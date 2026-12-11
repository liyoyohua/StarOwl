package com.starowl.app.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ParentLockMode(val label: String) {
    MATH("趣味乘法题"),
    PIN("4位数字密码"),
    OFF("关闭家长锁")
}

data class AppSettings(
    val multiChildModeEnabled: Boolean = false,
    val parentLockMode: ParentLockMode = ParentLockMode.MATH,
    val parentPin: String = "1234",
    val allowDeduction: Boolean = false,
    val activeChildId: Long = 1L
)

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("starowl_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        val lockModeStr = prefs.getString(KEY_LOCK_MODE, ParentLockMode.MATH.name) ?: ParentLockMode.MATH.name
        val lockMode = runCatching { ParentLockMode.valueOf(lockModeStr) }.getOrDefault(ParentLockMode.MATH)
        return AppSettings(
            multiChildModeEnabled = prefs.getBoolean(KEY_MULTI_CHILD, false),
            parentLockMode = lockMode,
            parentPin = prefs.getString(KEY_PARENT_PIN, "1234") ?: "1234",
            allowDeduction = prefs.getBoolean(KEY_ALLOW_DEDUCTION, false),
            activeChildId = prefs.getLong(KEY_ACTIVE_CHILD_ID, 1L)
        )
    }

    fun setMultiChildMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MULTI_CHILD, enabled).apply()
        _settings.value = _settings.value.copy(multiChildModeEnabled = enabled)
    }

    fun setParentLockMode(mode: ParentLockMode) {
        prefs.edit().putString(KEY_LOCK_MODE, mode.name).apply()
        _settings.value = _settings.value.copy(parentLockMode = mode)
    }

    fun setParentPin(pin: String) {
        if (pin.length == 4 && pin.all { it.isDigit() }) {
            prefs.edit().putString(KEY_PARENT_PIN, pin).apply()
            _settings.value = _settings.value.copy(parentPin = pin)
        }
    }

    fun setAllowDeduction(allow: Boolean) {
        prefs.edit().putBoolean(KEY_ALLOW_DEDUCTION, allow).apply()
        _settings.value = _settings.value.copy(allowDeduction = allow)
    }

    fun setActiveChildId(childId: Long) {
        prefs.edit().putLong(KEY_ACTIVE_CHILD_ID, childId).apply()
        _settings.value = _settings.value.copy(activeChildId = childId)
    }

    companion object {
        private const val KEY_MULTI_CHILD = "multi_child_mode"
        private const val KEY_LOCK_MODE = "parent_lock_mode"
        private const val KEY_PARENT_PIN = "parent_pin"
        private const val KEY_ALLOW_DEDUCTION = "allow_deduction"
        private const val KEY_ACTIVE_CHILD_ID = "active_child_id"
    }
}
