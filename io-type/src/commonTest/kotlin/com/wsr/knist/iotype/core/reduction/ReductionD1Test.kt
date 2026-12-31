@file:Suppress("NonAsciiCharacters")

package com.wsr.knist.iotype.core.reduction

import com.wsr.knist.iotype.assertContentEquals
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d0
import com.wsr.knist.iotype.core.d1
import com.wsr.knist.iotype.core.reduction.average
import com.wsr.knist.iotype.core.reduction.max
import com.wsr.knist.iotype.core.reduction.maxIndex
import com.wsr.knist.iotype.core.reduction.min
import com.wsr.knist.iotype.core.reduction.sum
import com.wsr.knist.iotype.core.reduction.topK
import com.wsr.knist.iotype.core.reduction.topP
import com.wsr.knist.iotype.ioTypeTestRule
import kotlin.test.Test

class ReductionD1Test {
    @Test
    fun `1次元平均`() = ioTypeTestRule {
        val d1 = IOType.d1(listOf(1f, 2f, 3f, 4f))
        val actual = d1.average()
        assertContentEquals(
            expected = IOType.d0(2.5f),
            actual = actual,
        )
    }

    @Test
    fun `1次元内最大値`() = ioTypeTestRule {
        val d1 = IOType.d1(listOf(1f, 4f, 2f, 3f))
        val actual = d1.max()
        assertContentEquals(
            expected = IOType.d0(4f),
            actual = actual,
        )
    }

    @Test
    fun `1次元内最小値`() = ioTypeTestRule {
        val d1 = IOType.d1(listOf(1f, 4f, 2f, 3f))
        val actual = d1.min()
        assertContentEquals(
            expected = IOType.d0(1f),
            actual = actual,
        )
    }

    @Test
    fun `1次元合計`() = ioTypeTestRule {
        val d1 = IOType.d1(listOf(1f, 2f, 3f, 4f))
        val actual = d1.sum()
        assertContentEquals(
            expected = IOType.d0(10f),
            actual = actual,
        )
    }

    @Test
    fun `1次元最大値インデックス`() = ioTypeTestRule {
        val d1 = IOType.d1(listOf(1f, 4f, 2f, 3f))
        val actual = d1.maxIndex()
        assertContentEquals(expected = IOType.d0(1f), actual = actual)
    }

    @Test
    fun `1次元topK_k=1`() = ioTypeTestRule {
        val d1 = IOType.d1(listOf(1f, 4f, 2f, 3f))
        val actual = d1.topK(k = 1)
        assertContentEquals(expected = IOType.d0(1f), actual = actual)
    }

    @Test
    fun `1次元topP_p=0`() = ioTypeTestRule {
        val d1 = IOType.d1(listOf(1f, 4f, 2f, 3f))
        val actual = d1.topP(p = 0f)
        assertContentEquals(expected = IOType.d0(1f), actual = actual)
    }
}
