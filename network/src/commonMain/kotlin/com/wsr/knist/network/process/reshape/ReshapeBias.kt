package com.wsr.knist.network.process.reshape

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.elementwise.operation.times.times
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.network.Graph
import com.wsr.knist.network.GraphBuilder
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.GraphId
import kotlin.jvm.JvmName
import kotlinx.serialization.Serializable

@JvmName("createReshapeBiasD2")
context(scope: IOScope)
fun List<ReshapeBias.D2>.create(input: Batch<IOType.D2>, env: GraphEnv): Batch<IOType.D2>? {
    val iterator = iterator()
    if (!iterator.hasNext()) return null
    var acc = with(iterator.next()) { scope.create(input, env) }
    while (iterator.hasNext()) {
        acc *= with(iterator.next()) { scope.create(input, env) }
    }
    return acc
}

@JvmName("createReshapeBiasD3")
context(scope: IOScope)
fun List<ReshapeBias.D3>.create(input: Batch<IOType.D3>, env: GraphEnv): Batch<IOType.D3>? {
    val iterator = iterator()
    if (!iterator.hasNext()) return null
    var acc = with(iterator.next()) { scope.create(input, env) }
    while (iterator.hasNext()) {
        acc *= with(iterator.next()) { scope.create(input, env) }
    }
    return acc
}

interface ReshapeBias {
    interface D2 : ReshapeBias {
        fun IOScope.create(input: Batch<IOType.D2>, env: GraphEnv): Batch<IOType.D2>

        @Serializable
        data class Mask(val nodeId: GraphId, val value: Float) : D2 {
            override fun IOScope.create(input: Batch<IOType.D2>, env: GraphEnv): Batch<IOType.D2> {
                val target: Batch<IOType.D2> = env[nodeId]
                return target.eq(value).eq(0f)
            }
        }

        data class Builder(val inputI: Int, val inputJ: Int, val nodes: List<Graph.Node> = emptyList(), val biases: List<D2> = emptyList()) {
            fun mask(node: GraphBuilder.Node.D2, value: Float): Builder {
                require(inputI == node.inputI && inputJ == node.inputJ)
                val observer = Graph.Node.Observe(from = node.from)
                return copy(
                    nodes = (nodes + node.nodes + observer).distinctBy { it.id },
                    biases = biases + Mask(nodeId = observer.id, value = value),
                )
            }
        }
    }

    interface D3 : ReshapeBias {
        fun IOScope.create(input: Batch<IOType.D3>, env: GraphEnv): Batch<IOType.D3>

        @Serializable
        data class Mask(val nodeId: GraphId, val value: Float) : D3 {
            override fun IOScope.create(input: Batch<IOType.D3>, env: GraphEnv): Batch<IOType.D3> {
                val target: Batch<IOType.D3> = env[nodeId]
                return target.eq(value).eq(0f)
            }
        }

        data class Builder(val inputI: Int, val inputJ: Int, val inputK: Int, val nodes: List<Graph.Node> = emptyList(), val biases: List<D3> = emptyList()) {
            fun mask(node: GraphBuilder.Node.D3, value: Float): Builder {
                require(inputI == node.inputI && inputJ == node.inputJ && inputK == node.inputK)
                val observer = Graph.Node.Observe(from = node.from)
                return copy(
                    nodes = (nodes + node.nodes + observer).distinctBy { it.id },
                    biases = biases + Mask(nodeId = observer.id, value = value),
                )
            }
        }
    }
}
