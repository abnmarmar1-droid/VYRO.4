#!/data/data/com.termux/files/usr/bin/bash
# Glass icon buttons for VYRO. Run from the repo root: bash apply_glass.sh
set -e
cd "${1:-.}"
UI=shared/src/commonMain/kotlin/com/vyro/shared/ui
[ -d "$UI" ] || { echo "Run this inside ~/VYRO-repo (folder $UI not found)"; exit 1; }

cat > "$UI/components/GlassIconButtons.kt" <<'KOTLIN'
@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.vyro.shared.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.dp
import androidx.compose.material3.FilledIconButton as M3FilledIconButton
import androidx.compose.material3.FilledTonalIconButton as M3FilledTonalIconButton
import androidx.compose.material3.IconButton as M3IconButton

/**
 * Glass icon buttons: same look as the song options sheet (translucent white fill + thin light rim).
 * They have the same signature as the Material 3 buttons, so a file only has to import these instead of
 * `androidx.compose.material3.IconButton` / `FilledTonalIconButton` / `FilledIconButton` to get the glass style.
 */
private val GlassFill = Color.White.copy(alpha = 0.08f)

private fun IconButtonColors.glassContainer(): IconButtonColors =
    copy(containerColor = if (containerColor.isSpecified && containerColor.alpha > 0.01f) containerColor else GlassFill)

private fun IconButtonColors.translucentContainer(maxAlpha: Float): IconButtonColors =
    copy(containerColor = containerColor.copy(alpha = minOf(containerColor.alpha, maxAlpha)))

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconButtonShapes = IconButtonDefaults.shapes(),
    content: @Composable () -> Unit,
) {
    M3IconButton(
        onClick = onClick,
        modifier = modifier.border(1.dp, GlassRimBrush, shapes.shape),
        enabled = enabled,
        colors = colors.glassContainer(),
        interactionSource = interactionSource,
        shapes = shapes,
        content = content,
    )
}

@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconButtonShapes = IconButtonDefaults.shapes(),
    content: @Composable () -> Unit,
) {
    M3FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier.border(1.dp, GlassRimBrush, shapes.shape),
        enabled = enabled,
        colors = colors.translucentContainer(0.40f),
        interactionSource = interactionSource,
        shapes = shapes,
        content = content,
    )
}

@Composable
fun FilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconButtonShapes = IconButtonDefaults.shapes(),
    content: @Composable () -> Unit,
) {
    M3FilledIconButton(
        onClick = onClick,
        modifier = modifier.border(1.dp, GlassRimBrush, shapes.shape),
        enabled = enabled,
        colors = colors,
        interactionSource = interactionSource,
        shapes = shapes,
        content = content,
    )
}
KOTLIN

# make the glass rim brush reusable
sed -i 's/^private val GlassRimBrush =/internal val GlassRimBrush =/' "$UI/components/StaticPlayerButtonShapes.kt"

# swap imports in every Kotlin file
for n in IconButton FilledTonalIconButton FilledIconButton; do
  grep -rl "^import androidx.compose.material3.$n\$" --include=*.kt . | while read f; do
    case "$f" in *GlassIconButtons.kt) continue;; esac
    if grep -q "^package com.vyro.shared.ui.components\$" "$f"; then
      sed -i "/^import androidx.compose.material3.$n\$/d" "$f"
    else
      sed -i "s/^import androidx.compose.material3.$n\$/import com.vyro.shared.ui.components.$n/" "$f"
    fi
  done
done
echo "Done. Files changed:"; git status --short 2>/dev/null | wc -l
