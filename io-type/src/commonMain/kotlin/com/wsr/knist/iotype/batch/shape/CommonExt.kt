package com.wsr.knist.iotype.batch.shape

import com.wsr.knist.base.data.DataBuffer
import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType

fun <T : IOType> List<T>.toBatch(): Batch<T> {
    val shape = first().shape
    val step = shape.reduce { acc, i -> acc * i }
    val batchValue = DataBuffer.create(size * step)
    forEachIndexed { index, item ->
        val start = index * step
        Backend.copyInto(item.value, batchValue, start until start + item.value.size)
    }
    return Batch(
        value = batchValue,
        size = size,
        shape = shape,
    )
}
