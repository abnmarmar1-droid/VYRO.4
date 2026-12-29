@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.vyro.shared.ui.selection

import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import com.vyro.shared.ui.components.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.vyro.shared.generated.resources.Res
import com.vyro.shared.generated.resources.cancel
import com.vyro.shared.generated.resources.deselect_all
import com.vyro.shared.generated.resources.menu
import com.vyro.shared.generated.resources.n_selected
import com.vyro.shared.generated.resources.select_all
import com.vyro.shared.ui.icons.VyroIcons
import com.vyro.shared.ui.navigation.navigationPopupSource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The one selection top bar used by every screen: close (X), "N selected", a select-all
 * checkbox and the three-dots button that opens the screen's selection menu.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionTopBar(
    count: Int,
    allSelected: Boolean,
    onClose: () -> Unit,
    onSelectAll: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
    moreEnabled: Boolean = count > 0,
    showSelectAll: Boolean = true,
    showClose: Boolean = true,
) {
    val selectedLabel = pluralStringResource(Res.plurals.n_selected, count, count)
    val selectAllChecked = allSelected && count > 0
    val selectAllLabel = stringResource(if (selectAllChecked) Res.string.deselect_all else Res.string.select_all)
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = selectedLabel,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        },
        navigationIcon =
            if (showClose) {
                {
                    IconButton(onClick = onClose, shapes = IconButtonDefaults.shapes()) {
                        Icon(VyroIcons.Filled.Close, contentDescription = stringResource(Res.string.cancel))
                    }
                }
            } else {
                {}
            },
        actions = {
            if (showSelectAll) {
                Checkbox(
                    modifier =
                        Modifier.semantics(mergeDescendants = true) {
                            contentDescription = selectAllLabel
                        },
                    checked = selectAllChecked,
                    onCheckedChange = { onSelectAll() },
                )
            }
            IconButton(
                modifier = Modifier.navigationPopupSource(),
                onClick = onMore,
                enabled = moreEnabled,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(VyroIcons.Default.MoreVert, contentDescription = stringResource(Res.string.menu))
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                // Let the page aurora show through instead of drawing an opaque strip.
                containerColor = Color.Transparent,
                scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
            ),
    )
}
