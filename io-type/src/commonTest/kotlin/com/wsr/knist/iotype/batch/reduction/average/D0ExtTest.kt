@file:Suppress("NonAsciiCharacters")

package com.wsr.knist.iotype.batch.reduction.average
import com.wsr.knist.iotype.assertContentEquals
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d0
import com.wsr.knist.iotype.ioTypeTestRule
import kotlin.test.Test

class D0ExtTest {
    @Test
    fun `batchAverage=D0バッチの平均`() = ioTypeTestRule {
        val batch = Batch.of(IOType.d0(2f), IOType.d0(4f), IOType.d0(6f))
        val result = batch.batchAverage()
        assertContentEquals(IOType.d0(4f), result)
    }
}
