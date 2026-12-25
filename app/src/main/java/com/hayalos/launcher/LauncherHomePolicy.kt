package com.hayalos.launcher

/** Shared launcher routing and presentation rules, independent of Compose/Android. */
internal object LauncherHomePolicy {
    data class Destination(val page: String, val appsTab: String? = null)

    fun destination(route: String): Destination = when (route) {
        "games" -> Destination("apps", "Oyun")
        "store", "apps" -> Destination("apps", "Tümü")
        else -> Destination(route)
    }

    fun carouselIndex(index: Int, count: Int): Int =
        index.coerceIn(0, (count - 1).coerceAtLeast(0))

    fun hasCarouselNavigation(count: Int): Boolean = count > 1

    fun heroTitle(title: String?): String = title?.takeIf { it.isNotBlank() } ?: "Film ve dizi kaynakları"

    fun heroActionLabel(hasContent: Boolean): String = if (hasContent) "İzle" else "HayPlayer’ı aç"

    fun settingsRowMinimumDp(touchDevice: Boolean): Int = if (touchDevice) 48 else 0
}
