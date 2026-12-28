package io.github.reactivecircus.routebinding.compiler.fir.diagnostics

import io.github.reactivecircus.routebinding.compiler.ClassIds
import io.github.reactivecircus.routebinding.compiler.fir.routeBindingSessionComponent
import org.jetbrains.kotlin.KtSourceElement
import org.jetbrains.kotlin.descriptors.ClassKind
import org.jetbrains.kotlin.descriptors.Visibilities
import org.jetbrains.kotlin.diagnostics.DiagnosticReporter
import org.jetbrains.kotlin.diagnostics.reportOn
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.analysis.checkers.MppCheckerKind
import org.jetbrains.kotlin.fir.analysis.checkers.context.CheckerContext
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirNamedFunctionChecker
import org.jetbrains.kotlin.fir.declarations.FirFunction
import org.jetbrains.kotlin.fir.declarations.FirNamedFunction
import org.jetbrains.kotlin.fir.declarations.FirValueParameter
import org.jetbrains.kotlin.fir.declarations.findArgumentByName
import org.jetbrains.kotlin.fir.declarations.getAnnotationByClassId
import org.jetbrains.kotlin.fir.declarations.getKClassArgument
import org.jetbrains.kotlin.fir.declarations.hasAnnotation
import org.jetbrains.kotlin.fir.declarations.utils.effectiveVisibility
import org.jetbrains.kotlin.fir.declarations.utils.nameOrSpecialName
import org.jetbrains.kotlin.fir.expressions.FirAnnotation
import org.jetbrains.kotlin.fir.resolve.getContainingClass
import org.jetbrains.kotlin.fir.resolve.providers.symbolProvider
import org.jetbrains.kotlin.fir.symbols.impl.FirRegularClassSymbol
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.fir.types.classId
import org.jetbrains.kotlin.fir.types.coneType
import org.jetbrains.kotlin.fir.types.constructClassLikeType
import org.jetbrains.kotlin.fir.types.isSubtypeOf
import org.jetbrains.kotlin.fir.types.renderReadable
import org.jetbrains.kotlin.name.Name
import java.util.EnumSet

internal object RouteBindingFunctionChecker : FirNamedFunctionChecker(MppCheckerKind.Common) {
    context(context: CheckerContext, reporter: DiagnosticReporter)
    override fun check(declaration: FirNamedFunction) {
        val session = context.session
        val annotation = declaration.getAnnotationByClassId(ClassIds.RouteBinding.Annotation, session) ?: return

        val functionName = declaration.nameOrSpecialName.asString()

        val isTopLevel = declaration.getContainingClass() == null
        if (!isTopLevel) {
            reporter.reportOn(
                declaration.source,
                RouteBindingDiagnostics.FUNCTION_MUST_BE_TOP_LEVEL,
                functionName,
            )
        } else {
            val sameNameFunctions = session.routeBindingSessionComponent
                .topLevelFunctionsByCallableId[declaration.symbol.callableId]
            if ((sameNameFunctions?.size ?: 0) > 1) {
                reporter.reportOn(
                    declaration.source,
                    RouteBindingDiagnostics.DUPLICATE_BINDING_FUNCTION_NAME,
                    functionName,
                )
            }
        }

        if (!declaration.hasAnnotation(ClassIds.Compose.Composable, session)) {
            reporter.reportOn(
                declaration.source,
                RouteBindingDiagnostics.FUNCTION_MUST_BE_COMPOSABLE,
                functionName,
            )
        }

        val visibility = declaration.effectiveVisibility.toVisibility()

        if (visibility == Visibilities.Private) {
            reporter.reportOn(
                declaration.source,
                RouteBindingDiagnostics.FUNCTION_CANNOT_BE_PRIVATE,
                functionName,
            )
        }
        if (visibility.isPublicAPI) {
            reporter.reportOn(
                declaration.source,
                RouteBindingDiagnostics.FUNCTION_CAN_BE_INTERNAL,
                functionName,
            )
        }

        checkRoute(declaration, annotation)
        checkParameterTypes(declaration, annotation, functionName)
        checkMetadataProvider(declaration, annotation)
    }

    context(context: CheckerContext, reporter: DiagnosticReporter)
    private fun checkRoute(declaration: FirNamedFunction, annotation: FirAnnotation) {
        val session = context.session
        val routeType = annotation.getKClassArgument(routeArgName) ?: return
        val routeClassId = routeType.classId ?: return
        val argumentSource = annotation.findArgumentByName(routeArgName)?.source ?: declaration.source

        val routeClassSymbol = session.symbolProvider.getClassLikeSymbolByClassId(routeClassId)
            as? FirRegularClassSymbol
        if (routeClassSymbol != null && routeClassSymbol.effectiveVisibility.privateApi) {
            reporter.reportOn(
                argumentSource,
                RouteBindingDiagnostics.ROUTE_CANNOT_BE_PRIVATE,
                routeClassId.shortClassName.asString(),
            )
        }

        val bindingsForRoute = session.routeBindingSessionComponent.functionsByRouteClassId[routeClassId]
        if ((bindingsForRoute?.size ?: 0) > 1) {
            reporter.reportOn(
                argumentSource,
                RouteBindingDiagnostics.DUPLICATE_ROUTE_BINDING,
                routeClassId.shortClassName.asString(),
            )
        }
    }

    context(context: CheckerContext, reporter: DiagnosticReporter)
    private fun checkParameterTypes(
        declaration: FirFunction,
        annotation: FirAnnotation,
        functionName: String,
    ) {
        val session = context.session
        val seenParamTypes = EnumSet.noneOf(SupportedParamType::class.java)
        val annotationRouteType = annotation.getKClassArgument(routeArgName)

        val receiverParam = declaration.receiverParameter
        if (receiverParam != null) {
            val receiverType = receiverParam.typeRef.coneType
            val supportedType = receiverType.toSupportedParamTypeOrNull(session)
            if (supportedType == null) {
                reporter.reportOn(
                    receiverParam.source,
                    RouteBindingDiagnostics.UNSUPPORTED_RECEIVER_TYPE,
                    functionName,
                    receiverType.renderReadable(),
                )
            } else {
                seenParamTypes.add(supportedType)
                if (supportedType == SupportedParamType.NavKeySubtype) {
                    checkRouteTypeMismatch(receiverParam.source, receiverType, annotationRouteType, functionName)
                }
            }
        }

        for (param in declaration.contextParameters) {
            checkContextParameter(param, functionName, session, seenParamTypes, annotationRouteType)
        }

        for (param in declaration.valueParameters) {
            checkValueParameter(param, functionName, session, seenParamTypes, annotationRouteType)
        }
    }

    context(context: CheckerContext, reporter: DiagnosticReporter)
    private fun checkContextParameter(
        param: FirValueParameter,
        functionName: String,
        session: FirSession,
        seenParamTypes: EnumSet<SupportedParamType>,
        annotationRouteType: ConeKotlinType?,
    ) {
        val paramType = param.returnTypeRef.coneType
        val supportedType = paramType.toSupportedParamTypeOrNull(session)
        if (supportedType == null) {
            reporter.reportOn(
                param.source,
                RouteBindingDiagnostics.UNSUPPORTED_CONTEXT_PARAMETER_TYPE,
                functionName,
                param.name.asString(),
                paramType.renderReadable(),
            )
            return
        }
        if (!seenParamTypes.add(supportedType)) {
            reporter.reportOn(
                param.source,
                RouteBindingDiagnostics.DUPLICATE_PARAMETER_TYPE,
                functionName,
                supportedType.displayName,
            )
        } else if (supportedType == SupportedParamType.NavKeySubtype) {
            checkRouteTypeMismatch(param.source, paramType, annotationRouteType, functionName)
        }
    }

    context(context: CheckerContext, reporter: DiagnosticReporter)
    private fun checkValueParameter(
        param: FirValueParameter,
        functionName: String,
        session: FirSession,
        seenParamTypes: EnumSet<SupportedParamType>,
        annotationRouteType: ConeKotlinType?,
    ) {
        if (param.defaultValue != null) return
        val paramType = param.returnTypeRef.coneType
        val supportedType = paramType.toSupportedParamTypeOrNull(session)
        if (supportedType == null) {
            reporter.reportOn(
                param.source,
                RouteBindingDiagnostics.UNSUPPORTED_VALUE_PARAMETER_TYPE,
                functionName,
                param.name.asString(),
                paramType.renderReadable(),
            )
            return
        }
        if (!seenParamTypes.add(supportedType)) {
            reporter.reportOn(
                param.source,
                RouteBindingDiagnostics.DUPLICATE_PARAMETER_TYPE,
                functionName,
                supportedType.displayName,
            )
        } else if (supportedType == SupportedParamType.NavKeySubtype) {
            checkRouteTypeMismatch(param.source, paramType, annotationRouteType, functionName)
        }
    }

    context(context: CheckerContext, reporter: DiagnosticReporter)
    private fun checkRouteTypeMismatch(
        source: KtSourceElement?,
        paramType: ConeKotlinType,
        annotationRouteType: ConeKotlinType?,
        functionName: String,
    ) {
        if (annotationRouteType == null) return
        if (paramType.classId != annotationRouteType.classId) {
            reporter.reportOn(
                source,
                RouteBindingDiagnostics.ROUTE_PARAMETER_TYPE_MISMATCH,
                functionName,
                annotationRouteType.renderReadable(),
                paramType.renderReadable(),
            )
        }
    }

    context(context: CheckerContext, reporter: DiagnosticReporter)
    private fun checkMetadataProvider(declaration: FirNamedFunction, annotation: FirAnnotation) {
        val session = context.session
        val metadataProviderType = annotation.getKClassArgument(metadataProviderArgName) ?: return
        val metadataProviderClassId = metadataProviderType.classId ?: return

        val classSymbol = session.symbolProvider.getClassLikeSymbolByClassId(metadataProviderClassId)
            as? FirRegularClassSymbol ?: return
        val argumentSource = annotation.findArgumentByName(metadataProviderArgName)?.source ?: declaration.source
        if (classSymbol.classKind != ClassKind.OBJECT) {
            reporter.reportOn(
                argumentSource,
                RouteBindingDiagnostics.METADATA_PROVIDER_MUST_BE_OBJECT,
                metadataProviderClassId.shortClassName.asString(),
            )
        }
        if (classSymbol.effectiveVisibility.privateApi) {
            reporter.reportOn(
                argumentSource,
                RouteBindingDiagnostics.METADATA_PROVIDER_CANNOT_BE_PRIVATE,
                metadataProviderClassId.shortClassName.asString(),
            )
        }
    }
}

private val routeArgName = Name.identifier("route")
private val metadataProviderArgName = Name.identifier("metadataProvider")
private val navKeyType = ClassIds.Nav3.NavKey.constructClassLikeType()

private enum class SupportedParamType(val displayName: String) {
    SharedTransitionScope("SharedTransitionScope"),
    NavBackStack("NavBackStack<NavKey>"),
    NavKeySubtype("NavKey"),
}

private fun ConeKotlinType.toSupportedParamTypeOrNull(session: FirSession): SupportedParamType? {
    val classId = this.classId ?: return null
    if (classId == ClassIds.Compose.SharedTransitionScope) return SupportedParamType.SharedTransitionScope
    if (classId == ClassIds.Nav3.NavBackStack) return SupportedParamType.NavBackStack
    if (this.isSubtypeOf(navKeyType, session)) return SupportedParamType.NavKeySubtype
    return null
}
