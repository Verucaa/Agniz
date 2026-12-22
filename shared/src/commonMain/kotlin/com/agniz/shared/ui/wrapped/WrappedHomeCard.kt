@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.agniz.shared.ui.wrapped

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.wrapped_home_body
import com.agniz.shared.generated.resources.wrapped_home_card_dismissed
import com.agniz.shared.generated.resources.wrapped_home_title
import com.agniz.shared.settings.Settings
import com.agniz.shared.ui.icons.AgnizIcons
import com.agniz.shared.ui.theme.rememberAgnizGlassTokens
import com.agniz.shared.ui.utils.toPolygonShape
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

internal fun wrappedHomeCardPending(today: LocalDate): Boolean =
    today.month == Month.DECEMBER && Settings.shared.wrappedCardDismissedYear != today.year

/** The Home card runs from December 3 until it is swiped away or the recap is watched to its last chapter. */
internal fun wrappedHomeCardDue(today: LocalDate): Boolean = wrappedHomeCardPending(today) && today.day >= 3

/**
 * A December Home card announcing this year's Agniz Wrapped. Tapping opens the recap; swiping it away
 * retires it for the year and reports where Wrapped stays available through [onDismissed].
 */
@Composable
fun WrappedHomeCard(
    onClick: () -> Unit,
    onDismissed: (message: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    var dismissed by remember { mutableStateOf(false) }
    if (dismissed || !wrappedHomeCardDue(today)) return
    val message = stringResource(Res.string.wrapped_home_card_dismissed, today.year.toString())
    val state =
        remember {
            SwipeToDismissBoxState(SwipeToDismissBoxValue.Settled, positionalThreshold = { it * 0.4f })
        }
    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        backgroundContent = {},
        onDismiss = {
            Settings.shared.wrappedCardDismissedYear = today.year
            dismissed = true
            onDismissed(message)
        },
    ) {
        WrappedHomeCardContent(today.year.toString(), onClick)
    }
}

@Composable
private fun WrappedHomeCardContent(
    year: String,
    onClick: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val dark = c.surface.luminance() < 0.5f
    val glassTokens = rememberAgnizGlassTokens(elevated = true)
    val container =
        when {
            glassTokens.enabled && !dark -> Color.White
            glassTokens.enabled -> Color.White.copy(alpha = 0.16f)
            dark -> c.primaryContainer
            else -> c.primaryFixed
        }
    val content =
        if (glassTokens.enabled) {
            c.onSurface
        } else if (dark) {
            c.onPrimaryContainer
        } else {
            c.onPrimaryFixed
        }
    val badge =
        when {
            glassTokens.enabled && !dark -> Color(0xFF141518)
            glassTokens.enabled -> Color.White
            dark -> c.tertiary
            else -> c.tertiaryFixedDim
        }
    val onBadge =
        when {
            glassTokens.enabled && !dark -> Color.White
            glassTokens.enabled -> Color(0xFF0E0F12)
            dark -> c.onTertiary
            else -> c.onTertiaryFixed
        }
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = container,
        contentColor = content,
        border = if (glassTokens.enabled) glassTokens.borderStroke else null,
    ) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .matchParentSize()
                        .graphicsLayer { rotationZ = -8f }
                        .background(badge, MaterialShapes.SoftBurst.toPolygonShape()),
                )
                Text(year.takeLast(2), color = onBadge, style = wrappedLabelStyle())
            }
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(Res.string.wrapped_home_title, year),
                    style = wrappedTitleStyle(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(stringResource(Res.string.wrapped_home_body), style = MaterialTheme.typography.bodyMedium)
            }
            Icon(AgnizIcons.AutoMirrored.Filled.ArrowForward, null)
        }
    }
}
