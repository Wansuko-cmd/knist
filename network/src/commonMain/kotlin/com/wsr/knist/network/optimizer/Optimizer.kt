package com.wsr.knist.network.optimizer

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import kotlin.jvm.JvmName
import kotlinx.serialization.Serializable

interface Optimizer {
    fun d1(i: Int): D1
    fun d2(i: Int, j: Int): D2
    fun d3(i: Int, j: Int, k: Int): D3
    fun d4(i: Int, j: Int, k: Int, l: Int): D4

    @Serializable
    abstract class D1 {
        protected var step: Int = 0
            private set

        protected abstract fun IOScope.adapt(weight: IOType.D1, dw: IOType.D1): IOType.D1

        @JvmName("adaptWithIOScope")
        context(scope: IOScope)
        fun adapt(weight: IOType.D1, dw: IOType.D1): IOType.D1 = scope.adapt(weight, dw).also { step++ }

        context(scope: IOScope)
        fun adapt(weight: IOType.D1, dw: Batch<IOType.D1>): IOType.D1 = with(scope) { adapt(weight, dw.batchAverage()) }
    }

    @Serializable
    abstract class D2 {
        protected var step: Int = 0
            private set

        protected abstract fun IOScope.adapt(weight: IOType.D2, dw: IOType.D2): IOType.D2

        @JvmName("adaptWithIOScope")
        context(scope: IOScope)
        fun adapt(weight: IOType.D2, dw: IOType.D2): IOType.D2 = scope.adapt(weight, dw).also { step++ }

        context(scope: IOScope)
        fun adapt(weight: IOType.D2, dw: Batch<IOType.D2>): IOType.D2 = with(scope) { adapt(weight, dw.batchAverage()) }
    }

    @Serializable
    abstract class D3 {
        protected var step: Int = 0
            private set

        protected abstract fun IOScope.adapt(weight: IOType.D3, dw: IOType.D3): IOType.D3

        @JvmName("adaptWithIOScope")
        context(scope: IOScope)
        fun adapt(weight: IOType.D3, dw: IOType.D3): IOType.D3 = scope.adapt(weight, dw).also { step++ }

        context(scope: IOScope)
        fun adapt(weight: IOType.D3, dw: Batch<IOType.D3>): IOType.D3 = with(scope) { adapt(weight, dw.batchAverage()) }
    }

    @Serializable
    abstract class D4 {
        protected var step: Int = 0
            private set

        protected abstract fun IOScope.adapt(weight: IOType.D4, dw: IOType.D4): IOType.D4

        @JvmName("adaptWithIOScope")
        context(scope: IOScope)
        fun adapt(weight: IOType.D4, dw: IOType.D4): IOType.D4 = scope.adapt(weight, dw).also { step++ }

        context(scope: IOScope)
        fun adapt(weight: IOType.D4, dw: Batch<IOType.D4>): IOType.D4 = with(scope) { adapt(weight, dw.batchAverage()) }
    }
}
