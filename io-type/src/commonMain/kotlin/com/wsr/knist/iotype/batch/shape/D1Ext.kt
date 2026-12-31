package com.wsr.knist.iotype.batch.shape

import com.wsr.knist.base.data.DataBuffer
import com.wsr.knist.base.data.size
import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d1
import com.wsr.knist.iotype.batch.d2
import com.wsr.knist.iotype.batch.d3
import com.wsr.knist.iotype.batch.d4
import com.wsr.knist.iotype.batch.get
import com.wsr.knist.iotype.batch.i
import com.wsr.knist.iotype.core.D2
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@ScopeOp
fun Batch<IOType.D1>.broadcastToD2(axis: Int, size: Int): Batch<IOType.D2.Global> = when (axis) {
    0 -> {
        val result = Backend.gather(x = DataBuffer.create(size), y = value, i = this.size, j = 1, k = i)
        Batch.d2(this.size, size, i, result)
    }

    1 -> {
        val result = Backend.gather(x = DataBuffer.create(size), y = value, i = this.size * i, j = 1, k = 1)
        Batch.d2(this.size, i, size, result)
    }

    else -> throw IllegalArgumentException("Batch<IOType.D1>.broadcastToD2 axis is $axis not 0 or 1.")
}

fun Batch<IOType.D1>.toD2(): IOType.D2 = IOType.D2(shape = listOf(size, i), value = value)

fun IOType.D2.toBatch(): Batch<IOType.D1> = Batch.d1(size = i, j, value)

@JvmName("batchD1sToList")
fun Batch<IOType.D1>.toList(): List<IOType.D1> = List(size) { get(it) }

@JvmName("batchD1sReshapeToD1")
fun Batch<IOType.D1>.reshapeToD1(): Batch<IOType.D1> = Batch.d1(size, step, value)

@JvmName("batchD1sReshapeToD2")
fun Batch<IOType.D1>.reshapeToD2(i: Int, j: Int): Batch<IOType.D2> = reshapeToD2(listOf(i, j))

@JvmName("batchD1sReshapeToD2ByShape")
fun Batch<IOType.D1>.reshapeToD2(shape: List<Int>): Batch<IOType.D2> = Batch.d2(size, shape, value)

@JvmName("batchD1sReshapeToD3")
fun Batch<IOType.D1>.reshapeToD3(i: Int, j: Int, k: Int): Batch<IOType.D3> = reshapeToD3(listOf(i, j, k))

@JvmName("batchD1sReshapeToD3ByShape")
fun Batch<IOType.D1>.reshapeToD3(shape: List<Int>): Batch<IOType.D3> = Batch.d3(size, shape, value)

@JvmName("batchD1sReshapeToD4")
fun Batch<IOType.D1>.reshapeToD4(i: Int, j: Int, k: Int, l: Int): Batch<IOType.D4> = reshapeToD4(listOf(i, j, k, l))

@JvmName("batchD1sReshapeToD4ByShape")
fun Batch<IOType.D1>.reshapeToD4(shape: List<Int>): Batch<IOType.D4> = Batch.d4(size, shape, value)

@ScopeOp
fun Batch<IOType.D1>.slice(indices: IntProgression): Batch<IOType.D1.Global> {
    val result = Backend.slice(x = value, xi = size, xj = i, axis = 1, indices = indices)
    return Batch.d1(size, indices.size, result)
}

@ScopeOp
fun Batch<IOType.D1>.concat(other: Batch<IOType.D1>): Batch<IOType.D1.Global> {
    val newI = i + other.i
    val result = DataBuffer.create(size * newI)
    Backend.copyInto(value, result, yi = size, yj = newI, axis = 1, indices = 0 until i)
    Backend.copyInto(other.value, result, yi = size, yj = newI, axis = 1, indices = i until newI)
    return Batch.d1(size, newI, result)
}

@ScopeOp
fun Batch<IOType.D1>.interleave(other: Batch<IOType.D1>): Batch<IOType.D1.Global> {
    require(size == other.size && i == other.i)
    val newI = i * 2
    val result = DataBuffer.create(value.size + other.value.size)
    Backend.copyInto(
        x = value,
        y = result,
        yi = size,
        yj = newI,
        axis = 1,
        indices = 0 until newI step 2,
    )
    Backend.copyInto(
        x = other.value,
        y = result,
        yi = size,
        yj = newI,
        axis = 1,
        indices = 1 until newI step 2,
    )
    return Batch.d1(size, newI, result)
}
