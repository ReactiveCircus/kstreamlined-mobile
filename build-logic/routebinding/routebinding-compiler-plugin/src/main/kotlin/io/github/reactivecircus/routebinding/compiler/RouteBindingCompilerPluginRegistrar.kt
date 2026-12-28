package io.github.reactivecircus.routebinding.compiler

import io.github.reactivecircus.routebinding.compiler.fir.RouteBindingFirExtensionRegistrar
import io.github.reactivecircus.routebinding.compiler.ir.RouteBindingIrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.cli.common.messages.MessageCollector
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.config.AnalysisFlags
import org.jetbrains.kotlin.config.CommonConfigurationKeys
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.config.JVMConfigurationKeys
import org.jetbrains.kotlin.config.MessageCollectorAccess
import org.jetbrains.kotlin.config.languageVersionSettings
import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrarAdapter

public class RouteBindingCompilerPluginRegistrar : CompilerPluginRegistrar() {
    override val pluginId: String get() = RouteBindingPluginId

    override val supportsK2: Boolean get() = true

    override fun ExtensionStorage.registerExtensions(configuration: CompilerConfiguration) {
        @OptIn(MessageCollectorAccess::class)
        val messageCollector = configuration[CommonConfigurationKeys.MESSAGE_COLLECTOR_KEY, MessageCollector.NONE]

        FirExtensionRegistrarAdapter.registerExtension(RouteBindingFirExtensionRegistrar)

        val isHeaderMode = configuration.languageVersionSettings.getFlag(AnalysisFlags.headerMode) ||
            configuration.getBoolean(JVMConfigurationKeys.SKIP_BODIES)
        if (!isHeaderMode) {
            IrGenerationExtension.registerExtension(
                extension = RouteBindingIrGenerationExtension(
                    messageCollector = messageCollector,
                ),
            )
        }
    }
}
