// FILE: file1.kt

package screen1

import androidx.compose.runtime.Composable
import DummyRoute
import io.github.reactivecircus.routebinding.runtime.RouteBinding

@RouteBinding(<!DUPLICATE_ROUTE_BINDING!>DummyRoute::class<!>)
@Composable
internal fun FirstScreen() {
}

// FILE: file2.kt

package screen2

import androidx.compose.runtime.Composable
import DummyRoute
import io.github.reactivecircus.routebinding.runtime.RouteBinding

@RouteBinding(<!DUPLICATE_ROUTE_BINDING!>DummyRoute::class<!>)
@Composable
internal fun SecondScreen() {
}
