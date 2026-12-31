package com.wsr.knist.scope.processor

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.symbol.Modifier
import com.google.devtools.ksp.symbol.Variance

class ScopeOpProcessor(private val codeGenerator: CodeGenerator) : SymbolProcessor {
    override fun process(resolver: Resolver): List<KSAnnotated> {
        val functions = resolver
            .getSymbolsWithAnnotation("com.wsr.knist.scope.annotation.ScopeOp")
            .filterIsInstance<KSFunctionDeclaration>()
            .toList()

        if (functions.isNotEmpty()) {
            val file = codeGenerator.createNewFile(
                dependencies = Dependencies(
                    aggregating = true,
                    *functions.mapNotNull { it.containingFile }.toTypedArray(),
                ),
                packageName = "com.wsr.knist.iotype.core",
                fileName = "IOScope",
            )
            val ops = functions.mapNotNull { it.toOpsInfoOrNull() }
            file.bufferedWriter().use { it.write(generateIOScopeFile(ops)) }
        }

        return emptyList()
    }

    private fun KSFunctionDeclaration.toOpsInfoOrNull(): OpsInfo? {
        return OpsInfo(
            fqn = qualifiedName?.asString() ?: return null,
            modifiers = buildList {
                add("inline")
                if (Modifier.OPERATOR in modifiers) add("operator")
                if (Modifier.INFIX in modifiers) add("infix")
            }
                .joinToString(separator = " "),
            receiver = extensionReceiver?.resolve()?.toFqnString(),
            params = parameters.map { it.toParam() },
            returnType = returnType?.resolve()?.toFqnString() ?: return null,
        )
    }

    private fun KSValueParameter.toParam(): Param = Param(
        name = name!!.asString(),
        type = type.resolve().toFqnString(),
        default = annotations
            .find { it.shortName.asString() == "ScopeOpDefault" }
            ?.arguments?.firstOrNull()?.value as? String,
    )

    // 例: Batch<IOType.D1> -> com.wsr.knist.iotype.batch.Batch<com.wsr.knist.iotype.core.IOType.D1>
    private fun KSType.toFqnString(): String {
        val fqn = declaration.qualifiedName?.asString() ?: declaration.simpleName.asString()
        val args = when {
            arguments.isEmpty() -> ""

            else -> arguments.joinToString(prefix = "<", separator = ", ", postfix = ">") { arg ->
                when (arg.variance) {
                    Variance.STAR -> "*"
                    else -> arg.type?.resolve()?.toFqnString() ?: "*"
                }
            }
        }
        return "$fqn$args" + if (isMarkedNullable) "?" else ""
    }
}
