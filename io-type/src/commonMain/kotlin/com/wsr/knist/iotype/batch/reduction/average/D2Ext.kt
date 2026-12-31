package com.wsr.knist.iotype.batch.reduction.average

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d0
import com.wsr.knist.iotype.batch.d1
import com.wsr.knist.iotype.batch.i
import com.wsr.knist.iotype.batch.j
import com.wsr.knist.iotype.core.D2
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@JvmName("batchD2sAverage")
@ScopeOp
fun Batch<IOType.D2>.average(): Batch<IOType.D0.Global> {
    val result = Backend.average(x = value, xi = size, xj = step, axis = 1)
    return Batch.d0(size, result)
}

@JvmName("batchD2sAverageWithAxis")
@ScopeOp
fun Batch<IOType.D2>.average(axis: Int): Batch<IOType.D1.Global> {
    val result = Backend.average(x = value, xi = size, xj = i, xk = j, axis = axis + 1)
    return Batch.d1(
        size,
        when (axis) {
            0 -> listOf(j)
            else -> listOf(i)
        },
        result,
    )
}

@JvmName("batchD2sBatchAverage")
@ScopeOp
fun Batch<IOType.D2>.batchAverage(): IOType.D2 {
    val result = Backend.average(x = value, xi = size, xj = step, axis = 0)
    return IOType.D2(shape = shape, value = result)
}
