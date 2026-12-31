package com.wsr.knist.iotype.batch.elementwise.operation.times

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d0
import com.wsr.knist.iotype.batch.d1
import com.wsr.knist.iotype.batch.d2
import com.wsr.knist.iotype.batch.d3
import com.wsr.knist.iotype.batch.get
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@JvmName("batchFloatTimesD0s")
@ScopeOp
operator fun Float.times(other: Batch<IOType.D0>): Batch<IOType.D0.Global> {
    val result = Backend.times(x = this, y = other.value)
    return Batch.d0(other.size, result)
}

@JvmName("batchFloatTimesD1s")
@ScopeOp
operator fun Float.times(other: Batch<IOType.D1>): Batch<IOType.D1.Global> {
    val result = Backend.times(x = this, y = other.value)
    return Batch.d1(other.size, other.shape, result)
}

@JvmName("batchFloatTimesD2s")
@ScopeOp
operator fun Float.times(other: Batch<IOType.D2>): Batch<IOType.D2.Global> {
    val result = Backend.times(x = this, y = other.value)
    return Batch.d2(other.size, other.shape, result)
}

@JvmName("batchFloatTimesD3s")
@ScopeOp
operator fun Float.times(other: Batch<IOType.D3>): Batch<IOType.D3.Global> {
    val result = Backend.times(x = this, y = other.value)
    return Batch.d3(other.size, other.shape, result)
}

@JvmName("batchD0sTimesFloat")
@ScopeOp
operator fun Batch<IOType.D0>.times(other: Float): Batch<IOType.D0.Global> {
    val result = Backend.times(x = value, y = other)
    return Batch.d0(size, result)
}

@JvmName("batchD0sTimesD0s")
@ScopeOp
operator fun Batch<IOType.D0>.times(other: Batch<IOType.D0>): Batch<IOType.D0.Global> {
    val result = Backend.times(x = value, y = other.value)
    return Batch.d0(size, result)
}

@JvmName("batchD0sTimesD1s")
@ScopeOp
operator fun Batch<IOType.D0>.times(other: Batch<IOType.D1>): Batch<IOType.D1.Global> {
    val result = Backend.times(x = value, y = other.value, yi = other.size, yj = other.step, axis = 0)
    return Batch.d1(size, other.shape, result)
}

@JvmName("batchD0sTimesD2s")
@ScopeOp
operator fun Batch<IOType.D0>.times(other: Batch<IOType.D2>): Batch<IOType.D2.Global> {
    val result = Backend.times(
        x = value,
        y = other.value,
        yi = size,
        yj = other.step,
        axis = 0,
    )
    return Batch.d2(size, other.shape, result)
}

@JvmName("batchD0sTimesD3s")
@ScopeOp
operator fun Batch<IOType.D0>.times(other: Batch<IOType.D3>): Batch<IOType.D3.Global> {
    val result = Backend.times(
        x = value,
        y = other.value,
        yi = size,
        yj = other.step,
        axis = 0,
    )
    return Batch.d3(size, other.shape, result)
}
