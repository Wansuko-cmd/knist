@file:Suppress("NonAsciiCharacters", "UNCHECKED_CAST")

package com.wsr.knist.network.process.compute.affine

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d1
import com.wsr.knist.iotype.core.d2
import com.wsr.knist.iotype.core.get
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.assertContentEquals
import com.wsr.knist.network.networkScopeTestRule
import com.wsr.knist.network.optimizer.Scheduler
import com.wsr.knist.network.optimizer.sgd.Sgd
import kotlin.test.Test

class AffineAxis0D2Test {
    // axis = 1 の入力を転置したもの。出力と勾配も axis = 1 の結果を転置した値になる
    private val target
        get() = AffineAxis0D2(
            inputI = 3,
            inputJ = 2,
            neuron = 4,
            optimizer = Sgd(scheduler = Scheduler.Fix(rate = 0.01f)).d2(3, 4),
            weight = IOType.d2(3, 4) { i, j -> i * 2f + j },
        )
    private val input
        get() = Batch.of(
            IOType.d2(3, 2) { i, j -> i * (j + 2f) },
            IOType.d2(3, 2) { i, j -> i * (j + 4f) },
        )

    @Test
    fun `expect=i軸を全結合`() = networkScopeTestRule {
        val actual = with(target) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(20f, 30f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(26f, 39f), actual = actual[0][1])
        assertContentEquals(expected = IOType.d1(32f, 48f), actual = actual[0][2])
        assertContentEquals(expected = IOType.d1(38f, 57f), actual = actual[0][3])
        assertContentEquals(expected = IOType.d1(40f, 50f), actual = actual[1][0])
    }

    @Test
    fun `train=逆伝播を行い勾配を返す`() = networkScopeTestRule {
        val actual = with(target) {
            _train(input = input, env = GraphEnv(), calcDelta = { it })
        } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(204f, 306f), actual = actual[0][0])
        assertContentEquals(expected = IOType.d1(436f, 654f), actual = actual[0][1])
        assertContentEquals(expected = IOType.d1(668f, 1002f), actual = actual[0][2])
        assertContentEquals(expected = IOType.d1(408f, 510f), actual = actual[1][0])
    }

    @Test
    fun `train=重みを更新する`() = networkScopeTestRule {
        val target = target

        with(target) { _train(input = input, env = GraphEnv(), calcDelta = { it }) }
        val actual = with(target) { _expect(input = input, env = GraphEnv()) } as Batch<IOType.D2>

        assertContentEquals(expected = IOType.d1(-7.0f, -10.5f), actual = actual[0][0], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(-9.1f, -13.65f), actual = actual[0][1], absoluteTolerance = 1e-4f)
        assertContentEquals(expected = IOType.d1(-14.0f, -17.5f), actual = actual[1][0], absoluteTolerance = 1e-4f)
    }
}
