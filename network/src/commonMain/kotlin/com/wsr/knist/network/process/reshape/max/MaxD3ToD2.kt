package com.wsr.knist.network.process.reshape.max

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
internal class MaxD3ToD2(
    override val inputI: Int,
    override val inputJ: Int,
    override val inputK: Int,
    private val axis: Int,
    private val biases: List<@Polymorphic ReshapeBias.D3>,
    override val id: String = Uuid.random().toString(),
) : Reshape.D3ToD2() {
    override val outputI: Int = if (axis == 0) inputJ else inputI
    override val outputJ: Int = if (axis == 2) inputJ else inputK
    private val basicOpAxis1 = if (axis == 0) 1 else 0
    private val basicOpAxis2 = if (axis == 2) 1 else 2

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
            val output = input.where(condition = mask, onFalse = -1e9f).max(axis = axis)
            val isInvalid = mask.sum(axis = axis) eq 0f
            output.where(condition = isInvalid, onTrue = 0f, onFalse = output)
        } else {
            input.max(axis = axis)
        }
    }

    override fun IOScope.train(input: Batch<IOType.D3>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D2>) -> Batch<IOType.D2>): Batch<IOType.D3> {
        val mask = biases.create(input, env)
        return if (mask != null) {
            val masked = input.where(condition = mask, onFalse = -1e9f)
            val isInvalid = mask.sum(axis = axis) eq 0f
            val output = masked.max(axis = axis).where(condition = isInvalid, onTrue = 0f)
            val delta = calcDelta(output)

            // 同値が複数ある場合は勾配を等分
            val selected = masked.eq(output.broadcastToD3(axis = axis, size = inputShape[axis]), absoluteTolerance = 0f, relativeTolerance = 0f) * mask
            val count = selected.sum(axis = axis).let { it.where(it eq 0f, onTrue = 1f, onFalse = it) }
            selected.times(delta / count, axis1 = basicOpAxis1, axis2 = basicOpAxis2)
        } else {
            val output = input.max(axis = axis)
            val delta = calcDelta(output)

            // 同値が複数ある場合は勾配を等分
            val selected = input.eq(output.broadcastToD3(axis = axis, size = inputShape[axis]), absoluteTolerance = 0f, relativeTolerance = 0f)
            selected.times(delta / selected.sum(axis = axis), axis1 = basicOpAxis1, axis2 = basicOpAxis2)
        }
    }
}

fun GraphBuilder.Node.D3.max(axis: Int, biases: ReshapeBias.D3.Builder.() -> ReshapeBias.D3.Builder = { this }, id: String = Uuid.random().toString()): GraphBuilder.Node.D2 {
    val biasBuilder = ReshapeBias.D3.Builder(inputI = inputI, inputJ = inputJ, inputK = inputK).biases()
    val reshape = MaxD3ToD2(inputI, inputJ, inputK, axis, biasBuilder.biases, id)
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
