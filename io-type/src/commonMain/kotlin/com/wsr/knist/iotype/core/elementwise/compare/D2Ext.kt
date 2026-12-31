package com.wsr.knist.iotype.core.elementwise.compare

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.core.D2
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import com.wsr.knist.scope.annotation.ScopeOpDefault

@ScopeOp
infix fun IOType.D2.eq(other: Float): IOType.D2.Global = eq(
    other = other,
    absoluteTolerance = EQUALS_ABSOLUTE_TOLERANCE,
    relativeTolerance = EQUALS_RELATIVE_TOLERANCE,
)

@ScopeOp
fun IOType.D2.eq(
    other: Float,
    @ScopeOpDefault(EQUALS_ABSOLUTE_TOLERANCE_FQN) absoluteTolerance: Float = EQUALS_ABSOLUTE_TOLERANCE,
    @ScopeOpDefault(EQUALS_RELATIVE_TOLERANCE_FQN) relativeTolerance: Float = EQUALS_RELATIVE_TOLERANCE,
): IOType.D2.Global {
    val result = Backend.equals(
        x = value,
        y = other,
        absoluteTolerance = absoluteTolerance,
        relativeTolerance = relativeTolerance,
    )
    return IOType.D2(shape = shape, value = result)
}

@ScopeOp
infix fun IOType.D2.eq(other: IOType.D2): IOType.D2.Global = eq(
    other = other,
    absoluteTolerance = EQUALS_ABSOLUTE_TOLERANCE,
    relativeTolerance = EQUALS_RELATIVE_TOLERANCE,
)

@ScopeOp
fun IOType.D2.eq(
    other: IOType.D2,
    @ScopeOpDefault(EQUALS_ABSOLUTE_TOLERANCE_FQN) absoluteTolerance: Float = EQUALS_ABSOLUTE_TOLERANCE,
    @ScopeOpDefault(EQUALS_RELATIVE_TOLERANCE_FQN) relativeTolerance: Float = EQUALS_RELATIVE_TOLERANCE,
): IOType.D2.Global {
    val result = Backend.equals(
        x = value,
        y = other.value,
        absoluteTolerance = absoluteTolerance,
        relativeTolerance = relativeTolerance,
    )
    return IOType.D2(shape = shape, value = result)
}

@ScopeOp
infix fun IOType.D2.gt(other: Float): IOType.D2.Global {
    val result = Backend.greaterThan(value, other)
    return IOType.D2(shape = shape, value = result)
}

@ScopeOp
infix fun IOType.D2.gt(other: IOType.D2): IOType.D2.Global {
    val result = Backend.greaterThan(value, other.value)
    return IOType.D2(shape = shape, value = result)
}

@ScopeOp
infix fun IOType.D2.lt(other: Float): IOType.D2.Global {
    val result = Backend.lessThan(value, other)
    return IOType.D2(shape = shape, value = result)
}

@ScopeOp
infix fun IOType.D2.lt(other: IOType.D2): IOType.D2.Global {
    val result = Backend.lessThan(value, other.value)
    return IOType.D2(shape = shape, value = result)
}
