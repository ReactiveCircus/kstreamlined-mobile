import androidx.compose.runtime.Composable
import io.github.reactivecircus.routebinding.runtime.RouteBinding
import io.github.reactivecircus.routebinding.runtime.RouteMetadataProvider

private object PrivateMetadataProvider : RouteMetadataProvider {
    override fun provide(): Map<String, Any> = mapOf("key" to "value")
}

@RouteBinding(DummyRoute::class, metadataProvider = <!METADATA_PROVIDER_CANNOT_BE_PRIVATE!>PrivateMetadataProvider::class<!>)
@Composable
internal fun Screen1() {
}
