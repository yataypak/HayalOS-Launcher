package com.hayalos.launcher

import java.security.MessageDigest

/** Pure policies for guide reminders and scoped favorites. Never carries stream credentials. */
internal object HayTvGuidePolicy {
    val reminderLeads = listOf(0, 5, 15, 30)

    fun profileKey(base: String, profile: String): String? = when (profile) {
        "MAIN" -> base // Existing users retain their legacy favorites.
        "CHILD" -> "$base.child"
        else -> null // Guest preferences never persist.
    }

    fun reminderId(sourceId: String, itemId: String, start: Long): String {
        val identity = "${sourceId.length}:$sourceId${itemId.length}:$itemId:$start"
        return MessageDigest.getInstance("SHA-256").digest(identity.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 0xFF) }
    }

    fun reminderAt(start: Long, end: Long, now: Long, leadMinutes: Int): Long? {
        if (now < 0 || start <= now || end <= start || start - now > 8 * 86_400_000L ||
            end - start > 86_400_000L || leadMinutes !in reminderLeads) return null
        return (start - leadMinutes * 60_000L).coerceAtLeast(now)
    }

    fun canDeliver(profile: String, allowed: Boolean, locked: Boolean, at: Long, end: Long, now: Long) =
        profile == "MAIN" && allowed && !locked && now >= at && now < end

    fun orderFavoriteKeys(keys: List<String>, order: List<String>): List<String> {
        val rank = order.withIndex().associate { it.value to it.index }
        return keys.distinct().sortedBy { rank[it] ?: Int.MAX_VALUE }
    }
}
