package com.example.pedalbeat

import kotlin.math.PI
import kotlin.math.sin

const val PERIOD_SECONDS = 10.0
const val MIN_RATE = 0.1
const val MAX_RATE = 2.0

fun oscillatingRate(elapsedSeconds: Double): Double {
    val mid = (MIN_RATE + MAX_RATE) / 2.0
    val amplitude = (MAX_RATE - MIN_RATE) / 2.0
    return mid + amplitude * sin(2.0 * PI * elapsedSeconds / PERIOD_SECONDS)
}
