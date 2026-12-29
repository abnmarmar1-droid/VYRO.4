package com.vyro.shared.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vyro.shared.ui.glass.glassDialogSurface
import com.vyro.shared.cast.CastDevice
import com.vyro.shared.cast.CastError
import com.vyro.shared.cast.CastProtocol
import com.vyro.shared.cast.CastState
import com.vyro.shared.deviceconnect.DcSyncState
import com.vyro.shared.deviceconnect.DeviceConnectManager
import com.vyro.shared.generated.resources.Res
import com.vyro.shared.generated.resources.cast_connection_failed
import com.vyro.shared.generated.resources.cast_discovery_failed
import com.vyro.shared.generated.resources.cast_no_media
import com.vyro.shared.generated.resources.cast_playback_failed
import com.vyro.shared.generated.resources.cast_stream_port_unavailable
import com.vyro.shared.generated.resources.cast_stream_unreachable
import com.vyro.shared.generated.resources.cast_unsupported_stream
import com.vyro.shared.generated.resources.dlna
import com.vyro.shared.generated.resources.fcast
import com.vyro.shared.generated.resources.google_cast
import com.vyro.shared.generated.resources.sonos
import com.vyro.shared.settings.Settings
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CastDeviceDialog(
    devices: List<CastDevice>,
    state: CastState,
    onDismiss: () -> Unit,
    onStartDiscovery: () -> Unit,
    onStopDiscovery: () -> Unit,
    onDeviceClick: (CastDevice) -> Unit,
    onDisconnect: () -> Unit,
    deviceState: DeviceConnectManager.State? = null,
    syncState: DcSyncState = DcSyncState(),
    onEnableDeviceConnect: (() -> Unit)? = null,
    onTransferTo: (String) -> Unit = {},
) {
    if (!Settings.shared.castEnabled) return
    val visible by LocalVisualWorkActive.current.collectAsState()
    DisposableEffect(visible) {
        if (visible) onStartDiscovery()
        onDispose(onStopDiscovery)
    }
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.widthIn(max = 480.dp),
    ) {
        Surface(
            shape = AlertDialogDefaults.shape,
            color = Color.Transparent,
            tonalElevation = 0.dp,
            modifier = Modifier.glassDialogSurface(AlertDialogDefaults.shape),
        ) {
            ConnectedDevicesContent(
                devices = devices,
                castState = state,
                onDeviceClick = onDeviceClick,
                onDisconnectCast = onDisconnect,
                onClose = onDismiss,
                deviceState = deviceState,
                syncState = syncState,
                onEnableDeviceConnect = onEnableDeviceConnect,
                onTransferTo = onTransferTo,
                modifier = Modifier.heightIn(max = 640.dp),
            )
        }
    }
}

@Composable
internal fun protocolName(protocol: CastProtocol): String =
    stringResource(
        when (protocol) {
            CastProtocol.FCAST -> Res.string.fcast
            CastProtocol.GOOGLE_CAST -> Res.string.google_cast
            CastProtocol.DLNA -> Res.string.dlna
            CastProtocol.SONOS -> Res.string.sonos
        },
    )

internal val CastError.stringResource: StringResource
    get() =
        when (this) {
            CastError.DISCOVERY_FAILED -> Res.string.cast_discovery_failed
            CastError.NO_MEDIA -> Res.string.cast_no_media
            CastError.UNSUPPORTED_STREAM -> Res.string.cast_unsupported_stream
            CastError.CONNECTION_FAILED -> Res.string.cast_connection_failed
            CastError.PLAYBACK_FAILED -> Res.string.cast_playback_failed
            CastError.STREAM_PORT_UNAVAILABLE -> Res.string.cast_stream_port_unavailable
            CastError.STREAM_UNREACHABLE -> Res.string.cast_stream_unreachable
        }
