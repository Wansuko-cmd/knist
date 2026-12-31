package com.wsr.knist.iotype.core.elementwise.math

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.core.D2
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.elementwise.operation.div.div
import com.wsr.knist.iotype.core.elementwise.operation.minus.minus
import com.wsr.knist.iotype.core.get
import com.wsr.knist.iotype.core.reduction.max
import com.wsr.knist.iotype.core.reduction.sum
import com.wsr.knist.scope.annotation.ScopeOp
import com.wsr.knist.scope.annotation.ScopeOpDefault
import kotlin.math.pow

@ScopeOp
fun IOType.D2.exp(): IOType.D2.Global {
    val result = Backend.exp(x = value)
    return IOType.D2(shape = shape, value = result)
}

@ScopeOp
fun IOType.D2.ln(e: Float): IOType.D2.Global {
    val result = Backend.ln(x = value, e = e)
    return IOType.D2(shape = shape, value = result)
}

@ScopeOp
fun IOType.D2.pow(n: Int): IOType.D2.Global {
    val result = Backend.pow(x = value, n = n)
    return IOType.D2(shape = shape, value = result)
}

@ScopeOp
fun IOType.D2.softmax(): IOType.D2.Global {
    val max = max()
    val exp = (this - max).exp()
    val sum = exp.sum()
    return exp / sum
}

@ScopeOp
fun IOType.D2.softmax(axis: Int): IOType.D2.Global {
    val max = max(axis = axis)
    val exp = this.minus(other = max, axis = if (axis == 0) 1 else 0).exp()
    val sum = exp.sum(axis = axis)
    return exp.div(other = sum, axis = if (axis == 0) 1 else 0)
}

@ScopeOp
fun IOType.D2.sqrt(@ScopeOpDefault("1e-7f") e: Float = 1e-7f): IOType.D2.Global {
    val result = Backend.sqrt(x = value, e = e)
    return IOType.D2(shape = shape, value = result)
}
