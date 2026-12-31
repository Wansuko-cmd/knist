package com.wsr.knist.iotype.batch

import com.wsr.knist.base.data.DataBuffer
import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.elementwise.operation.times.times
import com.wsr.knist.iotype.core.D2
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d2
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@PublishedApi
internal inline fun Batch.Companion.d2Impl(size: Int, i: Int, j: Int, init: (b: Int, i: Int, j: Int) -> Float = { _, _, _ -> 0f }): Batch<IOType.D2.Global> {
    val value = FloatArray(size * i * j)

    @Suppress("LocalVariableName")
    repeat(size) { _b ->
        repeat(i) { _i ->
            repeat(j) { _j ->
                value[(_b * i + _i) * j + _j] = init(_b, _i, _j)
            }
        }
    }

    return Batch.d2Impl(size = size, i = i, j = j, value = value)
}

@PublishedApi
internal inline fun Batch.Companion.d2Impl(size: Int, shape: List<Int>, init: (b: Int, i: Int, j: Int) -> Float = { _, _, _ -> 0f }): Batch<IOType.D2.Global> = d2Impl(size, shape[0], shape[1], init)

@PublishedApi
internal fun Batch.Companion.d2Impl(size: Int, i: Int, j: Int, value: FloatArray): Batch<IOType.D2.Global> = Batch(value = DataBuffer.create(value), size = size, shape = listOf(i, j))

internal fun Batch.Companion.d2Impl(size: Int, i: Int, j: Int, value: DataBuffer): Batch<IOType.D2.Global> = Batch(value = value, size = size, shape = listOf(i, j))

internal fun Batch.Companion.d2Impl(size: Int, shape: List<Int>, value: DataBuffer): Batch<IOType.D2.Global> = Batch(value = value, size = size, shape = shape)

val Batch<IOType.D2>.i get() = shape[0]

val Batch<IOType.D2>.j get() = shape[1]

@JvmName("batchD2sGet")
@ScopeOp
operator fun Batch<IOType.D2>.get(i: Int): IOType.D2 {
    val index = i * step
    val result = Backend.slice(x = value, indices = index until index + step)
    return IOType.D2(shape = shape, value = result)
}

@ScopeOp
operator fun Batch<IOType.D2>.unaryMinus(): Batch<IOType.D2> = -1f * this
