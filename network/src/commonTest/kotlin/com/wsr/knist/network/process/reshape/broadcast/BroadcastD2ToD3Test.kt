@file:Suppress("NonAsciiCharacters", "UNCHECKED_CAST")

package com.wsr.knist.network.process.reshape.broadcast

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d1
import com.wsr.knist.iotype.core.d2
import com.wsr.knist.iotype.core.get
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.assertContentEquals
import com.wsr.knist.network.networkScopeTestRule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class BroadcastD2ToD3Test {
    internal fun target(axis: Int, size: Int = 2) = BroadcastD2ToD3(inputI = 2, inputJ = 2, axis = axis, size = size)
    val input
        get() = Batch.of(
            IOType.d2(
                IOType.d1(1f, 2f),
                IOType.d1(3f, 4f),
            ),
        )

    @Test
    fun `出力サイズ=追加した軸の位置にsizeが入る`() {
        assertEquals(expected = listOf(5, 2, 2), actual = target(axis = 0, size = 5).outputShape)
        assertEquals(expected = listOf(2, 5, 2), actual = target(axis = 1, size = 5).outputShape)
        assertEquals(expected = listOf(2, 2, 5), actual = target(axis = 2, size = 5).outputShape)
    }

    @Test
    fun `expect axis=0=先頭に軸を追加`() = networkScopeTestRule {
        val actual = with(target(axis = 0)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D3>

        for (s in 0..1) {
            assertContentEquals(expected = IOType.d1(1f, 2f), actual = actual[0][s][0])
            assertContentEquals(expected = IOType.d1(3f, 4f), actual = actual[0][s][1])
        }
    }

    @Test
    fun `expect axis=1=中間に軸を追加`() = networkScopeTestRule {
        val actual = with(target(axis = 1)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D3>

        for (s in 0..1) {
            assertContentEquals(expected = IOType.d1(1f, 2f), actual = actual[0][0][s])
            assertContentEquals(expected = IOType.d1(3f, 4f), actual = actual[0][1][s])
        }
    }

    @Test
    fun `expect axis=2=末尾に軸を追加`() = networkScopeTestRule {
        val actual = with(target(axis = 2)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(1f, 1f), actual = actual[0][0][0])
        assertContentEquals(expected = IOType.d1(2f, 2f), actual = actual[0][0][1])
        assertContentEquals(expected = IOType.d1(3f, 3f), actual = actual[0][1][0])
        assertContentEquals(expected = IOType.d1(4f, 4f), actual = actual[0][1][1])
    }

    @Test
    fun `train axis=1=並べた方向に勾配を合計する`() = networkScopeTestRule {
        val actual = with(target(axis = 1)) {
            _train(input = input, env = GraphEnv(), calcDelta = { it })
        } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(2f, 4f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(6f, 8f), actual = actual[0][1])
    }

    @Test
    fun `axisとsizeが不正な場合は例外を投げる`() {
        assertFails { target(axis = 3) }
        assertFails { target(axis = 0, size = 0) }
    }
}
