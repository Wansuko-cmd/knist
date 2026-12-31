package com.wsr.knist.iotype.batch.index

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d1
import com.wsr.knist.iotype.batch.i
import com.wsr.knist.iotype.batch.j
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp

@ScopeOp
fun IOType.D0.gather(other: Batch<IOType.D2>, axis: Int = 1): Batch<IOType.D1.Global> = when (axis) {
    0 -> {
        val result = Backend.gather(x = value, y = other.value, i = other.size, j = other.i, k = other.j)
        Batch.d1(other.size, other.j, result)
    }

    else -> {
        val result = Backend.gather(
            x = value,
            y = other.value,
            i = other.size * other.i,
            j = other.j,
            k = 1,
        )
        Batch.d1(other.size, other.i, result)
    }
}
