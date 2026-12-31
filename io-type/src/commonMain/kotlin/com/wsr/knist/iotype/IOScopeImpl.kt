package com.wsr.knist.iotype

import com.wsr.knist.buffer.Backend
import com.wsr.knist.iotype.batch.Batch
import com.wsr.knist.iotype.batch.d1
import com.wsr.knist.iotype.batch.d2
import com.wsr.knist.iotype.batch.d3
import com.wsr.knist.iotype.batch.i
import com.wsr.knist.iotype.batch.j
import com.wsr.knist.iotype.batch.shape.toD2
import com.wsr.knist.iotype.batch.shape.toD3
import com.wsr.knist.iotype.batch.shape.toD4
import com.wsr.knist.iotype.batch.toLocal
import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType
import com.wsr.knist.iotype.core.shape.reshapeToD2
import kotlin.jvm.JvmName

// 手動実装用
abstract class IOScopeImpl {
    abstract val scope: IOScope

    fun IOType.D1.softmax(): IOType.D1.Local = with(scope) {
        val max = max()
        val exp = (this@softmax - max).exp()
        val sum = exp.sum()
        exp / sum
    }

    fun IOType.D2.softmax(): IOType.D2.Local = with(scope) {
        val max = max()
        val exp = (this@softmax - max).exp()
        val sum = exp.sum()
        exp / sum
    }

    fun IOType.D2.softmax(axis: Int): IOType.D2.Local = with(scope) {
        val max = max(axis = axis)
        val exp = this@softmax.minus(other = max, axis = if (axis == 0) 1 else 0).exp()
        val sum = exp.sum(axis = axis)
        exp.div(other = sum, axis = if (axis == 0) 1 else 0)
    }

    fun IOType.D3.softmax(): IOType.D3.Local = with(scope) {
        val max = max()
        val exp = (this@softmax - max).exp()
        val sum = exp.sum()
        exp / sum
    }

    fun IOType.D3.softmax(axis: Int): IOType.D3.Local = with(scope) {
        val axis1 = when (axis) {
            0 -> 1
            else -> 0
        }
        val axis2 = when (axis) {
            0, 1 -> 2
            else -> 1
        }
        val max = max(axis = axis)
        val exp = this@softmax.minus(other = max, axis1 = axis1, axis2 = axis2).exp()
        val sum = exp.sum(axis = axis)
        exp.div(other = sum, axis1 = axis1, axis2 = axis2)
    }

    fun IOType.D4.softmax(): IOType.D4.Local = with(scope) {
        val max = max()
        val exp = (this@softmax - max).exp()
        val sum = exp.sum()
        exp / sum
    }

    fun IOType.D4.softmax(axis: Int): IOType.D4.Local = with(scope) {
        val axis1 = when (axis) {
            0 -> 1
            else -> 0
        }
        val axis2 = when (axis) {
            0, 1 -> 2
            else -> 1
        }
        val axis3 = when (axis) {
            0, 1, 2 -> 3
            else -> 2
        }
        val max = max(axis = axis)
        val exp = this@softmax.minus(other = max, axis1 = axis1, axis2 = axis2, axis3 = axis3).exp()
        val sum = exp.sum(axis = axis)
        exp.div(other = sum, axis1 = axis1, axis2 = axis2, axis3 = axis3)
    }

    @JvmName("batchD1sSoftmax")
    fun Batch<IOType.D1>.softmax(): Batch<IOType.D1.Local> = with(scope) {
        val result = toD2().softmax(axis = 1).value
        Batch.d1(size, shape, result).toLocal()
    }

    @JvmName("batchD2sSoftmax")
    fun Batch<IOType.D2>.softmax(): Batch<IOType.D2.Local> = with(scope) {
        val result = toD3().reshapeToD2(i = size, j = step).softmax(axis = 1).value
        Batch.d2(size, shape, result).toLocal()
    }

    @JvmName("batchD2sSoftmaxWithAxis")
    fun Batch<IOType.D2>.softmax(axis: Int): Batch<IOType.D2.Local> = with(scope) {
        val result = toD3().softmax(axis = axis + 1).value
        Batch.d2(size, shape, result).toLocal()
    }

    @JvmName("batchD3sSoftmax")
    fun Batch<IOType.D3>.softmax(): Batch<IOType.D3.Local> = with(scope) {
        val result = toD4().reshapeToD2(i = size, j = step).softmax(axis = 1).value
        Batch.d3(size, shape, result).toLocal()
    }

    @JvmName("batchD3sSoftmaxWithAxis")
    fun Batch<IOType.D3>.softmax(axis: Int): Batch<IOType.D3.Local> = with(scope) {
        val result = toD4().softmax(axis = axis + 1).value
        Batch.d3(size, shape, result).toLocal()
    }

    @JvmName("batchD1sTanh")
    fun Batch<IOType.D1>.tanh(): Batch<IOType.D1.Local> = with(scope) {
        2f * (this@tanh * 2f).sigmoid() - 1f
    }

    @JvmName("batchD2sTanh")
    fun Batch<IOType.D2>.tanh(): Batch<IOType.D2.Local> = with(scope) {
        2f * (this@tanh * 2f).sigmoid() - 1f
    }

    @JvmName("batchD3sTanh")
    fun Batch<IOType.D3>.tanh(): Batch<IOType.D3.Local> = with(scope) {
        2f * (this@tanh * 2f).sigmoid() - 1f
    }

    @JvmName("batchD2sMatMulD2")
    fun Batch<IOType.D2>.matMul(other: IOType.D2, transA: Boolean = false, transB: Boolean = false): Batch<IOType.D2.Local> = with(scope) {
        val x = if (transA) this@matMul.transpose() else this@matMul
        val m = x.i
        val n = if (transB) other.i else other.j
        val k = x.j
        val result = Backend.matMul(
            x = x.value,
            transX = false,
            y = other.value,
            transY = transB,
            m = size * m,
            n = n,
            k = k,
            b = 1,
        )
        Batch.d2(size, m, n, result).toLocal()
    }
}
