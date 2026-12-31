package com.wsr.knist.iotype.batch.elementwise.math

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d3
import com.wsr.knist.iotype.batch.elementwise.operation.minus.minus
import com.wsr.knist.iotype.batch.elementwise.operation.times.times
import com.wsr.knist.iotype.batch.i
import com.wsr.knist.iotype.batch.j
import com.wsr.knist.iotype.batch.k
import com.wsr.knist.iotype.batch.shape.toBatch
import com.wsr.knist.iotype.batch.shape.toD4
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.elementwise.math.softmax
import com.wsr.knist.iotype.core.shape.reshapeToD2
import com.wsr.knist.iotype.core.shape.reshapeToD4
import com.wsr.knist.scope.annotation.ScopeOp
import com.wsr.knist.scope.annotation.ScopeOpDefault
import kotlin.jvm.JvmName

@JvmName("batchD3sExp")
@ScopeOp
fun Batch<IOType.D3>.exp(): Batch<IOType.D3.Global> {
    val result = Backend.exp(x = value)
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sLn")
@ScopeOp
fun Batch<IOType.D3>.ln(@ScopeOpDefault("1e-7f")e: Float = 1e-7f): Batch<IOType.D3.Global> {
    val result = Backend.ln(x = value, e = e)
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sPow")
@ScopeOp
fun Batch<IOType.D3>.pow(n: Int): Batch<IOType.D3.Global> {
    val result = Backend.pow(x = value, n = n)
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sSigmoid")
@ScopeOp
fun Batch<IOType.D3>.sigmoid(): Batch<IOType.D3.Global> = Batch.d3(size, shape, Backend.sigmoid(value))

@JvmName("batchD3sSoftmax")
@ScopeOp
fun Batch<IOType.D3>.softmax(): Batch<IOType.D3.Global> {
    val result = toD4().reshapeToD2(i = size, j = step).softmax(axis = 1).value
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sSoftmaxWithAxis")
@ScopeOp
fun Batch<IOType.D3>.softmax(axis: Int): Batch<IOType.D3.Global> {
    val result = toD4().softmax(axis = axis + 1).value
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sSqrt")
@ScopeOp
fun Batch<IOType.D3>.sqrt(@ScopeOpDefault("1e-7f")e: Float = 1e-7f): Batch<IOType.D3.Global> {
    val result = Backend.sqrt(x = value, e = e)
    return Batch.d3(size, shape, result)
}

@JvmName("batchD3sTanh")
@ScopeOp
fun Batch<IOType.D3>.tanh(): Batch<IOType.D3.Global> = 2f * (this * 2f).sigmoid() - 1f
