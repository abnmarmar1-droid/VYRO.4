package com.vyro.android.ui.menu

import androidx.compose.runtime.Composable
import com.vyro.shared.db.MusicDatabase
import com.vyro.shared.model.YTItem
import com.vyro.shared.ui.menu.SpeedDialToggle
import org.koin.compose.koinInject
import com.vyro.shared.ui.menu.rememberSpeedDialToggle as rememberSharedSpeedDialToggle

@Composable
internal fun rememberSpeedDialToggle(item: YTItem): SpeedDialToggle = rememberSharedSpeedDialToggle(item, koinInject<MusicDatabase>())
