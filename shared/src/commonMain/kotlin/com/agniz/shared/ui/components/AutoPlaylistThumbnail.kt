package com.agniz.shared.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import com.agniz.shared.ui.icons.AgnizIcons
import org.jetbrains.compose.resources.painterResource

const val AUTO_PLAYLIST_ICON_PREFIX = "auto_playlist_icon_"
const val AUTO_PLAYLIST_ICON_LIKED = "auto_playlist_icon_liked"
const val AUTO_PLAYLIST_ICON_DOWNLOADED = "auto_playlist_icon_downloaded"
const val AUTO_PLAYLIST_ICON_TOP100 = "auto_playlist_icon_top100"
const val AUTO_PLAYLIST_ICON_UPLOADED = "auto_playlist_icon_uploaded"
const val AUTO_PLAYLIST_ICON_CACHED = "auto_playlist_icon_cached"

fun String?.isAutoPlaylistIcon(): Boolean = this?.startsWith(AUTO_PLAYLIST_ICON_PREFIX) == true

@Composable
fun AutoPlaylistThumbnail(
    iconIdentifier: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
) {
    libraryCover(iconIdentifier)?.let { cover ->
        Image(painterResource(cover), null, modifier.clip(shape), contentScale = ContentScale.Crop)
        return
    }
    val (icon, iconTint, iconBackground) = autoPlaylistIconStyle(iconIdentifier)
    BoxWithConstraints(
        modifier =
            modifier
                .clip(shape)
                .background(iconBackground),
        contentAlignment = Alignment.Center,
    ) {
        val iconSize = minOf(maxWidth, maxHeight) * 0.4f
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun autoPlaylistIconStyle(iconIdentifier: String?): Triple<ImageVector, Color, Color> {
    val colorScheme = MaterialTheme.colorScheme
    return when (iconIdentifier) {
        AUTO_PLAYLIST_ICON_LIKED -> {
            Triple(
                AgnizIcons.Outlined.FavoriteBorder,
                Color(0xFFFFFFFF),
                Color(0xFFAF2543),
            )
        }

        "auto_playlist_icon_history" -> {
            Triple(AgnizIcons.Outlined.History, colorScheme.onSurfaceVariant, colorScheme.surfaceVariant)
        }

        "auto_playlist_icon_podcasts" -> {
            Triple(AgnizIcons.Outlined.Podcasts, colorScheme.onTertiaryContainer, colorScheme.tertiaryContainer)
        }

        AUTO_PLAYLIST_ICON_DOWNLOADED -> {
            Triple(
                AgnizIcons.Outlined.Download,
                Color(0xFFFFFFFF),
                Color(0xFF0A8463),
            )
        }

        AUTO_PLAYLIST_ICON_TOP100 -> {
            Triple(
                AgnizIcons.AutoMirrored.Outlined.TrendingUp,
                Color(0xFFFFFFFF),
                Color(0xFF6D28D9),
            )
        }

        AUTO_PLAYLIST_ICON_UPLOADED -> {
            Triple(
                AgnizIcons.Outlined.Backup,
                Color(0xFFFFFFFF),
                Color(0xFFA62C74),
            )
        }

        AUTO_PLAYLIST_ICON_CACHED -> {
            Triple(
                AgnizIcons.Outlined.Storage,
                Color(0xFFFFFFFF),
                Color(0xFFC06814),
            )
        }

        else -> {
            Triple(
                AgnizIcons.AutoMirrored.Outlined.QueueMusic,
                colorScheme.onSurfaceVariant,
                colorScheme.surfaceVariant,
            )
        }
    }
}
