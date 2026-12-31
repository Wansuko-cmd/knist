package com.wsr.knist.iotype.batch.index

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d2
import com.wsr.knist.iotype.batch.i
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp

@ScopeOp
fun Batch<IOType.D1>.gather(other: IOType.D2): Batch<IOType.D2.Global> {
    val result = Backend.gather(x = value, y = other.value, i = 1, j = other.i, k = other.j)
    return Batch.d2(size, i, other.j, result)
}
