@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.agniz.shared.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.add_to_favorites
import com.agniz.shared.generated.resources.remove_from_favorites
import com.agniz.shared.ui.icons.AgnizIcons
import com.agniz.shared.ui.theme.rememberAgnizGlassTokens
import com.agniz.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlaylistHeaderActions(
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    playLabel: String,
    shuffleLabel: String,
    showPlayback: Boolean,
    isFavorite: Boolean,
    onFavorite: (() -> Unit)?,
    buttonHeight: Dp,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showPlayback) {
            HeaderPlaybackButtons(onPlayAll, onShuffle, playLabel, shuffleLabel, buttonHeight, Modifier.weight(1f))
        } else {
            Spacer(Modifier.weight(1f))
        }
        if (onFavorite != null) {
            val glassTokens = rememberAgnizGlassTokens(elevated = true)
            val isLight = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
            ToggleButton(
                checked = isFavorite,
                onCheckedChange = { onFavorite() },
                modifier = Modifier.testTag("playlist_favorite").height(buttonHeight).width(48.dp).tvFocusHighlight(CircleShape),
                shapes = ToggleButtonDefaults.shapesFor(buttonHeight).withStaticCorners(),
                colors =
                    ToggleButtonDefaults.colors(
                        containerColor = if (glassTokens.enabled) glassTokens.elevatedContainerColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        checkedContainerColor = if (glassTokens.enabled) Color.White.copy(alpha = 0.94f) else MaterialTheme.colorScheme.primary,
                        checkedContentColor = if (glassTokens.enabled) Color(0xFF0E0F12) else MaterialTheme.colorScheme.onPrimary,
                    ),
                border =
                    if (glassTokens.enabled) {
                        if (isFavorite && isLight) BorderStroke(1.dp, Color(0x22000000)) else glassTokens.borderStroke
                    } else {
                        null
                    },
                contentPadding = PaddingValues(0.dp),
            ) {
                Icon(
                    if (isFavorite) AgnizIcons.Filled.Favorite else AgnizIcons.Default.FavoriteBorder,
                    stringResource(if (isFavorite) Res.string.remove_from_favorites else Res.string.add_to_favorites),
                    Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
internal fun HeaderPlaybackButtons(
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    playLabel: String,
    shuffleLabel: String,
    buttonHeight: Dp,
    modifier: Modifier = Modifier,
    playFirst: Boolean = false,
    tonalShuffle: Boolean = false,
    enabled: Boolean = true,
) {
    val labels = if (playFirst) listOf(playLabel, shuffleLabel) else listOf(shuffleLabel, playLabel)
    val icons =
        if (playFirst) {
            listOf(
                AgnizIcons.Default.PlayArrow,
                AgnizIcons.Rounded.Shuffle,
            )
        } else {
            listOf(AgnizIcons.Rounded.Shuffle, AgnizIcons.Default.PlayArrow)
        }
    val callbacks = if (playFirst) listOf(onPlayAll, onShuffle) else listOf(onShuffle, onPlayAll)
    ButtonGroup(
        overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) },
        modifier = modifier,
        expandedRatio = 1f,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            customItem(
                buttonGroupContent = {
                    val interactionSource = remember { MutableInteractionSource() }
                    val shapes =
                        if (index == 0) {
                            ButtonGroupDefaults.connectedLeadingButtonShapes()
                        } else {
                            ButtonGroupDefaults.connectedTrailingButtonShapes()
                        }.withStaticCorners()
                    val glassTokens = rememberAgnizGlassTokens()
                    val buttonModifier =
                        Modifier
                            .testTag(if (label == playLabel) "playlist_play_all" else "playlist_shuffle")
                            .weight(1f)
                            .animateWidth(interactionSource, 12.dp)
                            .height(buttonHeight)
                            .tvFocusHighlight(shapes.shape)
                    val buttonShapes = ButtonDefaults.shapes(shape = shapes.shape, pressedShape = shapes.pressedShape)
                    val content: @Composable RowScope.() -> Unit = {
                        Icon(icons[index], null, Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    if (tonalShuffle && index == if (playFirst) 1 else 0) {
                        FilledTonalButton(
                            onClick = callbacks[index],
                            enabled = enabled,
                            interactionSource = interactionSource,
                            modifier = buttonModifier,
                            shapes = buttonShapes,
                            colors =
                                ButtonDefaults.filledTonalButtonColors(
                                    containerColor = if (glassTokens.enabled) glassTokens.elevatedContainerColor else MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                            border = if (glassTokens.enabled) glassTokens.borderStroke else null,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            content = content,
                        )
                    } else {
                        val isLight = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
                        Button(
                            onClick = callbacks[index],
                            enabled = enabled,
                            interactionSource = interactionSource,
                            modifier = buttonModifier,
                            shapes = buttonShapes,
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = if (glassTokens.enabled) Color.White.copy(alpha = 0.94f) else MaterialTheme.colorScheme.primary,
                                    contentColor = if (glassTokens.enabled) Color(0xFF0E0F12) else MaterialTheme.colorScheme.onPrimary,
                                ),
                            border =
                                if (glassTokens.enabled) {
                                    BorderStroke(1.dp, if (isLight) Color(0x22000000) else Color.White)
                                } else {
                                    null
                                },
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            content = content,
                        )
                    }
                },
                menuContent = {
                    DropdownMenuItem(text = { Text(label) }, onClick = callbacks[index], enabled = enabled)
                },
            )
        }
    }
}
