import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import io.github.reactivecircus.routebinding.runtime.RouteBinding
import io.github.reactivecircus.routebinding.runtime.RouteMetadataProvider

data object Route1 : NavKey
data object Route2 : NavKey
data object Route3 : NavKey

class ClassMetadataProvider : RouteMetadataProvider {
    override fun provide(): Map<String, Any> = mapOf("key" to "value")
}

@RouteBinding(Route1::class, metadataProvider = <!METADATA_PROVIDER_MUST_BE_OBJECT!>ClassMetadataProvider::class<!>)
@Composable
internal fun Screen1() {
}

@RouteBinding(Route2::class, metadataProvider = <!METADATA_PROVIDER_MUST_BE_OBJECT!>RouteMetadataProvider::class<!>)
@Composable
internal fun Screen2() {
}

@RouteBinding(Route3::class, metadataProvider = <!METADATA_PROVIDER_MUST_BE_OBJECT!>Nothing::class<!>)
@Composable
internal fun Screen3() {
}
