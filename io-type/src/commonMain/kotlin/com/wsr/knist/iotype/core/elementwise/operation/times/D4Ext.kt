package com.wsr.knist.iotype.core.elementwise.operation.times

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
@ScopeOp
operator fun IOType.D4.times(other: Float): IOType.D4.Global {
    val result = Backend.times(x = value, y = other)
    return IOType.D4.Global(shape = shape, value = result)
}

@ScopeOp
operator fun IOType.D4.times(other: IOType.D0): IOType.D4.Global {
    val result = Backend.times(x = value, xi = 1, xj = size, y = other.value, axis = 0)
    return IOType.D4.Global(shape = shape, value = result)
}

@ScopeOp
fun IOType.D4.times(other: IOType.D1, axis: Int): IOType.D4.Global {
    val result = Backend.times(
        x = value,
        xi = i,
        xj = j,
        xk = k,
        xl = l,
        y = other.value,
        axis = axis,
    )
    return IOType.D4.Global(shape = shape, value = result)
}

@ScopeOp
fun IOType.D4.times(other: IOType.D2, axis1: Int, axis2: Int): IOType.D4.Global {
    val result = Backend.times(
        x = value,
        xi = i,
        xj = j,
        xk = k,
        xl = l,
        y = other.value,
        yi = other.i,
        yj = other.j,
        axis1 = axis1,
        axis2 = axis2,
    )
    return IOType.D4.Global(shape = shape, value = result)
}

@ScopeOp
fun IOType.D4.times(other: IOType.D3, axis1: Int, axis2: Int, axis3: Int): IOType.D4.Global {
    val result = Backend.times(
        x = value,
        xi = i,
        xj = j,
        xk = k,
        xl = l,
        y = other.value,
        yi = other.i,
        yj = other.j,
        yk = other.k,
        axis1 = axis1,
        axis2 = axis2,
        axis3 = axis3,
    )
    return IOType.D4.Global(shape = shape, value = result)
}

@ScopeOp
operator fun IOType.D4.times(other: IOType.D4): IOType.D4.Global {
    val result = Backend.times(x = value, y = other.value)
    return IOType.D4.Global(shape = shape, value = result)
}
