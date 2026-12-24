@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.vyro.shared.ui.menu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import com.vyro.shared.ui.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.vyro.shared.generated.resources.Res
import com.vyro.shared.generated.resources.artist_name
import com.vyro.shared.generated.resources.cancel
import com.vyro.shared.generated.resources.clear_artist_alias
import com.vyro.shared.generated.resources.edit_artist
import com.vyro.shared.generated.resources.save
import com.vyro.shared.model.ArtistItem
import com.vyro.shared.settings.ArtistNameAliases
import com.vyro.shared.settings.displayTitle
import com.vyro.shared.ui.components.AlertDialog
import org.jetbrains.compose.resources.stringResource

@Composable
fun ArtistNameAliasDialog(
    artist: ArtistItem,
    onDismiss: () -> Unit,
) {
    val name = remember(artist.id) { TextFieldState(artist.displayTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.edit_artist)) },
        text = {
            Column {
                OutlinedTextField(
                    state = name,
                    label = { Text(stringResource(Res.string.artist_name)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                TextButton(
                    onClick = {
                        ArtistNameAliases.clear(artist.id, artist.channelId, artist.title)
                        onDismiss()
                    },
                    shapes = ButtonDefaults.shapes(),
                ) { Text(stringResource(Res.string.clear_artist_alias)) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.text.isNotBlank(),
                onClick = {
                    ArtistNameAliases.set(artist.id, artist.channelId, artist.displayTitle, name.text.toString().trim())
                    onDismiss()
                },
                shapes = ButtonDefaults.shapes(),
            ) { Text(stringResource(Res.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) { Text(stringResource(Res.string.cancel)) } },
    )
}
