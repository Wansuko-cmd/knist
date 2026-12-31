@file:Suppress("NonAsciiCharacters", "UNCHECKED_CAST")

package com.wsr.knist.network.process.reshape.average

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d1
import com.wsr.knist.iotype.core.d2
import com.wsr.knist.iotype.core.get
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.GraphId
import com.wsr.knist.network.assertContentEquals
import com.wsr.knist.network.networkScopeTestRule
import com.wsr.knist.network.process.reshape.ReshapeBias
import kotlin.test.Test

class AverageD2ToD1Test {
    internal fun target(axis: Int, biases: List<ReshapeBias.D2> = emptyList()) = AverageD2ToD1(inputI = 2, inputJ = 3, axis = axis, biases = biases)
    val input
        get() = Batch.of(
            IOType.d2(
                IOType.d1(1f, 2f, 3f),
                IOType.d1(4f, 5f, 6f),
            ),
            IOType.d2(
                IOType.d1(7f, 8f, 9f),
                IOType.d1(10f, 11f, 12f),
            ),
        )

    @Test
    fun `expect axis=1=行方向に平均`() = networkScopeTestRule {
        val actual = with(target(axis = 1)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D1>

        assertContentEquals(expected = IOType.d1(2f, 5f), actual = actual[0])
        assertContentEquals(expected = IOType.d1(8f, 11f), actual = actual[1])
    }

    @Test
    fun `expect axis=0=列方向に平均`() = networkScopeTestRule {
        val actual = with(target(axis = 0)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D1>

        assertContentEquals(expected = IOType.d1(2.5f, 3.5f, 4.5f), actual = actual[0])
        assertContentEquals(expected = IOType.d1(8.5f, 9.5f, 10.5f), actual = actual[1])
    }

    @Test
    fun `train axis=1=行方向へ勾配を伝播`() = networkScopeTestRule {
        val actual = with(target(axis = 1)) {
            _train(input = input, env = GraphEnv(), calcDelta = { it })
        } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(0.6667f, 0.6667f, 0.6667f), actual = actual[0][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(1.6667f, 1.6667f, 1.6667f), actual = actual[0][1], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(2.6667f, 2.6667f, 2.6667f), actual = actual[1][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(3.6667f, 3.6667f, 3.6667f), actual = actual[1][1], absoluteTolerance = 1e-4f)
    }

    @Test
    fun `train axis=0=列方向へ勾配を伝播`() = networkScopeTestRule {
        val actual = with(target(axis = 0)) {
            _train(input = input, env = GraphEnv(), calcDelta = { it })
        } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(1.25f, 1.75f, 2.25f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(1.25f, 1.75f, 2.25f), actual = actual[0][1])
        assertContentEquals(expected = IOType.d1(4.25f, 4.75f, 5.25f), actual = actual[1][0])
        assertContentEquals(expected = IOType.d1(4.25f, 4.75f, 5.25f), actual = actual[1][1])
    }

    // 1つ目のサンプルは2行目がPAD(0)、2つ目は全て有効
    private fun maskedEnv(nodeId: GraphId, first: IOType.D2, second: IOType.D2) = GraphEnv().also {
        it[nodeId] = Batch.of(first, second)
    }

    private val validRow get() = IOType.d1(1f, 1f, 1f)
    private val padRow get() = IOType.d1(0f, 0f, 0f)

    @Test
    fun `expect mask=有効な要素だけで平均する`() = networkScopeTestRule {
        val nodeId = GraphId()
        val target = target(axis = 0, biases = listOf(ReshapeBias.D2.Mask(nodeId = nodeId, value = 0f)))
        val env = maskedEnv(nodeId, IOType.d2(validRow, padRow), IOType.d2(validRow, validRow))

        val actual = with(target) { _expect(input = input, env = env) } as Batch<IOType.D1>

        assertContentEquals(expected = IOType.d1(1f, 2f, 3f), actual = actual[0])
        assertContentEquals(expected = IOType.d1(8.5f, 9.5f, 10.5f), actual = actual[1])
    }

    @Test
    fun `expect mask=有効な要素がない場合は0を返す`() = networkScopeTestRule {
        val nodeId = GraphId()
        val target = target(axis = 0, biases = listOf(ReshapeBias.D2.Mask(nodeId = nodeId, value = 0f)))
        val env = maskedEnv(nodeId, IOType.d2(padRow, padRow), IOType.d2(validRow, validRow))

        val actual = with(target) { _expect(input = input, env = env) } as Batch<IOType.D1>

        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[0])
        assertContentEquals(expected = IOType.d1(8.5f, 9.5f, 10.5f), actual = actual[1])
    }

    @Test
    fun `train mask=有効な要素にだけ有効数で割った勾配を伝播`() = networkScopeTestRule {
        val nodeId = GraphId()
        val target = target(axis = 0, biases = listOf(ReshapeBias.D2.Mask(nodeId = nodeId, value = 0f)))
        val env = maskedEnv(nodeId, IOType.d2(validRow, padRow), IOType.d2(validRow, validRow))

        val actual = with(target) {
            _train(input = input, env = env, calcDelta = { it })
        } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(1f, 2f, 3f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[0][1])
        assertContentEquals(expected = IOType.d1(4.25f, 4.75f, 5.25f), actual = actual[1][0])
        assertContentEquals(expected = IOType.d1(4.25f, 4.75f, 5.25f), actual = actual[1][1])
    }

    @Test
    fun `train mask=有効な要素がない場合は勾配も0でNaNにならない`() = networkScopeTestRule {
        val nodeId = GraphId()
        val target = target(axis = 0, biases = listOf(ReshapeBias.D2.Mask(nodeId = nodeId, value = 0f)))
        val env = maskedEnv(nodeId, IOType.d2(padRow, padRow), IOType.d2(validRow, validRow))

        val actual = with(target) {
            _train(input = input, env = env, calcDelta = { it })
        } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[0][1])
    }
}
