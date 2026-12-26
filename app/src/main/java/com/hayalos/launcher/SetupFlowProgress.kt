package com.hayalos.launcher

/** Progress records steps reviewed, not permission grants or installed APKs. */
internal object SetupFlowProgress {
    fun percent(reviewed: Int, total: Int): Int =
        if (total <= 0) 0 else (reviewed.coerceIn(0, total).toLong() * 100 / total).toInt()

    fun advance(reviewed: Int, current: Int, total: Int): Int =
        if (total <= 0) 0 else maxOf(reviewed.coerceIn(0, total), current.coerceIn(0, total - 1) + 1)

    fun downloaded(selected: Set<String>, verified: Set<String>): Int =
        selected.count { it in verified }

    fun installed(selected: Set<String>, installed: Set<String>): Int =
        selected.count { it in installed }

    fun isReady(status: String, grantedLabel: String): Boolean =
        status == grantedLabel || status in setOf("Açık", "Etkin", "HayalOS seçili", "Kurulu")

    fun downloadFraction(percent: Number?): Float = (percent?.toFloat() ?: 0f).coerceIn(0f, 100f) / 100f
}
