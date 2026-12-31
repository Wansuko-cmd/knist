package com.wsr.knist.iotype

import com.wsr.knist.base.KotlinBackend
import com.wsr.knist.buffer.Backend
import kotlin.time.measureTime

fun ioTypeTestRule(evaluate: () -> Unit) {
    Backend.set(backend = KotlinBackend)
    measureTime { evaluate() }
        .also { time -> println("$time") }
}
