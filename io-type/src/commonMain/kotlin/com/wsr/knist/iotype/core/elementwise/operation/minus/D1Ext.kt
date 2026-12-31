package com.wsr.knist.iotype.core.elementwise.operation.minus

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
@ScopeOp
operator fun IOType.D1.minus(other: Float): IOType.D1.Global {
    val result = Backend.minus(x = value, y = other)
    return IOType.D1.Global(value = result)
}

@ScopeOp
operator fun IOType.D1.minus(other: IOType.D0): IOType.D1.Global {
    val result = Backend.minus(x = value, xi = 1, xj = size, y = other.value, axis = 0)
    return IOType.D1.Global(value = result)
}

@ScopeOp
operator fun IOType.D1.minus(other: IOType.D1): IOType.D1.Global {
    val result = Backend.minus(x = value, y = other.value)
    return IOType.D1.Global(value = result)
}

@ScopeOp
fun IOType.D1.minus(other: IOType.D2, axis: Int): IOType.D2.Global {
    val result = Backend.minus(x = value, y = other.value, yi = other.i, yj = other.j, axis = axis)
    return IOType.D2.Global(shape = other.shape, value = result)
}
