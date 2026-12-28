import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import io.github.reactivecircus.routebinding.runtime.RouteBinding

data object Route1 : NavKey
data object Route2 : NavKey
data object Route3 : NavKey
data class AnotherRoute(val id: Int) : NavKey

// duplicate NavKey subtype: receiver + value param
@RouteBinding(Route1::class)
@Composable
internal fun Route1.DuplicateNavKeySubtype(
    <!DUPLICATE_PARAMETER_TYPE!>route: AnotherRoute<!>,
) {
}

// duplicate SharedTransitionScope: context param + value param
@RouteBinding(Route2::class)
@Composable
context(sharedTransitionScope: SharedTransitionScope)
internal fun DuplicateSharedTransitionScope(
    <!DUPLICATE_PARAMETER_TYPE!>sharedTransitionScope2: SharedTransitionScope<!>,
) {
}

// duplicate NavBackStack: two value params
@RouteBinding(Route3::class)
@Composable
internal fun DuplicateNavBackStack(
    backStack1: NavBackStack<NavKey>,
    <!DUPLICATE_PARAMETER_TYPE!>backStack2: NavBackStack<NavKey><!>,
) {
}
