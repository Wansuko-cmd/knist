package com.wsr.knist.network.output.softmax

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.shape.toD2
import com.wsr.knist.iotype.batch.unaryMinus
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.network.GraphBuilder
import com.wsr.knist.network.GraphScope.addOutput
import com.wsr.knist.network.converter.Converter
import com.wsr.knist.network.converter.raw.RawD2
import com.wsr.knist.network.output.Output
import com.wsr.knist.network.output.TResult
import kotlinx.serialization.Serializable

@Serializable
internal class SoftmaxWithLossAxisD2 internal constructor(val outputI: Int, val outputJ: Int, val axis: Int, val temperature: Float) : Output.D2() {
    private val axisT = when (axis) {
        0, 1 -> if (axis == 0) 1 else 0
        else -> throw IllegalArgumentException("SoftmaxWithLossAxisD2 axis is $axis, not 0 or 1.")
    }

    override fun IOScope.expect(input: Batch<IOType.D2>): Batch<IOType.D2> {
        val input = input / temperature
        return input.softmax(axis = axis)
    }

    override fun IOScope.train(input: Batch<IOType.D2>, label: (Batch<IOType.D2>) -> Batch<IOType.D2>): TResult<IOType.D2> {
        val input = input / temperature
        val output = input.softmax(axis = axis)

        val label = label(output)
        val mask = label.sum(axis = axis) gt 0f

        // -Σ y * log(p)
        val losses = -(output.ln(1e-7f) * label).sum(axis = axis)
        val maskedLosses = losses * mask

        // 有効値のみの平均を取る
        val loss = maskedLosses.toD2().sum() / mask.toD2().sum()

        val delta = (output - label).times(other = mask, axis = axisT) / temperature
        return TResult(loss = loss, delta = delta)
    }
}

fun GraphBuilder.Node.D2.softmaxWithLoss(axis: Int, temperature: Float = 1f): GraphBuilder.Result.Sink1<Batch<IOType.D2>> {
    val output = when (axis) {
        0, 1 -> SoftmaxWithLossAxisD2(
            outputI = inputI,
            outputJ = inputJ,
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
        converter = RawD2(inputI, inputJ),
    )
}

fun <O> GraphBuilder.Node.D2.softmaxWithLoss(axis: Int, temperature: Float = 1f, converter: GraphBuilder.Node.D2.() -> Converter.D2<O>): GraphBuilder.Result.Sink1<O> {
    val output = when (axis) {
        0, 1 -> SoftmaxWithLossAxisD2(
            outputI = inputI,
            outputJ = inputJ,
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
