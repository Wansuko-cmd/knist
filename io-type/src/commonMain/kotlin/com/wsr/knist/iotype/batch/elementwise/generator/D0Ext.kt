package com.wsr.knist.iotype.batch.elementwise.generator

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d0
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import com.wsr.knist.scope.annotation.ScopeOpDefault
import kotlin.random.Random

@ScopeOp
fun Batch.Companion.random(size: Int, from: Float, until: Float, @ScopeOpDefault("kotlin.random.Random") random: Random = Random): Batch<IOType.D0.Global> {
    val result = Backend.random(size = size, from = from, until = until, random = random)
    return Batch.d0(size = size, value = result)
}
