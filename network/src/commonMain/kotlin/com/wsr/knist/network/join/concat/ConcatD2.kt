package com.wsr.knist.network.join.concat

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.i
import com.wsr.knist.iotype.batch.j
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.network.GraphBuilder
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.GraphScope
import com.wsr.knist.network.join.Join
import kotlinx.serialization.Serializable

@Serializable
internal class ConcatD2(override val outputI: Int, override val outputJ: Int, private val axis: Int) : Join.D2() {
    override fun IOScope.expect(inputs: List<Batch<IOType.D2>>, env: GraphEnv): Batch<IOType.D2> = inputs.reduce { acc, batch -> acc.concat(batch, axis = axis) }

    override fun IOScope.train(inputs: List<Batch<IOType.D2>>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType.D2>) -> Batch<IOType.D2>): List<Batch<IOType.D2>> {
        val output = inputs.reduce { acc, batch -> acc.concat(batch, axis = axis) }
        val delta = calcDelta(output)
        var from = 0
        return when (axis) {
            0 -> List(inputs.size) {
                val index = inputs[it].i
                delta.slice(from until from + index, axis = 0).also { from += index }
            }

            else -> List(inputs.size) {
                val index = inputs[it].j
                delta.slice(from until from + index, axis = 1).also { from += index }
            }
        }
    }
}

fun GraphScope.concat(vararg nodes: GraphBuilder.Node.D2, axis: Int): GraphBuilder.Node.D2 = when (axis) {
    0 -> {
        require(nodes.distinctBy { it.inputJ }.size == 1)
        return addJoin(
            join = ConcatD2(
                outputI = nodes.sumOf { it.inputI },
                outputJ = nodes[0].inputJ,
                axis = 0,
            ),
            nodes = nodes,
        )
    }

    1 -> {
        require(nodes.distinctBy { it.inputI }.size == 1)
        return addJoin(
            join = ConcatD2(
                outputI = nodes[0].inputI,
                outputJ = nodes.sumOf { it.inputJ },
                axis = 1,
            ),
            nodes = nodes,
        )
    }

    else -> throw IllegalArgumentException("axis is $axis, not 0 or 1.")
}
