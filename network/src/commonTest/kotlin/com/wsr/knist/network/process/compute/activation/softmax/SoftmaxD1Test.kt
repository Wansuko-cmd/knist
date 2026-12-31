@file:Suppress("NonAsciiCharacters", "UNCHECKED_CAST")

package com.wsr.knist.network.process.compute.activation.softmax

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d1
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.assertContentEquals
import com.wsr.knist.network.networkScopeTestRule
import kotlin.math.exp
import kotlin.test.Test

class SoftmaxD1Test {
    val target
        get() = SoftmaxD1(inputI = 4)
    val input
        get() = Batch.of(
            IOType.d1(1f, 2f, -1f, 0.5f),
            IOType.d1(0f, -0.5f, 1.5f, 2f),
        )

    private fun softmax(xs: FloatArray): FloatArray {
        val max = xs.max()
        val exp = FloatArray(xs.size) { exp(xs[it] - max) }
        val sum = exp.sum()
        return FloatArray(xs.size) { exp[it] / sum }
    }

    private fun vjp(xs: FloatArray): FloatArray {
        val out = softmax(xs)
        val sum = out.sumOf { (it * it).toDouble() }.toFloat()
        return FloatArray(out.size) { out[it] * (out[it] - sum) }
    }

    @Test
    fun `expect=全要素に対するsoftmaxを計算する`() = networkScopeTestRule {
        val actual = with(target) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D1>

        val e0 = softmax(floatArrayOf(1f, 2f, -1f, 0.5f))
        val e1 = softmax(floatArrayOf(0f, -0.5f, 1.5f, 2f))

        assertContentEquals(
            expected = IOType.d1(e0[0], e0[1], e0[2], e0[3]),
            actual = actual[0],
            absoluteTolerance = 1e-4f,
        )
        assertContentEquals(
            expected = IOType.d1(e1[0], e1[1], e1[2], e1[3]),
            actual = actual[1],
            absoluteTolerance = 1e-4f,
        )
    }

    @Test
    fun `train=softmaxのヤコビアンによるvjpを返す`() = networkScopeTestRule {
        val actual = with(target) {
            _train(input = input, env = GraphEnv(), calcDelta = { it })
        } as Batch<IOType.D1>

        val e0 = vjp(floatArrayOf(1f, 2f, -1f, 0.5f))
        val e1 = vjp(floatArrayOf(0f, -0.5f, 1.5f, 2f))

        assertContentEquals(
            expected = IOType.d1(e0[0], e0[1], e0[2], e0[3]),
            actual = actual[0],
            absoluteTolerance = 1e-4f,
        )
        assertContentEquals(
            expected = IOType.d1(e1[0], e1[1], e1[2], e1[3]),
            actual = actual[1],
            absoluteTolerance = 1e-4f,
        )
    }
}
