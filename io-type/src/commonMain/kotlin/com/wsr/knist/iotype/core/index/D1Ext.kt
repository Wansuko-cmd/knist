package com.wsr.knist.iotype.core.index

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.core.D2
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp

@ScopeOp
fun IOType.D1.gather(other: IOType.D2): IOType.D2.Global {
    val result = Backend.gather(x = value, y = other.value, i = 1, j = other.i, k = other.j)
    return IOType.D2(shape = listOf(i, other.j), value = result)
}
