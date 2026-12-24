/*
 * Copyright 2026, compose-miuix-ui contributors
 * SPDX-License-Identifier: Apache-2.0
 *
 * Hardened DampedDragAnimation for VYRO:
 * - Guaranteed press/scale deflation on release, drag cancel, rapid taps,
 *   external snap/update interruptions, coroutine cancellation, and disposal.
 * - Deflate jobs always run on [animationScope] (never on a cancelling settle scope).
 * - Monotonic [pressGeneration] prevents stale press/release jobs from winning races.
 */
package com.vyro.shared.ui.glass.backdrop.catalog.utils

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.MutatorMutex
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.time.TimeSource

/**
 * Keeps the logical position, pressed morphology, and normalized drag velocity in sync.
 * Callers translate the dimensionless [value] into pixels for their own layout.
 */
class DampedDragAnimation(
    private val animationScope: CoroutineScope,
    val initialValue: Float,
    val valueRange: ClosedRange<Float>,
    val visibilityThreshold: Float,
    val initialScale: Float,
    val pressedScale: Float,
    val canDrag: (Offset) -> Boolean = { true },
    val onDragStarted: DampedDragAnimation.(position: Offset) -> Unit,
    val onDragStopped: DampedDragAnimation.() -> Unit,
    val onDrag: DampedDragAnimation.(size: IntSize, dragAmount: Offset) -> Unit,
) {
    private val valueAnimationSpec = spring(1f, 1000f, visibilityThreshold)
    private val velocityAnimationSpec = spring(0.5f, 300f, visibilityThreshold * 10f)
    private val pressProgressAnimationSpec = spring(0.95f, 900f, 0.001f)
    private val scaleXAnimationSpec = spring(0.65f, 320f, 0.001f)
    private val scaleYAnimationSpec = spring(0.72f, 320f, 0.001f)

    private val valueAnimation = Animatable(initialValue, visibilityThreshold)
    private val velocityAnimation = Animatable(0f, 5f)
    private val pressProgressAnimation = Animatable(0f, 0.001f)
    private val scaleXAnimation = Animatable(initialScale, 0.001f)
    private val scaleYAnimation = Animatable(initialScale, 0.001f)

    private val mutatorMutex = MutatorMutex()
    private var pressJob: Job? = null
    private var releaseJob: Job? = null
    private var settleJob: Job? = null
    private var valueJob: Job? = null
    private var pressGeneration: Int = 0
    private var isPointerActive: Boolean = false
    private val velocityTracker = VelocityTracker()
    private val startMark = TimeSource.Monotonic.markNow()

    private fun nowMillis(): Long = startMark.elapsedNow().inWholeMilliseconds

    val value: Float get() = valueAnimation.value
    val progress: Float
        get() = (value - valueRange.start) /
            (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-6f)
    val targetValue: Float get() = valueAnimation.targetValue
    val pressProgress: Float get() = pressProgressAnimation.value.coerceIn(0f, 1f)
    val scaleX: Float get() = scaleXAnimation.value
    val scaleY: Float get() = scaleYAnimation.value
    val velocity: Float get() = velocityAnimation.value
    val isDragging: Boolean get() = isPointerActive

    val modifier: Modifier = Modifier.pointerInput(Unit) {
        inspectDragGestures(
            onDragStart = { down ->
                isPointerActive = true
                onDragStarted(down.position)
                press()
            },
            onDragEnd = {
                isPointerActive = false
                try {
                    onDragStopped()
                } finally {
                    release()
                }
            },
            onDragCancel = {
                isPointerActive = false
                try {
                    onDragStopped()
                } finally {
                    release()
                }
            },
        ) { change, dragAmount ->
            val isInside = canDrag(change.position)
            val wasInside = canDrag(change.previousPosition)
            if (isInside && wasInside) {
                onDrag(size, dragAmount)
            }
        }
    }

    fun press() {
        val gen = ++pressGeneration
        releaseJob?.cancel()
        pressJob?.cancel()
        velocityTracker.resetTracking()
        pressJob = animationScope.launch {
            if (gen != pressGeneration) return@launch
            launch { pressProgressAnimation.animateTo(1f, pressProgressAnimationSpec) }
            launch { scaleXAnimation.animateTo(pressedScale, scaleXAnimationSpec) }
            launch { scaleYAnimation.animateTo(pressedScale, scaleYAnimationSpec) }
        }
    }

    fun release() {
        val gen = ++pressGeneration
        pressJob?.cancel()
        releaseJob?.cancel()
        releaseJob = animationScope.launch {
            withFrameMillis { }
            if (gen != pressGeneration) return@launch
            // Cap the wait so drag input during release cannot hold the stretch indefinitely.
            if (abs(value - targetValue) > visibilityThreshold) {
                val threshold = (valueRange.endInclusive - valueRange.start) * 0.025f
                withTimeoutOrNull(250) {
                    snapshotFlow { valueAnimation.value }
                        .first { abs(it - valueAnimation.targetValue) < threshold }
                }
            }
            if (gen != pressGeneration) return@launch
            launchDeflate(gen)
        }
    }

    /**
     * Immediately cancels any active press/release jobs and animates the thumb
     * back to its exact resting size and opacity on [animationScope].
     */
    fun deflate() {
        val gen = ++pressGeneration
        pressJob?.cancel()
        releaseJob?.cancel()
        releaseJob = animationScope.launch {
            launchDeflate(gen)
        }
    }

    private fun CoroutineScope.launchDeflate(gen: Int) {
        if (gen != pressGeneration) return
        launch { velocityAnimation.animateTo(0f, velocityAnimationSpec) }
        launch { pressProgressAnimation.animateTo(0f, pressProgressAnimationSpec) }
        launch { scaleXAnimation.animateTo(initialScale, scaleXAnimationSpec) }
        launch { scaleYAnimation.animateTo(initialScale, scaleYAnimationSpec) }
    }

    /**
     * Cancels all running animations and snaps morphology back to rest.
     * Safe to call from `DisposableEffect.onDispose`.
     */
    fun reset() {
        pressGeneration++
        isPointerActive = false
        pressJob?.cancel()
        releaseJob?.cancel()
        settleJob?.cancel()
        valueJob?.cancel()
        animationScope.launch {
            velocityAnimation.snapTo(0f)
            pressProgressAnimation.snapTo(0f)
            scaleXAnimation.snapTo(initialScale)
            scaleYAnimation.snapTo(initialScale)
        }
    }

    /**
     * Drag path: snaps value synchronously without queueing animateTo frames.
     * Also cancels any stale programmatic settle so the finger always wins.
     */
    fun updateValue(value: Float) {
        val coerced = if (value.isFinite()) value.coerceIn(valueRange) else valueAnimation.value
        settleJob?.cancel()
        valueJob?.cancel()
        valueJob = animationScope.launch {
            valueAnimation.snapTo(coerced)
            snapVelocity()
        }
    }

    /**
     * Programmatic / tap path: single-flight.
     * Rapid taps cancel the previous settle cleanly; the `finally` block cancels
     * any active press job and ALWAYS launches deflation on [animationScope]
     * (never on the cancelling coroutine scope) so the component can never remain enlarged.
     */
    fun animateToValue(
        value: Float,
        animatePress: Boolean = true,
    ) {
        settleJob?.cancel()
        valueJob?.cancel()
        val targetValue = if (value.isFinite()) value.coerceIn(valueRange) else valueAnimation.value
        val shouldPress = animatePress && !isPointerActive
        settleJob = animationScope.launch {
            mutatorMutex.mutate {
                var startedPress = false
                try {
                    if (shouldPress) {
                        startedPress = true
                        press()
                    }
                    valueAnimation.animateTo(targetValue, valueAnimationSpec)
                    if (velocityAnimation.value != 0f) {
                        velocityAnimation.animateTo(0f, velocityAnimationSpec)
                    }
                } finally {
                    // Always deflate on [animationScope] so cancellation of this
                    // settleJob or of valueAnimation can never strand pressProgress/scale.
                    if (!isPointerActive && (
                            startedPress ||
                                pressProgressAnimation.value != 0f ||
                                scaleXAnimation.value != initialScale ||
                                scaleYAnimation.value != initialScale
                            )
                    ) {
                        deflate()
                    }
                }
            }
        }
    }

    /** Snap value directly when an external pager owns the animation. */
    suspend fun snapValue(value: Float) {
        valueAnimation.snapTo(if (value.isFinite()) value.coerceIn(valueRange) else valueAnimation.value)
    }

    private suspend fun snapVelocity() {
        velocityTracker.addPosition(nowMillis(), Offset(valueAnimation.value, 0f))
        val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-6f)
        val raw = velocityTracker.calculateVelocity().x / span
        velocityAnimation.snapTo(if (raw.isFinite()) raw else 0f)
    }
}
