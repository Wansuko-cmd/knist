package com.wsr.knist.network.join.max

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.network.GraphBuilder
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.GraphScope
import com.wsr.knist.network.join.Join
import kotlinx.serialization.Serializable

@Serializable
internal class MaxD2(override val outputI: Int, override val outputJ: Int) : Join.D2() {
    override fun IOScope.expect(inputs: List<Batch<IOType.D2>>, env: GraphEnv): Batch<IOType.D2> = inputs.reduce { acc, batch -> where(condition = acc gt batch, onTrue = acc, onFalse = batch) }

    override fun IOScope.train(inputs: List<Batch<IOType.D2>>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D2>) -> Batch<IOType.D2>): List<Batch<IOType.D2>> {
        val output = inputs.reduce { acc, batch -> where(condition = acc gt batch, onTrue = acc, onFalse = batch) }
        val delta = calcDelta(output)

        // 同値が複数ある場合は勾配を等分
        val masks = inputs.map { input -> input.eq(output, absoluteTolerance = 0f, relativeTolerance = 0f) }
        val count = masks.reduce { acc, mask -> acc + mask }
        val onTrue = delta / count
        return masks.map { mask -> where(condition = mask, onTrue = onTrue, onFalse = 0f) }
    }
}

fun GraphScope.max(vararg nodes: GraphBuilder.Node.D2): GraphBuilder.Node.D2 {
    require(nodes.distinctBy { it.inputI to it.inputJ }.size == 1)
    return addJoin(
        join = MaxD2(outputI = nodes[0].inputI, outputJ = nodes[0].inputJ),
        nodes = nodes,
    )
}
