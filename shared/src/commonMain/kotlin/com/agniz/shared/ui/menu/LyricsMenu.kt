/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.agniz.shared.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.agniz.shared.api.lyrics.LyricsUtils
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.ai_translation_for_track
import com.agniz.shared.generated.resources.ai_translation_new_desc
import com.agniz.shared.generated.resources.ai_translation_new_title
import com.agniz.shared.generated.resources.cancel
import com.agniz.shared.generated.resources.copied
import com.agniz.shared.generated.resources.copy
import com.agniz.shared.generated.resources.edit
import com.agniz.shared.generated.resources.edit_lyrics
import com.agniz.shared.generated.resources.lyrics_offset
import com.agniz.shared.generated.resources.lyrics_romanization_show_original
import com.agniz.shared.generated.resources.lyrics_romanize_title
import com.agniz.shared.generated.resources.lyrics_show_translations
import com.agniz.shared.generated.resources.no_provider_results_found
import com.agniz.shared.generated.resources.offset_ms
import com.agniz.shared.generated.resources.open_lyrics_settings
import com.agniz.shared.generated.resources.refetch
import com.agniz.shared.generated.resources.save
import com.agniz.shared.generated.resources.sources
import com.agniz.shared.model.LyricsProviderResult
import com.agniz.shared.model.SongItem
import com.agniz.shared.model.previewAspectRatio
import com.agniz.shared.model.previewThumbnailUrl
import com.agniz.shared.settings.Settings
import com.agniz.shared.settings.displayName
import com.agniz.shared.ui.components.ExpressiveSwitch
import com.agniz.shared.ui.components.Material3MenuGroup
import com.agniz.shared.ui.components.Material3MenuItemData
import com.agniz.shared.ui.components.PlayerMenuAction
import com.agniz.shared.ui.components.PlayerMenuPrimaryActions
import com.agniz.shared.ui.components.PopupVisibility
import com.agniz.shared.ui.components.lyrics.LyricsEditorScreen
import com.agniz.shared.ui.icons.AgnizIcons
import com.agniz.shared.ui.player.LocalPlayerPlatform
import com.agniz.shared.ui.utils.setText
import com.agniz.shared.ui.utils.verticalScrollWithDrag
import com.agniz.shared.viewmodels.LyricsUiState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LyricsMenu(
    song: SongItem,
    lyricsUiState: LyricsUiState,
    onDismiss: () -> Unit,
    onRefetch: (customTitle: String?, customArtist: String?) -> Unit,
    onLoadProviders: (customTitle: String?, customArtist: String?) -> Unit,
    onSelectProvider: (LyricsProviderResult) -> Unit,
    onShowLyricsOffset: () -> Unit,
    onLyricsChanged: () -> Unit,
    onManualAiTranslationChange: ((Boolean) -> Unit)? = null,
    onWebSearch: ((String) -> Boolean)? = null,
    onNewAiTranslation: (() -> Unit)? = null,
    onCopied: (() -> Unit)? = null,
    onOpenLyricsSettings: () -> Unit = {},
) {
    val clipboard = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()

    var editorSong by remember { mutableStateOf(song.id to song.title) }
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var showProviderDialog by rememberSaveable { mutableStateOf(false) }
    var showSearchDialog by rememberSaveable { mutableStateOf(false) }

    val queryTitle = lyricsUiState.queryTitle ?: song.title
    val queryArtist = lyricsUiState.queryArtist ?: song.artists.joinToString { it.name }
    var editText by rememberSaveable(
        stateSaver = TextFieldValue.Saver,
    ) { mutableStateOf(TextFieldValue(lyricsUiState.rawLyrics.orEmpty())) }
    val snackbarHostState = remember { SnackbarHostState() }
    val copiedMessage = stringResource(Res.string.copied)
    val romanizeAsMain = Settings.shared.isLyricsRomanizationActive && Settings.shared.lyricsRomanizeAsMain
    val toggleChecked =
        if (romanizeAsMain) {
            Settings.shared.lyricsShowOriginalLyrics
        } else {
            Settings.shared.lyricsRomanizationEnabled
        }
    var manualAiTranslationChecked by remember(lyricsUiState.manualAiTranslationEnabled) {
        mutableStateOf(lyricsUiState.manualAiTranslationEnabled)
    }

    PopupVisibility(visible = showEditDialog) {
        LyricsEditorScreen(
            songId = editorSong.first,
            songTitle = editorSong.second,
            rawLyrics = editText.text,
            onChanged = onLyricsChanged,
            onDismiss = {
                showEditDialog = false
                onDismiss()
            },
        )
    }

    PopupVisibility(visible = showSearchDialog) {
        LyricsSearchDialog(
            initialTitle = queryTitle,
            initialArtist = queryArtist,
            onDismiss = { showSearchDialog = false },
            onSearch = { title, artist ->
                onLoadProviders(title, artist)
                showSearchDialog = false
                showProviderDialog = true
            },
            onSearchOnline =
                onWebSearch?.let { search ->
                    { query ->
                        if (search(query)) {
                            showSearchDialog = false
                            onDismiss()
                        }
                    }
                },
        )
    }

    PopupVisibility(visible = showProviderDialog) {
        LyricsProviderDialog(
            search = lyricsUiState.providerSearch,
            noResultsText = stringResource(Res.string.no_provider_results_found),
            onDismiss = { showProviderDialog = false },
            onSelect = { result ->
                onSelectProvider(result)
                showProviderDialog = false
                onDismiss()
            },
        )
    }

    LocalPlayerPlatform.current.ModalSheet(
        onDismissRequest = onDismiss,
        sheetMaxWidth = BottomSheetDefaults.SheetMaxWidth,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .verticalScrollWithDrag(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExpressiveMediaMenuHeader(
                title = song.title,
                subtitle = song.artists.joinToString { it.displayName },
                thumbnail = song.previewThumbnailUrl,
                thumbnailAspectRatio = song.previewAspectRatio,
            )

            PlayerMenuPrimaryActions(
                actions =
                    listOf(
                        PlayerMenuAction(
                            icon = AgnizIcons.Outlined.Edit,
                            title = stringResource(Res.string.edit),
                            onClick = {
                                editText = TextFieldValue(LyricsUtils.lyricsForEditing(lyricsUiState.rawLyrics, lyricsUiState.lyrics))
                                editorSong = song.id to song.title
                                showEditDialog = true
                            },
                        ),
                        PlayerMenuAction(
                            icon = AgnizIcons.Outlined.Cached,
                            title = stringResource(Res.string.refetch),
                            onClick = {
                                onRefetch(queryTitle, queryArtist)
                                onDismiss()
                            },
                        ),
                        PlayerMenuAction(
                            icon = AgnizIcons.Outlined.Search,
                            title = stringResource(Res.string.sources),
                            onClick = {
                                showSearchDialog = true
                            },
                        ),
                    ),
            )

            Material3MenuGroup(
                items =
                    listOfNotNull(
                        if (Settings.shared.lyricsAiTranslationEnabled || onNewAiTranslation != null) {
                            Material3MenuItemData(
                                title = { Text(stringResource(Res.string.ai_translation_for_track)) },
                                icon = {
                                    Icon(
                                        imageVector = AgnizIcons.Outlined.Translate,
                                        contentDescription = null,
                                    )
                                },
                                onClick = {
                                    if (Settings.shared.lyricsAiTranslationEnabled) {
                                        manualAiTranslationChecked = !manualAiTranslationChecked
                                        onManualAiTranslationChange?.invoke(manualAiTranslationChecked)
                                    }
                                },
                                trailingContent = {
                                    ExpressiveSwitch(
                                        checked = manualAiTranslationChecked,
                                        enabled = Settings.shared.lyricsAiTranslationEnabled,
                                        onCheckedChange = {
                                            manualAiTranslationChecked = it
                                            onManualAiTranslationChange?.invoke(it)
                                        },
                                    )
                                },
                            )
                        } else {
                            null
                        },
                        onNewAiTranslation
                            ?.takeIf { Settings.shared.lyricsAiTranslationEnabled && manualAiTranslationChecked }
                            ?.let { translate ->
                                Material3MenuItemData(
                                    title = { Text(stringResource(Res.string.ai_translation_new_title)) },
                                    description = { Text(stringResource(Res.string.ai_translation_new_desc)) },
                                    icon = {
                                        Icon(
                                            imageVector = AgnizIcons.Outlined.Cached,
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        translate()
                                        onDismiss()
                                    },
                                )
                            },
                        if (lyricsUiState.lyrics.any {
                                !it.translatedText.isNullOrBlank() || !it.backgroundTranslatedText.isNullOrBlank()
                            }
                        ) {
                            Material3MenuItemData(
                                title = { Text(stringResource(Res.string.lyrics_show_translations)) },
                                icon = {
                                    Icon(
                                        imageVector = AgnizIcons.Outlined.Translate,
                                        contentDescription = null,
                                    )
                                },
                                onClick = {
                                    Settings.shared.lyricsShowTranslations = !Settings.shared.lyricsShowTranslations
                                },
                                trailingContent = {
                                    ExpressiveSwitch(
                                        checked = Settings.shared.lyricsShowTranslations,
                                        onCheckedChange = { Settings.shared.lyricsShowTranslations = it },
                                    )
                                },
                            )
                        } else {
                            null
                        },
                        Material3MenuItemData(
                            title = {
                                Text(
                                    stringResource(
                                        if (romanizeAsMain) {
                                            Res.string.lyrics_romanization_show_original
                                        } else {
                                            Res.string.lyrics_romanize_title
                                        },
                                    ),
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = AgnizIcons.Outlined.Translate,
                                    contentDescription = null,
                                )
                            },
                            onClick = {
                                if (romanizeAsMain) {
                                    Settings.shared.lyricsShowOriginalLyrics = !toggleChecked
                                } else {
                                    Settings.shared.lyricsRomanizationEnabled = !toggleChecked
                                }
                            },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = toggleChecked,
                                    onCheckedChange = {
                                        if (romanizeAsMain) {
                                            Settings.shared.lyricsShowOriginalLyrics = it
                                        } else {
                                            Settings.shared.lyricsRomanizationEnabled = it
                                        }
                                    },
                                )
                            },
                        ),
                        if (lyricsUiState.lyrics.any { it.time > 0L }) {
                            Material3MenuItemData(
                                title = { Text(stringResource(Res.string.lyrics_offset)) },
                                description = {
                                    val sign = if (lyricsUiState.timingOffsetMs > 0) "+" else ""
                                    Text(sign + stringResource(Res.string.offset_ms, lyricsUiState.timingOffsetMs))
                                },
                                icon = {
                                    Icon(
                                        imageVector = AgnizIcons.Outlined.FastForward,
                                        contentDescription = null,
                                    )
                                },
                                onClick = {
                                    onDismiss()
                                    onShowLyricsOffset()
                                },
                            )
                        } else {
                            null
                        },
                        Material3MenuItemData(
                            title = { Text(stringResource(Res.string.copy)) },
                            description = {
                                Text(
                                    lyricsUiState.lyrics
                                        .firstOrNull()
                                        ?.text
                                        .orEmpty(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = AgnizIcons.Outlined.ContentCopy,
                                    contentDescription = null,
                                )
                            },
                            onClick = {
                                val textToCopy =
                                    LyricsUtils.toPlainText(lyricsUiState.lyrics)
                                coroutineScope.launch {
                                    clipboard.setText(textToCopy)
                                    if (onCopied != null) {
                                        onCopied()
                                    } else {
                                        snackbarHostState.showSnackbar(copiedMessage)
                                    }
                                }
                            },
                        ),
                        Material3MenuItemData(
                            title = { Text(stringResource(Res.string.open_lyrics_settings)) },
                            icon = {
                                Icon(
                                    imageVector = AgnizIcons.Outlined.Settings,
                                    contentDescription = null,
                                )
                            },
                            onClick = {
                                onDismiss()
                                onOpenLyricsSettings()
                            },
                        ),
                    ),
            )

            SnackbarHost(snackbarHostState)
            Spacer(Modifier.height(24.dp))
        }
    }
}
