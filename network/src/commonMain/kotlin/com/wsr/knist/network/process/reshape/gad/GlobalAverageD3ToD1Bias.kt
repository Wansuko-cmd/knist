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
fun List<GlobalAverageD3ToD1Bias>.create(input: Batch<IOType.D3>, env: GraphEnv): Batch<IOType.D3>? {
    val iterator = iterator()
    if (!iterator.hasNext()) return null
    var acc = with(iterator.next()) { scope.create(input, env) }
    while (iterator.hasNext()) {
        acc *= with(iterator.next()) { scope.create(input, env) }
    }
    return acc
}

interface GlobalAverageD3ToD1Bias {
    fun IOScope.create(input: Batch<IOType.D3>, env: GraphEnv): Batch<IOType.D3>

    @Serializable
    data class Mask(val nodeId: GraphId, val value: Float) : GlobalAverageD3ToD1Bias {
        override fun IOScope.create(input: Batch<IOType.D3>, env: GraphEnv): Batch<IOType.D3> {
            val target: Batch<IOType.D3> = env[nodeId]
            return target.eq(value).eq(0f)
        }
    }
}

data class GlobalAverageD3ToD1BiasBuilder(
    val inputI: Int,
    val inputJ: Int,
    val inputK: Int,
    val nodes: List<Graph.Node> = emptyList(),
    val biases: List<GlobalAverageD3ToD1Bias> = emptyList(),
) {
    fun mask(node: GraphBuilder.Node.D3, value: Float): GlobalAverageD3ToD1BiasBuilder {
        require(inputI == node.inputI && inputJ == node.inputJ && inputK == node.inputK)
        val observer = Graph.Node.Observe(from = node.from)
        return copy(
            nodes = (nodes + node.nodes + observer).distinctBy { it.id },
            biases = biases + GlobalAverageD3ToD1Bias.Mask(nodeId = observer.id, value = value),
        )
    }
}
