package com.vyro.shared.utils

import kotlin.time.Clock

object VyroClock {
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()
}
