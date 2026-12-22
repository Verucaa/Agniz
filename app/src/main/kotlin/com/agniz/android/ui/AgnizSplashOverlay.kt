/*
 * Agniz Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.agniz.android.ui

import android.app.Activity
import android.view.TextureView
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import com.agniz.android.R
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.app_name
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import timber.log.Timber

private const val DEFAULT_SPLASH_ASPECT_RATIO = 9f / 16f
private const val SPLASH_SAFETY_TIMEOUT_MS = 8500L
private const val SPLASH_FADE_OUT_MS = 320

/**
 * Fullscreen silent video splash overlay playing `res/raw/splash_animation.mp4`.
 * Uses a Constrained Baseline 720p30 stream, decoder fallback, and opaque TextureView
 * inside an offscreen compositing layer so it renders reliably on both real devices and
 * software Android emulators while fading out cleanly without audio focus conflicts.
 */
@OptIn(UnstableApi::class)
@Composable
internal fun AgnizSplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = colorResource(R.color.startup_background)
    val appName = stringResource(Res.string.app_name)
    val isInspectionMode = LocalInspectionMode.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current

    val exitAlpha = remember { Animatable(1f) }
    var exiting by remember { mutableStateOf(false) }
    var hasFinished by remember { mutableStateOf(false) }
    var videoAspectRatio by remember { mutableFloatStateOf(DEFAULT_SPLASH_ASPECT_RATIO) }

    fun finishOnce() {
        if (!hasFinished) {
            hasFinished = true
            onFinished()
        }
    }

    // Ensure system bar icons stay readable (light/white) over the pure black splash animation.
    DisposableEffect(view, isInspectionMode) {
        if (isInspectionMode) {
            return@DisposableEffect onDispose {}
        }
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previousLightStatus = controller?.isAppearanceLightStatusBars
        val previousLightNav = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            if (previousLightStatus != null) controller?.isAppearanceLightStatusBars = previousLightStatus
            if (previousLightNav != null) controller?.isAppearanceLightNavigationBars = previousLightNav
        }
    }

    val exoPlayer =
        remember(context, isInspectionMode) {
            if (isInspectionMode) {
                null
            } else {
                val renderersFactory =
                    DefaultRenderersFactory(context).setEnableDecoderFallback(true)
                ExoPlayer
                    .Builder(context, renderersFactory)
                    .setAudioAttributes(AudioAttributes.DEFAULT, /* handleAudioFocus = */ false)
                    .build()
                    .apply {
                        volume = 0f
                        repeatMode = Player.REPEAT_MODE_OFF
                        trackSelectionParameters =
                            trackSelectionParameters
                                .buildUpon()
                                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                                .build()
                        val rawUri = RawResourceDataSource.buildRawResourceUri(R.raw.splash_animation)
                        setMediaItem(MediaItem.fromUri(rawUri))
                        playWhenReady = true
                        prepare()
                    }
            }
        }

    DisposableEffect(exoPlayer, lifecycleOwner) {
        if (exoPlayer == null) {
            return@DisposableEffect onDispose {}
        }
        val playerListener =
            object : Player.Listener {
                override fun onVideoSizeChanged(videoSize: VideoSize) {
                    if (videoSize.width > 0 && videoSize.height > 0) {
                        val par = if (videoSize.pixelWidthHeightRatio > 0f) videoSize.pixelWidthHeightRatio else 1f
                        videoAspectRatio = (videoSize.width * par) / videoSize.height.toFloat()
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        exiting = true
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    Timber.tag("AgnizSplash").w(error, "Splash video playback failed; continuing to app")
                    exiting = true
                }
            }
        val lifecycleObserver =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START,
                    Lifecycle.Event.ON_RESUME,
                    -> if (!exiting) exoPlayer.play()

                    Lifecycle.Event.ON_PAUSE,
                    Lifecycle.Event.ON_STOP,
                    -> exoPlayer.pause()

                    else -> Unit
                }
            }
        exoPlayer.addListener(playerListener)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            exoPlayer.removeListener(playerListener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(isInspectionMode) {
        if (!isInspectionMode) {
            delay(SPLASH_SAFETY_TIMEOUT_MS)
            exiting = true
        }
    }

    LaunchedEffect(exiting) {
        if (exiting) {
            exoPlayer?.pause()
            exitAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = SPLASH_FADE_OUT_MS, easing = FastOutSlowInEasing),
            )
            finishOnce()
        }
    }

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .testTag("agniz_splash_overlay")
                .semantics { contentDescription = appName }
                .graphicsLayer {
                    alpha = exitAlpha.value
                    compositingStrategy = CompositingStrategy.Offscreen
                }.background(backgroundColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    if (!exiting) exiting = true
                },
        contentAlignment = Alignment.Center,
    ) {
        val containerRatio = if (maxHeight > 0.dp) maxWidth / maxHeight else DEFAULT_SPLASH_ASPECT_RATIO
        val targetModifier =
            if (containerRatio > videoAspectRatio) {
                Modifier.size(width = maxHeight * videoAspectRatio, height = maxHeight)
            } else {
                Modifier.size(width = maxWidth, height = maxWidth / videoAspectRatio)
            }
        if (exoPlayer != null) {
            Box(
                modifier = targetModifier,
                contentAlignment = Alignment.Center,
            ) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            layoutParams =
                                ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                )
                            isOpaque = true
                            exoPlayer.setVideoTextureView(this)
                        }
                    },
                    onRelease = { textureView ->
                        exoPlayer.clearVideoTextureView(textureView)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            Image(
                painter = painterResource(R.drawable.splash_preview_frame),
                contentDescription = appName,
                contentScale = ContentScale.Fit,
                modifier = targetModifier,
            )
        }
    }
}
