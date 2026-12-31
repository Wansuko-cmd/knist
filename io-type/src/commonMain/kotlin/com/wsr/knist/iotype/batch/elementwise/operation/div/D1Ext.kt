package com.wsr.knist.iotype.batch.elementwise.operation.div

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d1
import com.wsr.knist.iotype.batch.d2
import com.wsr.knist.iotype.batch.get
import com.wsr.knist.iotype.batch.i
import com.wsr.knist.iotype.batch.j
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@JvmName("batchD1sDivFloat")
@ScopeOp
operator fun Batch<IOType.D1>.div(other: Float): Batch<IOType.D1.Global> {
    val result = Backend.div(x = value, y = other)
    return Batch.d1(size, shape, result)
}

@JvmName("batchD1sDivD0s")
@ScopeOp
operator fun Batch<IOType.D1>.div(other: Batch<IOType.D0>): Batch<IOType.D1.Global> {
    val result = Backend.div(
        x = value,
        xi = size,
        xj = step,
        y = other.value,
        axis = 0,
    )
    return Batch.d1(size, shape, result)
}

@JvmName("batchD1sDivD1")
@ScopeOp
operator fun Batch<IOType.D1>.div(other: IOType.D1): Batch<IOType.D1.Global> {
    val result = Backend.div(x = value, xi = size, xj = step, y = other.value, axis = 1)
    return Batch.d1(size, shape, result)
}

@JvmName("batchD1sDivD1s")
@ScopeOp
operator fun Batch<IOType.D1>.div(other: Batch<IOType.D1>): Batch<IOType.D1.Global> {
    val result = Backend.div(x = value, y = other.value)
    return Batch.d1(size, shape, result)
}

@JvmName("batchD1sDivD2sWithAxis")
@ScopeOp
fun Batch<IOType.D1>.div(other: Batch<IOType.D2>, axis: Int): Batch<IOType.D2.Global> {
    val result = Backend.div(
        x = value,
        xi = size,
        xj = i,
        y = other.value,
        yi = other.size,
        yj = other.i,
        yk = other.j,
        axis1 = 0,
        axis2 = axis + 1,
    )
    return Batch.d2(size, other.shape, result)
}
