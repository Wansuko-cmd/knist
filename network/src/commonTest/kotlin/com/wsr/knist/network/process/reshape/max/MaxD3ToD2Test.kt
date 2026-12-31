@file:Suppress("NonAsciiCharacters", "UNCHECKED_CAST")

package com.wsr.knist.network.process.reshape.max

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d1
import com.wsr.knist.iotype.core.d2
import com.wsr.knist.iotype.core.d3
import com.wsr.knist.iotype.core.get
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.GraphId
import com.wsr.knist.network.assertContentEquals
import com.wsr.knist.network.networkScopeTestRule
import com.wsr.knist.network.process.reshape.ReshapeBias
import kotlin.test.Test
import kotlin.test.assertFails

class MaxD3ToD2Test {
    private val nodeId = GraphId()

    // 同値の最大値と、全て負の値を含む
    private val input
        get() = Batch.of(
            IOType.d3(IOType.d2(IOType.d1(1f, 9f, 3f), IOType.d1(4f, 5f, 6f)), IOType.d2(IOType.d1(7f, 9f, 2f), IOType.d1(8f, 0f, 6f))),
            IOType.d3(IOType.d2(IOType.d1(-1f, -2f, -3f), IOType.d1(-4f, -5f, -6f)), IOType.d2(IOType.d1(-7f, -8f, -9f), IOType.d1(-10f, -11f, -12f))),
        )

    // 1つ目は一部がPAD(0)、2つ目は全てPAD(0)
    private val maskEnv
        get() = GraphEnv().also {
            it[nodeId] = Batch.of(
                IOType.d3(IOType.d2(IOType.d1(1f, 0f, 1f), IOType.d1(1f, 1f, 1f)), IOType.d2(IOType.d1(0f, 0f, 0f), IOType.d1(0f, 1f, 1f))),
                IOType.d3(IOType.d2(IOType.d1(0f, 0f, 0f), IOType.d1(0f, 0f, 0f)), IOType.d2(IOType.d1(0f, 0f, 0f), IOType.d1(0f, 0f, 0f))),
            )
        }

    private val mask get() = listOf(ReshapeBias.D3.Mask(nodeId = nodeId, value = 0f))

    private fun target(axis: Int, biases: List<ReshapeBias.D3> = emptyList()) = MaxD3ToD2(inputI = 2, inputJ = 2, inputK = 3, axis = axis, biases = biases)

    @Test
    fun `expect axis=0=最大値の位置にだけ伝播し同値は等分`() = networkScopeTestRule {
        val actual = with(target(axis = 0)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(7f, 9f, 3f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(8f, 5f, 6f), actual = actual[0][1])
        assertContentEquals(expected = IOType.d1(-1f, -2f, -3f), actual = actual[1][0])
        assertContentEquals(expected = IOType.d1(-4f, -5f, -6f), actual = actual[1][1])
    }

    @Test
    fun `train axis=0=最大値の位置にだけ伝播し同値は等分`() = networkScopeTestRule {
        val actual = with(target(axis = 0)) {
            _train(input = input, env = GraphEnv(), calcDelta = { (it as Batch<IOType.D2>) + 1f })
        } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(0f, 5f, 4f), actual = actual[0][0][0])
        assertContentEquals(expected = IOType.d1(0f, 6f, 3.5f), actual = actual[0][0][1])
        assertContentEquals(expected = IOType.d1(8f, 5f, 0f), actual = actual[0][1][0])
        assertContentEquals(expected = IOType.d1(9f, 0f, 3.5f), actual = actual[0][1][1])
        assertContentEquals(expected = IOType.d1(0f, -1f, -2f), actual = actual[1][0][0])
        assertContentEquals(expected = IOType.d1(-3f, -4f, -5f), actual = actual[1][0][1])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[1][1][0])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[1][1][1])
    }

    @Test
    fun `expect axis=1=最大値の位置にだけ伝播`() = networkScopeTestRule {
        val actual = with(target(axis = 1)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(4f, 9f, 6f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(8f, 9f, 6f), actual = actual[0][1])
        assertContentEquals(expected = IOType.d1(-1f, -2f, -3f), actual = actual[1][0])
        assertContentEquals(expected = IOType.d1(-7f, -8f, -9f), actual = actual[1][1])
    }

    @Test
    fun `train axis=1=最大値の位置にだけ伝播`() = networkScopeTestRule {
        val actual = with(target(axis = 1)) {
            _train(input = input, env = GraphEnv(), calcDelta = { (it as Batch<IOType.D2>) + 1f })
        } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(0f, 10f, 0f), actual = actual[0][0][0])
        assertContentEquals(expected = IOType.d1(5f, 0f, 7f), actual = actual[0][0][1])
        assertContentEquals(expected = IOType.d1(0f, 10f, 0f), actual = actual[0][1][0])
        assertContentEquals(expected = IOType.d1(9f, 0f, 7f), actual = actual[0][1][1])
        assertContentEquals(expected = IOType.d1(0f, -1f, -2f), actual = actual[1][0][0])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[1][0][1])
        assertContentEquals(expected = IOType.d1(-6f, -7f, -8f), actual = actual[1][1][0])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[1][1][1])
    }

    @Test
    fun `expect axis=2=最大値の位置にだけ伝播`() = networkScopeTestRule {
        val actual = with(target(axis = 2)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(9f, 6f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(9f, 8f), actual = actual[0][1])
        assertContentEquals(expected = IOType.d1(-1f, -4f), actual = actual[1][0])
        assertContentEquals(expected = IOType.d1(-7f, -10f), actual = actual[1][1])
    }

    @Test
    fun `train axis=2=最大値の位置にだけ伝播`() = networkScopeTestRule {
        val actual = with(target(axis = 2)) {
            _train(input = input, env = GraphEnv(), calcDelta = { (it as Batch<IOType.D2>) + 1f })
        } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(0f, 10f, 0f), actual = actual[0][0][0])
        assertContentEquals(expected = IOType.d1(0f, 0f, 7f), actual = actual[0][0][1])
        assertContentEquals(expected = IOType.d1(0f, 10f, 0f), actual = actual[0][1][0])
        assertContentEquals(expected = IOType.d1(9f, 0f, 0f), actual = actual[0][1][1])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[1][0][0])
        assertContentEquals(expected = IOType.d1(-3f, 0f, 0f), actual = actual[1][0][1])
        assertContentEquals(expected = IOType.d1(-6f, 0f, 0f), actual = actual[1][1][0])
        assertContentEquals(expected = IOType.d1(-9f, 0f, 0f), actual = actual[1][1][1])
    }

    @Test
    fun `expect mask=無効な要素を除外し全て無効なら0`() = networkScopeTestRule {
        val actual = with(target(axis = 2, biases = mask)) { _expect(input = input, env = maskEnv) } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(3f, 6f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(0f, 6f), actual = actual[0][1])
        assertContentEquals(expected = IOType.d1(0f, 0f), actual = actual[1][0])
        assertContentEquals(expected = IOType.d1(0f, 0f), actual = actual[1][1])
    }

    @Test
    fun `train mask=無効な要素を除外し全て無効なら0`() = networkScopeTestRule {
        val actual = with(target(axis = 2, biases = mask)) {
            _train(input = input, env = maskEnv, calcDelta = { (it as Batch<IOType.D2>) + 1f })
        } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(0f, 0f, 4f), actual = actual[0][0][0])
        assertContentEquals(expected = IOType.d1(0f, 0f, 7f), actual = actual[0][0][1])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[0][1][0])
        assertContentEquals(expected = IOType.d1(0f, 0f, 7f), actual = actual[0][1][1])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[1][0][0])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[1][0][1])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[1][1][0])
        assertContentEquals(expected = IOType.d1(0f, 0f, 0f), actual = actual[1][1][1])
    }

    @Test
    fun `軸が不正な場合は例外を投げる`() = networkScopeTestRule {
        assertFails { target(axis = -1) }
        assertFails { target(axis = 3) }
    }
}
