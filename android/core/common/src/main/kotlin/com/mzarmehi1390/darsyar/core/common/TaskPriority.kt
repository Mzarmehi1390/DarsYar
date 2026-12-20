package com.mzarmehi1390.darsyar.core.common

/**
 * Optional learner-set task priority. Older records and backups without a
 * priority default to [Normal] so existing task data keeps working unchanged.
 */
enum class TaskPriority(val storageValue: String, val label: String) {
    High("high", "بالا"),
    Normal("normal", "معمولی"),
    Low("low", "پایین");

    companion object {
        val default: TaskPriority = Normal

        fun parseOrNull(value: String?): TaskPriority? =
            entries.firstOrNull { it.storageValue == value }

        fun fromStorage(value: String?): TaskPriority = parseOrNull(value) ?: default
    }
}
