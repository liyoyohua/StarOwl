package com.starowl.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.starowl.app.data.local.entity.CheckInEntity
import com.starowl.app.data.local.entity.ChildProfileEntity
import com.starowl.app.data.local.entity.GoalEntity
import com.starowl.app.data.local.entity.RedemptionEntity
import com.starowl.app.data.local.entity.RewardEntity
import com.starowl.app.data.local.entity.StarLedgerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildDao {
    @Query("SELECT * FROM child_profile ORDER BY id ASC")
    fun observeAllChildren(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profile ORDER BY id ASC")
    suspend fun getAllChildrenOnce(): List<ChildProfileEntity>

    @Query("SELECT * FROM child_profile WHERE id = :id")
    suspend fun getById(id: Long): ChildProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(child: ChildProfileEntity): Long

    @Update
    suspend fun update(child: ChildProfileEntity)

    @Query("UPDATE child_profile SET starBalance = MAX(0, starBalance + :delta) WHERE id = :childId")
    suspend fun adjustStars(childId: Long, delta: Int)

    @Delete
    suspend fun delete(child: ChildProfileEntity)

    @Query("DELETE FROM child_profile")
    suspend fun deleteAll()
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goal WHERE childId = :childId ORDER BY sortOrder ASC, id ASC")
    fun observeGoalsForChild(childId: Long): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goal ORDER BY id ASC")
    suspend fun getAllGoalsOnce(): List<GoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: GoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(goals: List<GoalEntity>)

    @Update
    suspend fun update(goal: GoalEntity)

    @Delete
    suspend fun delete(goal: GoalEntity)

    @Query("DELETE FROM goal WHERE childId = :childId")
    suspend fun deleteForChild(childId: Long)

    @Query("DELETE FROM goal")
    suspend fun deleteAll()
}

@Dao
interface CheckInDao {
    @Query("SELECT * FROM check_in_log WHERE childId = :childId AND dateEpochDay = :dateEpochDay")
    fun observeCheckInsForDate(childId: Long, dateEpochDay: Long): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM check_in_log WHERE childId = :childId AND dateEpochDay BETWEEN :startDay AND :endDay")
    fun observeCheckInsInRange(childId: Long, startDay: Long, endDay: Long): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM check_in_log WHERE childId = :childId AND goalId = :goalId AND dateEpochDay = :dateEpochDay LIMIT 1")
    suspend fun findCheckIn(childId: Long, goalId: Long, dateEpochDay: Long): CheckInEntity?

    @Query("SELECT * FROM check_in_log ORDER BY id ASC")
    suspend fun getAllCheckInsOnce(): List<CheckInEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(checkIn: CheckInEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(checkIns: List<CheckInEntity>)

    @Delete
    suspend fun delete(checkIn: CheckInEntity)

    @Query("DELETE FROM check_in_log WHERE childId = :childId")
    suspend fun deleteForChild(childId: Long)

    @Query("DELETE FROM check_in_log")
    suspend fun deleteAll()
}

@Dao
interface RewardDao {
    @Query("SELECT * FROM reward WHERE childId IS NULL OR childId = :childId ORDER BY costStars ASC, id ASC")
    fun observeRewardsForChild(childId: Long): Flow<List<RewardEntity>>

    @Query("SELECT * FROM reward ORDER BY costStars ASC, id ASC")
    fun observeAllRewards(): Flow<List<RewardEntity>>

    @Query("SELECT * FROM reward ORDER BY id ASC")
    suspend fun getAllRewardsOnce(): List<RewardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reward: RewardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rewards: List<RewardEntity>)

    @Update
    suspend fun update(reward: RewardEntity)

    @Delete
    suspend fun delete(reward: RewardEntity)

    @Query("DELETE FROM reward")
    suspend fun deleteAll()
}

@Dao
interface RedemptionDao {
    @Query("SELECT * FROM redemption_log WHERE childId = :childId ORDER BY createdAt DESC")
    fun observeRedemptionsForChild(childId: Long): Flow<List<RedemptionEntity>>

    @Query("SELECT * FROM redemption_log ORDER BY id ASC")
    suspend fun getAllRedemptionsOnce(): List<RedemptionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(redemption: RedemptionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(redemptions: List<RedemptionEntity>)

    @Update
    suspend fun update(redemption: RedemptionEntity)

    @Query("DELETE FROM redemption_log WHERE childId = :childId")
    suspend fun deleteForChild(childId: Long)

    @Query("DELETE FROM redemption_log")
    suspend fun deleteAll()
}

@Dao
interface LedgerDao {
    @Query("SELECT * FROM star_ledger WHERE childId = :childId ORDER BY createdAt DESC LIMIT 100")
    fun observeLedgerForChild(childId: Long): Flow<List<StarLedgerEntity>>

    @Query("SELECT * FROM star_ledger ORDER BY id ASC")
    suspend fun getAllLedgerOnce(): List<StarLedgerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: StarLedgerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<StarLedgerEntity>)

    @Query("DELETE FROM star_ledger WHERE childId = :childId")
    suspend fun deleteForChild(childId: Long)

    @Query("DELETE FROM star_ledger")
    suspend fun deleteAll()
}
