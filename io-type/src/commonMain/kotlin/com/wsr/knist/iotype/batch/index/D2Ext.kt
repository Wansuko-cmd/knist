package com.wsr.knist.iotype.batch.index

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.j
import com.wsr.knist.iotype.core.D2
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp

@ScopeOp
fun Batch<IOType.D2>.scatterAdd(other: Batch<IOType.D1>, n: Int): IOType.D2 {
    val result = Backend.scatterAdd(x = value, y = other.value, i = 1, j = n, k = j, b = size)
    return IOType.D2(shape = listOf(n, j), value = result)
}
