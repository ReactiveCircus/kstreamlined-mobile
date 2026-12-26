package io.github.reactivecircus.routebinding.compiler.fir

import dev.zacsweers.metro.compiler.api.GraphContribution
import dev.zacsweers.metro.compiler.api.fir.FirContributionProvider
import io.github.reactivecircus.routebinding.compiler.ClassIds
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.extensions.FirDeclarationPredicateRegistrar
import org.jetbrains.kotlin.fir.extensions.predicate.LookupPredicate
import org.jetbrains.kotlin.fir.extensions.predicateBasedProvider
import org.jetbrains.kotlin.fir.symbols.impl.FirNamedFunctionSymbol
import org.jetbrains.kotlin.name.ClassId

internal class RouteBindingContributionExtension(
    private val session: FirSession,
) : FirContributionProvider {
    private val hasRouteBindingAnnotation = LookupPredicate.BuilderContext.annotated(
        ClassIds.RouteBinding.Annotation.asSingleFqName(),
    )

    private val navEntryInstallerClassIds: List<ClassId> by lazy {
        session.predicateBasedProvider
            .getSymbolsByPredicate(hasRouteBindingAnnotation)
            .filterIsInstance<FirNamedFunctionSymbol>()
            .map { generateNavEntryInstallerClassId(it) }
    }

    override fun FirDeclarationPredicateRegistrar.registerPredicates() {
        register(hasRouteBindingAnnotation)
    }

    override fun getContributions(scopeClassId: ClassId): List<GraphContribution> {
        if (scopeClassId != ClassIds.Metro.AppScope) return emptyList()
        return navEntryInstallerClassIds.map { classId ->
            GraphContribution.GeneratedMarker(
                contributingClassId = classId,
                scope = scopeClassId,
            )
        }
    }
}
