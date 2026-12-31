@file:Suppress("NonAsciiCharacters", "UNCHECKED_CAST")

package com.wsr.knist.network.process.compute.activation.sigmoid

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d3
import com.wsr.knist.iotype.core.get
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.assertContentEquals
import com.wsr.knist.network.networkScopeTestRule
import kotlin.math.exp
import kotlin.test.Test

class SigmoidD3Test {
    val target
        get() = SigmoidD3(inputI = 1, inputJ = 2, inputK = 2)
    val input
        get() = Batch.of(
            IOType.d3(1, 2, 2) { _, j, k -> if (j == 0) k.toFloat() else -k.toFloat() - 1f },
            IOType.d3(1, 2, 2) { _, j, k -> if (j == 0) k * 0.5f else -k * 1.5f - 2f },
        )

    fun sigmoid(x: Float): Float = 1f / (1f + exp(-x))

    @Test
    fun `expect=シグモイド関数を適用する`() = networkScopeTestRule {
        val actual = with(target) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D3>

        assertContentEquals(
            expected = IOType.d1(sigmoid(0f), sigmoid(1f)),
            actual = actual[0][0][0],
            absoluteTolerance = 1e-4f,
        )
        assertContentEquals(
            expected = IOType.d1(sigmoid(-1f), sigmoid(-2f)),
            actual = actual[0][0][1],
            absoluteTolerance = 1e-4f,
        )
        assertContentEquals(
            expected = IOType.d1(sigmoid(0f), sigmoid(0.5f)),
            actual = actual[1][0][0],
            absoluteTolerance = 1e-4f,
        )
        assertContentEquals(
            expected = IOType.d1(sigmoid(-2f), sigmoid(-3.5f)),
            actual = actual[1][0][1],
            absoluteTolerance = 1e-4f,
        )
    }

    @Test
    fun `train=output_times_1_minus_outputを勾配に掛けて返す`() = networkScopeTestRule {
        val actual = with(target) {
            _train(input = input, env = GraphEnv(), calcDelta = { it })
        } as Batch<IOType.D3>

        fun grad(x: Float): Float {
            val s = sigmoid(x)
            return s * s * (1f - s)
        }

        assertContentEquals(
            expected = IOType.d1(grad(0f), grad(1f)),
            actual = actual[0][0][0],
            absoluteTolerance = 1e-4f,
        )
        assertContentEquals(
            expected = IOType.d1(grad(-1f), grad(-2f)),
            actual = actual[0][0][1],
            absoluteTolerance = 1e-4f,
        )
        assertContentEquals(
            expected = IOType.d1(grad(0f), grad(0.5f)),
            actual = actual[1][0][0],
            absoluteTolerance = 1e-4f,
        )
        assertContentEquals(
            expected = IOType.d1(grad(-2f), grad(-3.5f)),
            actual = actual[1][0][1],
            absoluteTolerance = 1e-4f,
        )
    }
}
