package io.github.reactivecircus.routebinding.compiler.ir

import io.github.reactivecircus.routebinding.compiler.ClassIds
import io.github.reactivecircus.routebinding.compiler.ir.symbols.Nav3Symbols
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.cli.common.messages.MessageCollector
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment

internal class RouteBindingIrGenerationExtension(
    private val messageCollector: MessageCollector,
) : IrGenerationExtension {
    override fun generate(moduleFragment: IrModuleFragment, pluginContext: IrPluginContext) {
        val navEntryInstallerClasses = buildList {
            for (file in moduleFragment.files) {
                for (declaration in file.declarations) {
                    if (declaration is IrClass &&
                        declaration.origin == RouteBindingOrigins.NavEntryInstallerClassDeclaration
                    ) {
                        add(declaration)
                    }
                }
            }
        }
        if (navEntryInstallerClasses.isEmpty()) return

        val nav3Symbols = Nav3Symbols.create(
            pluginContext,
            messageCollector,
            entryProviderScopeClassId = ClassIds.Nav3.EntryProviderScope,
        )
        if (nav3Symbols == null) return

        val transformer = RouteBindingClassTransformer(
            pluginContext = pluginContext,
            nav3Symbols = nav3Symbols,
        )
        for (irClass in navEntryInstallerClasses) {
            transformer.transform(irClass)
        }
    }
}
