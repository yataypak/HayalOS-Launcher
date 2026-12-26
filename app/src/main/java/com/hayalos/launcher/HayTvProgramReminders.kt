package com.hayalos.launcher

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.work.*
import org.json.JSONObject
import java.util.concurrent.TimeUnit

internal data class HayTvReminder(
    val key: String, val sourceId: String, val itemId: String,
    val channel: String, val title: String, val start: Long, val end: Long,
    val at: Long, val lead: Int, val work: String, val status: String
) {
    val pending get() = status == "Planlandı"
}

/** WorkManager survives process restarts/reboots; exact delivery cannot be promised on Android. */
internal object HayTvProgramReminders {
    private const val PREFS = "haytv_epg_reminders_v1"
    private const val CHANNEL = "haytv_epg_reminders"
    private const val ACTIVE_LIMIT = 40
    private const val HISTORY_LIMIT = 50
    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun parse(key: String, raw: Any?): HayTvReminder? = runCatching {
        val j = JSONObject(raw as String)
        HayTvReminder(key, j.getString("source"), j.getString("item"), j.getString("channel"),
            j.getString("title"), j.getLong("start"), j.getLong("end"), j.getLong("at"),
            j.getInt("lead"), j.getString("work"), j.getString("status"))
    }.getOrNull()

    private fun stored(ctx: Context) = prefs(ctx).all.mapNotNull { (k, v) ->
        if (k.matches(Regex("[a-f0-9]{64}"))) parse(k, v) else null
    }.sortedWith(compareByDescending<HayTvReminder> { it.pending }.thenBy { it.start })

    private fun save(ctx: Context, reminder: HayTvReminder): Boolean {
        val j = JSONObject().put("source", reminder.sourceId).put("item", reminder.itemId)
            .put("channel", reminder.channel).put("title", reminder.title).put("start", reminder.start)
            .put("end", reminder.end).put("at", reminder.at).put("lead", reminder.lead)
            .put("work", reminder.work).put("status", reminder.status)
        return prefs(ctx).edit().putString(reminder.key, j.toString()).commit()
    }

    fun isMain(ctx: Context): Boolean = AdvancedPrefs.get(ctx).profile == HayalProfile.MAIN &&
        ctx.getSharedPreferences("hayalos_advanced", Context.MODE_PRIVATE).getString("profile", "MAIN") == "MAIN"

    private fun manager(ctx: Context) = ctx.getSystemService(NotificationManager::class.java)

    fun notificationsAllowed(ctx: Context): Boolean {
        val nm = manager(ctx) ?: return false
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "HayPlayer program hatırlatıcıları", NotificationManager.IMPORTANCE_HIGH))
        return (Build.VERSION.SDK_INT < 33 || ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            nm.areNotificationsEnabled() && nm.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    private fun sourceAllowed(ctx: Context, id: String): Boolean {
        val builtIn = HAYALOS_BUILTIN_IPTV_SOURCES.firstOrNull { it.id == id }
        if (builtIn != null) return HayTvSourceConsent.builtInAllowed(ctx, builtIn)
        // External shares, expired or deleted sources cannot create persistent reminders.
        return IptvVault.load(ctx).any { it.id == id }
    }

    private fun locked(ctx: Context, source: String, item: String) =
        "$source|$item" in ctx.getSharedPreferences("haytv_player", Context.MODE_PRIVATE)
            .getStringSet("locked_channels", emptySet()).orEmpty()

    @Synchronized fun list(ctx: Context): List<HayTvReminder> {
        if (!isMain(ctx)) return emptyList()
        val now = System.currentTimeMillis()
        return stored(ctx).map { r ->
            if (r.pending && r.end <= now) r.copy(status = "Program sona erdi").also { save(ctx, it) } else r
        }
    }

    /** Called off the main thread. Return success only after the WorkManager enqueue operation succeeds. */
    @Synchronized fun schedule(ctx: Context, entry: IptvEntry, program: IptvProgram, lead: Int): String? {
        if (!isMain(ctx)) return "Hatırlatıcılar yalnızca ana kullanıcı için kullanılabilir."
        if (!notificationsAllowed(ctx)) return "Bildirim iznini ve HayPlayer bildirim kanalını aç."
        if (entry.kind != "live" || hayRadioKind(entry.kind, entry.group, entry.sourceId, url = entry.streamUrl) ||
            entry.sourceId.isBlank() || entry.id.isBlank() || entry.sourceId.length > 512 || entry.id.length > 512 ||
            !hayEpgChannelMatches(program, entry) ||
            program.title.isBlank() || locked(ctx, entry.sourceId, entry.id) || !sourceAllowed(ctx, entry.sourceId))
            return "Bu program için hatırlatıcı oluşturulamaz."
        val now = System.currentTimeMillis()
        val at = HayTvGuidePolicy.reminderAt(program.startMillis, program.endMillis, now, lead)
            ?: return "Gelecekteki geçerli bir program seç."
        val key = HayTvGuidePolicy.reminderId(entry.sourceId, entry.id, program.startMillis)
        val plans = list(ctx)
        if (plans.any { it.key == key && it.pending }) return "Bu programa zaten hatırlatıcı eklenmiş. Değiştirmek için önce iptal et."
        if (plans.count { it.pending } >= ACTIVE_LIMIT) return "En fazla $ACTIVE_LIMIT etkin hatırlatıcı oluşturulabilir."
        val request = OneTimeWorkRequestBuilder<HayTvProgramReminderWorker>()
            .setInitialDelay((at - now).coerceAtLeast(0L), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("key" to key)).build()
        val reminder = HayTvReminder(key, entry.sourceId, entry.id, entry.name.take(150),
            program.title.take(180), program.startMillis, program.endMillis, at, lead, request.id.toString(), "Planlandı")
        if (!save(ctx, reminder)) return "Hatırlatıcı kaydedilemedi."
        return try {
            WorkManager.getInstance(ctx).enqueueUniqueWork("haytv-reminder-$key", ExistingWorkPolicy.REPLACE, request)
                .result.get(15, TimeUnit.SECONDS)
            val editor = prefs(ctx).edit()
            plans.filter { !it.pending }.sortedByDescending { it.start }.drop(HISTORY_LIMIT)
                .filter { it.key != key }.forEach { editor.remove(it.key) }
            editor.apply()
            null
        } catch (ex: Exception) {
            save(ctx, reminder.copy(status = "Planlama başarısız"))
            runCatching { WorkManager.getInstance(ctx).cancelWorkById(request.id) }
            "Android hatırlatıcı planlanamadı."
        }
    }

    @Synchronized fun cancel(ctx: Context, key: String): Boolean {
        if (!isMain(ctx)) return false
        val reminder = parse(key, prefs(ctx).all[key])?.takeIf { it.pending } ?: return false
        if (!save(ctx, reminder.copy(status = "İptal edildi"))) return false
        runCatching { WorkManager.getInstance(ctx).cancelUniqueWork("haytv-reminder-$key") }
        manager(ctx)?.cancel("epg-$key", 1)
        return true
    }

    @SuppressLint("MissingPermission")
    @Synchronized fun deliver(ctx: Context, key: String, workId: String): Boolean {
        val reminder = parse(key, prefs(ctx).all[key])?.takeIf { it.pending && it.work == workId } ?: return true
        val now = System.currentTimeMillis()
        if (now < reminder.at) return false // Clock adjusted; let WorkManager retry after backoff.
        val allowed = runCatching { notificationsAllowed(ctx) && sourceAllowed(ctx, reminder.sourceId) }.getOrDefault(false)
        if (!HayTvGuidePolicy.canDeliver(if (isMain(ctx)) "MAIN" else "RESTRICTED", allowed,
                locked(ctx, reminder.sourceId, reminder.itemId), reminder.at, reminder.end, now)) {
            save(ctx, reminder.copy(status = if (now >= reminder.end) "Program sona erdi" else "Bildirim atlandı (izin / profil / kaynak)"))
            return true
        }
        val notification = Notification.Builder(ctx, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("HayPlayer • ${reminder.channel}")
            .setContentText(if (now >= reminder.start) "${reminder.title} şimdi yayında" else "${reminder.title} yakında başlayacak")
            .setVisibility(Notification.VISIBILITY_PRIVATE).setOnlyAlertOnce(true).setAutoCancel(true)
            .setContentIntent(PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            .build()
        val delivered = runCatching { manager(ctx)?.notify("epg-$key", 1, notification) ?: error("no manager") }.isSuccess
        save(ctx, reminder.copy(status = if (delivered) "Bildirim gönderildi" else "Bildirim gönderilemedi"))
        return true
    }
}

class HayTvProgramReminderWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val key = inputData.getString("key")?.takeIf { it.matches(Regex("[a-f0-9]{64}")) } ?: return Result.failure()
        return if (HayTvProgramReminders.deliver(applicationContext, key, id.toString())) Result.success() else Result.retry()
    }
}
