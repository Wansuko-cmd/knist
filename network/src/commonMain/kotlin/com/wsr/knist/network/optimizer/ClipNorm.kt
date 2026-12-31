package com.wsr.knist.network.optimizer

import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import kotlinx.serialization.Serializable

fun Optimizer.D1.clipNorm(maxNorm: Float): Optimizer.D1 = if (maxNorm == Float.MAX_VALUE) this else ClipNormD1(this, maxNorm)

fun Optimizer.D2.clipNorm(maxNorm: Float): Optimizer.D2 = if (maxNorm == Float.MAX_VALUE) this else ClipNormD2(this, maxNorm)

fun Optimizer.D3.clipNorm(maxNorm: Float): Optimizer.D3 = if (maxNorm == Float.MAX_VALUE) this else ClipNormD3(this, maxNorm)

fun Optimizer.D4.clipNorm(maxNorm: Float): Optimizer.D4 = if (maxNorm == Float.MAX_VALUE) this else ClipNormD4(this, maxNorm)

@Serializable
internal class ClipNormD1(private val inner: Optimizer.D1, private val maxNorm: Float) : Optimizer.D1() {
    override fun IOScope.adapt(weight: IOType.D1, dw: IOType.D1): IOType.D1 {
        val norm = dw.pow(2).sum().sqrt()
        val scale = maxNorm / norm
        val clipped = scale.where(condition = scale lt 1f, onFalse = 1f)
        return inner.adapt(weight, dw * clipped)
    }
}

@Serializable
internal class ClipNormD2(private val inner: Optimizer.D2, private val maxNorm: Float) : Optimizer.D2() {
    override fun IOScope.adapt(weight: IOType.D2, dw: IOType.D2): IOType.D2 {
        val norm = dw.pow(2).sum().sqrt()
        val scale = maxNorm / norm
        val clipped = scale.where(condition = scale lt 1f, onFalse = 1f)
        return inner.adapt(weight, dw * clipped)
    }
}

@Serializable
internal class ClipNormD3(private val inner: Optimizer.D3, private val maxNorm: Float) : Optimizer.D3() {
    override fun IOScope.adapt(weight: IOType.D3, dw: IOType.D3): IOType.D3 {
        val norm = dw.pow(2).sum().sqrt()
        val scale = maxNorm / norm
        val clipped = scale.where(condition = scale lt 1f, onFalse = 1f)
        return inner.adapt(weight, dw * clipped)
    }
}

@Serializable
internal class ClipNormD4(private val inner: Optimizer.D4, private val maxNorm: Float) : Optimizer.D4() {
    override fun IOScope.adapt(weight: IOType.D4, dw: IOType.D4): IOType.D4 {
        val norm = dw.pow(2).sum().sqrt()
        val scale = maxNorm / norm
        val clipped = scale.where(condition = scale lt 1f, onFalse = 1f)
        return inner.adapt(weight, dw * clipped)
    }
}
