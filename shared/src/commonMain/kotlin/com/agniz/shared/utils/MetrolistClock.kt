package com.agniz.shared.utils

import kotlin.time.Clock

object MetrolistClock {
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()
}
