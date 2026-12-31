package com.wsr.knist.iotype.core.index

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.core.D2
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp

@ScopeOp
fun IOType.D2.scatterAdd(other: IOType.D1, n: Int): IOType.D2.Global {
    val result = Backend.scatterAdd(x = value, y = other.value, i = 1, j = n, k = j, b = 1)
    return IOType.D2(shape = listOf(n, j), value = result)
}
