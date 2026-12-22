package com.agniz.android.ui.menu

import androidx.compose.runtime.Composable
import com.agniz.shared.db.MusicDatabase
import com.agniz.shared.model.YTItem
import com.agniz.shared.ui.menu.SpeedDialToggle
import org.koin.compose.koinInject
import com.agniz.shared.ui.menu.rememberSpeedDialToggle as rememberSharedSpeedDialToggle

@Composable
internal fun rememberSpeedDialToggle(item: YTItem): SpeedDialToggle = rememberSharedSpeedDialToggle(item, koinInject<MusicDatabase>())
