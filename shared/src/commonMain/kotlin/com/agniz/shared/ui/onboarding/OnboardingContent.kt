@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.agniz.shared.ui.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.app_name
import com.agniz.shared.generated.resources.downloads
import com.agniz.shared.generated.resources.library
import com.agniz.shared.generated.resources.lyrics
import com.agniz.shared.generated.resources.offline_mode
import com.agniz.shared.generated.resources.onboarding_notification_downloads
import com.agniz.shared.generated.resources.onboarding_notification_playback
import com.agniz.shared.generated.resources.onboarding_privacy_open_failed
import com.agniz.shared.generated.resources.onboarding_privacy_policy
import com.agniz.shared.generated.resources.onboarding_sentry_diagnostics
import com.agniz.shared.generated.resources.onboarding_sentry_opt_in
import com.agniz.shared.generated.resources.onboarding_sentry_private
import com.agniz.shared.generated.resources.onboarding_step_of
import com.agniz.shared.generated.resources.pause
import com.agniz.shared.generated.resources.play
import com.agniz.shared.generated.resources.privacy_policy
import com.agniz.shared.generated.resources.songs
import com.agniz.shared.ui.components.AgnizAnimatedLogoBadge
import com.agniz.shared.ui.components.AgnizLogoMark
import com.agniz.shared.ui.icons.AgnizIcons
import com.agniz.shared.ui.navigation.AdaptiveWidthBreakpoint
import com.agniz.shared.ui.navigation.PredictiveNavigationContent
import com.agniz.shared.ui.navigation.widthBreakpoint
import com.agniz.shared.ui.theme.DefaultThemeColor
import com.agniz.shared.ui.theme.agnizLiquidGlass
import com.agniz.shared.ui.theme.rememberAgnizGlassTokens
import com.agniz.shared.ui.utils.verticalScrollWithDrag
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

enum class OnboardingPage {
    WELCOME,
    MIGRATION,
    MIGRATION_COMPLETE,
    CRASH_REPORTS,
    NOTIFICATIONS,
    LANGUAGE_LYRICS,
    PLAYBACK,
    FINISH,
}

data class OnboardingPageContent(
    val page: OnboardingPage,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val step: Int,
    val stepCount: Int,
    val primaryLabel: String,
    val secondaryLabel: String?,
    val isWorking: Boolean,
    val error: String?,
    val backLabel: String,
    val onPrimary: () -> Unit,
    val onSecondary: (() -> Unit)?,
    val onBack: (() -> Unit)?,
)

@Composable
fun OnboardingTransition(
    content: OnboardingPageContent,
    previousContent: OnboardingPageContent?,
    body: @Composable (OnboardingPageContent) -> Unit,
) {
    val history = remember { mutableMapOf<OnboardingPage, OnboardingPageContent>() }
    SideEffect {
        history[content.page] = content
        previousContent?.let { history[it.page] = it }
    }
    PredictiveNavigationContent(
        targetState = content.page,
        previousState = previousContent?.page ?: content.page,
        backEnabled = previousContent != null && content.onBack != null && !content.isWorking,
        onBack = { checkNotNull(content.onBack).invoke() },
        modifier = Modifier.fillMaxSize(),
    ) { page ->
        body(
            when (page) {
                content.page -> content
                previousContent?.page -> checkNotNull(previousContent)
                else -> history.getValue(page)
            },
        )
    }
}

@Composable
fun OnboardingContent(
    content: OnboardingPageContent,
    welcomeContent: @Composable (Modifier) -> Unit,
    featureContent: @Composable (OnboardingPage) -> Unit,
    modifier: Modifier = Modifier,
    preferredActionModifier: Modifier = Modifier,
    previousContent: OnboardingPageContent? = null,
) {
    var paused by rememberSaveable { mutableStateOf(false) }
    var replayCount by rememberSaveable { mutableIntStateOf(0) }
    OnboardingTransition(content, previousContent) { page ->
        OnboardingPageLayout(
            content = page,
            welcomeContent = welcomeContent,
            featureContent = featureContent,
            modifier = modifier,
            preferredActionModifier = preferredActionModifier,
            paused = paused,
            replayCount = replayCount,
            onToggleMotion = {
                if (paused) {
                    replayCount++
                    paused = false
                } else {
                    paused = true
                }
            },
        )
    }
}

@Composable
private fun OnboardingPageLayout(
    content: OnboardingPageContent,
    welcomeContent: @Composable (Modifier) -> Unit,
    featureContent: @Composable (OnboardingPage) -> Unit,
    modifier: Modifier = Modifier,
    preferredActionModifier: Modifier,
    paused: Boolean,
    replayCount: Int,
    onToggleMotion: () -> Unit,
) {
    val stepDescription = stringResource(Res.string.onboarding_step_of, content.step, content.stepCount)

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .clipToBounds()
                .semantics {
                    paneTitle = content.title
                    stateDescription = stepDescription
                },
    ) {
        OnboardingSlideAnimatedBackground(
            page = content.page,
            paused = paused,
            modifier = Modifier.fillMaxSize(),
        )
        BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            val wide = maxWidth.widthBreakpoint >= AdaptiveWidthBreakpoint.EXPANDED && maxWidth > maxHeight
            val gutter = if (wide) 48.dp else 20.dp
            val stageWidth = minOf(maxWidth, 680.dp)
            val availableHeight = maxHeight
            Column(Modifier.width(stageWidth).fillMaxHeight().align(Alignment.Center)) {
                OnboardingTopBar(
                    content = content,
                    stepDescription = stepDescription,
                    welcomeContent = welcomeContent,
                    paused = paused,
                    onToggleMotion = onToggleMotion,
                    gutter = gutter,
                )

                val scrollState = rememberScrollState()
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    CompositionLocalProvider(LocalOnboardingCardReplayKey provides Pair(content.page, replayCount)) {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .verticalScrollWithDrag(scrollState)
                                    .padding(horizontal = gutter, vertical = if (availableHeight < 520.dp) 12.dp else 18.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            if (content.page == OnboardingPage.WELCOME) {
                                WelcomeSlideBody(
                                    content = content,
                                    compact = availableHeight < 540.dp,
                                    paused = paused,
                                    replayKey = replayCount,
                                )
                            } else {
                                SetupSlideHeader(content = content, stepDescription = stepDescription)
                                when (content.page) {
                                    OnboardingPage.CRASH_REPORTS -> CrashReportsGrid()
                                    OnboardingPage.NOTIFICATIONS -> NotificationsGrid()
                                    else -> Unit
                                }
                            }

                            featureContent(content.page)

                            content.error?.let { errorText ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = errorText,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(14.dp).semantics { liveRegion = LiveRegionMode.Polite },
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                OnboardingBottomActions(
                    content = content,
                    preferredActionModifier = preferredActionModifier,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = availableHeight * 0.42f)
                            .verticalScrollWithDrag(rememberScrollState())
                            .padding(horizontal = gutter, vertical = 14.dp),
                )
            }
        }
    }
}

@Composable
private fun OnboardingTopBar(
    content: OnboardingPageContent,
    stepDescription: String,
    welcomeContent: @Composable (Modifier) -> Unit,
    paused: Boolean,
    onToggleMotion: () -> Unit,
    gutter: androidx.compose.ui.unit.Dp,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = gutter, end = gutter, top = 12.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (content.page == OnboardingPage.WELCOME) {
                    welcomeContent(Modifier.size(26.dp))
                } else {
                    AgnizLogoMark(
                        modifier = Modifier.size(24.dp),
                        primaryColor = MaterialTheme.colorScheme.onSurface,
                        accentColor = DefaultThemeColor,
                    )
                }
                Text(
                    text = stringResource(Res.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val pillTokens = rememberAgnizGlassTokens(forceEnabled = true)
                Surface(
                    shape = CircleShape,
                    color = pillTokens.containerColor,
                    border = pillTokens.borderStroke,
                ) {
                    Text(
                        text = "${content.step} / ${content.stepCount}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                IconButton(
                    onClick = onToggleMotion,
                    modifier = Modifier.testTag("onboarding_motion_toggle"),
                    shapes = IconButtonDefaults.shapes(),
                    colors =
                        IconButtonDefaults.iconButtonColors(
                            containerColor = pillTokens.containerColor,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                ) {
                    Icon(
                        imageVector = if (paused) AgnizIcons.Filled.PlayArrow else AgnizIcons.Filled.Pause,
                        contentDescription = stringResource(if (paused) Res.string.play else Res.string.pause),
                    )
                }
            }
        }

        // Segmented step progress track
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics { stateDescription = stepDescription },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val total = content.stepCount.coerceAtLeast(1)
            for (index in 1..total) {
                val active = index <= content.step
                val isCurrent = index == content.step
                val segmentWeight by animateFloatAsState(
                    targetValue = if (isCurrent) 1.55f else 1f,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                    label = "stepSegmentWeight",
                )
                Box(
                    modifier =
                        Modifier
                            .weight(segmentWeight)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> DefaultThemeColor
                                    active -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                },
                            ),
                )
            }
        }
    }
}

@Composable
private fun WelcomeSlideBody(
    content: OnboardingPageContent,
    compact: Boolean,
    paused: Boolean,
    replayKey: Int,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val glassTokens = rememberAgnizGlassTokens(elevated = true, forceEnabled = true)

    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .onboardingCardEntrance(index = 0)
                .testTag("onboarding_agniz_hero_card"),
        shape = RoundedCornerShape(28.dp),
        color = glassTokens.elevatedContainerColor,
        border = glassTokens.borderStroke,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .drawWithCache {
                        val center = Offset(size.width * 0.85f, size.height * 0.22f)
                        val radius = (size.width * 0.62f).coerceAtLeast(1f)
                        val glow =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        DefaultThemeColor.copy(alpha = if (isDark) 0.18f else 0.11f),
                                        Color.Transparent,
                                    ),
                                center = center,
                                radius = radius,
                            )
                        onDrawBehind {
                            drawCircle(brush = glow, radius = radius, center = center)
                        }
                    }.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AgnizAnimatedLogoBadge(
                    size = if (compact) 68.dp else 80.dp,
                    shape = RoundedCornerShape(24.dp),
                    animateOnMount = !paused,
                    replayKey = replayKey,
                    animationDurationMs = 520,
                    primaryColor = Color.White,
                    accentColor = DefaultThemeColor,
                    containerColor = Color(0xFF141416),
                    contentDescription = stringResource(Res.string.app_name),
                    modifier = Modifier.testTag("onboarding_animated_logo"),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = content.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 24.sp else 28.sp,
                        lineHeight = if (compact) 30.sp else 34.sp,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = content.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    val welcomeHighlights =
        listOf(
            OnboardingGridCardData(
                icon = AgnizIcons.Outlined.MusicNote,
                title = stringResource(Res.string.songs),
                subtitle = stringResource(Res.string.onboarding_notification_playback),
                selected = true,
                testTag = "onboarding_welcome_grid_songs",
            ),
            OnboardingGridCardData(
                icon = AgnizIcons.Outlined.Lyrics,
                title = stringResource(Res.string.lyrics),
                subtitle = stringResource(Res.string.onboarding_step_of, 1, content.stepCount),
                selected = false,
                testTag = "onboarding_welcome_grid_lyrics",
            ),
            OnboardingGridCardData(
                icon = AgnizIcons.Outlined.Download,
                title = stringResource(Res.string.offline_mode),
                subtitle = stringResource(Res.string.downloads),
                selected = false,
                testTag = "onboarding_welcome_grid_downloads",
            ),
            OnboardingGridCardData(
                icon = AgnizIcons.Outlined.LibraryMusic,
                title = stringResource(Res.string.library),
                subtitle = stringResource(Res.string.app_name),
                selected = true,
                testTag = "onboarding_welcome_grid_library",
            ),
        )

    OnboardingGridLayout(
        items = welcomeHighlights,
        preferredColumns = 2,
    ) { item ->
        OnboardingGridCard(
            icon = item.icon,
            title = item.title,
            subtitle = item.subtitle,
            selected = item.selected,
            testTag = item.testTag,
        )
    }

    PrivacyLinkRow()
}

@Composable
private fun SetupSlideHeader(
    content: OnboardingPageContent,
    stepDescription: String,
) {
    val isLight = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
    val glassTokens = rememberAgnizGlassTokens(elevated = true, forceEnabled = true)
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = glassTokens.elevatedContainerColor,
        border = glassTokens.borderStroke,
        modifier =
            Modifier
                .fillMaxWidth()
                .onboardingCardEntrance(index = 0)
                .testTag("onboarding_slide_header_${content.page.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isLight) Color.White else Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, if (isLight) Color(0x1F000000) else Color.White.copy(alpha = 0.48f)),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = content.icon,
                            contentDescription = null,
                            tint = if (isLight) Color(0xFF141518) else Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stepDescription,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = content.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() },
                    )
                }
            }
            Text(
                text = content.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CrashReportsGrid() {
    val uriHandler = LocalUriHandler.current
    val privacyUrl = "https://github.com/Verucaa"
    var openFailed by remember { mutableStateOf(false) }

    val cards =
        listOf(
            OnboardingGridCardData(
                icon = AgnizIcons.Outlined.Tune,
                title = stringResource(Res.string.onboarding_sentry_opt_in),
                selected = false,
                testTag = "onboarding_crash_opt_in_card",
            ),
            OnboardingGridCardData(
                icon = AgnizIcons.Outlined.Info,
                title = stringResource(Res.string.onboarding_sentry_diagnostics),
                selected = false,
                testTag = "onboarding_crash_diagnostics_card",
            ),
            OnboardingGridCardData(
                icon = AgnizIcons.Rounded.Lock,
                title = stringResource(Res.string.onboarding_sentry_private),
                selected = true,
                testTag = "onboarding_crash_private_card",
            ),
            OnboardingGridCardData(
                icon = AgnizIcons.Outlined.Shield,
                title = stringResource(Res.string.privacy_policy),
                selected = true,
                testTag = "onboarding_privacy_policy_card",
                onClick = { openFailed = runCatching { uriHandler.openUri(privacyUrl) }.isFailure },
            ),
        )

    OnboardingGridLayout(items = cards, preferredColumns = 2) { item ->
        OnboardingGridCard(
            icon = item.icon,
            title = item.title,
            selected = item.selected,
            testTag = item.testTag,
            onClick = item.onClick,
        )
    }

    if (openFailed) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(Res.string.onboarding_privacy_open_failed),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            SelectionContainer {
                Text(
                    text = privacyUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun NotificationsGrid() {
    val cards =
        listOf(
            OnboardingGridCardData(
                icon = AgnizIcons.Outlined.PlayArrow,
                title = stringResource(Res.string.onboarding_notification_playback),
                selected = true,
                testTag = "onboarding_notif_playback_card",
            ),
            OnboardingGridCardData(
                icon = AgnizIcons.Outlined.Download,
                title = stringResource(Res.string.onboarding_notification_downloads),
                selected = false,
                testTag = "onboarding_notif_downloads_card",
            ),
        )
    OnboardingGridLayout(items = cards, preferredColumns = 2) { item ->
        OnboardingGridCard(
            icon = item.icon,
            title = item.title,
            selected = item.selected,
            testTag = item.testTag,
        )
    }
}

@Composable
private fun PrivacyLinkRow() {
    val uriHandler = LocalUriHandler.current
    val privacyUrl = "https://github.com/Verucaa"
    var openFailed by remember { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.Start) {
        TextButton(
            onClick = { openFailed = runCatching { uriHandler.openUri(privacyUrl) }.isFailure },
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.testTag("onboarding_privacy_link"),
        ) {
            Icon(AgnizIcons.Outlined.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(Res.string.onboarding_privacy_policy))
        }
        if (openFailed) {
            Text(
                stringResource(Res.string.onboarding_privacy_open_failed),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            SelectionContainer { Text(privacyUrl, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

private data class OnboardingGridCardData(
    val icon: ImageVector,
    val title: String,
    val subtitle: String? = null,
    val selected: Boolean = false,
    val testTag: String? = null,
    val onClick: (() -> Unit)? = null,
)

private val LocalOnboardingCardReplayKey = compositionLocalOf<Any> { 0 }

fun Modifier.onboardingCardEntrance(
    index: Int,
    replayKey: Any? = null,
): Modifier =
    composed {
        val resolvedKey = replayKey ?: LocalOnboardingCardReplayKey.current
        val progress = remember(resolvedKey, index) { Animatable(0f) }
        LaunchedEffect(resolvedKey, index) {
            progress.snapTo(0f)
            delay((index * 55L).coerceAtMost(330L))
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.84f, stiffness = 380f),
            )
        }
        graphicsLayer {
            val t = progress.value
            alpha = t.coerceIn(0f, 1f)
            translationY = (1f - t) * 26.dp.toPx()
            val scale = 0.94f + 0.06f * t
            scaleX = scale
            scaleY = scale
        }
    }

@Composable
fun <T> OnboardingGridLayout(
    items: List<T>,
    modifier: Modifier = Modifier,
    preferredColumns: Int = 2,
    wideColumns: Int = preferredColumns,
    itemContent: @Composable (T) -> Unit,
) {
    if (items.isEmpty()) return
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns =
            if (maxWidth >= 560.dp && items.size >= wideColumns) {
                wideColumns
            } else {
                preferredColumns.coerceAtLeast(1)
            }
        val rows = items.chunked(columns)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            rows.forEachIndexed { rowIndex, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowItems.forEachIndexed { colIndex, item ->
                        val itemIndex = rowIndex * columns + colIndex
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .onboardingCardEntrance(index = itemIndex + 1),
                        ) {
                            itemContent(item)
                        }
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingGridCard(
    icon: ImageVector? = null,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeText: String? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    testTag: String? = null,
    role: Role? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(22.dp)
    val isLight = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
    val glassTokens = rememberAgnizGlassTokens(elevated = selected, forceEnabled = true)
    val containerColor =
        when {
            !enabled -> glassTokens.containerColor.copy(alpha = 0.35f)
            selected && isLight -> Color.White
            selected -> Color.White.copy(alpha = 0.22f)
            else -> glassTokens.containerColor
        }
    val borderStroke =
        when {
            !enabled -> glassTokens.subtleBorderStroke
            selected && isLight -> BorderStroke(1.5.dp, Color(0xFF18191D).copy(alpha = 0.24f))
            selected -> BorderStroke(1.5.dp, Color.White.copy(alpha = 0.86f))
            else -> glassTokens.borderStroke
        }
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier =
            modifier
                .fillMaxSize()
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                .then(
                    if (onClick != null) {
                        Modifier
                            .minimumInteractiveComponentSize()
                            .clip(shape)
                            .clickable(
                                enabled = enabled,
                                interactionSource = interactionSource,
                                indication = ripple(),
                                role = role,
                                onClick = onClick,
                            )
                    } else {
                        Modifier
                    },
                ),
        shape = shape,
        color = containerColor,
        border = borderStroke,
        shadowElevation = if (isLight && selected) 3.dp else 0.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .agnizLiquidGlass(
                        shape = shape,
                        elevated = selected,
                        tintColor = containerColor,
                        drawFill = false,
                        enabled = true,
                    ).padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (leadingContent != null) {
                    leadingContent()
                } else if (icon != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color =
                            when {
                                selected && isLight -> Color(0xFF141518).copy(alpha = 0.08f)
                                selected -> Color.White.copy(alpha = 0.90f)
                                isLight -> Color(0xFF141518).copy(alpha = 0.05f)
                                else -> Color.White.copy(alpha = 0.14f)
                            },
                        border =
                            BorderStroke(
                                0.8.dp,
                                if (isLight) Color(0x14000000) else Color.White.copy(alpha = 0.35f),
                            ),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint =
                                    when {
                                        selected && !isLight -> Color(0xFF0E0F12)
                                        isLight -> Color(0xFF141518)
                                        else -> Color.White
                                    },
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                if (trailingContent != null) {
                    trailingContent()
                } else if (badgeText != null) {
                    Surface(
                        shape = CircleShape,
                        color =
                            when {
                                selected -> Color.White
                                isLight -> Color(0xFF141518).copy(alpha = 0.07f)
                                else -> Color.White.copy(alpha = 0.18f)
                            },
                        border = BorderStroke(0.8.dp, if (isLight) Color(0x1A000000) else Color.White.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color =
                                when {
                                    selected -> Color(0xFF0E0F12)
                                    isLight -> Color(0xFF141518)
                                    else -> Color.White
                                },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingBottomActions(
    content: OnboardingPageContent,
    preferredActionModifier: Modifier,
    modifier: Modifier,
) {
    val secondaryWeight by animateFloatAsState(
        targetValue = if (content.secondaryLabel == null) 0f else 1f,
        animationSpec = tween(180),
        label = "Onboarding primary button width",
    )
    val glassTokens = rememberAgnizGlassTokens(elevated = true, forceEnabled = true)
    val isLight = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        content.onBack?.let { back ->
            IconButton(
                onClick = back,
                enabled = !content.isWorking,
                modifier = Modifier.testTag("onboarding_back_button"),
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(AgnizIcons.AutoMirrored.Filled.ArrowBack, contentDescription = content.backLabel)
            }
        }
        if (content.page != OnboardingPage.WELCOME) {
            content.secondaryLabel?.let { secondary ->
                TextButton(
                    onClick = content.onSecondary ?: {},
                    enabled = !content.isWorking,
                    modifier =
                        preferredActionModifier
                            .weight(secondaryWeight.coerceAtLeast(0.001f))
                            .heightIn(min = 54.dp)
                            .testTag("onboarding_secondary_button"),
                    shapes = ButtonDefaults.shapes(),
                    colors =
                        ButtonDefaults.textButtonColors(
                            containerColor = glassTokens.containerColor,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    border = glassTokens.subtleBorderStroke,
                ) { Text(secondary) }
            } ?: run {
                if (secondaryWeight > 0f) Spacer(Modifier.weight(secondaryWeight))
            }
        }
        Button(
            onClick = content.onPrimary,
            enabled = !content.isWorking,
            modifier =
                (if (content.secondaryLabel == null) preferredActionModifier else Modifier)
                    .weight(if (content.page == OnboardingPage.WELCOME) 1f else 3f - secondaryWeight)
                    .heightIn(min = 54.dp)
                    .testTag("onboarding_primary_button"),
            shapes = ButtonDefaults.shapes(),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = if (isLight) 0.96f else 0.92f),
                    contentColor = Color(0xFF0E0F12),
                ),
            border =
                BorderStroke(
                    width = 1.dp,
                    color = if (isLight) Color(0x22000000) else Color.White,
                ),
        ) {
            Text(content.primaryLabel, fontWeight = FontWeight.SemiBold)
            if (content.page == OnboardingPage.WELCOME) {
                Spacer(Modifier.width(8.dp))
                Icon(AgnizIcons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}
