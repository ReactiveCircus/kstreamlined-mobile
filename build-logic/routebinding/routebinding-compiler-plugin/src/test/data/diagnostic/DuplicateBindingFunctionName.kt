// FILE: file1.kt

package screen

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import io.github.reactivecircus.routebinding.runtime.RouteBinding

data object Route1 : NavKey

@RouteBinding(Route1::class)
@Composable
internal fun <!DUPLICATE_BINDING_FUNCTION_NAME!>SameNameScreen<!>(route: Route1) {
}

// FILE: file2.kt

package screen

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import io.github.reactivecircus.routebinding.runtime.RouteBinding

data object Route2 : NavKey

@RouteBinding(Route2::class)
@Composable
internal fun <!DUPLICATE_BINDING_FUNCTION_NAME!>SameNameScreen<!>(route: Route2) {
}
