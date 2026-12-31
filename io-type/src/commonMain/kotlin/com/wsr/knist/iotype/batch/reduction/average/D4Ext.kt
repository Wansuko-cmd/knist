package com.wsr.knist.iotype.batch.reduction.average

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.D4
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@JvmName("batchD4sBatchAverage")
@ScopeOp
fun Batch<IOType.D4>.batchAverage(): IOType.D4 {
    val result = Backend.average(x = value, xi = size, xj = step, axis = 0)
    return IOType.D4(shape = shape, value = result)
}
