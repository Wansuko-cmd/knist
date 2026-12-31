package com.wsr.knist.iotype.batch.reduction.average

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d0
import com.wsr.knist.iotype.core.D1
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@JvmName("batchD1sAverage")
@ScopeOp
fun Batch<IOType.D1>.average(): Batch<IOType.D0.Global> {
    val result = Backend.average(x = value, xi = size, xj = step, axis = 1)
    return Batch.d0(size, result)
}

@JvmName("batchD1sBatchAverage")
@ScopeOp
fun Batch<IOType.D1>.batchAverage(): IOType.D1 {
    val result = Backend.average(x = value, xi = size, xj = step, axis = 0)
    return IOType.D1(value = result)
}
