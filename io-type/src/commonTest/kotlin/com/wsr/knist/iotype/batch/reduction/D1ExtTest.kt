@file:Suppress("NonAsciiCharacters")

package com.wsr.knist.iotype.batch.reduction
import com.wsr.knist.iotype.assertContentEquals
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.get
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d0
import com.wsr.knist.iotype.core.d1
import com.wsr.knist.iotype.ioTypeTestRule
import kotlin.test.Test

class D1ExtTest {
    @Test
    fun `sum=D1バッチの各要素の合計`() = ioTypeTestRule {
        val batch = Batch.of(
            IOType.d1(listOf(1f, 2f, 3f)),
            IOType.d1(listOf(4f, 5f, 6f)),
        )
        val result = batch.sum()
        assertContentEquals(IOType.d0(6f), result[0])
        assertContentEquals(IOType.d0(15f), result[1])
    }

    @Test
    fun `max=D1バッチの各要素の最大値`() = ioTypeTestRule {
        val batch = Batch.of(
            IOType.d1(listOf(1f, 3f, 2f)),
            IOType.d1(listOf(6f, 4f, 5f)),
        )
        val result = batch.max()
        assertContentEquals(IOType.d0(3f), result[0])
        assertContentEquals(IOType.d0(6f), result[1])
    }

    @Test
    fun `min=D1バッチの各要素の最小値`() = ioTypeTestRule {
        val batch = Batch.of(
            IOType.d1(listOf(3f, 1f, 2f)),
            IOType.d1(listOf(5f, 6f, 4f)),
        )
        val result = batch.min()
        assertContentEquals(IOType.d0(1f), result[0])
        assertContentEquals(IOType.d0(4f), result[1])
    }

    @Test
    fun `maxIndex=D1バッチの最大値インデックス`() = ioTypeTestRule {
        val batch = Batch.of(
            IOType.d1(listOf(1f, 4f, 2f, 3f)),
            IOType.d1(listOf(3f, 1f, 4f, 2f)),
        )
        val result = batch.maxIndex()
        assertContentEquals(IOType.d0(1f), result[0])
        assertContentEquals(IOType.d0(2f), result[1])
    }

    @Test
    fun `topK_k=1=D1バッチの各要素から最大値インデックスを選択`() = ioTypeTestRule {
        val batch = Batch.of(
            IOType.d1(listOf(1f, 4f, 2f, 3f)),
            IOType.d1(listOf(3f, 1f, 4f, 2f)),
        )
        val result = batch.topK(k = 1)
        assertContentEquals(IOType.d0(1f), result[0])
        assertContentEquals(IOType.d0(2f), result[1])
    }

    @Test
    fun `topP_p=0=D1バッチの各要素から最大値インデックスを選択`() = ioTypeTestRule {
        val batch = Batch.of(
            IOType.d1(listOf(1f, 4f, 2f, 3f)),
            IOType.d1(listOf(3f, 1f, 4f, 2f)),
        )
        val result = batch.topP(p = 0f)
        assertContentEquals(IOType.d0(1f), result[0])
        assertContentEquals(IOType.d0(2f), result[1])
    }
}
