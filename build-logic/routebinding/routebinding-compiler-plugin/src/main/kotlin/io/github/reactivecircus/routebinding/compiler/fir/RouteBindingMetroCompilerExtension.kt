package io.github.reactivecircus.routebinding.compiler.fir

import dev.zacsweers.metro.compiler.api.MetroCompilerExtension
import dev.zacsweers.metro.compiler.api.MetroExtensionRegistrar

public class RouteBindingMetroCompilerExtension : MetroCompilerExtension {
    override fun MetroExtensionRegistrar.register() {
        firDeclarations(::RouteBindingDeclarationGenerationExtension)
        if (!options.generateClassesInIr) {
            firContributions(::RouteBindingContributionExtension)
        }
    }
}
