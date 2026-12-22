@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.agniz.android.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.agniz.shared.api.lastfm.LastFM
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.action_login
import com.agniz.shared.generated.resources.library
import com.agniz.shared.generated.resources.migrated
import com.agniz.shared.generated.resources.onboarding_account_picture
import com.agniz.shared.generated.resources.onboarding_no_saved_accounts
import com.agniz.shared.generated.resources.onboarding_restore_backup
import com.agniz.shared.generated.resources.onboarding_settings_hint
import com.agniz.shared.generated.resources.ready_to_migrate
import com.agniz.shared.settings.Settings
import com.agniz.shared.state.GlobalYouTube
import com.agniz.shared.state.GlobalYouTubeRepository
import com.agniz.shared.ui.LocalIsTv
import com.agniz.shared.ui.components.AgnizLogoMark
import com.agniz.shared.ui.components.ContainedLoadingIndicator
import com.agniz.shared.ui.icons.AgnizIcons
import com.agniz.shared.ui.onboarding.OnboardingGridCard
import com.agniz.shared.ui.onboarding.OnboardingGridLayout
import com.agniz.shared.ui.onboarding.OnboardingPage
import com.agniz.shared.ui.onboarding.OnboardingPageContent
import com.agniz.shared.ui.onboarding.onboardingCardEntrance
import com.agniz.shared.ui.theme.DefaultThemeColor
import com.agniz.shared.ui.theme.rememberAgnizGlassTokens
import org.jetbrains.compose.resources.stringResource
import com.agniz.shared.BuildConfig as SharedBuildConfig
import com.agniz.shared.ui.onboarding.OnboardingContent as SharedOnboardingContent

@Composable
internal fun OnboardingContent(
    content: OnboardingPageContent,
    preferences: @Composable (OnboardingPage) -> Unit,
    accounts: List<OnboardingAccount>,
    onLogin: () -> Unit,
    onRestore: () -> Unit,
    previousContent: OnboardingPageContent? = null,
) {
    val isTv = LocalIsTv.current
    val preferredActionFocusRequester = remember { FocusRequester() }
    LaunchedEffect(isTv, content.page, content.isWorking) {
        if (isTv && !content.isWorking) {
            withFrameNanos { }
            preferredActionFocusRequester.requestFocus()
        }
    }
    SharedOnboardingContent(
        content = content,
        previousContent = previousContent,
        preferredActionModifier =
            if (isTv) {
                Modifier.focusRequester(preferredActionFocusRequester)
            } else {
                Modifier
            },
        welcomeContent = { modifier ->
            AgnizLogoMark(
                modifier = modifier,
                primaryColor = MaterialTheme.colorScheme.onSurface,
                accentColor = DefaultThemeColor,
            )
        },
        featureContent = { page ->
            if (page == OnboardingPage.LANGUAGE_LYRICS || page == OnboardingPage.PLAYBACK) preferences(page)
            EditorialFeature(page, accounts, onLogin, onRestore)
            if (content.isWorking) {
                ContainedLoadingIndicator(Modifier.padding(top = 16.dp).size(48.dp))
            }
        },
    )
}

@Composable
private fun EditorialFeature(
    page: OnboardingPage,
    accounts: List<OnboardingAccount>,
    onLogin: () -> Unit,
    onRestore: () -> Unit,
) {
    when (page) {
        OnboardingPage.MIGRATION,
        OnboardingPage.MIGRATION_COMPLETE,
        -> {
            MigratedAccountsGrid(accounts, migrated = page == OnboardingPage.MIGRATION_COMPLETE)
        }

        OnboardingPage.FINISH -> {
            FinishActionsGrid(onLogin, onRestore)
        }

        OnboardingPage.LANGUAGE_LYRICS,
        OnboardingPage.PLAYBACK,
        OnboardingPage.WELCOME,
        OnboardingPage.CRASH_REPORTS,
        OnboardingPage.NOTIFICATIONS,
        -> {
        }
    }
}

private data class FinishActionTile(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val title: String,
    val highlighted: Boolean,
    val testTag: String,
    val onClick: () -> Unit,
)

@Composable
private fun FinishActionsGrid(
    onLogin: () -> Unit,
    onRestore: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val actions =
            listOf(
                FinishActionTile(
                    icon = AgnizIcons.AutoMirrored.Filled.Login,
                    title = stringResource(Res.string.action_login),
                    highlighted = true,
                    testTag = "onboarding_login_button",
                    onClick = onLogin,
                ),
                FinishActionTile(
                    icon = AgnizIcons.Outlined.SettingsBackupRestore,
                    title = stringResource(Res.string.onboarding_restore_backup),
                    highlighted = false,
                    testTag = "onboarding_restore_button",
                    onClick = onRestore,
                ),
            )
        OnboardingGridLayout(
            items = actions,
            preferredColumns = 2,
            wideColumns = 2,
        ) { action ->
            OnboardingGridCard(
                icon = action.icon,
                title = action.title,
                selected = action.highlighted,
                testTag = action.testTag,
                role = Role.Button,
                onClick = action.onClick,
            )
        }
        val glassTokens = rememberAgnizGlassTokens(forceEnabled = true)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = glassTokens.containerColor,
            border = glassTokens.subtleBorderStroke,
            modifier = Modifier.fillMaxWidth().onboardingCardEntrance(index = 3),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = AgnizIcons.Outlined.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(Res.string.onboarding_settings_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MigratedAccountsGrid(
    accounts: List<OnboardingAccount>,
    migrated: Boolean,
) {
    val statusBadge = stringResource(if (migrated) Res.string.migrated else Res.string.ready_to_migrate)
    val items =
        buildList<@Composable () -> Unit> {
            add {
                OnboardingGridCard(
                    icon = AgnizIcons.Outlined.LibraryMusic,
                    title = stringResource(Res.string.library),
                    badgeText = statusBadge,
                    selected = migrated,
                )
            }
            if (accounts.isEmpty()) {
                add {
                    OnboardingGridCard(
                        icon = AgnizIcons.Filled.Info,
                        title = stringResource(Res.string.onboarding_no_saved_accounts),
                        selected = false,
                    )
                }
            } else {
                accounts.forEach { account ->
                    add {
                        OnboardingGridCard(
                            title = account.displayName,
                            subtitle = account.service,
                            badgeText = statusBadge,
                            selected = migrated,
                            leadingContent = { OnboardingAccountAvatar(account, migrated) },
                        )
                    }
                }
            }
        }

    OnboardingGridLayout(
        items = items,
        preferredColumns = 2,
        wideColumns = 3,
    ) { renderCard ->
        renderCard()
    }
}

@Composable
private fun OnboardingAccountAvatar(
    account: OnboardingAccount,
    migrated: Boolean,
) {
    val resolvedImage by
        produceState(account.imageUrl, account.service, account.displayName) {
            if (value.isNullOrBlank() && account.fetchGoogleImage && Settings.shared.innerTubeCookie.isNotBlank()) {
                GlobalYouTube.updateCookie(Settings.shared.innerTubeCookie)
                value = GlobalYouTubeRepository.instance.getAccountInfo()?.thumbnailUrl
                if (!value.isNullOrBlank()) Settings.shared.accountThumbnail = value.orEmpty()
            }
            if (value.isNullOrBlank() && account.fetchLastFmImage && SharedBuildConfig.LASTFM_API_KEY.isNotBlank()) {
                value =
                    LastFM
                        .getUserInfo(GlobalYouTube.client, account.displayName, SharedBuildConfig.LASTFM_API_KEY)
                        .getOrNull()
                        ?.image
                        ?.lastOrNull { it.url.isNotBlank() }
                        ?.url
            }
        }
    Box(Modifier.size(46.dp)) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier.size(44.dp).align(Alignment.Center),
        ) {
            if (resolvedImage.isNullOrBlank()) {
                Icon(account.fallbackIcon, contentDescription = null, modifier = Modifier.padding(10.dp))
            } else {
                SubcomposeAsyncImage(
                    model = resolvedImage,
                    contentDescription = stringResource(Res.string.onboarding_account_picture, account.service),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = { Icon(account.fallbackIcon, contentDescription = null, modifier = Modifier.padding(10.dp)) },
                    error = { Icon(account.fallbackIcon, contentDescription = null, modifier = Modifier.padding(10.dp)) },
                )
            }
        }
        Surface(
            shape = CircleShape,
            color = if (migrated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
            contentColor = if (migrated) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(18.dp).align(Alignment.BottomEnd),
        ) {
            Icon(
                if (migrated) AgnizIcons.Filled.Check else AgnizIcons.Filled.Info,
                contentDescription = stringResource(if (migrated) Res.string.migrated else Res.string.ready_to_migrate),
                modifier = Modifier.padding(3.dp),
            )
        }
    }
}
