@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.agniz.shared.ui.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.ai_translation_enable
import com.agniz.shared.generated.resources.ai_translation_enable_description
import com.agniz.shared.generated.resources.app_language
import com.agniz.shared.generated.resources.audio_normalization
import com.agniz.shared.generated.resources.audio_quality
import com.agniz.shared.generated.resources.audio_quality_auto
import com.agniz.shared.generated.resources.audio_quality_high
import com.agniz.shared.generated.resources.audio_quality_low
import com.agniz.shared.generated.resources.cancel
import com.agniz.shared.generated.resources.cast_description
import com.agniz.shared.generated.resources.lyrics
import com.agniz.shared.generated.resources.lyrics_romanization_larger_text
import com.agniz.shared.generated.resources.lyrics_romanization_show_original
import com.agniz.shared.generated.resources.lyrics_romanization_show_romanization
import com.agniz.shared.generated.resources.lyrics_romanize_title
import com.agniz.shared.generated.resources.play_music_videos
import com.agniz.shared.generated.resources.play_music_videos_description
import com.agniz.shared.generated.resources.settings_cast_title
import com.agniz.shared.generated.resources.settings_normalization_summary
import com.agniz.shared.settings.Settings
import com.agniz.shared.ui.components.AlertDialog
import com.agniz.shared.ui.components.ExpressiveSwitch
import com.agniz.shared.ui.icons.AgnizIcons
import com.agniz.shared.ui.settings.SettingsChoice
import com.agniz.shared.ui.settings.SettingsHostChoice
import com.agniz.shared.ui.settings.SharedSettingsHost
import org.jetbrains.compose.resources.stringResource

private enum class OnboardingGridControl {
    SWITCH,
    CHOICE,
}

private data class OnboardingOptionTile(
    val id: String,
    val icon: ImageVector,
    val title: String,
    val subtitle: String? = null,
    val control: OnboardingGridControl,
    val checked: Boolean = false,
    val badgeText: String? = null,
    val testTag: String,
    val onAction: () -> Unit,
)

@Composable
fun OnboardingPreferences(
    page: OnboardingPage,
    host: SharedSettingsHost,
) {
    var settingsRevision by remember { mutableIntStateOf(0) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showAudioQualityDialog by remember { mutableStateOf(false) }
    val settings = Settings.shared

    // Re-evaluate values when settingsRevision changes.
    val languageChoices = remember(host.hostChoices, settingsRevision) {
        host.hostChoices[SettingsHostChoice.APP_LANGUAGE].orEmpty()
    }
    val selectedLanguageLabel =
        remember(languageChoices, settings.appLanguage, settingsRevision) {
            languageChoices.firstOrNull { it.id == settings.appLanguage }?.label ?: settings.appLanguage
        }
    val audioQualityChoices =
        listOf(
            SettingsChoice("AUTO", stringResource(Res.string.audio_quality_auto)),
            SettingsChoice("HIGH", stringResource(Res.string.audio_quality_high)),
            SettingsChoice("LOW", stringResource(Res.string.audio_quality_low)),
        )

    val tiles =
        when (page) {
            OnboardingPage.LANGUAGE_LYRICS -> {
                val romanizeAsMain = settings.isLyricsRomanizationActive && settings.lyricsRomanizeAsMain
                val largerTextLabel =
                    stringResource(if (romanizeAsMain) Res.string.lyrics_romanize_title else Res.string.lyrics)
                val secondaryChecked =
                    if (romanizeAsMain) settings.lyricsShowOriginalLyrics else settings.lyricsRomanizationEnabled
                val secondaryTitle =
                    stringResource(
                        if (romanizeAsMain) {
                            Res.string.lyrics_romanization_show_original
                        } else {
                            Res.string.lyrics_romanization_show_romanization
                        },
                    )
                val translationChecked = settings.lyricsAiTranslationEnabled
                buildList {
                    if (languageChoices.isNotEmpty()) {
                        add(
                            OnboardingOptionTile(
                                id = "appLanguage",
                                icon = AgnizIcons.Outlined.Language,
                                title = stringResource(Res.string.app_language),
                                subtitle = selectedLanguageLabel,
                                control = OnboardingGridControl.CHOICE,
                                badgeText = selectedLanguageLabel,
                                checked = true,
                                testTag = "onboarding_option_app_language",
                                onAction = { showLanguageDialog = true },
                            ),
                        )
                    }
                    add(
                        OnboardingOptionTile(
                            id = "translationEnabled",
                            icon = AgnizIcons.Outlined.Translate,
                            title = stringResource(Res.string.ai_translation_enable),
                            subtitle = stringResource(Res.string.ai_translation_enable_description),
                            control = OnboardingGridControl.SWITCH,
                            checked = translationChecked,
                            testTag = "onboarding_option_translation",
                            onAction = {
                                settings.lyricsAiTranslationEnabled = !translationChecked
                                settingsRevision++
                            },
                        ),
                    )
                    add(
                        OnboardingOptionTile(
                            id = "romanizationLargerText",
                            icon = AgnizIcons.Outlined.FormatAlignCenter,
                            title = stringResource(Res.string.lyrics_romanization_larger_text),
                            subtitle = largerTextLabel,
                            control = OnboardingGridControl.CHOICE,
                            badgeText = largerTextLabel,
                            checked = romanizeAsMain,
                            testTag = "onboarding_option_romanization_main",
                            onAction = {
                                val useRomanization = !romanizeAsMain
                                settings.lyricsRomanizeAsMain = useRomanization
                                if (useRomanization) {
                                    settings.lyricsRomanizationEnabled = true
                                }
                                settingsRevision++
                            },
                        ),
                    )
                    add(
                        OnboardingOptionTile(
                            id = "showSecondaryLyrics",
                            icon = AgnizIcons.Outlined.Lyrics,
                            title = secondaryTitle,
                            control = OnboardingGridControl.SWITCH,
                            checked = secondaryChecked,
                            testTag = "onboarding_option_secondary_lyrics",
                            onAction = {
                                val updated = !secondaryChecked
                                if (romanizeAsMain) {
                                    settings.lyricsShowOriginalLyrics = updated
                                } else {
                                    settings.lyricsRomanizationEnabled = updated
                                }
                                settingsRevision++
                            },
                        ),
                    )
                }
            }

            OnboardingPage.PLAYBACK -> {
                val videoEnabled = settings.musicVideoPlaybackEnabled
                val castEnabled = settings.castEnabled
                val normEnabled = settings.audioNormalization
                val currentQualityLabel =
                    audioQualityChoices.firstOrNull { it.id == settings.audioQuality }?.label ?: settings.audioQuality
                listOf(
                    OnboardingOptionTile(
                        id = "musicVideoPlaybackEnabled",
                        icon = AgnizIcons.Outlined.SmartDisplay,
                        title = stringResource(Res.string.play_music_videos),
                        subtitle = stringResource(Res.string.play_music_videos_description),
                        control = OnboardingGridControl.SWITCH,
                        checked = videoEnabled,
                        testTag = "onboarding_option_music_video",
                        onAction = {
                            settings.musicVideoPlaybackEnabled = !videoEnabled
                            settingsRevision++
                        },
                    ),
                    OnboardingOptionTile(
                        id = "castEnabled",
                        icon = AgnizIcons.Outlined.Cast,
                        title = stringResource(Res.string.settings_cast_title),
                        subtitle = stringResource(Res.string.cast_description),
                        control = OnboardingGridControl.SWITCH,
                        checked = castEnabled,
                        testTag = "onboarding_option_cast",
                        onAction = {
                            settings.castEnabled = !castEnabled
                            settingsRevision++
                        },
                    ),
                    OnboardingOptionTile(
                        id = "audioQuality",
                        icon = AgnizIcons.Outlined.Equalizer,
                        title = stringResource(Res.string.audio_quality),
                        subtitle = currentQualityLabel,
                        control = OnboardingGridControl.CHOICE,
                        badgeText = currentQualityLabel,
                        checked = true,
                        testTag = "onboarding_option_audio_quality",
                        onAction = { showAudioQualityDialog = true },
                    ),
                    OnboardingOptionTile(
                        id = "audioNormalization",
                        icon = AgnizIcons.Outlined.Tune,
                        title = stringResource(Res.string.audio_normalization),
                        subtitle = stringResource(Res.string.settings_normalization_summary),
                        control = OnboardingGridControl.SWITCH,
                        checked = normEnabled,
                        testTag = "onboarding_option_normalization",
                        onAction = {
                            settings.audioNormalization = !normEnabled
                            settingsRevision++
                        },
                    ),
                )
            }

            else -> {
                emptyList()
            }
        }

    OnboardingGridLayout(
        items = tiles,
        preferredColumns = 2,
        wideColumns = 2,
    ) { tile ->
        OnboardingGridCard(
            icon = tile.icon,
            title = tile.title,
            subtitle = tile.subtitle,
            badgeText = if (tile.control == OnboardingGridControl.CHOICE) tile.badgeText else null,
            selected = tile.checked,
            testTag = tile.testTag,
            role = if (tile.control == OnboardingGridControl.SWITCH) Role.Switch else Role.Button,
            trailingContent =
                if (tile.control == OnboardingGridControl.SWITCH) {
                    {
                        ExpressiveSwitch(
                            checked = tile.checked,
                            onCheckedChange = null,
                        )
                    }
                } else {
                    null
                },
            onClick = tile.onAction,
        )
    }

    if (showLanguageDialog && languageChoices.isNotEmpty()) {
        OnboardingChoiceDialog(
            title = stringResource(Res.string.app_language),
            choices = languageChoices,
            selectedId = settings.appLanguage,
            onDismiss = { showLanguageDialog = false },
            onSelect = { choice ->
                host.onHostChoiceSelected(SettingsHostChoice.APP_LANGUAGE, choice.id)
                settingsRevision++
                showLanguageDialog = false
            },
        )
    }

    if (showAudioQualityDialog) {
        OnboardingChoiceDialog(
            title = stringResource(Res.string.audio_quality),
            choices = audioQualityChoices,
            selectedId = settings.audioQuality,
            onDismiss = { showAudioQualityDialog = false },
            onSelect = { choice ->
                settings.audioQuality = choice.id
                settingsRevision++
                showAudioQualityDialog = false
            },
        )
    }
}

@Composable
private fun OnboardingChoiceDialog(
    title: String,
    choices: List<SettingsChoice>,
    selectedId: String,
    onDismiss: () -> Unit,
    onSelect: (SettingsChoice) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(choices, key = { it.id }) { choice ->
                    val selected = choice.id == selectedId
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.RadioButton) { onSelect(choice) }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RadioButton(selected = selected, onClick = null)
                        Text(
                            text = choice.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color =
                                if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(Res.string.cancel))
            }
        },
    )
}
