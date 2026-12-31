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
internal class BroadcastD2ToD3(override val inputI: Int, override val inputJ: Int, private val axis: Int, private val size: Int, override val id: String = Uuid.random().toString()) :
    Reshape.D2ToD3() {
    override val outputI: Int = if (axis == 0) size else inputI
    override val outputJ: Int = when (axis) {
        0 -> inputI
        1 -> size
        else -> inputJ
    }
    override val outputK: Int = if (axis == 2) size else inputJ

    init {
        require(axis in 0..2) {
            """
            invalid parameter.
            axis: $axis
            """.trimIndent()
        }
        require(size > 0) {
            """
            invalid parameter.
            size: $size
            """.trimIndent()
        }
    }

    override fun IOScope.expect(input: Batch<IOType.D2>, env: GraphEnv): Batch<IOType.D3> = input.broadcastToD3(axis = axis, size = size)

    override fun IOScope.train(input: Batch<IOType.D2>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D3>) -> Batch<IOType.D3>): Batch<IOType.D2> {
        val output = input.broadcastToD3(axis = axis, size = size)
        val delta = calcDelta(output)
        return delta.sum(axis = axis)
    }
}

fun GraphBuilder.Node.D2.broadcastToD3(axis: Int, size: Int, id: String = Uuid.random().toString()): GraphBuilder.Node.D3 = addReshape(
    reshape = BroadcastD2ToD3(inputI = inputI, inputJ = inputJ, axis = axis, size = size, id = id),
)
