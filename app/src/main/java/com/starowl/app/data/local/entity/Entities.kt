package com.starowl.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_profile")
data class ChildProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val avatarEmoji: String = "🦉",
    val themeColorHex: Long = 0xFFFFB800,
    val starBalance: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

enum class TimeSlot(val label: String, val emoji: String) {
    MORNING("早晨", "🌅"),
    AFTERNOON("放学后", "☀️"),
    EVENING("睡前", "🌙"),
    ANYTIME("随时", "✨")
}

@Entity(tableName = "goal")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val childId: Long,
    val title: String,
    val iconEmoji: String = "⭐",
    val timeSlot: String = TimeSlot.ANYTIME.name,
    /**
     * Bitmask for days of week: bit 0 = Mon (1), bit 1 = Tue (2), ..., bit 6 = Sun (64).
     * 127 = every day. Ignored when isOneTime = true.
     */
    val repeatDaysMask: Int = 127,
    val stars: Int = 1,
    val isOneTime: Boolean = false,
    val isActive: Boolean = true,
    val sortOrder: Int = 0
) {
    fun isScheduledForDayOfWeek(dayOfWeekValue: Int): Boolean {
        // java.time.DayOfWeek.value: Monday = 1 .. Sunday = 7
        if (isOneTime) return true
        val bit = 1 shl (dayOfWeekValue - 1)
        return (repeatDaysMask and bit) != 0
    }

    fun timeSlotEnum(): TimeSlot =
        runCatching { TimeSlot.valueOf(timeSlot) }.getOrDefault(TimeSlot.ANYTIME)
}

@Entity(tableName = "check_in_log")
data class CheckInEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val childId: Long,
    val goalId: Long,
    val dateEpochDay: Long,
    val starsEarned: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reward")
data class RewardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** null 表示所有孩子共享该奖励；非空表示仅某个孩子专属 */
    val childId: Long? = null,
    val title: String,
    val iconEmoji: String = "🎁",
    val costStars: Int = 5,
    val repeatable: Boolean = true,
    val isActive: Boolean = true
)

enum class RedemptionStatus(val label: String) {
    PENDING("待兑现"),
    FULFILLED("已兑现")
}

@Entity(tableName = "redemption_log")
data class RedemptionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val childId: Long,
    val rewardId: Long,
    val rewardTitleSnapshot: String,
    val rewardIconSnapshot: String,
    val costStars: Int,
    val status: String = RedemptionStatus.PENDING.name,
    val createdAt: Long = System.currentTimeMillis(),
    val fulfilledAt: Long? = null
)

enum class LedgerType(val label: String) {
    CHECK_IN("目标打卡"),
    UNDO_CHECK_IN("撤销打卡"),
    REDEEM("兑换奖励"),
    BONUS("特别加星"),
    DEDUCT("约定扣星")
}

@Entity(tableName = "star_ledger")
data class StarLedgerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val childId: Long,
    val delta: Int,
    val type: String,
    val note: String,
    val dateEpochDay: Long,
    val createdAt: Long = System.currentTimeMillis()
)
