package com.wsr.knist.iotype.batch

import com.wsr.knist.base.data.DataBuffer
import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.elementwise.operation.times.times
import com.wsr.knist.iotype.core.D1
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.scope.annotation.ScopeOp
import kotlin.jvm.JvmName

@PublishedApi
internal inline fun Batch.Companion.d1Impl(size: Int, i: Int, init: (b: Int, i: Int) -> Float = { _, _ -> 0f }): Batch<IOType.D1.Global> {
    val value = FloatArray(size * i)

    @Suppress("LocalVariableName")
    repeat(size) { _b ->
        repeat(i) { _i ->
            value[_b * i + _i] = init(_b, _i)
        }
    }

    return Batch.d1Impl(size = size, i = i, value = value)
}

@PublishedApi
internal inline fun Batch.Companion.d1Impl(size: Int, shape: List<Int>, init: (b: Int, i: Int) -> Float = { _, _ -> 0f }): Batch<IOType.D1.Global> = d1Impl(size, shape[0], init)

@PublishedApi
internal fun Batch.Companion.d1Impl(size: Int, i: Int, value: FloatArray): Batch<IOType.D1.Global> = Batch(value = DataBuffer.create(value), size = size, shape = listOf(i))

@PublishedApi
internal fun Batch.Companion.d1Impl(size: Int, i: Int, value: DataBuffer): Batch<IOType.D1.Global> = Batch(value = value, size = size, shape = listOf(i))

@PublishedApi
internal fun Batch.Companion.d1Impl(size: Int, shape: List<Int>, value: DataBuffer): Batch<IOType.D1.Global> = Batch(value = value, size = size, shape = shape)

val Batch<IOType.D1>.i get() = shape[0]

@JvmName("batchD1sGet")
@ScopeOp
operator fun Batch<IOType.D1>.get(i: Int): IOType.D1 {
    val index = i * step
    val result = Backend.slice(x = value, indices = index until index + step)
    return IOType.D1(result)
}

@ScopeOp
operator fun Batch<IOType.D1>.unaryMinus(): Batch<IOType.D1> = -1f * this
