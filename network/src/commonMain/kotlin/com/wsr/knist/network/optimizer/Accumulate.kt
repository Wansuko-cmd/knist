package com.wsr.knist.network.optimizer

import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.clone
import com.wsr.knist.iotype.core.elementwise.operation.plus.plus
import kotlinx.serialization.Serializable

fun Optimizer.D1.accumulate(stepUnit: Int): Optimizer.D1 = if (stepUnit == 1) this else AccumulateD1(this, stepUnit)

fun Optimizer.D2.accumulate(stepUnit: Int): Optimizer.D2 = if (stepUnit == 1) this else AccumulateD2(this, stepUnit)

fun Optimizer.D3.accumulate(stepUnit: Int): Optimizer.D3 = if (stepUnit == 1) this else AccumulateD3(this, stepUnit)

fun Optimizer.D4.accumulate(stepUnit: Int): Optimizer.D4 = if (stepUnit == 1) this else AccumulateD4(this, stepUnit)

@Serializable
internal class AccumulateD1(private val inner: Optimizer.D1, private val stepUnit: Int) : Optimizer.D1() {
    private var acc: IOType.D1.Global? = null
    private var pending: Int = 0

    override fun IOScope.adapt(weight: IOType.D1, dw: IOType.D1): IOType.D1 {
        acc = (if (acc == null) dw.clone() else acc!!.toLocal() + dw).toGlobal()
        if (++pending < stepUnit) return weight

        val avg = acc!!.toLocal() / stepUnit.toFloat()
        acc = null
        pending = 0
        return inner.adapt(weight, avg)
    }
}

@Serializable
internal class AccumulateD2(private val inner: Optimizer.D2, private val stepUnit: Int) : Optimizer.D2() {
    private var acc: IOType.D2.Global? = null
    private var pending: Int = 0

    override fun IOScope.adapt(weight: IOType.D2, dw: IOType.D2): IOType.D2 {
        acc = (if (acc == null) dw.clone() else acc!!.toLocal() + dw).toGlobal()
        if (++pending < stepUnit) return weight

        val avg = acc!!.toLocal() / stepUnit.toFloat()
        acc = null
        pending = 0
        return inner.adapt(weight, avg)
    }
}

@Serializable
internal class AccumulateD3(private val inner: Optimizer.D3, private val stepUnit: Int) : Optimizer.D3() {
    private var acc: IOType.D3.Global? = null
    private var pending: Int = 0

    override fun IOScope.adapt(weight: IOType.D3, dw: IOType.D3): IOType.D3 {
        acc = (if (acc == null) dw.clone() else acc!!.toLocal() + dw).toGlobal()
        if (++pending < stepUnit) return weight

        val avg = acc!!.toLocal() / stepUnit.toFloat()
        acc = null
        pending = 0
        return inner.adapt(weight, avg)
    }
}

@Serializable
internal class AccumulateD4(private val inner: Optimizer.D4, private val stepUnit: Int) : Optimizer.D4() {
    private var acc: IOType.D4.Global? = null
    private var pending: Int = 0

    override fun IOScope.adapt(weight: IOType.D4, dw: IOType.D4): IOType.D4 {
        acc = (if (acc == null) dw.clone() else acc!!.toLocal() + dw).toGlobal()
        if (++pending < stepUnit) return weight

        val avg = acc!!.toLocal() / stepUnit.toFloat()
        acc = null
        pending = 0
        return inner.adapt(weight, avg)
    }
}
