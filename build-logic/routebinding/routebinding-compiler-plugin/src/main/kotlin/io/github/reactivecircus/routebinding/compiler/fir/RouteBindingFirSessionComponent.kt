package io.github.reactivecircus.routebinding.compiler.fir

import io.github.reactivecircus.routebinding.compiler.ClassIds
import org.jetbrains.kotlin.descriptors.Visibilities
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.getAnnotationByClassId
import org.jetbrains.kotlin.fir.declarations.getKClassArgument
import org.jetbrains.kotlin.fir.extensions.FirDeclarationPredicateRegistrar
import org.jetbrains.kotlin.fir.extensions.FirExtensionSessionComponent
import org.jetbrains.kotlin.fir.extensions.predicate.LookupPredicate
import org.jetbrains.kotlin.fir.extensions.predicateBasedProvider
import org.jetbrains.kotlin.fir.symbols.impl.FirNamedFunctionSymbol
import org.jetbrains.kotlin.fir.types.classId
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.name.StandardClassIds

internal class RouteBindingFirSessionComponent(
    session: FirSession,
) : FirExtensionSessionComponent(session) {
    private val hasRouteBindingAnnotation = LookupPredicate.BuilderContext.annotated(
        ClassIds.RouteBinding.Annotation.asSingleFqName(),
    )

    val routeBindingFunctions: List<FirNamedFunctionSymbol> by lazy {
        session.predicateBasedProvider
            .getSymbolsByPredicate(hasRouteBindingAnnotation)
            .filterIsInstance<FirNamedFunctionSymbol>()
    }

    val topLevelFunctionsByCallableId: Map<CallableId, List<FirNamedFunctionSymbol>> by lazy {
        routeBindingFunctions
            .filter { it.callableId.classId == null }
            .groupBy { it.callableId }
    }

    val validTopLevelFunctionsByInstallerClassId: Map<ClassId, FirNamedFunctionSymbol> by lazy {
        routeBindingFunctions
            .filter { it.callableId.classId == null && it.rawStatus.visibility != Visibilities.Private }
            .groupBy { generateNavEntryInstallerClassId(it) }
            .mapNotNull { [classId, functions] ->
                functions.singleOrNull()?.let { classId to it }
            }
            .toMap()
    }

    val functionsByRouteClassId: Map<ClassId, List<FirNamedFunctionSymbol>> by lazy {
        routeBindingFunctions
            .mapNotNull { symbol ->
                val routeClassId = symbol
                    .getAnnotationByClassId(ClassIds.RouteBinding.Annotation, session)
                    ?.getKClassArgument(routeArgName)
                    ?.classId
                    ?.takeIf { it != StandardClassIds.Nothing }
                    ?: return@mapNotNull null
                routeClassId to symbol
            }
            .groupBy(keySelector = { it.first }, valueTransform = { it.second })
    }

    override fun FirDeclarationPredicateRegistrar.registerPredicates() {
        register(hasRouteBindingAnnotation)
    }
}

internal val FirSession.routeBindingSessionComponent: RouteBindingFirSessionComponent
    by FirSession.sessionComponentAccessor()

private val routeArgName = Name.identifier("route")
