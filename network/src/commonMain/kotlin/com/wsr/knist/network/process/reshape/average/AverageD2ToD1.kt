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
internal class AverageD2ToD1(
    override val inputI: Int,
    override val inputJ: Int,
    private val axis: Int,
    private val biases: List<@Polymorphic ReshapeBias.D2>,
    override val id: String = Uuid.random().toString(),
) : Reshape.D2ToD1() {
    override val outputI: Int = if (axis == 0) inputJ else inputI

    init {
        require(axis == 0 || axis == 1) {
            """
            invalid parameter.
            axis: $axis
            """.trimIndent()
        }
    }

    override fun IOScope.expect(input: Batch<IOType.D2>, env: GraphEnv): Batch<IOType.D1> {
        val mask = biases.create(input, env)
        return if (mask != null) {
            val count = mask.sum(axis = axis).let { it.where(it eq 0f, onTrue = 1f, onFalse = it) }
            (input * mask).sum(axis = axis) / count
        } else {
            input.average(axis = axis)
        }
    }

    override fun IOScope.train(input: Batch<IOType.D2>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D1>) -> Batch<IOType.D1>): Batch<IOType.D2> {
        val mask = biases.create(input, env)
        return if (mask != null) {
            val count = mask.sum(axis = axis).let { it.where(it eq 0f, onTrue = 1f, onFalse = it) }
            val output = (input * mask).sum(axis = axis) / count
            val delta = calcDelta(output)
            (delta / count).broadcastToD2(axis = axis, size = inputShape[axis]) * mask
        } else {
            val output = input.average(axis = axis)
            val delta = calcDelta(output)
            (delta / inputShape[axis].toFloat()).broadcastToD2(axis = axis, size = inputShape[axis])
        }
    }
}

fun GraphBuilder.Node.D2.average(axis: Int, biases: ReshapeBias.D2.Builder.() -> ReshapeBias.D2.Builder = { this }, id: String = Uuid.random().toString()): GraphBuilder.Node.D1 {
    val biasBuilder = ReshapeBias.D2.Builder(inputI = inputI, inputJ = inputJ).biases()
    val reshape = AverageD2ToD1(inputI = inputI, inputJ = inputJ, axis = axis, biases = biasBuilder.biases, id = id)
    val node = Graph.Node.Attach(from = from, process = reshape)
    return GraphBuilder.Node.D1(
        from = node.id,
        nodes = (nodes + biasBuilder.nodes + node).distinctBy { it.id },
        optimizer = optimizer,
        initializer = initializer,
        inputI = reshape.outputI,
    )
}
