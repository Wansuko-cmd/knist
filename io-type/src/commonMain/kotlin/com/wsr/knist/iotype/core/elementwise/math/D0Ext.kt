package com.wsr.knist.iotype.core.elementwise.math

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.core.D0
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.get
import com.wsr.knist.scope.annotation.ScopeOp
import com.wsr.knist.scope.annotation.ScopeOpDefault
import kotlin.math.pow

@ScopeOp
fun IOType.D0.pow(n: Int): IOType.D0.Global {
    val result = Backend.pow(x = value, n = n)
    return IOType.D0(value = result)
}

@ScopeOp
fun IOType.D0.sqrt(@ScopeOpDefault("1e-7f") e: Float = 1e-7f): IOType.D0.Global {
    val result = Backend.sqrt(x = value, e = e)
    return IOType.D0(value = result)
}
