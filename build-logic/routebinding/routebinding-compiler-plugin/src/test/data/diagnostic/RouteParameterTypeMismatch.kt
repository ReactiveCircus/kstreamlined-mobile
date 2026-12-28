import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import io.github.reactivecircus.routebinding.runtime.RouteBinding

data object Route1 : NavKey
data object Route2 : NavKey
data object Route3 : NavKey
data object Route4 : NavKey
data class AnotherRoute(val id: Int) : NavKey

// matching route type — no error
@RouteBinding(Route1::class)
@Composable
internal fun MatchingRouteType(
    route: Route1,
) {
}

// mismatched route type as value param
@RouteBinding(Route2::class)
@Composable
internal fun MismatchedValueParam(
    <!ROUTE_PARAMETER_TYPE_MISMATCH!>route: AnotherRoute<!>,
) {
}

// mismatched route type as context param
@RouteBinding(Route3::class)
@Composable
context(<!ROUTE_PARAMETER_TYPE_MISMATCH!>route: AnotherRoute<!>)
internal fun MismatchedContextParam() {
}

// mismatched route type as receiver
@RouteBinding(Route4::class)
@Composable
internal fun <!ROUTE_PARAMETER_TYPE_MISMATCH!>AnotherRoute<!>.MismatchedReceiver() {
}
