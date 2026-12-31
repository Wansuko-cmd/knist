@file:Suppress("NonAsciiCharacters")

package com.wsr.knist.network.process.reshape.sum

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.d1
import com.wsr.knist.network.Network
import com.wsr.knist.network.assertContentEquals
import com.wsr.knist.network.converter.raw.RawD1
import com.wsr.knist.network.create
import com.wsr.knist.network.initializer.Fixed
import com.wsr.knist.network.networkTestRule
import com.wsr.knist.network.optimizer.Scheduler
import com.wsr.knist.network.optimizer.sgd.Sgd
import com.wsr.knist.network.output.mean.meanSquare
import com.wsr.knist.network.port
import com.wsr.knist.network.process.reshape.broadcast.broadcastToD2
import com.wsr.knist.network.process.reshape.token.tokenEmbedding
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

class SumMaskNodeTest {
    private fun network(maskValue: Float) = Network.create(
        port = port(RawD1(4)),
        optimizer = Sgd(scheduler = Scheduler.Fix(rate = 0.01f)),
        initializer = Fixed(0.5f),
    ) { input ->
        input.tokenEmbedding(vocabSize = 3, tokenSize = 4)
            .sum(axis = 0, biases = { mask(input.broadcastToD2(axis = 1, size = 4), maskValue) })
            .meanSquare()
    }

    @Test
    fun `mask=broadcastで広げた派生ノードを渡してもグラフに含まれて計算される`() = networkTestRule {
        val network = network(maskValue = 0f)

        runTest {
            val actual = network.expect(Batch.of(IOType.d1(0f, 1f, 2f, 1f)))

            assertContentEquals(expected = Batch.of(IOType.d1(1.5f, 1.5f, 1.5f, 1.5f)), actual = actual)
        }
    }

    @Test
    fun `mask=全てのトークンが無効な場合は0を返す`() = networkTestRule {
        val network = network(maskValue = 1f)

        runTest {
            val actual = network.expect(Batch.of(IOType.d1(1f, 1f, 1f, 1f)))

            assertContentEquals(expected = Batch.of(IOType.d1(0f, 0f, 0f, 0f)), actual = actual)
        }
    }

    @Test
    fun `mask=broadcastで広げた派生ノードを渡しても学習できる`() = networkTestRule {
        val network = network(maskValue = 0f)

        runTest {
            network.train(
                input = Batch.of(IOType.d1(0f, 1f, 2f, 1f)),
                label = Batch.of(IOType.d1(1f, 1f, 1f, 1f)),
            )
        }
    }

    @Test
    fun `mask=cloneで復元しても同じ結果になる`() = networkTestRule {
        val network = network(maskValue = 0f).clone()

        runTest {
            val actual = network.expect(Batch.of(IOType.d1(0f, 1f, 2f, 1f)))

            assertContentEquals(expected = Batch.of(IOType.d1(1.5f, 1.5f, 1.5f, 1.5f)), actual = actual)
        }
    }
}
