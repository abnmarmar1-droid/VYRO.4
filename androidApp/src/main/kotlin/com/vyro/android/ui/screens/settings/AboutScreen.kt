/**
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vyro.android.ui.screens.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.vyro.android.BuildConfig
import com.vyro.android.LocalMiniPlayerBottomInset
import com.vyro.shared.generated.resources.Res
import com.vyro.shared.generated.resources.app_name
import com.vyro.shared.generated.resources.logo
import com.vyro.shared.ui.screens.AboutScreen
import com.vyro.shared.ui.settings.LocalSettingsPageHasTopBar
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AndroidAboutScreen(
    onNavigateBack: () -> Unit,
    onDevtoolsUnlocked: () -> Unit = {},
) {
    val miniPlayerInset = LocalMiniPlayerBottomInset.current

    AboutScreen(
        logo = painterResource(Res.drawable.logo),
        appName = stringResource(Res.string.app_name),
        version = BuildConfig.VERSION_NAME,
        isDebug = BuildConfig.DEBUG,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
        bottomInset = miniPlayerInset,
        onNavigateBack = onNavigateBack.takeUnless { LocalSettingsPageHasTopBar.current },
        onDevtoolsUnlocked = onDevtoolsUnlocked,
    )
}
