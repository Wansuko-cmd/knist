package com.wsr.knist.iotype.batch.elementwise.operation.div

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d3
import com.wsr.knist.iotype.batch.i
import com.wsr.knist.iotype.batch.j
import com.wsr.knist.iotype.batch.k
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@JvmName("batchD3sDivFloat")
@ScopeOp
operator fun Batch<IOType.D3>.div(other: Float): Batch<IOType.D3.Global> {
    val result = Backend.div(x = value, y = other)
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sDivD0s")
@ScopeOp
operator fun Batch<IOType.D3>.div(other: Batch<IOType.D0>): Batch<IOType.D3.Global> {
    val result = Backend.div(x = value, xi = size, xj = step, y = other.value, axis = 0)
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sDivD1WithAxis")
@ScopeOp
fun Batch<IOType.D3>.div(other: IOType.D1, axis: Int): Batch<IOType.D3.Global> {
    val result = Backend.div(
        x = value,
        xi = size,
        xj = i,
        xk = j,
        xl = k,
        y = other.value,
        axis = axis + 1,
    )
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sDivD2")
@ScopeOp
operator fun Batch<IOType.D3>.div(other: IOType.D2): Batch<IOType.D3.Global> = div(other = other, axis1 = 1, axis2 = 2)

@JvmName("batchD3sDivD2WithAxis")
@ScopeOp
fun Batch<IOType.D3>.div(other: IOType.D2, axis1: Int, axis2: Int): Batch<IOType.D3.Global> {
    val result = Backend.div(
        x = value,
        xi = size,
        xj = i,
        xk = j,
        xl = k,
        y = other.value,
        yi = other.i,
        yj = other.j,
        axis1 = axis1 + 1,
        axis2 = axis2 + 1,
    )
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sDivD2s")
@ScopeOp
operator fun Batch<IOType.D3>.div(other: Batch<IOType.D2>) = div(other, axis1 = 1, axis2 = 2)

@JvmName("batchD3sDivD2sWithAxis")
@ScopeOp
fun Batch<IOType.D3>.div(other: Batch<IOType.D2>, axis1: Int, axis2: Int): Batch<IOType.D3.Global> {
    val result = Backend.div(
        x = value,
        xi = size,
        xj = i,
        xk = j,
        xl = k,
        y = other.value,
        yi = other.size,
        yj = other.i,
        yk = other.j,
        axis1 = 0,
        axis2 = axis1 + 1,
        axis3 = axis2 + 1,
    )
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sDivD3")
@ScopeOp
operator fun Batch<IOType.D3>.div(other: IOType.D3): Batch<IOType.D3.Global> {
    val result = Backend.div(
        x = value,
        xi = size,
        xj = step,
        y = other.value,
        axis = 1,
    )
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sDivD3s")
@ScopeOp
operator fun Batch<IOType.D3>.div(other: Batch<IOType.D3>): Batch<IOType.D3.Global> {
    val result = Backend.div(x = value, y = other.value)
    return Batch.d3(size, shape, result)
}
