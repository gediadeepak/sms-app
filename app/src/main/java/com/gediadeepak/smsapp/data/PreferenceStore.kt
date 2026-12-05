package com.gediadeepak.smsapp.data

import android.content.Context
import com.gediadeepak.smsapp.core.*

class PreferenceStore(context: Context) {
    private val storage = context.getSharedPreferences("sandesh_settings", Context.MODE_PRIVATE)
    fun load() = Preferences(
        personalLabel = storage.getString("personal", "Personal") ?: "Personal",
        workLabel = storage.getString("work", "Work") ?: "Work",
        suggestions = storage.getBoolean("suggestions", true),
        theme = when (val saved = storage.getString("theme", "BLUE")) {
            "LIGHT", "SYSTEM" -> ThemeMode.GREEN
            else -> runCatching { ThemeMode.valueOf(saved!!) }.getOrDefault(ThemeMode.BLUE)
        },
        defaultSubscriptionId = storage.getInt("default_subscription", -1).takeIf { it >= 0 },
        aiEnabled = storage.getBoolean("ai_enabled", false),
        aiSummaries = storage.getBoolean("ai_summaries", true),
        aiReplies = storage.getBoolean("ai_replies", true),
        undoSend = storage.getBoolean("undo_send", true),
        groupBusinesses = storage.getBoolean("group_businesses", false),
        smartCategories = storage.getBoolean("smart_categories", false),
        smartReminders = storage.getBoolean("smart_reminders", false),
        advancedFeaturesUnlocked = storage.getBoolean("advanced_features_unlocked", false),
    )
    fun save(preferences: Preferences) { storage.edit().putString("personal", preferences.personalLabel).putString("work", preferences.workLabel)
        .putBoolean("suggestions", preferences.suggestions).putString("theme", preferences.theme.name)
        .putInt("default_subscription", preferences.defaultSubscriptionId ?: -1)
        .putBoolean("ai_enabled", preferences.aiEnabled).putBoolean("ai_summaries", preferences.aiSummaries)
        .putBoolean("ai_replies", preferences.aiReplies).putBoolean("undo_send", preferences.undoSend)
        .putBoolean("group_businesses", preferences.groupBusinesses)
        .putBoolean("smart_categories", preferences.smartCategories)
        .putBoolean("smart_reminders", preferences.smartReminders)
        .putBoolean("advanced_features_unlocked", preferences.advancedFeaturesUnlocked).apply() }
}
