package com.wsr.knist.network.process.reshape.average

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.network.Graph
import com.wsr.knist.network.GraphBuilder
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.process.Reshape
import com.wsr.knist.network.process.reshape.ReshapeBias
import com.wsr.knist.network.process.reshape.create
import kotlin.uuid.Uuid
import kotlinx.serialization.Polymorphic
import kotlinx.serialization.Serializable

@Serializable
internal class AverageD3ToD1(
    override val inputI: Int,
    override val inputJ: Int,
    override val inputK: Int,
    private val axis1: Int,
    private val axis2: Int,
    private val biases: List<@Polymorphic ReshapeBias.D3>,
    override val id: String = Uuid.random().toString(),
) : Reshape.D3ToD1() {
    override val outputI: Int = when (axis1 to axis2) {
        0 to 1 -> inputK
        0 to 2 -> inputJ
        else -> inputI
    }

    init {
        require(axis1 in 0..2 && axis2 in 0..2 && axis1 < axis2) {
            """
            invalid parameter.
            axis1: $axis1
            axis2: $axis2
            """.trimIndent()
        }
    }

    override fun IOScope.expect(input: Batch<IOType.D3>, env: GraphEnv): Batch<IOType.D1> {
        val mask = biases.create(input, env)
        return if (mask != null) {
            val count = mask.sum(axis = axis1).sum(axis = axis2 - 1).let { it.where(it eq 0f, onTrue = 1f, onFalse = it) }
            (input * mask).sum(axis = axis1).sum(axis = axis2 - 1) / count
        } else {
            input.average(axis = axis1).average(axis = axis2 - 1)
        }
    }

    override fun IOScope.train(input: Batch<IOType.D3>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D1>) -> Batch<IOType.D1>): Batch<IOType.D3> {
        val mask = biases.create(input, env)
        return if (mask != null) {
            val count = mask.sum(axis = axis1).sum(axis = axis2 - 1).let { it.where(it eq 0f, onTrue = 1f, onFalse = it) }
            val output = (input * mask).sum(axis = axis1).sum(axis = axis2 - 1) / count
            val delta = calcDelta(output)
            (delta / count)
                .broadcastToD2(axis = axis1, size = inputShape[axis1])
                .broadcastToD3(axis = axis2, size = inputShape[axis2]) * mask
        } else {
            val output = input.average(axis = axis1).average(axis = axis2 - 1)
            val delta = calcDelta(output)
            (delta / (inputShape[axis1] * inputShape[axis2]).toFloat())
                .broadcastToD2(axis = axis1, size = inputShape[axis1])
                .broadcastToD3(axis = axis2, size = inputShape[axis2])
        }
    }
}

fun GraphBuilder.Node.D3.average(axis1: Int, axis2: Int, biases: ReshapeBias.D3.Builder.() -> ReshapeBias.D3.Builder = { this }, id: String = Uuid.random().toString()): GraphBuilder.Node.D1 {
    val biasBuilder = ReshapeBias.D3.Builder(inputI = inputI, inputJ = inputJ, inputK = inputK).biases()
    val reshape = AverageD3ToD1(inputI, inputJ, inputK, axis1, axis2, biasBuilder.biases, id)
    val node = Graph.Node.Attach(from = from, process = reshape)
    return GraphBuilder.Node.D1(
        from = node.id,
        nodes = (nodes + biasBuilder.nodes + node).distinctBy { it.id },
        optimizer = optimizer,
        initializer = initializer,
        inputI = reshape.outputI,
    )
}
