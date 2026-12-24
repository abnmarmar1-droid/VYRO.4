@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.vyro.shared.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton as M3OutlinedIconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.vyro.shared.generated.resources.Res
import com.vyro.shared.generated.resources.add_to_favorites
import com.vyro.shared.generated.resources.add_to_playlist
import com.vyro.shared.generated.resources.mini_player_subscribe_artist
import com.vyro.shared.generated.resources.mini_player_unsubscribe_artist
import com.vyro.shared.generated.resources.remove_from_favorites
import com.vyro.shared.settings.Settings
import com.vyro.shared.ui.glass.GlassTokens
import com.vyro.shared.ui.glass.glassPressScale
import com.vyro.shared.ui.icons.VyroIcons
import com.vyro.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

@Composable
fun MiniPlayerActions(
    isLiked: Boolean,
    isArtistSubscribed: Boolean,
    onAddToPlaylist: (() -> Unit)?,
    onLike: (() -> Unit)?,
    onSubscribeToggle: (() -> Unit)?,
    borderColor: Color,
    contentColor: Color,
) {
    val settings = Settings.shared
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (settings.showMiniPlayerPlaylistButton && onAddToPlaylist != null) {
            MiniPlayerActionButton(
                icon = VyroIcons.AutoMirrored.Outlined.PlaylistAdd,
                label = stringResource(Res.string.add_to_playlist),
                onClick = onAddToPlaylist,
                borderColor = borderColor,
                contentColor = contentColor,
            )
        }
        if (settings.showMiniPlayerSubscribeButton && onSubscribeToggle != null) {
            val activeColor = MaterialTheme.colorScheme.primary
            MiniPlayerActionButton(
                icon = if (isArtistSubscribed) VyroIcons.Filled.PersonRemove else VyroIcons.Filled.PersonAdd,
                label =
                    stringResource(
                        if (isArtistSubscribed) Res.string.mini_player_unsubscribe_artist else Res.string.mini_player_subscribe_artist,
                    ),
                onClick = onSubscribeToggle,
                borderColor = if (isArtistSubscribed) activeColor.copy(alpha = 0.55f) else borderColor,
                contentColor = if (isArtistSubscribed) activeColor else contentColor,
            )
        }
        if (settings.showMiniPlayerLikeButton && onLike != null) {
            MiniPlayerActionButton(
                icon = if (isLiked) VyroIcons.Filled.Favorite else VyroIcons.Outlined.FavoriteBorder,
                label = stringResource(if (isLiked) Res.string.remove_from_favorites else Res.string.add_to_favorites),
                onClick = onLike,
                borderColor = if (isLiked) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else borderColor,
                contentColor = if (isLiked) MaterialTheme.colorScheme.error else contentColor,
            )
        }
    }
}

@Composable
private fun MiniPlayerActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    borderColor: Color,
    contentColor: Color,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val interactionSource = remember { MutableInteractionSource() }
    M3OutlinedIconButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier =
            Modifier
                .size(40.dp)
                .glassPressScale(interactionSource, pressedScale = GlassTokens.IconButtonPressedScale)
                .tvFocusHighlight(CircleShape, scale = 1.08f, borderWidth = 4.dp),
        shapes = IconButtonDefaults.shapes(shape = CircleShape),
        border = BorderStroke(1.dp, borderColor.copy(alpha = maxOf(borderColor.alpha, 0.28f))),
        colors =
            IconButtonDefaults.outlinedIconButtonColors(
                containerColor = GlassTokens.subtleButtonFillColor(isDark),
                contentColor = contentColor,
            ),
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(19.dp))
    }
}
