package com.wsr.knist.iotype.batch.reduction.average

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d0
import com.wsr.knist.iotype.batch.d2
import com.wsr.knist.iotype.batch.i
import com.wsr.knist.iotype.batch.j
import com.wsr.knist.iotype.batch.k
import com.wsr.knist.iotype.core.D3
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@JvmName("batchD3sAverage")
@ScopeOp
fun Batch<IOType.D3>.average(): Batch<IOType.D0.Global> {
    val result = Backend.average(x = value, xi = size, xj = step, axis = 1)
    return Batch.d0(size, result)
}

@JvmName("batchD3sAverageWithAxis")
@ScopeOp
fun Batch<IOType.D3>.average(axis: Int): Batch<IOType.D2.Global> = when (axis) {
    0 -> Batch.d2(
        size,
        j,
        k,
        Backend.average(x = value, xi = size, xj = i, xk = j * k, axis = 1),
    )

    1 -> Batch.d2(
        size,
        i,
        k,
        Backend.average(x = value, xi = size * i, xj = j, xk = k, axis = 1),
    )

    2 -> Batch.d2(
        size,
        i,
        j,
        Backend.average(x = value, xi = size, xj = i * j, xk = k, axis = 2),
    )

    else -> throw IllegalArgumentException("axis is $axis, not 0, 1 or 2.")
}

@JvmName("batchD3sBatchAverage")
@ScopeOp
fun Batch<IOType.D3>.batchAverage(): IOType.D3 {
    val result = Backend.average(x = value, xi = size, xj = step, axis = 0)
    return IOType.D3(shape = shape, value = result)
}
