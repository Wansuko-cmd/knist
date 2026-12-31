package com.wsr.knist.network.process.compute.affine

import com.wsr.knist.network.GraphBuilder
import com.wsr.knist.network.GraphScope.addCompute
import com.wsr.knist.network.initializer.WeightInitializer
import com.wsr.knist.network.optimizer.Optimizer
import kotlin.uuid.Uuid

fun GraphBuilder.Node.D2.affine(
    neuron: Int,
    axis: Int,
    optimizer: Optimizer = this.optimizer,
    initializer: WeightInitializer = this.initializer,
    id: String = Uuid.random().toString(),
): GraphBuilder.Node.D2 {
    val process = when (axis) {
        0 -> AffineAxis0D2(
            inputI = inputI,
            inputJ = inputJ,
            neuron = neuron,
            optimizer = optimizer.d2(inputI, neuron),
            weight = initializer.d2(
                input = listOf(inputI),
                output = listOf(neuron),
                i = inputI,
                j = neuron,
            ),
            id = id,
        )

        1 -> AffineAxis1D2(
            inputI = inputI,
            inputJ = inputJ,
            neuron = neuron,
            optimizer = optimizer.d2(inputJ, neuron),
            weight = initializer.d2(
                input = listOf(inputJ),
                output = listOf(neuron),
                i = inputJ,
                j = neuron,
            ),
            id = id,
        )

        else -> throw IllegalStateException(
            """
            invalid parameter.
            axis: $axis
            """.trimIndent(),
        )
    }
    return addCompute(compute = process)
}
