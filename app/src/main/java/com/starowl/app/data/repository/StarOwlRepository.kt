package com.starowl.app.data.repository

import androidx.room.withTransaction
import com.starowl.app.data.backup.BackupManager
import com.starowl.app.data.local.StarOwlDatabase
import com.starowl.app.data.local.entity.CheckInEntity
import com.starowl.app.data.local.entity.ChildProfileEntity
import com.starowl.app.data.local.entity.GoalEntity
import com.starowl.app.data.local.entity.LedgerType
import com.starowl.app.data.local.entity.RedemptionEntity
import com.starowl.app.data.local.entity.RedemptionStatus
import com.starowl.app.data.local.entity.RewardEntity
import com.starowl.app.data.local.entity.StarLedgerEntity
import com.starowl.app.data.local.entity.TimeSlot
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class StarOwlRepository(
    private val db: StarOwlDatabase,
    private val backupManager: BackupManager
) {
    fun observeAllChildren(): Flow<List<ChildProfileEntity>> = db.childDao().observeAllChildren()

    fun observeGoalsForChild(childId: Long): Flow<List<GoalEntity>> = db.goalDao().observeGoalsForChild(childId)

    fun observeCheckInsForDate(childId: Long, dateEpochDay: Long): Flow<List<CheckInEntity>> =
        db.checkInDao().observeCheckInsForDate(childId, dateEpochDay)

    fun observeCheckInsInRange(childId: Long, startDay: Long, endDay: Long): Flow<List<CheckInEntity>> =
        db.checkInDao().observeCheckInsInRange(childId, startDay, endDay)

    fun observeRewardsForChild(childId: Long): Flow<List<RewardEntity>> =
        db.rewardDao().observeRewardsForChild(childId)

    fun observeAllRewards(): Flow<List<RewardEntity>> = db.rewardDao().observeAllRewards()

    fun observeRedemptionsForChild(childId: Long): Flow<List<RedemptionEntity>> =
        db.redemptionDao().observeRedemptionsForChild(childId)

    fun observeLedgerForChild(childId: Long): Flow<List<StarLedgerEntity>> =
        db.ledgerDao().observeLedgerForChild(childId)

    suspend fun ensureSeeded() {
        StarOwlDatabase.seedInitialData(db)
    }

    /**
     * 切换某个目标在指定日期的打卡状态。
     * 返回 true 表示本次是“完成打卡”，false 表示本次是“撤销打卡”。
     */
    suspend fun toggleCheckIn(childId: Long, goal: GoalEntity, dateEpochDay: Long): Boolean {
        return db.withTransaction {
            val existing = db.checkInDao().findCheckIn(childId, goal.id, dateEpochDay)
            if (existing == null) {
                db.checkInDao().insert(
                    CheckInEntity(
                        childId = childId,
                        goalId = goal.id,
                        dateEpochDay = dateEpochDay,
                        starsEarned = goal.stars
                    )
                )
                db.childDao().adjustStars(childId, goal.stars)
                db.ledgerDao().insert(
                    StarLedgerEntity(
                        childId = childId,
                        delta = goal.stars,
                        type = LedgerType.CHECK_IN.name,
                        note = "完成「${goal.title}」",
                        dateEpochDay = dateEpochDay
                    )
                )
                // 如果是一次性任务，完成后自动归档停用
                if (goal.isOneTime) {
                    db.goalDao().update(goal.copy(isActive = false))
                }
                true
            } else {
                db.checkInDao().delete(existing)
                db.childDao().adjustStars(childId, -existing.starsEarned)
                db.ledgerDao().insert(
                    StarLedgerEntity(
                        childId = childId,
                        delta = -existing.starsEarned,
                        type = LedgerType.UNDO_CHECK_IN.name,
                        note = "撤销「${goal.title}」",
                        dateEpochDay = dateEpochDay
                    )
                )
                false
            }
        }
    }

    /**
     * 家长临时加星或扣星
     */
    suspend fun adjustStarsManually(childId: Long, delta: Int, note: String) {
        if (delta == 0) return
        val today = LocalDate.now().toEpochDay()
        db.withTransaction {
            db.childDao().adjustStars(childId, delta)
            db.ledgerDao().insert(
                StarLedgerEntity(
                    childId = childId,
                    delta = delta,
                    type = if (delta > 0) LedgerType.BONUS.name else LedgerType.DEDUCT.name,
                    note = note.ifBlank { if (delta > 0) "家长特别奖励" else "约定扣星" },
                    dateEpochDay = today
                )
            )
        }
    }

    /**
     * 兑换奖励
     */
    suspend fun redeemReward(childId: Long, reward: RewardEntity): Result<Unit> = runCatching {
        val today = LocalDate.now().toEpochDay()
        db.withTransaction {
            val child = db.childDao().getById(childId)
                ?: throw IllegalStateException("找不到孩子档案")
            if (child.starBalance < reward.costStars) {
                throw IllegalStateException("小星星还不够哦，再攒 ${reward.costStars - child.starBalance} 颗吧！")
            }

            db.childDao().adjustStars(childId, -reward.costStars)
            db.redemptionDao().insert(
                RedemptionEntity(
                    childId = childId,
                    rewardId = reward.id,
                    rewardTitleSnapshot = reward.title,
                    rewardIconSnapshot = reward.iconEmoji,
                    costStars = reward.costStars,
                    status = RedemptionStatus.PENDING.name
                )
            )
            db.ledgerDao().insert(
                StarLedgerEntity(
                    childId = childId,
                    delta = -reward.costStars,
                    type = LedgerType.REDEEM.name,
                    note = "兑换「${reward.title}」",
                    dateEpochDay = today
                )
            )
            if (!reward.repeatable) {
                db.rewardDao().update(reward.copy(isActive = false))
            }
        }
    }

    suspend fun markRedemptionFulfilled(redemption: RedemptionEntity) {
        db.redemptionDao().update(
            redemption.copy(
                status = RedemptionStatus.FULFILLED.name,
                fulfilledAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveGoal(goal: GoalEntity) {
        if (goal.id == 0L) db.goalDao().insert(goal) else db.goalDao().update(goal)
    }

    suspend fun deleteGoal(goal: GoalEntity) {
        db.goalDao().delete(goal)
    }

    suspend fun saveReward(reward: RewardEntity) {
        if (reward.id == 0L) db.rewardDao().insert(reward) else db.rewardDao().update(reward)
    }

    suspend fun deleteReward(reward: RewardEntity) {
        db.rewardDao().delete(reward)
    }

    /**
     * 新增孩子档案（多孩子模式），自动为其创建 2 个默认习惯示例方便上手
     */
    suspend fun addChild(name: String, avatarEmoji: String, themeColorHex: Long): Long {
        return db.withTransaction {
            val newChildId = db.childDao().insert(
                ChildProfileEntity(
                    name = name.trim(),
                    avatarEmoji = avatarEmoji,
                    themeColorHex = themeColorHex,
                    starBalance = 0
                )
            )
            db.goalDao().insertAll(
                listOf(
                    GoalEntity(
                        childId = newChildId,
                        title = "自己按时刷牙洗脸",
                        iconEmoji = "🪥",
                        timeSlot = TimeSlot.MORNING.name,
                        repeatDaysMask = 127,
                        stars = 1,
                        sortOrder = 1
                    ),
                    GoalEntity(
                        childId = newChildId,
                        title = "按时上床乖乖睡觉",
                        iconEmoji = "😴",
                        timeSlot = TimeSlot.EVENING.name,
                        repeatDaysMask = 127,
                        stars = 1,
                        sortOrder = 2
                    )
                )
            )
            newChildId
        }
    }

    suspend fun updateChild(child: ChildProfileEntity) {
        db.childDao().update(child)
    }

    suspend fun deleteChild(child: ChildProfileEntity) {
        db.withTransaction {
            db.ledgerDao().deleteForChild(child.id)
            db.redemptionDao().deleteForChild(child.id)
            db.checkInDao().deleteForChild(child.id)
            db.goalDao().deleteForChild(child.id)
            db.childDao().delete(child)
        }
    }

    suspend fun exportBackupJson(): String = backupManager.exportToJson()

    suspend fun importBackupJson(json: String): Result<Int> = backupManager.importFromJson(json)
}
