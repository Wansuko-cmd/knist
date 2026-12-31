package com.wsr.knist.network.process.compute.bias

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.network.GraphBuilder
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.GraphScope.addCompute
import com.wsr.knist.network.initializer.Fixed
import com.wsr.knist.network.initializer.WeightInitializer
import com.wsr.knist.network.optimizer.Optimizer
import com.wsr.knist.network.process.Compute
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

@Serializable
class BiasAxisD3(
    override val inputI: Int,
    override val inputJ: Int,
    override val inputK: Int,
    private val axis: Int,
    private var optimizer: Optimizer.D1,
    private var weight: IOType.D1.Global,
    override val id: String = Uuid.random().toString(),
) : Compute.D3() {
    override val outputI: Int get() = inputI
    override val outputJ: Int get() = inputJ
    override val outputK: Int get() = inputK
    private val sumAxis1 = when (axis) {
        0 -> 1
        else -> 0
    }
    private val sumAxis2 = when (axis) {
        0, 1 -> 1
        else -> 0
    }

    override fun IOScope.expect(input: Batch<IOType.D3>, env: GraphEnv): Batch<IOType.D3> = input.plus(other = weight, axis = axis)

    override fun IOScope.train(input: Batch<IOType.D3>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D3>) -> Batch<IOType.D3>): Batch<IOType.D3> {
        val output = input.plus(other = weight, axis = axis)
        val delta = calcDelta(output)
        weight = optimizer.adapt(weight = weight.toLocal(), dw = delta.sum(sumAxis1).sum(sumAxis2)).toGlobal()
        return delta
    }

    override fun update(optimizer: Optimizer) {
        val inputT = when (axis) {
            0 -> inputI
            1 -> inputJ
            else -> inputK
        }
        this.optimizer = optimizer.d1(i = inputT)
    }
}

fun GraphBuilder.Node.D3.bias(axis: Int, optimizer: Optimizer = this.optimizer, initializer: WeightInitializer = Fixed(0f), id: String = Uuid.random().toString()): GraphBuilder.Node.D3 {
    val process = when (axis) {
        0, 1, 2 -> {
            val inputT = when (axis) {
                0 -> inputI
                1 -> inputJ
                else -> inputK
            }
            BiasAxisD3(
                inputI = inputI,
                inputJ = inputJ,
                inputK = inputK,
                axis = axis,
                optimizer = optimizer.d1(inputT),
                weight = initializer.d1(
                    input = listOf(inputT),
                    output = listOf(inputT),
                    size = inputT,
                ),
                id = id,
            )
        }

        else -> throw IllegalStateException(
            """
            invalid parameter.
            axis: $axis
            """.trimIndent(),
        )
    }
    return addCompute(compute = process)
}
