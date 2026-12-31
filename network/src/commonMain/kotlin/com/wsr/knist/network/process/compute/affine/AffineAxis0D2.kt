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
class AffineAxis0D2 internal constructor(
    override val inputI: Int,
    override val inputJ: Int,
    private val neuron: Int,
    private var optimizer: Optimizer.D2,
    private var weight: IOType.D2.Global,
    override val id: String = Uuid.random().toString(),
) : Compute.D2() {
    override val outputI: Int get() = neuron
    override val outputJ: Int get() = inputJ

    override fun IOScope.expect(input: Batch<IOType.D2>, env: GraphEnv): Batch<IOType.D2> = input.matMul(weight, transA = true).transpose()

    override fun IOScope.train(input: Batch<IOType.D2>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D2>) -> Batch<IOType.D2>): Batch<IOType.D2> {
        val output = input.matMul(weight, transA = true).transpose()
        val delta = calcDelta(output)

        val dx = delta.matMul(weight, transA = true, transB = true).transpose()
        val dw = input.matMul(delta, transB = true)

        weight = optimizer.adapt(weight = weight.toLocal(), dw = dw).toGlobal()
        return dx
    }

    override fun update(optimizer: Optimizer) {
        this.optimizer = optimizer.d2(inputI, neuron)
    }
}
