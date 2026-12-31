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

class BroadcastD1ToD3Test {
    internal fun target(axis1: Int, axis2: Int) = BroadcastD1ToD3(inputI = 2, axis1 = axis1, size1 = 3, axis2 = axis2, size2 = 4)
    val input
        get() = Batch.of(
            IOType.d1(1f, 2f),
            IOType.d1(3f, 4f),
        )

    @Test
    fun `出力サイズ=追加した軸にsize、残った軸に入力の長さが入る`() {
        assertEquals(expected = listOf(3, 4, 2), actual = target(axis1 = 0, axis2 = 1).outputShape)
        assertEquals(expected = listOf(3, 2, 4), actual = target(axis1 = 0, axis2 = 2).outputShape)
        assertEquals(expected = listOf(2, 3, 4), actual = target(axis1 = 1, axis2 = 2).outputShape)
    }

    @Test
    fun `expect axis1=0 axis2=1=入力はk方向に残る`() = networkScopeTestRule {
        val actual = with(target(axis1 = 0, axis2 = 1)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(1f, 2f), actual = actual[0][0][0])
        assertContentEquals(expected = IOType.d1(1f, 2f), actual = actual[0][2][3])
        assertContentEquals(expected = IOType.d1(3f, 4f), actual = actual[1][1][2])
    }

    @Test
    fun `expect axis1=0 axis2=2=入力はj方向に残る`() = networkScopeTestRule {
        val actual = with(target(axis1 = 0, axis2 = 2)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(1f, 1f, 1f, 1f), actual = actual[0][0][0])
        assertContentEquals(expected = IOType.d1(2f, 2f, 2f, 2f), actual = actual[0][0][1])
        assertContentEquals(expected = IOType.d1(2f, 2f, 2f, 2f), actual = actual[0][2][1])
    }

    @Test
    fun `expect axis1=1 axis2=2=入力はi方向に残る`() = networkScopeTestRule {
        val actual = with(target(axis1 = 1, axis2 = 2)) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D3>

        assertContentEquals(expected = IOType.d1(1f, 1f, 1f, 1f), actual = actual[0][0][0])
        assertContentEquals(expected = IOType.d1(2f, 2f, 2f, 2f), actual = actual[0][1][2])
        assertContentEquals(expected = IOType.d1(3f, 3f, 3f, 3f), actual = actual[1][0][0])
    }

    @Test
    fun `train=広げた2方向に勾配を合計する`() = networkScopeTestRule {
        for ((a1, a2) in listOf(0 to 1, 0 to 2, 1 to 2)) {
            val actual = with(target(axis1 = a1, axis2 = a2)) {
                _train(input = input, env = GraphEnv(), calcDelta = { it })
            } as Batch<IOType.D1>

            assertContentEquals(expected = IOType.d1(12f, 24f), actual = actual[0])
            assertContentEquals(expected = IOType.d1(36f, 48f), actual = actual[1])
        }
    }

    @Test
    fun `axisとsizeが不正な場合は例外を投げる`() {
        assertFails { target(axis1 = 1, axis2 = 0) }
        assertFails { target(axis1 = 0, axis2 = 0) }
        assertFails { target(axis1 = 0, axis2 = 3) }
        assertFails { BroadcastD1ToD3(inputI = 2, axis1 = 0, size1 = 0, axis2 = 1, size2 = 4) }
    }
}
