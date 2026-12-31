@file:Suppress("NonAsciiCharacters", "UNCHECKED_CAST")

package com.wsr.knist.network.process.reshape.broadcast

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d1
import com.wsr.knist.iotype.core.get
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.assertContentEquals
import com.wsr.knist.network.networkScopeTestRule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class BroadcastD1ToD2Test {
    internal fun target(axis: Int, size: Int = 2) = BroadcastD1ToD2(inputI = 3, axis = axis, size = size)
    val input
        get() = Batch.of(
            IOType.d1(1f, 2f, 3f),
            IOType.d1(4f, 5f, 6f),
        )

    @Test
    fun `出力サイズ axis=0=先頭に軸を追加`() {
        val target = target(axis = 0, size = 2)

        assertEquals(expected = listOf(2, 3), actual = target.outputShape)
    }

    @Test
    fun `出力サイズ axis=1=末尾に軸を追加`() {
        val target = target(axis = 1, size = 2)

        assertEquals(expected = listOf(3, 2), actual = target.outputShape)
    }

    @Test
    fun `expect axis=0=行方向に同じ値を並べる`() = networkScopeTestRule {
        val actual = with(target(axis = 0)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(1f, 2f, 3f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(1f, 2f, 3f), actual = actual[0][1])
        assertContentEquals(expected = IOType.d1(4f, 5f, 6f), actual = actual[1][0])
        assertContentEquals(expected = IOType.d1(4f, 5f, 6f), actual = actual[1][1])
    }

    @Test
    fun `expect axis=1=列方向に同じ値を並べる`() = networkScopeTestRule {
        val actual = with(target(axis = 1)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(1f, 1f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(2f, 2f), actual = actual[0][1])
        assertContentEquals(expected = IOType.d1(3f, 3f), actual = actual[0][2])
        assertContentEquals(expected = IOType.d1(4f, 4f), actual = actual[1][0])
    }

    @Test
    fun `train axis=0=並べた方向に勾配を合計する`() = networkScopeTestRule {
        val actual = with(target(axis = 0)) {
            _train(input = input, env = GraphEnv(), calcDelta = { it })
        } as Batch<IOType.D1>

        assertContentEquals(expected = IOType.d1(2f, 4f, 6f), actual = actual[0])
        assertContentEquals(expected = IOType.d1(8f, 10f, 12f), actual = actual[1])
    }

    @Test
    fun `train axis=1=並べた方向に勾配を合計する`() = networkScopeTestRule {
        val actual = with(target(axis = 1, size = 3)) {
            _train(input = input, env = GraphEnv(), calcDelta = { it })
        } as Batch<IOType.D1>

        assertContentEquals(expected = IOType.d1(3f, 6f, 9f), actual = actual[0])
    }

    @Test
    fun `axisとsizeが不正な場合は例外を投げる`() {
        assertFails { target(axis = 2) }
        assertFails { target(axis = 0, size = 0) }
    }
}
