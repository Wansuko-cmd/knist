package com.wsr.knist.iotype

import com.wsr.knist.iotype.core.IOScope
import com.wsr.knist.iotype.core.IOType

// 手動実装用
interface IOScopeImpl {
    val scope: IOScope

    fun IOType.D1.softmax(): IOType.D1.Local = with(scope) {
        val max = max()
        val exp = (this@softmax - max).exp()
        val sum = exp.sum()
        return exp / sum
    }
}
