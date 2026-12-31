@file:Suppress("NonAsciiCharacters")

package com.wsr.knist.iotype.core.elementwise.compare

import com.wsr.knist.iotype.assertContentEquals
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d1
import com.wsr.knist.iotype.core.d3
import com.wsr.knist.iotype.core.d4
import com.wsr.knist.iotype.core.elementwise.compare.eq
import com.wsr.knist.iotype.core.elementwise.compare.gt
import com.wsr.knist.iotype.core.elementwise.compare.lt
import com.wsr.knist.iotype.ioTypeTestRule
import kotlin.test.Test

class CompareTest {
    @Test
    fun `equals=入力のFloat値と等価かどうか`() = ioTypeTestRule {
        val d1 = IOType.d1(listOf(1f, 2f, 3f))
        val actual = d1 eq 2f
        assertContentEquals(
            expected = IOType.d1(listOf(0f, 1f, 0f)),
            actual = actual,
        )
    }

    @Test
    fun `equals=入力のD1と等価かどうか`() = ioTypeTestRule {
        val d1a = IOType.d1(listOf(1f, 2f, 3f))
        val d1b = IOType.d1(listOf(1f, 0f, 3f))
        val actual = d1a eq d1b
        assertContentEquals(
            expected = IOType.d1(listOf(1f, 0f, 1f)),
            actual = actual,
        )
    }

    @Test
    fun `greaterThan=入力のFloat値より大きいかどうか`() = ioTypeTestRule {
        val d1 = IOType.d1(listOf(1f, 2f, 3f))
        val actual = d1 gt 2f
        assertContentEquals(
            expected = IOType.d1(listOf(0f, 0f, 1f)),
            actual = actual,
        )
    }

    @Test
    fun `greaterThan=入力のD1より大きいかどうか`() = ioTypeTestRule {
        val d1a = IOType.d1(listOf(1f, 2f, 3f))
        val d1b = IOType.d1(listOf(2f, 2f, 2f))
        val actual = d1a gt d1b
        assertContentEquals(
            expected = IOType.d1(listOf(0f, 0f, 1f)),
            actual = actual,
        )
    }

    @Test
    fun `lessThan=入力のFloat値より小さいかどうか`() = ioTypeTestRule {
        val d1 = IOType.d1(listOf(1f, 2f, 3f))
        val actual = d1 lt 2f
        assertContentEquals(
            expected = IOType.d1(listOf(1f, 0f, 0f)),
            actual = actual,
        )
    }

    @Test
    fun `lessThan=入力のD1より小さいかどうか`() = ioTypeTestRule {
        val d1a = IOType.d1(listOf(1f, 2f, 3f))
        val d1b = IOType.d1(listOf(2f, 2f, 2f))
        val actual = d1a lt d1b
        assertContentEquals(
            expected = IOType.d1(listOf(1f, 0f, 0f)),
            actual = actual,
        )
    }

    @Test
    fun `greaterThan=D3を入力のFloat値より大きいかどうか`() = ioTypeTestRule {
        val x = IOType.d3(1, 2, 2) { _, j, k -> (j * 2 + k + 1).toFloat() }
        val actual = x gt 2f
        assertContentEquals(
            expected = IOType.d3(listOf(1, 2, 2), listOf(0f, 0f, 1f, 1f)),
            actual = actual,
        )
    }

    @Test
    fun `greaterThan=D3を入力のD3より大きいかどうか`() = ioTypeTestRule {
        val x = IOType.d3(1, 2, 2) { _, j, k -> (j * 2 + k + 1).toFloat() }
        val actual = x gt IOType.d3(1, 2, 2) { _, _, _ -> 2f }
        assertContentEquals(
            expected = IOType.d3(listOf(1, 2, 2), listOf(0f, 0f, 1f, 1f)),
            actual = actual,
        )
    }

    @Test
    fun `lessThan=D3を入力のFloat値より小さいかどうか`() = ioTypeTestRule {
        val x = IOType.d3(1, 2, 2) { _, j, k -> (j * 2 + k + 1).toFloat() }
        val actual = x lt 2f
        assertContentEquals(
            expected = IOType.d3(listOf(1, 2, 2), listOf(1f, 0f, 0f, 0f)),
            actual = actual,
        )
    }

    @Test
    fun `lessThan=D3を入力のD3より小さいかどうか`() = ioTypeTestRule {
        val x = IOType.d3(1, 2, 2) { _, j, k -> (j * 2 + k + 1).toFloat() }
        val actual = x lt IOType.d3(1, 2, 2) { _, _, _ -> 2f }
        assertContentEquals(
            expected = IOType.d3(listOf(1, 2, 2), listOf(1f, 0f, 0f, 0f)),
            actual = actual,
        )
    }

    @Test
    fun `greaterThan=D4を入力のFloat値より大きいかどうか`() = ioTypeTestRule {
        val x = IOType.d4(1, 2, 1, 2) { _, j, _, l -> (j * 2 + l + 1).toFloat() }
        val actual = x gt 2f
        assertContentEquals(
            expected = IOType.d4(listOf(1, 2, 1, 2), listOf(0f, 0f, 1f, 1f)),
            actual = actual,
        )
    }

    @Test
    fun `greaterThan=D4を入力のD4より大きいかどうか`() = ioTypeTestRule {
        val x = IOType.d4(1, 2, 1, 2) { _, j, _, l -> (j * 2 + l + 1).toFloat() }
        val actual = x gt IOType.d4(1, 2, 1, 2) { _, _, _, _ -> 2f }
        assertContentEquals(
            expected = IOType.d4(listOf(1, 2, 1, 2), listOf(0f, 0f, 1f, 1f)),
            actual = actual,
        )
    }

    @Test
    fun `lessThan=D4を入力のFloat値より小さいかどうか`() = ioTypeTestRule {
        val x = IOType.d4(1, 2, 1, 2) { _, j, _, l -> (j * 2 + l + 1).toFloat() }
        val actual = x lt 2f
        assertContentEquals(
            expected = IOType.d4(listOf(1, 2, 1, 2), listOf(1f, 0f, 0f, 0f)),
            actual = actual,
        )
    }

    @Test
    fun `lessThan=D4を入力のD4より小さいかどうか`() = ioTypeTestRule {
        val x = IOType.d4(1, 2, 1, 2) { _, j, _, l -> (j * 2 + l + 1).toFloat() }
        val actual = x lt IOType.d4(1, 2, 1, 2) { _, _, _, _ -> 2f }
        assertContentEquals(
            expected = IOType.d4(listOf(1, 2, 1, 2), listOf(1f, 0f, 0f, 0f)),
            actual = actual,
        )
    }
}
