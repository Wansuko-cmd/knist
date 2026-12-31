package com.wsr.knist.iotype.batch.elementwise.operation.plus

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d0
import com.wsr.knist.iotype.batch.d1
import com.wsr.knist.iotype.batch.d2
import com.wsr.knist.iotype.batch.d3
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@JvmName("batchFloatPlusD0s")
@ScopeOp
operator fun Float.plus(other: Batch<IOType.D0>): Batch<IOType.D0.Global> {
    val result = Backend.plus(x = this, y = other.value)
    return Batch.d0(other.size, result)
}

@JvmName("batchFloatPlusD1s")
@ScopeOp
operator fun Float.plus(other: Batch<IOType.D1>): Batch<IOType.D1.Global> {
    val result = Backend.plus(x = this, y = other.value)
    return Batch.d1(other.size, other.shape, result)
}

@JvmName("batchFloatPlusD2s")
@ScopeOp
operator fun Float.plus(other: Batch<IOType.D2>): Batch<IOType.D2.Global> {
    val result = Backend.plus(x = this, y = other.value)
    return Batch.d2(other.size, other.shape, result)
}

@JvmName("batchFloatPlusD3s")
@ScopeOp
operator fun Float.plus(other: Batch<IOType.D3>): Batch<IOType.D3.Global> {
    val result = Backend.plus(x = this, y = other.value)
    return Batch.d3(other.size, other.shape, result)
}

@JvmName("batchD0sPlusFloat")
@ScopeOp
operator fun Batch<IOType.D0>.plus(other: Float): Batch<IOType.D0.Global> {
    val result = Backend.plus(x = value, y = other)
    return Batch.d0(size, result)
}

@JvmName("batchD0sPlusD0s")
@ScopeOp
operator fun Batch<IOType.D0>.plus(other: Batch<IOType.D0>): Batch<IOType.D0.Global> {
    val result = Backend.plus(x = value, y = other.value)
    return Batch.d0(size, result)
}

@JvmName("batchD0sPlusD1s")
@ScopeOp
operator fun Batch<IOType.D0>.plus(other: Batch<IOType.D1>): Batch<IOType.D1.Global> {
    val result = Backend.plus(x = value, y = other.value, yi = other.size, yj = other.step, axis = 0)
    return Batch.d1(size, other.shape, result)
}

@JvmName("batchD0sPlusD2s")
@ScopeOp
operator fun Batch<IOType.D0>.plus(other: Batch<IOType.D2>): Batch<IOType.D2.Global> {
    val result = Backend.plus(
        x = value,
        y = other.value,
        yi = size,
        yj = other.step,
        axis = 0,
    )
    return Batch.d2(size, other.shape, result)
}

@JvmName("batchD0sPlusD3s")
@ScopeOp
operator fun Batch<IOType.D0>.plus(other: Batch<IOType.D3>): Batch<IOType.D3.Global> {
    val result = Backend.plus(
        x = value,
        y = other.value,
        yi = size,
        yj = other.step,
        axis = 0,
    )
    return Batch.d3(size, other.shape, result)
}
