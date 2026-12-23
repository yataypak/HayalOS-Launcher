package com.hayalos.launcher

/** Channel stepping is independent of the visible LazyRow window and safe for large lists. */
internal fun hayTvNextChannelIndex(current: Int, delta: Int, count: Int): Int {
    if (count <= 0) return -1
    if (current !in 0 until count) return if (delta < 0) count - 1 else 0
    val n = count.toLong()
    val raw = (current.toLong() + delta.toLong()) % n
    return ((raw + n) % n).toInt()
}

internal fun hayTvChannelPageIndex(current: Int, pages: Int, count: Int): Int {
    if (count <= 0) return -1
    if (current !in 0 until count) return if (pages < 0) count - 1 else 0
    return (current.toLong() + pages * 10L).coerceIn(0L, count - 1L).toInt()
}
