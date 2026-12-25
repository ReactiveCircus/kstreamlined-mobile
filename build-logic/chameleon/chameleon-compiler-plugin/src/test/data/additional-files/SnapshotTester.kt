class SnapshotTester {
    val snapshots = mutableListOf<ThemeVariant>()

    fun snapshot(
        addSurface: Boolean = true,
        themeVariant: ThemeVariant = ThemeVariant.Light,
        content: @Composable () -> Unit,
    ) {
        snapshots += themeVariant
        content()
    }
}

enum class ThemeVariant {
    Light,
    Dark,
}
