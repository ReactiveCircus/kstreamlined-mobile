// ENABLE_COMPOSE_COMPILER

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.createGraph
import dev.zacsweers.metro.DependencyGraph
import io.github.reactivecircus.routebinding.runtime.NavEntryInstaller
import io.github.reactivecircus.routebinding.runtime.RouteBinding
import kotlin.test.assertEquals

@Target(AnnotationTarget.TYPE)
annotation class TypeTag

data object Route1 : NavKey
data object Route2 : NavKey
data object Route3 : NavKey
data object Route4 : NavKey
data object Route5 : NavKey
data object Route6 : NavKey
data object Route7 : NavKey
data object Route8 : NavKey
data object Route9 : NavKey

// standard
@RouteBinding(Route1::class)
@Composable
internal fun SharedTransitionScope.Screen1(
    backStack: NavBackStack<NavKey>,
    route: Route1,
) {
}

// no receiver or params
@RouteBinding(Route2::class)
@Composable
internal fun Screen2() {
}

// backstack only
@RouteBinding(Route3::class)
@Composable
internal fun Screen3(
    backStack: NavBackStack<NavKey>,
) {
}

// route only
@RouteBinding(Route4::class)
@Composable
internal fun Screen4(
    route: Route4,
) {
}

// SharedTransitionScope as value param
@RouteBinding(Route5::class)
@Composable
internal fun Screen5(
    sharedTransitionScope: SharedTransitionScope,
    backStack: NavBackStack<NavKey>,
    route: Route5,
) {
}

// SharedTransitionScope as context parameter
@RouteBinding(Route6::class)
@Composable
context(sharedTransitionScope: SharedTransitionScope)
internal fun Screen6(
    backStack: NavBackStack<NavKey>,
    route: Route6,
) {
}

// all params as context parameters
@RouteBinding(Route7::class)
@Composable
context(sharedTransitionScope: SharedTransitionScope, backStack: NavBackStack<NavKey>, route: Route7)
internal fun Screen7() {
}

// param with default value
@RouteBinding(Route8::class)
@Composable
internal fun SharedTransitionScope.Screen8(
    backStack: NavBackStack<NavKey>,
    route: Route8,
    title: String = "Title",
) {
}

// type-annotated parameters
@RouteBinding(Route9::class)
@Composable
internal fun (@TypeTag SharedTransitionScope).Screen9(
    backStack: @TypeTag NavBackStack<NavKey>,
    route: @TypeTag Route9,
) {
}

@DependencyGraph(AppScope::class)
interface AppGraph {
    val installers: Set<NavEntryInstaller>
}

fun box(): String {
    val graph = createGraph<AppGraph>()
    assertEquals(
        listOf(
            "Screen1_NavEntryInstaller",
            "Screen2_NavEntryInstaller",
            "Screen3_NavEntryInstaller",
            "Screen4_NavEntryInstaller",
            "Screen5_NavEntryInstaller",
            "Screen6_NavEntryInstaller",
            "Screen7_NavEntryInstaller",
            "Screen8_NavEntryInstaller",
            "Screen9_NavEntryInstaller",
        ),
        graph.installers.mapNotNull { it::class.qualifiedName }.sorted(),
    )
    return "OK"
}
