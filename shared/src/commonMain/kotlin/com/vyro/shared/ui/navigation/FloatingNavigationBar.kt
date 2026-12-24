@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.vyro.shared.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vyro.shared.ui.components.focusOutline
import com.vyro.shared.ui.glass.GlassCapsuleShape
import com.vyro.shared.ui.glass.GlassFloatingTabsContainer
import com.vyro.shared.ui.glass.GlassTokens
import com.vyro.shared.ui.glass.LocalBarGlass

val LocalFloatingNavBar = compositionLocalOf { false }

private val FloatingBarMaxWidth = 460.dp

@Composable
internal fun <T> FloatingNavigation(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    navigationVisible: Boolean,
    itemModifier: @Composable (T) -> Modifier,
    onBarHeightChanged: (Dp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val bottomOrigin = remember { TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f) }
    AnimatedVisibility(
        visible = navigationVisible,
        modifier = modifier,
        // Smooth shrink + fade-out on hide, smooth expand + fade-in on show (CONVX-style motion).
        enter =
            fadeIn(
                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
            ) +
                scaleIn(
                    initialScale = 0.80f,
                    transformOrigin = bottomOrigin,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                ) +
                expandVertically(
                    expandFrom = Alignment.Bottom,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 440f),
                ),
        exit =
            fadeOut(
                animationSpec = tween(durationMillis = 190, easing = FastOutLinearInEasing),
            ) +
                scaleOut(
                    targetScale = 0.80f,
                    transformOrigin = bottomOrigin,
                    animationSpec = tween(durationMillis = 210, easing = FastOutLinearInEasing),
                ) +
                shrinkVertically(
                    shrinkTowards = Alignment.Bottom,
                    animationSpec = tween(durationMillis = 230, easing = FastOutLinearInEasing),
                ),
    ) {
        FloatingNavigationBar(
            items = items,
            selectedKey = selectedKey,
            onSelect = onSelect,
            itemModifier = itemModifier,
            modifier =
                Modifier.onSizeChanged { size ->
                    onBarHeightChanged(with(density) { size.height.toDp() })
                },
        )
    }
}

@Composable
private fun <T> FloatingNavigationBar(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    itemModifier: @Composable (T) -> Modifier,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val glass = LocalBarGlass.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val accentColor = MaterialTheme.colorScheme.primary
    val selectedIndex = items.indexOfFirst { it.key == selectedKey }.coerceAtLeast(0)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(ShortNavigationBarDefaults.windowInsets)
                .padding(
                    start = GlassTokens.NavBarHorizontalPadding,
                    end = GlassTokens.NavBarHorizontalPadding,
                    top = 6.dp,
                    bottom = GlassTokens.NavBarBottomPadding,
                ),
        contentAlignment = Alignment.Center,
    ) {
        GlassFloatingTabsContainer(
            tabsCount = items.size,
            selectedIndex = selectedIndex,
            onTabSelected = { index ->
                items.getOrNull(index)?.let { onSelect(it.key) }
            },
            source = glass,
            isDark = isDark,
            accentColor = accentColor,
            height = GlassTokens.NavBarHeight,
            modifier = Modifier.widthIn(max = FloatingBarMaxWidth).fillMaxWidth(),
        ) {
            items.forEach { item ->
                FloatingNavigationItem(
                    item = item,
                    selected = item.key == selectedKey,
                    isDark = isDark,
                    accentColor = accentColor,
                    onClick = { onSelect(item.key) },
                    modifier = itemModifier(item.key),
                )
            }
        }
    }
}

@Composable
private fun <T> RowScope.FloatingNavigationItem(
    item: AdaptiveNavigationItem<T>,
    selected: Boolean,
    isDark: Boolean,
    accentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 460f, visibilityThreshold = 0.001f),
        label = "floatingTabPress",
    )
    val contentColor by animateColorAsState(
        targetValue =
            if (selected) {
                accentColor
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.80f else 0.72f)
            },
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "floatingTabContentColor",
    )

    Column(
        modifier =
            modifier
                .weight(1f)
                .fillMaxHeight()
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }.clip(GlassCapsuleShape)
                .focusOutline(GlassCapsuleShape)
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    role = Role.Tab,
                    interactionSource = interactionSource,
                    indication = null,
                ).padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BadgedBox(
            badge = {
                item.badge?.let { badge ->
                    Badge { Text(badge) }
                }
            },
        ) {
            AnimatedContent(
                targetState = selected,
                transitionSpec = {
                    (
                        fadeIn(tween(180)) +
                            scaleIn(
                                initialScale = 0.82f,
                                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                            )
                        ) togetherWith (
                        fadeOut(tween(120)) +
                            scaleOut(targetScale = 0.86f, animationSpec = tween(120))
                        )
                },
                label = "floatingTabIcon",
            ) { isSelected ->
                Icon(
                    imageVector = if (isSelected) item.selectedIcon else item.icon,
                    contentDescription = item.label,
                    tint = contentColor,
                    modifier = Modifier.size(23.dp),
                )
            }
        }
        Text(
            text = item.label,
            color = contentColor,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
