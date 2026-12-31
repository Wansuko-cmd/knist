package com.wsr.knist.network.output.softmax

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.shape.toD3
import com.wsr.knist.iotype.batch.unaryMinus
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.network.GraphBuilder
import com.wsr.knist.network.GraphScope.addOutput
import com.wsr.knist.network.converter.Converter
import com.wsr.knist.network.converter.raw.RawD3
import com.wsr.knist.network.output.Output
import com.wsr.knist.network.output.TResult
import kotlinx.serialization.Serializable

@Serializable
internal class SoftmaxWithLossAxisD3 internal constructor(val outputI: Int, val outputJ: Int, val outputK: Int, val axis: Int, val temperature: Float) : Output.D3() {
    private val axis1 = when (axis) {
        0 -> 1
        1, 2 -> 0
        else -> throw IllegalArgumentException("SoftmaxWithLossAxisD3 axis is $axis, not 0, 1 or 2.")
    }
    private val axis2 = when (axis) {
        0, 1 -> 2
        else -> 1
    }

    override fun IOScope.expect(input: Batch<IOType.D3>): Batch<IOType.D3> {
        val input = input / temperature
        return input.softmax(axis = axis)
    }

    override fun IOScope.train(input: Batch<IOType.D3>, label: (Batch<IOType.D3>) -> Batch<IOType.D3>): TResult<IOType.D3> {
        val input = input / temperature
        val output = input.softmax(axis = axis)

        val label = label(output)
        val mask = label.sum(axis = axis) gt 0f

        // -Σ y * log(p)
        val losses = -(output.ln(1e-7f) * label).sum(axis = axis)
        val maskedLosses = losses * mask

        // 有効値のみの平均を取る
        val loss = maskedLosses.toD3().sum() / mask.toD3().sum()

        val delta = (output - label).times(other = mask, axis1 = axis1, axis2 = axis2) / temperature
        return TResult(loss = loss, delta = delta)
    }
}

fun GraphBuilder.Node.D3.softmaxWithLoss(axis: Int, temperature: Float = 1f): GraphBuilder.Result.Sink1<Batch<IOType.D3>> {
    val output = when (axis) {
        0, 1, 2 -> SoftmaxWithLossAxisD3(
            outputI = inputI,
            outputJ = inputJ,
            outputK = inputK,
            axis = axis,
            temperature = temperature,
        )

        else -> throw IllegalStateException(
            """
            invalid parameter.
            axis: $axis
            """.trimIndent(),
        )
    }
    return addOutput(
        output = output,
        converter = RawD3(inputI, inputJ, inputK),
    )
}

fun <O> GraphBuilder.Node.D3.softmaxWithLoss(axis: Int, temperature: Float = 1f, converter: GraphBuilder.Node.D3.() -> Converter.D3<O>): GraphBuilder.Result.Sink1<O> {
    val output = when (axis) {
        0, 1, 2 -> SoftmaxWithLossAxisD3(
            outputI = inputI,
            outputJ = inputJ,
            outputK = inputK,
            axis = axis,
            temperature = temperature,
        )

        else -> throw IllegalStateException(
            """
            invalid parameter.
            axis: $axis
            """.trimIndent(),
        )
    }
    return addOutput(
        output = output,
        converter = converter(),
    )
}
