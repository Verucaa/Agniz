/*
 * Agniz Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.shared.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.settings_home_section_dynamic
import com.agniz.shared.generated.resources.settings_home_section_items
import com.agniz.shared.settings.Settings
import com.agniz.shared.ui.screens.HomeShelfBuilder
import com.agniz.shared.ui.screens.homeContentText
import com.agniz.shared.viewmodels.HomeViewModel.HomeUiState
import org.jetbrains.compose.resources.stringResource

@Composable
fun settingsHomeSections(state: HomeUiState): List<SettingsHomeSection> =
    HomeShelfBuilder.build(state, homeContentText(), 1000.dp, includeHidden = true).map { section ->
        SettingsHomeSection(
            id = section.key,
            preferenceKey = section.visibilityKey,
            title = section.title,
            description =
                if (section.items.isNotEmpty()) {
                    stringResource(Res.string.settings_home_section_items, section.items.size)
                } else {
                    stringResource(Res.string.settings_home_section_dynamic)
                },
            visible = Settings.shared.shouldShowHomeSection(section.visibilityKey, section.title, section.legacyVisibilityKey),
        )
    }
