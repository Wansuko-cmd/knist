package com.wsr.knist.iotype.batch.elementwise.operation.times

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d2
import com.wsr.knist.iotype.batch.d3
import com.wsr.knist.iotype.batch.get
import com.wsr.knist.iotype.batch.i
import com.wsr.knist.iotype.batch.j
import com.wsr.knist.iotype.batch.k
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.get
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@JvmName("batchD2TimesD2s")
@ScopeOp
operator fun IOType.D2.times(other: Batch<IOType.D2>): Batch<IOType.D2.Global> {
    val result = Backend.times(
        x = value,
        y = other.value,
        yi = other.size,
        yj = other.step,
        axis = 1,
    )
    return Batch.d2(other.size, other.shape, result)
}

@JvmName("batchD2sTimesFloat")
@ScopeOp
operator fun Batch<IOType.D2>.times(other: Float): Batch<IOType.D2.Global> {
    val result = Backend.times(x = value, y = other)
    return Batch.d2(size, shape, result)
}

@JvmName("batchD2sTimesD0s")
@ScopeOp
operator fun Batch<IOType.D2>.times(other: Batch<IOType.D0>): Batch<IOType.D2.Global> {
    val result = Backend.times(x = value, xi = size, xj = step, y = other.value, axis = 0)
    return Batch.d2(size, shape, result)
}

@JvmName("batchD2sTimesD1WithAxis")
@ScopeOp
fun Batch<IOType.D2>.times(other: IOType.D1, axis: Int): Batch<IOType.D2.Global> {
    val result = Backend.times(x = value, xi = size, xj = i, xk = j, y = other.value, axis = axis + 1)
    return Batch.d2(size, shape, result)
}

@JvmName("batchD2sTimesD1sWithAxis")
@ScopeOp
fun Batch<IOType.D2>.times(other: Batch<IOType.D1>, axis: Int): Batch<IOType.D2.Global> {
    val result = Backend.times(
        x = value,
        xi = size,
        xj = i,
        xk = j,
        y = other.value,
        yi = other.size,
        yj = other.i,
        axis1 = 0,
        axis2 = axis + 1,
    )
    return Batch.d2(size, shape, result)
}

@JvmName("batchD2sTimesD2")
@ScopeOp
operator fun Batch<IOType.D2>.times(other: IOType.D2): Batch<IOType.D2.Global> {
    val result = Backend.times(
        x = value,
        xi = size,
        xj = step,
        y = other.value,
        axis = 1,
    )
    return Batch.d2(size, shape, result)
}

@JvmName("batchD2sTimesD2s")
@ScopeOp
operator fun Batch<IOType.D2>.times(other: Batch<IOType.D2>): Batch<IOType.D2.Global> {
    val result = Backend.times(x = value, y = other.value)
    return Batch.d2(size, shape, result)
}

@JvmName("batchD2sTimesD3sWithAxis")
@ScopeOp
fun Batch<IOType.D2>.times(other: Batch<IOType.D3>, axis1: Int, axis2: Int): Batch<IOType.D3.Global> {
    val result = Backend.times(
        x = value,
        xi = size,
        xj = i,
        xk = j,
        y = other.value,
        yi = other.size,
        yj = other.i,
        yk = other.j,
        yl = other.k,
        axis1 = 0,
        axis2 = axis1 + 1,
        axis3 = axis2 + 1,
    )
    return Batch.d3(other.size, other.shape, result)
}
