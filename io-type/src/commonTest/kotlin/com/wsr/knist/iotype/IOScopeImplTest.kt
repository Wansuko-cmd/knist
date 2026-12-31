@file:Suppress("NonAsciiCharacters")

package com.wsr.knist.iotype

import com.wsr.knist.buffer.BufferScope
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d1
import com.wsr.knist.iotype.batch.d2
import com.wsr.knist.iotype.batch.d3
import com.wsr.knist.iotype.batch.elementwise.math.softmax
import com.wsr.knist.iotype.batch.elementwise.math.tanh
import com.wsr.knist.iotype.batch.linalg.matMul
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d1
import com.wsr.knist.iotype.core.d2
import com.wsr.knist.iotype.core.d3
import com.wsr.knist.iotype.core.d4
import com.wsr.knist.iotype.core.elementwise.math.softmax
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IOScopeImplTest {

    @Test
    fun `D1のsoftmax`() = ioTypeTestRule {
        val x = IOType.d1(2) { i -> i * 0.3f }
        assertScoped(expected = x.softmax()) { x.softmax() }
    }

    @Test
    fun `D2のsoftmax`() = ioTypeTestRule {
        val x = IOType.d2(2, 3) { i, j -> i * 0.3f - j * 0.2f }
        assertScoped(expected = x.softmax()) { x.softmax() }
    }

    @Test
    fun `D2のsoftmax_axis=0`() = ioTypeTestRule {
        val x = IOType.d2(2, 3) { i, j -> i * 0.3f - j * 0.2f }
        assertScoped(expected = x.softmax(axis = 0)) { x.softmax(axis = 0) }
    }

    @Test
    fun `D2のsoftmax_axis=1`() = ioTypeTestRule {
        val x = IOType.d2(2, 3) { i, j -> i * 0.3f - j * 0.2f }
        assertScoped(expected = x.softmax(axis = 1)) { x.softmax(axis = 1) }
    }

    @Test
    fun `D3のsoftmax`() = ioTypeTestRule {
        val x = IOType.d3(2, 3, 4) { i, j, k -> i * 0.3f - j * 0.2f + k * 0.1f }
        assertScoped(expected = x.softmax()) { x.softmax() }
    }

    @Test
    fun `D3のsoftmax_axis=0`() = ioTypeTestRule {
        val x = IOType.d3(2, 3, 4) { i, j, k -> i * 0.3f - j * 0.2f + k * 0.1f }
        assertScoped(expected = x.softmax(axis = 0)) { x.softmax(axis = 0) }
    }

    @Test
    fun `D3のsoftmax_axis=1`() = ioTypeTestRule {
        val x = IOType.d3(2, 3, 4) { i, j, k -> i * 0.3f - j * 0.2f + k * 0.1f }
        assertScoped(expected = x.softmax(axis = 1)) { x.softmax(axis = 1) }
    }

    @Test
    fun `D3のsoftmax_axis=2`() = ioTypeTestRule {
        val x = IOType.d3(2, 3, 4) { i, j, k -> i * 0.3f - j * 0.2f + k * 0.1f }
        assertScoped(expected = x.softmax(axis = 2)) { x.softmax(axis = 2) }
    }

    @Test
    fun `D4のsoftmax`() = ioTypeTestRule {
        val x = IOType.d4(2, 3, 4, 5) { i, j, k, l -> i * 0.3f - j * 0.2f + k * 0.1f - l * 0.05f }
        assertScoped(expected = x.softmax()) { x.softmax() }
    }

    @Test
    fun `D4のsoftmax_axis=0`() = ioTypeTestRule {
        val x = IOType.d4(2, 3, 4, 5) { i, j, k, l -> i * 0.3f - j * 0.2f + k * 0.1f - l * 0.05f }
        assertScoped(expected = x.softmax(axis = 0)) { x.softmax(axis = 0) }
    }

    @Test
    fun `D4のsoftmax_axis=1`() = ioTypeTestRule {
        val x = IOType.d4(2, 3, 4, 5) { i, j, k, l -> i * 0.3f - j * 0.2f + k * 0.1f - l * 0.05f }
        assertScoped(expected = x.softmax(axis = 1)) { x.softmax(axis = 1) }
    }

    @Test
    fun `D4のsoftmax_axis=2`() = ioTypeTestRule {
        val x = IOType.d4(2, 3, 4, 5) { i, j, k, l -> i * 0.3f - j * 0.2f + k * 0.1f - l * 0.05f }
        assertScoped(expected = x.softmax(axis = 2)) { x.softmax(axis = 2) }
    }

    @Test
    fun `D4のsoftmax_axis=3`() = ioTypeTestRule {
        val x = IOType.d4(2, 3, 4, 5) { i, j, k, l -> i * 0.3f - j * 0.2f + k * 0.1f - l * 0.05f }
        assertScoped(expected = x.softmax(axis = 3)) { x.softmax(axis = 3) }
    }

    @Test
    fun `BatchD1のsoftmax`() = ioTypeTestRule {
        val x = Batch.d1(2, 3) { b, i -> b * 0.5f + i * 0.3f }
        assertBatchScoped(expected = x.softmax()) { x.softmax() }
    }

    @Test
    fun `BatchD1のtanh`() = ioTypeTestRule {
        val x = Batch.d1(2, 3) { b, i -> b * 0.5f + i * 0.3f }
        assertBatchScoped(expected = x.tanh()) { x.tanh() }
    }

    @Test
    fun `BatchD2のsoftmax`() = ioTypeTestRule {
        val x = Batch.d2(2, 3, 4) { b, i, j -> b * 0.5f + i * 0.3f - j * 0.2f }
        assertBatchScoped(expected = x.softmax()) { x.softmax() }
    }

    @Test
    fun `BatchD2のsoftmax_axis=0`() = ioTypeTestRule {
        val x = Batch.d2(2, 3, 4) { b, i, j -> b * 0.5f + i * 0.3f - j * 0.2f }
        assertBatchScoped(expected = x.softmax(axis = 0)) { x.softmax(axis = 0) }
    }

    @Test
    fun `BatchD2のsoftmax_axis=1`() = ioTypeTestRule {
        val x = Batch.d2(2, 3, 4) { b, i, j -> b * 0.5f + i * 0.3f - j * 0.2f }
        assertBatchScoped(expected = x.softmax(axis = 1)) { x.softmax(axis = 1) }
    }

    @Test
    fun `BatchD2のtanh`() = ioTypeTestRule {
        val x = Batch.d2(2, 3, 4) { b, i, j -> b * 0.5f + i * 0.3f - j * 0.2f }
        assertBatchScoped(expected = x.tanh()) { x.tanh() }
    }

    @Test
    fun `BatchD3のsoftmax`() = ioTypeTestRule {
        val x = Batch.d3(2, 3, 4, 5) { b, i, j, k -> b * 0.5f + i * 0.3f - j * 0.2f + k * 0.1f }
        assertBatchScoped(expected = x.softmax()) { x.softmax() }
    }

    @Test
    fun `BatchD3のsoftmax_axis=0`() = ioTypeTestRule {
        val x = Batch.d3(2, 3, 4, 5) { b, i, j, k -> b * 0.5f + i * 0.3f - j * 0.2f + k * 0.1f }
        assertBatchScoped(expected = x.softmax(axis = 0)) { x.softmax(axis = 0) }
    }

    @Test
    fun `BatchD3のsoftmax_axis=1`() = ioTypeTestRule {
        val x = Batch.d3(2, 3, 4, 5) { b, i, j, k -> b * 0.5f + i * 0.3f - j * 0.2f + k * 0.1f }
        assertBatchScoped(expected = x.softmax(axis = 1)) { x.softmax(axis = 1) }
    }

    @Test
    fun `BatchD3のsoftmax_axis=2`() = ioTypeTestRule {
        val x = Batch.d3(2, 3, 4, 5) { b, i, j, k -> b * 0.5f + i * 0.3f - j * 0.2f + k * 0.1f }
        assertBatchScoped(expected = x.softmax(axis = 2)) { x.softmax(axis = 2) }
    }

    @Test
    fun `BatchD3のtanh`() = ioTypeTestRule {
        val x = Batch.d3(2, 3, 4, 5) { b, i, j, k -> b * 0.5f + i * 0.3f - j * 0.2f + k * 0.1f }
        assertBatchScoped(expected = x.tanh()) { x.tanh() }
    }

    @Test
    fun `BatchD2のmatMul_transA=false_transB=false`() = ioTypeTestRule {
        val x = Batch.d2(2, 3, 4) { b, i, j -> b * 0.5f + i * 0.3f - j * 0.2f }
        val y = IOType.d2(4, 5) { i, j -> i * 0.3f - j * 0.2f }
        // 転置しないので中間バッファは無い
        assertBatchScoped(expected = x.matMul(y, transA = false, transB = false), hasIntermediate = false) { x.matMul(y, transA = false, transB = false) }
    }

    @Test
    fun `BatchD2のmatMul_transA=false_transB=true`() = ioTypeTestRule {
        val x = Batch.d2(2, 3, 4) { b, i, j -> b * 0.5f + i * 0.3f - j * 0.2f }
        val y = IOType.d2(5, 4) { i, j -> i * 0.3f - j * 0.2f }
        // 転置しないので中間バッファは無い
        assertBatchScoped(expected = x.matMul(y, transA = false, transB = true), hasIntermediate = false) { x.matMul(y, transA = false, transB = true) }
    }

    @Test
    fun `BatchD2のmatMul_transA=true_transB=false`() = ioTypeTestRule {
        val x = Batch.d2(2, 3, 4) { b, i, j -> b * 0.5f + i * 0.3f - j * 0.2f }
        val y = IOType.d2(3, 5) { i, j -> i * 0.3f - j * 0.2f }
        assertBatchScoped(expected = x.matMul(y, transA = true, transB = false)) { x.matMul(y, transA = true, transB = false) }
    }

    @Test
    fun `BatchD2のmatMul_transA=true_transB=true`() = ioTypeTestRule {
        val x = Batch.d2(2, 3, 4) { b, i, j -> b * 0.5f + i * 0.3f - j * 0.2f }
        val y = IOType.d2(5, 3) { i, j -> i * 0.3f - j * 0.2f }
        assertBatchScoped(expected = x.matMul(y, transA = true, transB = true)) { x.matMul(y, transA = true, transB = true) }
    }

    private fun assertScoped(expected: IOType, block: IOScope.() -> IOType) {
        val bufferScope = BufferScope()
        val actual = IOScope(bufferScope).block()

        assertContentEquals(expected = expected, actual = actual)
        assertTrue(actual.value in bufferScope.buffers)
        assertTrue(bufferScope.buffers.size > 1)
    }

    private fun <T : IOType> assertBatchScoped(expected: Batch<T>, hasIntermediate: Boolean = true, block: IOScope.() -> Batch<T>) {
        val bufferScope = BufferScope()
        val actual = IOScope(bufferScope).block()

        assertEquals(expected.size, actual.size)
        assertEquals(expected.shape, actual.shape)
        assertContentEquals(
            expected = IOType.d1(expected.value.size) { expected.value[it] },
            actual = IOType.d1(actual.value.size) { actual.value[it] },
        )
        assertTrue(actual.value in bufferScope.buffers)
        assertEquals(hasIntermediate, bufferScope.buffers.size > 1)
    }
}
