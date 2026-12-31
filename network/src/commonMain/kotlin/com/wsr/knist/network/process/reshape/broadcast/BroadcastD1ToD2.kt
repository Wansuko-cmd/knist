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
internal class BroadcastD1ToD2(override val inputI: Int, private val axis: Int, private val size: Int, override val id: String = Uuid.random().toString()) : Reshape.D1ToD2() {
    override val outputI: Int = if (axis == 0) size else inputI
    override val outputJ: Int = if (axis == 0) inputI else size

    init {
        require(axis == 0 || axis == 1) {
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

    override fun IOScope.expect(input: Batch<IOType.D1>, env: GraphEnv): Batch<IOType.D2> = input.broadcastToD2(axis = axis, size = size)

    override fun IOScope.train(input: Batch<IOType.D1>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D2>) -> Batch<IOType.D2>): Batch<IOType.D1> {
        val output = input.broadcastToD2(axis = axis, size = size)
        val delta = calcDelta(output)
        return delta.sum(axis = axis)
    }
}

fun GraphBuilder.Node.D1.broadcastToD2(axis: Int, size: Int, id: String = Uuid.random().toString()): GraphBuilder.Node.D2 = addReshape(
    reshape = BroadcastD1ToD2(inputI = inputI, axis = axis, size = size, id = id),
)
