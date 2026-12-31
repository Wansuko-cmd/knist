package com.wsr.knist.iotype.core.elementwise.math

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.core.D4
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
fun IOType.D4.exp(): IOType.D4.Global {
    val result = Backend.exp(x = value)
    return IOType.D4(shape = shape, value = result)
}

@ScopeOp
fun IOType.D4.ln(e: Float): IOType.D4.Global {
    val result = Backend.ln(x = value, e = e)
    return IOType.D4(shape = shape, value = result)
}

@ScopeOp
fun IOType.D4.pow(n: Int): IOType.D4.Global {
    val result = Backend.pow(x = value, n = n)
    return IOType.D4(shape = shape, value = result)
}

@ScopeOp
fun IOType.D4.softmax(): IOType.D4.Global {
    val max = max()
    val exp = (this - max).exp()
    val sum = exp.sum()
    return exp / sum
}

@ScopeOp
fun IOType.D4.softmax(axis: Int): IOType.D4.Global {
    val axis1 = when (axis) {
        0 -> 1
        else -> 0
    }
    val axis2 = when (axis) {
        0, 1 -> 2
        else -> 1
    }
    val axis3 = when (axis) {
        0, 1, 2 -> 3
        else -> 2
    }
    val max = max(axis = axis)
    val exp = this.minus(other = max, axis1 = axis1, axis2 = axis2, axis3 = axis3).exp()
    val sum = exp.sum(axis = axis)
    return exp.div(other = sum, axis1 = axis1, axis2 = axis2, axis3 = axis3)
}

@ScopeOp
fun IOType.D4.sqrt(@ScopeOpDefault("1e-7f") e: Float = 1e-7f): IOType.D4.Global {
    val result = Backend.sqrt(x = value, e = e)
    return IOType.D4(shape = shape, value = result)
}
