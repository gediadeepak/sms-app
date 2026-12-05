package com.gediadeepak.smsapp.telephony

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.gediadeepak.smsapp.core.OfflineDueDateParser
import com.gediadeepak.smsapp.data.PreferenceStore
import com.gediadeepak.smsapp.data.SandeshDatabase
import com.gediadeepak.smsapp.data.SmartReminderRow
import java.security.MessageDigest

/** Schedules local reminders only after the user enables Smart due-date reminders. */
object SmartReminderScheduler {
    const val ACTION_REMINDER = "com.directmessage.app.SMART_REMINDER"
    private const val ACTION_BOOT = "android.intent.action.BOOT_COMPLETED"
    private const val EXTRA_KEY = "reminder_key"

    fun inspect(context: Context, smsId: String, threadId: String, address: String, body: String) {
        if (!PreferenceStore(context).load().smartReminders) return
        val due = OfflineDueDateParser.find(body) ?: return
        val alertAt = (due.dueAt - 86_400_000L).takeIf { it > System.currentTimeMillis() }
            ?: (System.currentTimeMillis() + 60_000L).takeIf { due.dueAt >= System.currentTimeMillis() - 86_400_000L }
            ?: return
        val key = digest("$smsId|${due.dueAt}")
        val row = SmartReminderRow(key, smsId, threadId, address, body, due.dueAt, alertAt)
        SandeshDatabase.get(context).saveSmartReminder(row)
        schedule(context, row)
    }

    fun schedule(context: Context, row: SmartReminderRow) {
        val alarm = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, SmartReminderReceiver::class.java).setAction(ACTION_REMINDER).putExtra(EXTRA_KEY, row.key)
        val pending = PendingIntent.getBroadcast(context, row.key.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, row.alertAt, pending)
    }

    fun reschedule(context: Context) {
        if (!PreferenceStore(context).load().smartReminders) return
        val now = System.currentTimeMillis()
        SandeshDatabase.get(context).smartReminders().filter { it.alertAt >= now }.forEach { schedule(context, it) }
    }

    fun scanRecent(context: Context) {
        if (!PreferenceStore(context).load().smartReminders) return
        context.contentResolver.query(Telephony.Sms.Inbox.CONTENT_URI, arrayOf("_id", "thread_id", "address", "body"), null, null, "date DESC")?.use { cursor ->
            var count = 0
            while (cursor.moveToNext() && count++ < 200) inspect(context, cursor.getString(0), cursor.getString(1), cursor.getString(2).orEmpty(), cursor.getString(3).orEmpty())
        }
    }

    fun clear(context: Context) {
        val alarm = context.getSystemService(AlarmManager::class.java)
        val database = SandeshDatabase.get(context)
        database.smartReminders().forEach { row ->
            val intent = Intent(context, SmartReminderReceiver::class.java).setAction(ACTION_REMINDER).putExtra(EXTRA_KEY, row.key)
            val pending = PendingIntent.getBroadcast(context, row.key.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            alarm.cancel(pending); pending.cancel(); database.removeSmartReminder(row.key)
        }
    }

    private fun digest(value: String): String = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
    internal const val KEY_EXTRA = EXTRA_KEY
}

class SmartReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.intent.action.BOOT_COMPLETED") { SmartReminderScheduler.reschedule(context); return }
        if (intent.action != SmartReminderScheduler.ACTION_REMINDER) return
        val key = intent.getStringExtra(SmartReminderScheduler.KEY_EXTRA) ?: return
        val database = SandeshDatabase.get(context)
        val row = database.smartReminder(key) ?: return
        if (!PreferenceStore(context).load().smartReminders) { database.removeSmartReminder(key); return }
        SmsNotifications.dueReminder(context, row)
        database.removeSmartReminder(key)
    }
}
