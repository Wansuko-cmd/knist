package com.wsr.knist.iotype.batch.reduction.average

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.D0
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@JvmName("batchD0sBatchAverage")
@ScopeOp
fun Batch<IOType.D0>.batchAverage(): IOType.D0 = IOType.D0(value = Backend.average(value))
