package com.vyro.shared.ui.settings

import androidx.compose.runtime.Composable

/** Opens the device file chooser; null where the platform has none wired up. */
@Composable
internal expect fun rememberBackgroundImagePicker(onPicked: (String) -> Unit): (() -> Unit)?
