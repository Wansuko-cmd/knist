package com.wsr.knist.network.process.reshape.broadcast

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.network.GraphBuilder
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.GraphScope.addReshape
import com.wsr.knist.network.process.Reshape
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

@Serializable
internal class BroadcastD1ToD3(
    override val inputI: Int,
    private val axis1: Int,
    private val size1: Int,
    private val axis2: Int,
    private val size2: Int,
    override val id: String = Uuid.random().toString(),
) : Reshape.D1ToD3() {
    override val outputI: Int = outputShapeOf(0)
    override val outputJ: Int = outputShapeOf(1)
    override val outputK: Int = outputShapeOf(2)

    init {
        require(axis1 in 0..2 && axis2 in 0..2 && axis1 < axis2) {
            """
            invalid parameter.
            axis1: $axis1
            axis2: $axis2
            """.trimIndent()
        }
        require(size1 > 0 && size2 > 0) {
            """
            invalid parameter.
            size1: $size1
            size2: $size2
            """.trimIndent()
        }
    }

    private fun outputShapeOf(index: Int): Int = when (index) {
        axis1 -> size1
        axis2 -> size2
        else -> inputI
    }

    override fun IOScope.expect(input: Batch<IOType.D1>, env: GraphEnv): Batch<IOType.D3> = input
        .broadcastToD2(axis = axis1, size = size1)
        .broadcastToD3(axis = axis2, size = size2)

    override fun IOScope.train(input: Batch<IOType.D1>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D3>) -> Batch<IOType.D3>): Batch<IOType.D1> {
        val output = input
            .broadcastToD2(axis = axis1, size = size1)
            .broadcastToD3(axis = axis2, size = size2)
        val delta = calcDelta(output)
        return delta.sum(axis = axis1).sum(axis = axis2 - 1)
    }
}

fun GraphBuilder.Node.D1.broadcastToD3(axis1: Int, size1: Int, axis2: Int, size2: Int, id: String = Uuid.random().toString()): GraphBuilder.Node.D3 = addReshape(
    reshape = BroadcastD1ToD3(inputI = inputI, axis1 = axis1, size1 = size1, axis2 = axis2, size2 = size2, id = id),
)
