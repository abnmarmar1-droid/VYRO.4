package com.vyro.shared.ui.glass

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Composable
actual fun Modifier.glassElasticHighlight(
    enabled: Boolean,
    magnitude: Float,
    shape: Shape,
): Modifier = this

@Composable
actual fun GlassFloatingTabsContainer(
    tabsCount: Int,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    source: GlassSource?,
    isDark: Boolean,
    accentColor: Color,
    modifier: Modifier,
    height: Dp,
    content: @Composable RowScope.() -> Unit,
) {
    val safeCount = tabsCount.coerceAtLeast(1)
    val safeIndex = selectedIndex.coerceIn(0, safeCount - 1)
    val widthPx = remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val animatedIndex by animateFloatAsState(
        targetValue = safeIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "glassTabPuckIndex",
    )
    val innerHeight = (height - 8.dp).coerceAtLeast(40.dp)
    val puckFill = GlassTokens.puckFillColor(isDark)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .onSizeChanged { widthPx.floatValue = it.width.toFloat() }
                .liquidGlassSurface(
                    source = source,
                    shape = GlassCapsuleShape,
                    isDark = isDark,
                    outerShadow = true,
                ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier =
                Modifier
                    .padding(horizontal = 4.dp)
                    .graphicsLayer {
                        val tw = with(density) { ((widthPx.floatValue - 8.dp.toPx()).coerceAtLeast(0f)) / safeCount }
                        translationX =
                            if (isLtr) animatedIndex * tw
                            else -animatedIndex * tw
                    }.height(innerHeight)
                    .fillMaxWidth(1f / safeCount)
                    .frostedGlassFill(
                        shape = GlassCapsuleShape,
                        fillColor = puckFill,
                        isDark = isDark,
                        withDarkRim = false,
                    ).background(accentColor.copy(alpha = if (isDark) 0.10f else 0.08f), GlassCapsuleShape),
        )
        Row(
            modifier =
                Modifier
                    .height(height)
                    .fillMaxWidth()
                    .padding(GlassTokens.NavBarInnerPadding),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
