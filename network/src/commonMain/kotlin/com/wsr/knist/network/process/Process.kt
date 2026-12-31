package com.wsr.knist.network.process

import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.network.GraphEnv
import com.wsr.knist.network.optimizer.Optimizer

sealed interface Process {
    val id: String
    val inputShape: List<Int>
    val outputShape: List<Int>

    @Suppress("FunctionName")
    fun IOScope._expect(input: Batch<IOType>, env: GraphEnv): Batch<IOType>

    @Suppress("FunctionName")
    fun IOScope._train(input: Batch<IOType>, env: GraphEnv, calcDelta: IOScope.(Batch<IOType>) -> Batch<IOType>): Batch<IOType>

    fun update(optimizer: Optimizer) {}
}
