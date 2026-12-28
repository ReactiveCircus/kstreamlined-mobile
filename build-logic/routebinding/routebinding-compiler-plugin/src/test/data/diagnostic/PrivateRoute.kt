import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import io.github.reactivecircus.routebinding.runtime.RouteBinding

private data object PrivateRoute : NavKey

@RouteBinding(<!ROUTE_CANNOT_BE_PRIVATE!>PrivateRoute::class<!>)
@Composable
internal fun Screen1() {
}
