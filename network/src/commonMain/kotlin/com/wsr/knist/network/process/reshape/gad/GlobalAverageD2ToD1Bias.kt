package com.wsr.knist.network.process.reshape.gad

import com.wsr.knist.batch.Batch
import com.wsr.knist.batch.elementwise.operation.times.times
import com.wsr.knist.core.IOScope
import com.wsr.knist.core.IOType
import com.wsr.knist.network.Graph
import com.wsr.knist.network.GraphBuilder
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.GraphId
import kotlinx.serialization.Serializable

context(scope: IOScope)
fun List<GlobalAverageD2ToD1Bias>.create(input: Batch<IOType.D2>, env: GraphEnv): Batch<IOType.D2>? {
    val iterator = iterator()
    if (!iterator.hasNext()) return null
    var acc = with(iterator.next()) { scope.create(input, env) }
    while (iterator.hasNext()) {
        acc *= with(iterator.next()) { scope.create(input, env) }
    }
    return acc
}

interface GlobalAverageD2ToD1Bias {
    fun IOScope.create(input: Batch<IOType.D2>, env: GraphEnv): Batch<IOType.D2>

    @Serializable
    data class Mask(val nodeId: GraphId, val value: Float) : GlobalAverageD2ToD1Bias {
        override fun IOScope.create(input: Batch<IOType.D2>, env: GraphEnv): Batch<IOType.D2> {
            val target: Batch<IOType.D2> = env[nodeId]
            return target.eq(value).eq(0f)
        }
    }
}

data class GlobalAverageD2ToD1BiasBuilder(val inputI: Int, val inputJ: Int, val nodes: List<Graph.Node> = emptyList(), val biases: List<GlobalAverageD2ToD1Bias> = emptyList()) {
    fun mask(node: GraphBuilder.Node.D2, value: Float): GlobalAverageD2ToD1BiasBuilder {
        require(inputI == node.inputI && inputJ == node.inputJ)
        val observer = Graph.Node.Observe(from = node.from)
        return copy(
            nodes = (nodes + node.nodes + observer).distinctBy { it.id },
            biases = biases + GlobalAverageD2ToD1Bias.Mask(nodeId = observer.id, value = value),
        )
    }
}
