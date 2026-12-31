package com.wsr.knist.network.process.compute.affine

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.optimizer.Optimizer
import com.wsr.knist.network.process.Compute
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

@Serializable
class AffineAxis1D2 internal constructor(
    override val inputI: Int,
    override val inputJ: Int,
    private val neuron: Int,
    private var optimizer: Optimizer.D2,
    private var weight: IOType.D2.Global,
    override val id: String = Uuid.random().toString(),
) : Compute.D2() {
    override val outputI: Int get() = inputI
    override val outputJ: Int get() = neuron

    override fun IOScope.expect(input: Batch<IOType.D2>, env: GraphEnv): Batch<IOType.D2> = input.matMul(weight)

    override fun IOScope.train(input: Batch<IOType.D2>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D2>) -> Batch<IOType.D2>): Batch<IOType.D2> {
        val output = input.matMul(weight)
        val delta = calcDelta(output)

        val dx = delta.matMul(weight, transB = true)
        val dw = input.matMul(delta, transA = true)

        weight = optimizer.adapt(weight = weight.toLocal(), dw = dw).toGlobal()
        return dx
    }

    override fun update(optimizer: Optimizer) {
        this.optimizer = optimizer.d2(inputJ, neuron)
    }
}
