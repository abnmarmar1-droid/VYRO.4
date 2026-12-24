/*
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vyro.android

import android.app.Application
import android.app.NotificationManager
import android.app.UiModeManager
import android.app.WallpaperManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.quicksettings.TileService
import android.util.Log
import android.webkit.WebView
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import coil3.ImageLoader
import coil3.SingletonImageLoader
import com.vyro.android.backup.BackupRestoreManager
import com.vyro.android.carlights.CarLights
import com.vyro.android.deviceconnect.AndroidDeviceConnect
import com.vyro.android.di.appModule
import com.vyro.android.locale.AppLocale
import com.vyro.android.onboarding.LegacyInstallMigration
import com.vyro.android.onboarding.OnboardingManager
import com.vyro.android.onboarding.shouldApplyTvContinuePlaybackDefault
import com.vyro.android.playback.AudioCacheManager
import com.vyro.android.playback.DownloadService
import com.vyro.android.playback.MusicService
import com.vyro.android.playback.PlayerConnection
import com.vyro.android.playback.SongDownloadManager
import com.vyro.android.playlistimport.AndroidPlaylistImportNotifier
import com.vyro.android.quicksettings.MusicRecognizerTileService
import com.vyro.android.recognition.MusicRecognitionService
import com.vyro.android.scrobble.LastFmSessionNotification
import com.vyro.android.ui.GlobalPlaybackNetworkMonitor
import com.vyro.android.utils.CrashHandler
import com.vyro.android.utils.IconUtils
import com.vyro.android.utils.SentryManager
import com.vyro.android.utils.createAppImageLoader
import com.vyro.android.utils.isAndroidTv
import com.vyro.android.widget.ExpressiveWidgetReceiver
import com.vyro.android.widget.VyroWidgetManager
import com.vyro.android.widget.MusicWidgetReceiver
import com.vyro.android.widget.PlaylistWidgetReceiver
import com.vyro.android.widget.RecognizerWidgetReceiver
import com.vyro.android.widget.RecognizerWidgets
import com.vyro.android.widget.TurntableWidgetReceiver
import com.vyro.android.widget.WidgetThemeConfig
import com.vyro.shared.api.lastfm.LastFM
import com.vyro.shared.api.lastfm.LastFmGalleryBrowser
import com.vyro.shared.auth.AuthManager
import com.vyro.shared.db.MusicDatabase
import com.vyro.shared.db.checkAndroidDatabaseVersion
import com.vyro.shared.discord.DiscordRpcManager
import com.vyro.shared.discord.DiscordTokenStore
import com.vyro.shared.discord.observeDiscordInitialization
import com.vyro.shared.equalizer.EqualizerProfiles
import com.vyro.shared.listentogether.network.isAllowedListenTogetherServerUrl
import com.vyro.shared.playlist.PendingPlaylistAdds
import com.vyro.shared.settings.BlockedContent
import com.vyro.shared.settings.ResumeOnOpenMode
import com.vyro.shared.settings.Settings
import com.vyro.shared.state.GlobalYouTube
import com.vyro.shared.state.SongLikeState
import com.vyro.shared.state.SongMetadataState
import com.vyro.shared.state.coreModule
import com.vyro.shared.utils.isCrashReportingAvailable
import com.vyro.shared.youtube.di.sharedModule
import com.vyro.shared.youtube.playback.AndroidContextProvider
import com.vyro.shared.youtube.playback.PlaybackEventLevel
import com.vyro.shared.youtube.playback.PlaybackEventLog
import com.vyro.shared.youtube.playback.PlaybackNetworkStateStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttp
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.setResourceReaderAndroidContext
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import com.vyro.shared.BuildConfig as SharedBuildConfig

class App :
    Application(),
    SingletonImageLoader.Factory {
    internal val startup = AppStartup()
    internal lateinit var recovery: StartupRecovery
        private set
    internal var infrastructureReady = false
        private set
    internal var restoringBackup = false
        private set

    val playbackNetworkMonitor by lazy { GlobalPlaybackNetworkMonitor(this) }

    lateinit var onboardingManager: OnboardingManager
        private set
    lateinit var legacyInstallMigration: LegacyInstallMigration
        private set

    var hadLegacyInstallationAtStartup: Boolean = false
        private set

    companion object {
        private const val TAG = "App"
        lateinit var instance: App
            private set

    }

    override fun attachBaseContext(base: Context) {
        val process = currentProcessName()
        if (process != "${base.packageName}:crash") CrashHandler.install(base)
        if (process == "${base.packageName}:crash") {
            CrashHandler.installCrashScreenGuard(base)
            super.attachBaseContext(base)
            return
        }
        if (currentProcessName() == "${base.packageName}:potoken") {
            super.attachBaseContext(base)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) WebView.setDataDirectorySuffix("potoken")
        } else if (process == base.packageName) {
            recovery =
                StartupRecovery(CrashHandler.store(base).pendingReportId()) {
                    infrastructureReady = false
                    CrashHandler.record(base, it)
                }
            var context = base
            recovery.run { context = AppLocale.wrap(base) }
            super.attachBaseContext(context)
        } else {
            super.attachBaseContext(AppLocale.wrap(base))
        }
    }

    @OptIn(ExperimentalResourceApi::class)
    override fun onCreate() {
        super.onCreate()
        Timber.plant(AppFailureTree())
        instance = this
        AndroidContextProvider.applicationContext = applicationContext
        val processName = currentProcessName()
        if (processName == packageName) {
            removeLegacyUpdateNotifications()
            Settings.shared.hasCanvasToggle = true
            recovery.run { initializeMainProcess() }
            return
        }
        setResourceReaderAndroidContext(applicationContext)
        if (processName == "$packageName:potoken" || processName == "$packageName:crash") {
            OkHttp.initialize(this)
        }
        if (processName == "$packageName:potoken" && BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
    }

    private fun removeLegacyUpdateNotifications() {
        getSystemService(NotificationManager::class.java)?.let { notifications ->
            listOf(1400, 1401, 1402).forEach(notifications::cancel)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                notifications.deleteNotificationChannel("updates")
            }
        }
        // Remove APKs left in the cache by older versions of the Android updater.
        cacheDir.resolve("updates").deleteRecursively()
    }

    @OptIn(ExperimentalResourceApi::class)
    private fun initializeMainProcess() {
        setResourceReaderAndroidContext(applicationContext)
        val appStart = SystemClock.elapsedRealtime()
        val hasPendingRestore = BackupRestoreManager.hasPendingRestore(this)
        restoringBackup = hasPendingRestore
        CoroutineScope(Dispatchers.Main.immediate).launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                startup.initialize(
                    restore = {
                        if (hasPendingRestore) {
                            withContext(Dispatchers.IO) { BackupRestoreManager.applyPendingRestore(this@App) }
                            Settings.shared.androidLastStorageAudit = 0L
                            Settings.shared.androidLastTrackedPlaylistSync = 0L
                        }
                    },
                    start = {
                        initializeApp(appStart)
                        infrastructureReady = true
                        withContext(Dispatchers.IO) {
                            Snapshot.withMutableSnapshot { SongLikeState.initialize() }
                            AuthManager().restorePersistedSession()
                        }
                        if (onboardingManager.isComplete) startDatabaseDependentServices()
                    },
                )
                restoringBackup = false
                if (hasPendingRestore) refreshWidgetsAfterRestore()
            } catch (error: Throwable) {
                recovery.capture(error)
            }
        }
    }

    private var wallpaperColorsListener: WallpaperManager.OnColorsChangedListener? = null
    private var widgetThemeObservationStarted = false

    private fun refreshWidgetsAfterRestore() {
        val manager = AppWidgetManager.getInstance(this) ?: return
        listOf(
            MusicWidgetReceiver::class.java,
            ExpressiveWidgetReceiver::class.java,
            PlaylistWidgetReceiver::class.java,
            TurntableWidgetReceiver::class.java,
            RecognizerWidgetReceiver::class.java,
        ).forEach { receiver ->
            val component = ComponentName(this, receiver)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                sendBroadcast(
                    Intent(
                        AppWidgetManager.ACTION_APPWIDGET_UPDATE,
                    ).setComponent(component).putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids),
                )
            }
        }
    }

    private fun observeWidgetThemeChanges() {
        if (widgetThemeObservationStarted) return
        widgetThemeObservationStarted = true
        get<CoroutineScope>().launch {
            snapshotFlow { WidgetThemeConfig.fromSettings() }
                .distinctUntilChanged()
                .collectLatest {
                    refreshInstalledWidgetsTheme()
                }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            getSystemService(UiModeManager::class.java)?.addContrastChangeListener(mainExecutor) {
                get<CoroutineScope>().launch { refreshInstalledWidgetsTheme() }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1 && wallpaperColorsListener == null) {
            runCatching {
                val listener =
                    WallpaperManager.OnColorsChangedListener { _, _ ->
                        if (Settings.shared.materialYouEnabled) {
                            get<CoroutineScope>().launch { refreshInstalledWidgetsTheme() }
                        }
                    }
                WallpaperManager.getInstance(this).addOnColorsChangedListener(listener, Handler(Looper.getMainLooper()))
                wallpaperColorsListener = listener
            }.onFailure { error ->
                Timber.tag(TAG).w(error, "Could not observe wallpaper color changes for widgets")
            }
        }
    }

    private suspend fun refreshInstalledWidgetsTheme() {
        runCatching {
            get<VyroWidgetManager>().refreshWidgetsTheme()
        }.onFailure { error ->
            if (error is CancellationException) throw error
            Timber.tag(TAG).w(error, "Failed to refresh widgets after theme change")
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (!infrastructureReady) return
        get<CoroutineScope>().launch { refreshInstalledWidgetsTheme() }
    }

    private fun initializeApp(appStart: Long) {
        checkAndroidDatabaseVersion(this)
        LastFM.initialize(SharedBuildConfig.LASTFM_API_KEY, SharedBuildConfig.LASTFM_SECRET)
        LastFM.renderedPageLoader = LastFmGalleryBrowser::load
        playbackNetworkMonitor.start()
        AppLocale.sync(this)
        legacyInstallMigration = LegacyInstallMigration(this)
        hadLegacyInstallationAtStartup = legacyInstallMigration.hasLegacyInstallation()
        onboardingManager = OnboardingManager(this, hadLegacyInstallationAtStartup)
        applyTvContinuePlaybackDefault()
        if (hadLegacyInstallationAtStartup) Settings.shared.migrateLegacyV13AccountSettings()
        setPlaybackServicesEnabled(onboardingManager.isComplete)
        migrateTelemetryConsent()
        migrateCleartextIntegrations()
        migrateLegacyEqualizerProfiles()
        EqualizerProfiles.ensureDefaultProfile()

        if (onboardingManager.isComplete) SentryManager.initialize(this)

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        val koinStart = SystemClock.elapsedRealtime()
        startKoin {
            androidContext(this@App)
            modules(coreModule, sharedModule, appModule)
        }
        Timber.tag(TAG).d("Koin init complete elapsed=%dms", SystemClock.elapsedRealtime() - koinStart)
        CarLights.start(
            context = this,
            applicationScope = get<CoroutineScope>(),
            playerConnection = { get<PlayerConnection>() },
            imageLoader = { get<ImageLoader>() },
        )

        get<CoroutineScope>().launch(Dispatchers.Main.immediate) {
            ProcessLifecycleOwner
                .get()
                .lifecycle.currentStateFlow
                .map { it.isAtLeast(Lifecycle.State.STARTED) }
                .distinctUntilChanged()
                .collect(DiscordRpcManager::setForeground)
        }
        get<CoroutineScope>().launch(Dispatchers.Main.immediate) {
            observeDiscordInitialization {
                DiscordTokenStore.init(this@App)
                DiscordRpcManager.init(GlobalYouTube.client)
            }
        }

        get<CoroutineScope>().launch {
            IconUtils.syncWithPreference(this@App)
        }

        get<CoroutineScope>().launch {
            BlockedContent.refreshAiSlopBlocklist()
        }

        val nm = NotificationManagerCompat.from(this)
        nm.createNotificationChannel(
            NotificationChannelCompat
                .Builder(SongDownloadManager.CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName(getString(R.string.downloads))
                .build(),
        )
        nm.createNotificationChannel(
            NotificationChannelCompat
                .Builder(SongDownloadManager.COMPLETION_CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(getString(R.string.completed_downloads))
                .build(),
        )
        AndroidPlaylistImportNotifier.ensureChannel(this)
        LastFmSessionNotification.register(this)

        Timber.tag(TAG).d("App onCreate complete elapsed=%dms", SystemClock.elapsedRealtime() - appStart)
    }

    private fun migrateLegacyEqualizerProfiles() {
        if (Settings.shared.equalizerProfilesJson.isNotEmpty()) return
        val legacy = getSharedPreferences("nanosonic_eq_profiles", MODE_PRIVATE)
        EqualizerProfiles.migrateLegacy(legacy.getString("eq_profiles", null), legacy.getString("active_profile_id", null))
    }

    private fun migrateCleartextIntegrations() {
        if (!isAllowedListenTogetherServerUrl(Settings.shared.listenTogetherServerUrl)) {
            Settings.shared.listenTogetherServerUrl = Settings.DEFAULT_LISTEN_TOGETHER_SERVER_URL
        }
        Settings.shared.listenTogetherCustomServers =
            Settings.shared.listenTogetherCustomServers
                .lineSequence()
                .filter(::isAllowedListenTogetherServerUrl)
                .joinToString("\n")
    }

    private fun migrateTelemetryConsent() {
        if (!isCrashReportingAvailable()) return
        val preferences = getSharedPreferences("vyro_security_migrations", MODE_PRIVATE)
        if (!preferences.getBoolean("telemetry_consent_v1", false)) {
            Settings.shared.sentryEnabled = false
            preferences.edit { putBoolean("telemetry_consent_v1", true) }
        }
    }

    private fun applyTvContinuePlaybackDefault() {
        val preferences = getSharedPreferences("vyro_onboarding", MODE_PRIVATE)
        val applied = preferences.getBoolean("tv_continue_playback_default_v1", false)
        if (
            shouldApplyTvContinuePlaybackDefault(
                isTv = isAndroidTv(),
                hasLegacyInstallation = hadLegacyInstallationAtStartup,
                onboardingComplete = onboardingManager.isComplete,
                migrationApplied = applied,
            )
        ) {
            Settings.shared.resumeOnOpenMode = ResumeOnOpenMode.ASK
            preferences.edit { putBoolean("tv_continue_playback_default_v1", true) }
        }
    }

    fun completeOnboarding(sendCrashReports: Boolean) {
        if (isCrashReportingAvailable()) Settings.shared.sentryEnabled = sendCrashReports
        onboardingManager.complete()
        setPlaybackServicesEnabled(true)
        SentryManager.initialize(this)
        startDatabaseDependentServices()
    }

    private fun setPlaybackServicesEnabled(enabled: Boolean) {
        val state =
            if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        listOf(MusicService::class.java, DownloadService::class.java).forEach { service ->
            packageManager.setComponentEnabledSetting(
                ComponentName(this, service),
                state,
                PackageManager.DONT_KILL_APP,
            )
        }
    }

    internal fun restoreDeviceConnectIfEnabled() {
        val canUseLocalNetwork = AndroidDeviceConnect.canUseLocalNetwork(this)
        get<CoroutineScope>().launch {
            AndroidDeviceConnect.manager.restoreIfEnabled(applicationContext, canUseLocalNetwork)
        }
    }

    private fun startDatabaseDependentServices() {
        get<CoroutineScope>().launch(Dispatchers.IO) {
            SongLikeState.recoverDatabaseLikes(get<MusicDatabase>())
        }
        get<CoroutineScope>().launch(Dispatchers.IO) { SentryManager.reportPlaybackClientStats() }
        get<CoroutineScope>().launch {
            MusicRecognitionService.status.collect {
                try {
                    TileService.requestListeningState(this@App, ComponentName(this@App, MusicRecognizerTileService::class.java))
                } catch (_: IllegalArgumentException) {
                    // Android rejects tile refreshes from a profile that is not the current user.
                } catch (error: SecurityException) {
                    Timber.tag(TAG).w(error, "Quick Settings tile refresh denied for this app or profile")
                }
            }
        }
        get<CoroutineScope>().launch {
            MusicRecognitionService.status.collectLatest {
                RecognizerWidgets.update(this@App)
            }
        }
        observeWidgetThemeChanges()
        SongMetadataState.bind(get<MusicDatabase>(), get<CoroutineScope>())
        PendingPlaylistAdds.bind(get<MusicDatabase>(), get<CoroutineScope>())
        get<SongDownloadManager>().observeTrackedPlaylists(get<CoroutineScope>())
        get<CoroutineScope>().launch {
            PlaybackNetworkStateStore.state
                .map { it.connected }
                .distinctUntilChanged()
                .collectLatest { connected ->
                    if (connected) get<AudioCacheManager>().repairDownloadedArtwork()
                }
        }
        get<CoroutineScope>().launch {
            val settings = Settings.shared
            val location = Json.encodeToString(listOf(settings.audioCacheLocation, settings.downloadLocation, settings.customDownloadPath))
            val now = System.currentTimeMillis()
            if (get<AudioCacheManager>().needsLegacyAudioImport() ||
                startupMaintenanceDue(settings.androidLastStorageAudit, now, STORAGE_AUDIT_INTERVAL_MS) ||
                settings.androidStorageAuditLocation != location
            ) {
                runStartupStorageAudit(
                    audit = { get<AudioCacheManager>().reconcileStorage() },
                    onSuccess = {
                        settings.androidStorageAuditLocation = location
                        settings.androidLastStorageAudit = now
                    },
                    onFailure = { Timber.tag(TAG).w(it, "Startup storage audit failed; retrying on next startup") },
                )
            }
        }
        get<CoroutineScope>().launch {
            val now = System.currentTimeMillis()
            if (PlaybackNetworkStateStore.current.connected &&
                startupMaintenanceDue(Settings.shared.androidLastTrackedPlaylistSync, now, TRACKED_PLAYLIST_SYNC_INTERVAL_MS)
            ) {
                if (get<SongDownloadManager>().syncTrackedPlaylists()) Settings.shared.androidLastTrackedPlaylistSync = now
            }
        }
        get<CoroutineScope>().launch {
            SongLikeState.newLikes.collect { song ->
                if (Settings.shared.autoDownloadOnLike) get<SongDownloadManager>().download(song)
            }
        }
        get<CoroutineScope>().launch(Dispatchers.IO) {
            if (get<SongDownloadManager>().hasRunnableDownloads()) DownloadService.start(this@App)
        }
    }

    override fun newImageLoader(context: Context): ImageLoader = createAppImageLoader(context)
}

private class AppFailureTree : Timber.Tree() {
    override fun isLoggable(
        tag: String?,
        priority: Int,
    ): Boolean = priority == Log.WARN || priority == Log.ERROR

    override fun log(
        priority: Int,
        tag: String?,
        message: String,
        t: Throwable?,
    ) {
        val level =
            when (priority) {
                Log.ERROR -> PlaybackEventLevel.ERROR
                Log.WARN -> PlaybackEventLevel.WARN
                else -> return
            }
        if (message.startsWith("[YtLogger] ")) return
        val messageWithoutThrowable =
            t?.let { throwable ->
                val stackTrace =
                    StringWriter(256)
                        .also { writer ->
                            throwable.printStackTrace(PrintWriter(writer, false))
                        }.toString()
                message.removeSuffix("\n$stackTrace").removeSuffix(stackTrace).removeSuffix("\n")
            } ?: message
        PlaybackEventLog.captureApplicationFailure(level, tag ?: "Android", messageWithoutThrowable, t)
    }
}

private fun currentProcessName(): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        Application.getProcessName()
    } else {
        File("/proc/self/cmdline").readText().substringBefore('\u0000')
    }
