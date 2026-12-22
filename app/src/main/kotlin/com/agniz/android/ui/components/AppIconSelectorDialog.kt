/**
 * Agniz Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.android.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.agniz.android.utils.AppIcon
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.appearance_app_icon
import com.agniz.shared.generated.resources.apply
import com.agniz.shared.generated.resources.cancel
import com.agniz.shared.ui.components.Dialog
import com.agniz.shared.ui.theme.rememberAgnizGlassTokens
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppIconSelectorDialog(
    currentIcon: AppIcon,
    onDismiss: () -> Unit,
    onApply: (AppIcon) -> Unit,
) {
    var selectedIcon by remember(currentIcon) { mutableStateOf(currentIcon) }
    val glassTokens = rememberAgnizGlassTokens(elevated = true)
    val dialogShape = RoundedCornerShape(28.dp)
    val surfaceColor =
        if (glassTokens.enabled) {
            if (glassTokens.isLightTheme) Color(0xFFF7F7FA) else Color(0xFF191B20)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
    val previewCardColor =
        if (glassTokens.enabled) {
            if (glassTokens.isLightTheme) Color.White else Color.White.copy(alpha = 0.08f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    val borderColor =
        if (glassTokens.enabled) {
            if (glassTokens.isLightTheme) Color(0x20000000) else Color.White.copy(alpha = 0.22f)
        } else {
            Color.Transparent
        }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .border(1.dp, borderColor, dialogShape)
                    .testTag("app_icon_dialog"),
            shape = dialogShape,
            color = surfaceColor,
            tonalElevation = if (glassTokens.enabled) 0.dp else 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
            ) {
                Text(
                    text = stringResource(Res.string.appearance_app_icon),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                ) {
                    Card(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .border(1.dp, borderColor, RoundedCornerShape(20.dp)),
                        colors = CardDefaults.cardColors(containerColor = previewCardColor),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            AppIconPreview(
                                icon = selectedIcon,
                                modifier =
                                    Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .border(1.dp, borderColor, RoundedCornerShape(20.dp)),
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = stringResource(selectedIcon.labelRes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 72.dp),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 300.dp)
                                .selectableGroup(),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(AppIcon.entries, key = { it.name }) { icon ->
                            val isSelected = icon == selectedIcon
                            val selectionRingColor =
                                if (glassTokens.enabled) {
                                    if (glassTokens.isLightTheme) Color(0xFF12141A) else Color.White
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            Column(
                                modifier =
                                    Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .selectable(
                                            selected = isSelected,
                                            role = Role.RadioButton,
                                            onClick = { selectedIcon = icon },
                                        ).padding(4.dp)
                                        .testTag("app_icon_option_${icon.name}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) selectionRingColor else borderColor,
                                                shape = RoundedCornerShape(14.dp),
                                            ),
                                ) {
                                    AppIconPreview(
                                        icon = icon,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(icon.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color =
                                        if (isSelected) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("app_icon_cancel_button"),
                    ) {
                        Text(stringResource(Res.string.cancel))
                    }
                    Button(
                        onClick = { onApply(selectedIcon) },
                        colors =
                            if (glassTokens.enabled) {
                                ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF0E0F12),
                                )
                            } else {
                                ButtonDefaults.buttonColors()
                            },
                        modifier =
                            Modifier
                                .then(
                                    if (glassTokens.enabled && glassTokens.isLightTheme) {
                                        Modifier.border(1.dp, Color(0x22000000), RoundedCornerShape(50))
                                    } else {
                                        Modifier
                                    },
                                ).testTag("app_icon_apply_button"),
                    ) {
                        Text(stringResource(Res.string.apply))
                    }
                }
            }
        }
    }
}

@Composable
private fun AppIconPreview(
    icon: AppIcon,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        icon.previewBackgroundRes?.let { background ->
            Image(
                painter = painterResource(background),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
        Image(
            painter = painterResource(icon.previewRes),
            contentDescription = null,
            modifier = Modifier.matchParentSize().padding(6.dp),
        )
    }
}
