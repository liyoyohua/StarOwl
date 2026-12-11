package com.starowl.app.data.backup

import androidx.room.withTransaction
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.starowl.app.data.local.StarOwlDatabase
import com.starowl.app.data.local.entity.CheckInEntity
import com.starowl.app.data.local.entity.ChildProfileEntity
import com.starowl.app.data.local.entity.GoalEntity
import com.starowl.app.data.local.entity.RedemptionEntity
import com.starowl.app.data.local.entity.RewardEntity
import com.starowl.app.data.local.entity.StarLedgerEntity

data class StarOwlBackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val children: List<ChildProfileEntity>,
    val goals: List<GoalEntity>,
    val checkIns: List<CheckInEntity>,
    val rewards: List<RewardEntity>,
    val redemptions: List<RedemptionEntity>,
    val ledger: List<StarLedgerEntity>
)

class BackupManager(private val db: StarOwlDatabase) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun exportToJson(): String {
        val payload = StarOwlBackupPayload(
            children = db.childDao().getAllChildrenOnce(),
            goals = db.goalDao().getAllGoalsOnce(),
            checkIns = db.checkInDao().getAllCheckInsOnce(),
            rewards = db.rewardDao().getAllRewardsOnce(),
            redemptions = db.redemptionDao().getAllRedemptionsOnce(),
            ledger = db.ledgerDao().getAllLedgerOnce()
        )
        return gson.toJson(payload)
    }

    suspend fun importFromJson(json: String): Result<Int> = runCatching {
        val payload = gson.fromJson(json, StarOwlBackupPayload::class.java)
            ?: throw IllegalArgumentException("备份文件内容无效")
        if (payload.children.isEmpty()) {
            throw IllegalArgumentException("备份文件中没有孩子档案数据")
        }

        db.withTransaction {
            db.ledgerDao().deleteAll()
            db.redemptionDao().deleteAll()
            db.checkInDao().deleteAll()
            db.goalDao().deleteAll()
            db.rewardDao().deleteAll()
            db.childDao().deleteAll()

            payload.children.forEach { db.childDao().insert(it) }
            db.goalDao().insertAll(payload.goals)
            db.checkInDao().insertAll(payload.checkIns)
            db.rewardDao().insertAll(payload.rewards)
            db.redemptionDao().insertAll(payload.redemptions)
            db.ledgerDao().insertAll(payload.ledger)
        }
        payload.children.size
    }
}
