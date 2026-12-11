package com.starowl.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.starowl.app.data.local.dao.CheckInDao
import com.starowl.app.data.local.dao.ChildDao
import com.starowl.app.data.local.dao.GoalDao
import com.starowl.app.data.local.dao.LedgerDao
import com.starowl.app.data.local.dao.RedemptionDao
import com.starowl.app.data.local.dao.RewardDao
import com.starowl.app.data.local.entity.CheckInEntity
import com.starowl.app.data.local.entity.ChildProfileEntity
import com.starowl.app.data.local.entity.GoalEntity
import com.starowl.app.data.local.entity.RedemptionEntity
import com.starowl.app.data.local.entity.RewardEntity
import com.starowl.app.data.local.entity.StarLedgerEntity
import com.starowl.app.data.local.entity.TimeSlot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ChildProfileEntity::class,
        GoalEntity::class,
        CheckInEntity::class,
        RewardEntity::class,
        RedemptionEntity::class,
        StarLedgerEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StarOwlDatabase : RoomDatabase() {
    abstract fun childDao(): ChildDao
    abstract fun goalDao(): GoalDao
    abstract fun checkInDao(): CheckInDao
    abstract fun rewardDao(): RewardDao
    abstract fun redemptionDao(): RedemptionDao
    abstract fun ledgerDao(): LedgerDao

    companion object {
        @Volatile
        private var INSTANCE: StarOwlDatabase? = null

        fun getInstance(context: Context): StarOwlDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StarOwlDatabase::class.java,
                    "starowl_local.db"
                )
                    .addCallback(SeedCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class SeedCallback(private val context: Context) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    val database = getInstance(context)
                    seedInitialData(database)
                }
            }
        }

        suspend fun seedInitialData(db: StarOwlDatabase) {
            if (db.childDao().getAllChildrenOnce().isNotEmpty()) return

            val childId = db.childDao().insert(
                ChildProfileEntity(
                    name = "小宝",
                    avatarEmoji = "🦉",
                    themeColorHex = 0xFFFFB800,
                    starBalance = 3
                )
            )

            db.goalDao().insertAll(
                listOf(
                    GoalEntity(
                        childId = childId,
                        title = "自己按时刷牙洗脸",
                        iconEmoji = "🪥",
                        timeSlot = TimeSlot.MORNING.name,
                        repeatDaysMask = 127,
                        stars = 1,
                        sortOrder = 1
                    ),
                    GoalEntity(
                        childId = childId,
                        title = "认真完成今日作业",
                        iconEmoji = "📚",
                        timeSlot = TimeSlot.AFTERNOON.name,
                        repeatDaysMask = 31, // 周一到周五
                        stars = 2,
                        sortOrder = 2
                    ),
                    GoalEntity(
                        childId = childId,
                        title = "自己收拾好玩具书包",
                        iconEmoji = "🧸",
                        timeSlot = TimeSlot.AFTERNOON.name,
                        repeatDaysMask = 127,
                        stars = 1,
                        sortOrder = 3
                    ),
                    GoalEntity(
                        childId = childId,
                        title = "阅读绘本或故事15分钟",
                        iconEmoji = "📖",
                        timeSlot = TimeSlot.EVENING.name,
                        repeatDaysMask = 127,
                        stars = 2,
                        sortOrder = 4
                    ),
                    GoalEntity(
                        childId = childId,
                        title = "按时上床乖乖睡觉",
                        iconEmoji = "😴",
                        timeSlot = TimeSlot.EVENING.name,
                        repeatDaysMask = 127,
                        stars = 1,
                        sortOrder = 5
                    )
                )
            )

            db.rewardDao().insertAll(
                listOf(
                    RewardEntity(
                        childId = null,
                        title = "看20分钟动画片",
                        iconEmoji = "📺",
                        costStars = 5,
                        repeatable = true
                    ),
                    RewardEntity(
                        childId = null,
                        title = "自选一份小零食",
                        iconEmoji = "🍦",
                        costStars = 8,
                        repeatable = true
                    ),
                    RewardEntity(
                        childId = null,
                        title = "周末去游乐场玩",
                        iconEmoji = "🎡",
                        costStars = 25,
                        repeatable = true
                    ),
                    RewardEntity(
                        childId = null,
                        title = "心仪已久的积木玩具",
                        iconEmoji = "🧩",
                        costStars = 60,
                        repeatable = false
                    )
                )
            )
        }
    }
}
