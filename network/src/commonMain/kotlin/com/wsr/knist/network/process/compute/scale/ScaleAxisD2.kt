package com.wsr.knist.network.process.compute.scale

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
class ScaleAxisD2 internal constructor(
    override val inputI: Int,
    override val inputJ: Int,
    private val axis: Int,
    private var optimizer: Optimizer.D1,
    private var weight: IOType.D1.Global,
    override val id: String = Uuid.random().toString(),
) : Compute.D2() {
    override val outputI: Int get() = inputI
    override val outputJ: Int get() = inputJ
    private val sumAxis = if (axis == 0) 1 else 0

    override fun IOScope.expect(input: Batch<IOType.D2>, env: GraphEnv): Batch<IOType.D2> = input.times(other = weight, axis = axis)

    override fun IOScope.train(input: Batch<IOType.D2>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D2>) -> Batch<IOType.D2>): Batch<IOType.D2> {
        val output = input.times(other = weight, axis = axis)
        val delta = calcDelta(output)

        val dx = delta.times(other = weight, axis = axis)
        weight = optimizer.adapt(
            weight = weight.toLocal(),
            dw = (input * delta).sum(axis = sumAxis),
        ).toGlobal()

        return dx
    }

    override fun update(optimizer: Optimizer) {
        val inputT = if (axis == 0) inputI else inputJ
        this.optimizer = optimizer.d1(i = inputT)
    }
}

fun GraphBuilder.Node.D2.scale(axis: Int, optimizer: Optimizer = this.optimizer, initializer: WeightInitializer = Fixed(1f), id: String = Uuid.random().toString()): GraphBuilder.Node.D2 {
    val process = when (axis) {
        0, 1 -> {
            val inputT = if (axis == 0) inputI else inputJ
            ScaleAxisD2(
                inputI = inputI,
                inputJ = inputJ,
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
