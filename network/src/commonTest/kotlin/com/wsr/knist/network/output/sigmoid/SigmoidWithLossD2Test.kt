@file:Suppress("NonAsciiCharacters", "UNCHECKED_CAST")

package com.wsr.knist.network.output.sigmoid

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.get
import com.wsr.knist.iotype.core.unwrap
import com.wsr.knist.network.networkScopeTestRule
import kotlin.test.Test
import kotlin.test.assertEquals

class SigmoidWithLossD2Test {
    @Test
    fun `expect=sigmoidを計算`() = networkScopeTestRule {
        val target = SigmoidWithLossD2(outputI = 2, outputJ = 2)
        val input = Batch.of(IOType.d2(2, 2) { i, j -> i * 2f + j })

        val actual = with(target) { _expect(input) } as Batch<IOType.D2>

        assertEquals(expected = 0.5f, actual = actual[0][0][0].unwrap())
        assertEquals(expected = 0.7310f, actual = actual[0][0][1].unwrap(), absoluteTolerance = 1e-4f)
        assertEquals(expected = 0.8807f, actual = actual[0][1][0].unwrap(), absoluteTolerance = 1e-4f)
        assertEquals(expected = 0.9525f, actual = actual[0][1][1].unwrap(), absoluteTolerance = 1e-4f)
    }

    @Test
    fun `train=sigmoidの逆伝播`() = networkScopeTestRule {
        val target = SigmoidWithLossD2(outputI = 2, outputJ = 2)
        val input = Batch.of(IOType.d2(2, 2) { i, j -> i * 2f + j })
        val label = Batch.of(IOType.d2(2, 2) { i, j -> i * 4f + j * 2f })

        val actual = with(target) { _train(input = input, label = { label }) }
        val loss = actual.loss.unwrap()
        val delta = actual.delta as Batch<IOType.D2>

        assertEquals(expected = -20.818f, actual = loss, absoluteTolerance = 1e-4f)
        assertEquals(expected = 0.5f, actual = delta[0][0][0].unwrap())
        assertEquals(expected = -1.2689f, actual = delta[0][0][1].unwrap(), absoluteTolerance = 1e-4f)
        assertEquals(expected = -3.1192f, actual = delta[0][1][0].unwrap(), absoluteTolerance = 1e-4f)
        assertEquals(expected = -5.0474f, actual = delta[0][1][1].unwrap(), absoluteTolerance = 1e-4f)
    }
}
