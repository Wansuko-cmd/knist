@file:Suppress("NonAsciiCharacters", "UNCHECKED_CAST")

package com.wsr.knist.network.process.compute.activation.softmax

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d3
import com.wsr.knist.iotype.core.get
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.assertContentEquals
import com.wsr.knist.network.networkScopeTestRule
import kotlin.test.Test

class SoftmaxAxisD3Test {
    val target0 get() = SoftmaxAxisD3(inputI = 2, inputJ = 2, inputK = 2, axis = 0)
    val target1 get() = SoftmaxAxisD3(inputI = 2, inputJ = 2, inputK = 2, axis = 1)
    val target2 get() = SoftmaxAxisD3(inputI = 2, inputJ = 2, inputK = 2, axis = 2)

    val input
        get() = Batch.of(
            IOType.d3(2, 2, 2) { i, j, k -> floatArrayOf(1f, 2f, -1f, 0.5f, 0f, -0.5f, 1.5f, 2f)[i * 4 + j * 2 + k] },
        )

    @Test
    fun `Axis0_expect=axis0で正規化`() = networkScopeTestRule {
        val actual = with(target0) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(0.7311f, 0.9241f), actual = actual[0][0][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.0759f, 0.1824f), actual = actual[0][0][1], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.2689f, 0.0759f), actual = actual[0][1][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.9241f, 0.8176f), actual = actual[0][1][1], absoluteTolerance = 1e-4f)
    }

    @Test
    fun `Axis0_train=axis0でのvjpを返す`() = networkScopeTestRule {
        val actual = with(target0) {
            _train(input = input, env = GraphEnv(), calcDelta = { it })
        } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(0.0909f, 0.0595f), actual = actual[0][0][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(-0.0595f, -0.0947f), actual = actual[0][0][1], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(-0.0909f, -0.0595f), actual = actual[0][1][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.0595f, 0.0947f), actual = actual[0][1][1], absoluteTolerance = 1e-4f)
    }

    @Test
    fun `Axis1_expect=axis1で正規化`() = networkScopeTestRule {
        val actual = with(target1) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(0.8808f, 0.8176f), actual = actual[0][0][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.1192f, 0.1824f), actual = actual[0][0][1], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.1824f, 0.0759f), actual = actual[0][1][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.8176f, 0.9241f), actual = actual[0][1][1], absoluteTolerance = 1e-4f)
    }

    @Test
    fun `Axis1_train=axis1でのvjpを返す`() = networkScopeTestRule {
        val actual = with(target1) {
            _train(input = input, env = GraphEnv(), calcDelta = { it })
        } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(0.0800f, 0.0947f), actual = actual[0][0][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(-0.0800f, -0.0947f), actual = actual[0][0][1], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(-0.0947f, -0.0595f), actual = actual[0][1][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.0947f, 0.0595f), actual = actual[0][1][1], absoluteTolerance = 1e-4f)
    }

    @Test
    fun `Axis2_expect=axis2で正規化`() = networkScopeTestRule {
        val actual = with(target2) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(0.2689f, 0.7311f), actual = actual[0][0][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.1824f, 0.8176f), actual = actual[0][0][1], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.6225f, 0.3775f), actual = actual[0][1][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.3775f, 0.6225f), actual = actual[0][1][1], absoluteTolerance = 1e-4f)
    }

    @Test
    fun `Axis2_train=axis2でのvjpを返す`() = networkScopeTestRule {
        val actual = with(target2) {
            _train(input = input, env = GraphEnv(), calcDelta = { it })
        } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(-0.0909f, 0.0909f), actual = actual[0][0][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(-0.0947f, 0.0947f), actual = actual[0][0][1], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(0.0576f, -0.0576f), actual = actual[0][1][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(-0.0576f, 0.0576f), actual = actual[0][1][1], absoluteTolerance = 1e-4f)
    }
}
