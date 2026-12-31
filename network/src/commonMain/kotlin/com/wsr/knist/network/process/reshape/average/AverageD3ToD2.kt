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
internal class AverageD3ToD2(
    override val inputI: Int,
    override val inputJ: Int,
    override val inputK: Int,
    private val axis: Int,
    private val biases: List<@Polymorphic ReshapeBias.D3>,
    override val id: String = Uuid.random().toString(),
) : Reshape.D3ToD2() {
    override val outputI: Int = if (axis == 0) inputJ else inputI
    override val outputJ: Int = if (axis == 2) inputJ else inputK

    init {
        require(axis in 0..2) {
            """
            invalid parameter.
            axis: $axis
            """.trimIndent()
        }
    }

    override fun IOScope.expect(input: Batch<IOType.D3>, env: GraphEnv): Batch<IOType.D2> {
        val mask = biases.create(input, env)
        return if (mask != null) {
            val count = mask.sum(axis = axis).let { it.where(it eq 0f, onTrue = 1f, onFalse = it) }
            (input * mask).sum(axis = axis) / count
        } else {
            input.average(axis = axis)
        }
    }

    override fun IOScope.train(input: Batch<IOType.D3>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D2>) -> Batch<IOType.D2>): Batch<IOType.D3> {
        val mask = biases.create(input, env)
        return if (mask != null) {
            val count = mask.sum(axis = axis).let { it.where(it eq 0f, onTrue = 1f, onFalse = it) }
            val output = (input * mask).sum(axis = axis) / count
            val delta = calcDelta(output)
            (delta / count).broadcastToD3(axis = axis, size = inputShape[axis]) * mask
        } else {
            val output = input.average(axis = axis)
            val delta = calcDelta(output)
            (delta / inputShape[axis].toFloat()).broadcastToD3(axis = axis, size = inputShape[axis])
        }
    }
}

fun GraphBuilder.Node.D3.average(axis: Int, biases: ReshapeBias.D3.Builder.() -> ReshapeBias.D3.Builder = { this }, id: String = Uuid.random().toString()): GraphBuilder.Node.D2 {
    val biasBuilder = ReshapeBias.D3.Builder(inputI = inputI, inputJ = inputJ, inputK = inputK).biases()
    val reshape = AverageD3ToD2(inputI, inputJ, inputK, axis, biasBuilder.biases, id)
    val node = Graph.Node.Attach(from = from, process = reshape)
    return GraphBuilder.Node.D2(
        from = node.id,
        nodes = (nodes + biasBuilder.nodes + node).distinctBy { it.id },
        optimizer = optimizer,
        initializer = initializer,
        inputI = reshape.outputI,
        inputJ = reshape.outputJ,
    )
}
