package io.github.reactivecircus.routebinding.compiler.fir

import io.github.reactivecircus.routebinding.compiler.ClassIds
import org.jetbrains.kotlin.fir.backend.FirMetadataSource
import org.jetbrains.kotlin.fir.declarations.FirDeclaration
import org.jetbrains.kotlin.fir.declarations.FirDeclarationDataKey
import org.jetbrains.kotlin.fir.declarations.FirDeclarationDataRegistry
import org.jetbrains.kotlin.fir.declarations.getKClassArgument
import org.jetbrains.kotlin.fir.symbols.impl.FirNamedFunctionSymbol
import org.jetbrains.kotlin.fir.types.classId
import org.jetbrains.kotlin.fir.types.coneType
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.name.StandardClassIds

internal class RouteBindingTargetData(
    val sourceFunctionSymbol: FirNamedFunctionSymbol,
) {
    object Attribute : FirDeclarationDataKey()

    fun resolveRouteClassId(): ClassId? =
        findRouteBindingAnnotation()
            ?.getKClassArgument(routeArgName)
            ?.classId
            ?.takeIf { it != StandardClassIds.Nothing }

    fun resolveMetadataProviderClassId(): ClassId? =
        findRouteBindingAnnotation()
            ?.getKClassArgument(metadataProviderArgName)
            ?.classId
            ?.takeIf { it != StandardClassIds.Nothing }

    private fun findRouteBindingAnnotation() =
        sourceFunctionSymbol.resolvedAnnotationsWithArguments.firstOrNull {
            it.annotationTypeRef.coneType.classId == ClassIds.RouteBinding.Annotation
        }
}

internal var FirDeclaration.routeBindingTargetData: RouteBindingTargetData?
    by FirDeclarationDataRegistry.data(RouteBindingTargetData.Attribute)

internal val IrClass.routeBindingTargetData: RouteBindingTargetData?
    get() = (metadata as? FirMetadataSource.Class)?.fir?.routeBindingTargetData

private val routeArgName = Name.identifier("route")
private val metadataProviderArgName = Name.identifier("metadataProvider")
