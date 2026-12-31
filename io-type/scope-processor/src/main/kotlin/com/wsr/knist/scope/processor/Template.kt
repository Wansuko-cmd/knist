package com.wsr.knist.scope.processor

// 例: $modifiers fun $receiver.$fqn($params): $returnType
internal data class OpsInfo(val fqn: String, val modifiers: String, val receiver: String?, val params: List<Param>, val returnType: String) {
    val alias = "_" + fqn.removePrefix("com.wsr.knist.").replace('.', '_')
    val shouldBeLocal = returnType.removeSuffix(">").endsWith(".Global")

    // 例: inline fun com.wsr.knist.iotype.core.IOType.D1.exp(): com.wsr.knist.iotype.core.IOType.D1.Local
    val signature = run {
        val name = fqn.substringAfterLast('.')
        val receiverPrefix = if (receiver != null) "$receiver." else ""
        val scopeReturnType = if (shouldBeLocal) returnType.replace(".Global", ".Local") else returnType
        "$modifiers fun $receiverPrefix$name(${params.joinToString(", ") { it.declaration }}): $scopeReturnType"
    }
}

internal data class Param(val name: String, val type: String, val default: String?) {
    val declaration = "$name: $type" + if (default != null) " = $default" else ""
}

internal fun generateIOScopeFile(ops: List<OpsInfo>): String = buildString {
    """
    @file:OptIn(kotlin.experimental.ExperimentalTypeInference::class)
    
    package com.wsr.knist.iotype.core
    
    import com.wsr.knist.buffer.BufferScope
    import com.wsr.knist.iotype.IOScopeImpl
    import com.wsr.knist.iotype.batch.toLocal
    """.trimIndent().also(::appendLine)
    ops.distinctBy { it.fqn }.forEach {
        "import ${it.fqn} as ${it.alias}".also(::appendLine)
    }
    appendLine()

    """
    @Suppress("NOTHING_TO_INLINE")
    class IOScope(val bufferScope: BufferScope) : IOScopeImpl() {
        override val scope: IOScope = this

        companion object {
            // 二重ラップ防止用(context parameterで優先順位を整える)
            context(scope: IOScope)
            inline fun <T> launch(block: IOScope.() -> T): T = scope.block()
        }
    """.trimIndent().also(::appendLine)

    ops.mapIndexed { index, op ->
        val prefix = if (op.receiver != null) "this." else ""
        """
        @kotlin.jvm.JvmName("_ioScopeImpl$index")
        ${op.signature} {
            val result = $prefix${op.alias}(${op.params.joinToString(", ") { it.name }})
            return ${if (op.shouldBeLocal) "result.toLocal()" else "result.also { bufferScope.register(it.value) }"}
        }
        """.trimIndent()
    }
        .forEach(::appendLine)

    """
    }
    inline fun <T> IOScope.Companion.launch(block: IOScope.() -> T): T {
        val bufferScope = BufferScope()
        val ioScope = IOScope(bufferScope)
        return bufferScope.use {
            val result = ioScope.block()
            bufferScope.remove(result)
            result
        }
    }
    @PublishedApi
    internal fun BufferScope.remove(target: Any?) {
        when(target) {
            is IOType -> remove(target.value)
            is com.wsr.knist.iotype.batch.Batch<*> -> remove(target.value)
            is Pair<*, *> -> {
                remove(target.first)
                remove(target.second)
            }
            is Triple<*, *, *> -> {
                remove(target.first)
                remove(target.second)
                remove(target.third)
            }
            is Iterable<*> -> target.forEach { remove(it) }
        }
    }
    """.trimIndent().also(::appendLine)
}
