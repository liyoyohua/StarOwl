package com.starowl.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.starowl.app.data.local.AppSettings
import com.starowl.app.data.local.ParentLockMode
import com.starowl.app.data.local.PreferencesManager
import com.starowl.app.data.local.entity.CheckInEntity
import com.starowl.app.data.local.entity.ChildProfileEntity
import com.starowl.app.data.local.entity.GoalEntity
import com.starowl.app.data.local.entity.RedemptionEntity
import com.starowl.app.data.local.entity.RewardEntity
import com.starowl.app.data.local.entity.StarLedgerEntity
import com.starowl.app.data.repository.StarOwlRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class GoalWithStatus(
    val goal: GoalEntity,
    val isCompletedToday: Boolean
)

data class StarOwlUiState(
    val isLoading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val children: List<ChildProfileEntity> = emptyList(),
    val activeChild: ChildProfileEntity? = null,
    val todayDate: LocalDate = LocalDate.now(),
    val todayGoals: List<GoalWithStatus> = emptyList(),
    val allChildGoals: List<GoalEntity> = emptyList(),
    val rewards: List<RewardEntity> = emptyList(),
    val allRewards: List<RewardEntity> = emptyList(),
    val redemptions: List<RedemptionEntity> = emptyList(),
    val ledger: List<StarLedgerEntity> = emptyList(),
    val selectedMonth: YearMonth = YearMonth.now(),
    val monthlyStarsByDay: Map<Int, Int> = emptyMap()
)

@OptIn(ExperimentalCoroutinesApi::class)
class StarOwlViewModel(
    private val repository: StarOwlRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val childrenAndSettings = combine(
        repository.observeAllChildren(),
        prefs.settings
    ) { children, settings ->
        val active = children.find { it.id == settings.activeChildId } ?: children.firstOrNull()
        Triple(children, settings, active)
    }

    private val childScopedData = childrenAndSettings.flatMapLatest { (children, settings, active) ->
        if (active == null) {
            flowOf(
                StarOwlUiState(
                    isLoading = false,
                    settings = settings,
                    children = children,
                    activeChild = null
                )
            )
        } else {
            val today = LocalDate.now()
            val todayEpoch = today.toEpochDay()

            val monthCheckInsFlow = _selectedMonth.flatMapLatest { ym ->
                val start = ym.atDay(1).toEpochDay()
                val end = ym.atEndOfMonth().toEpochDay()
                repository.observeCheckInsInRange(active.id, start, end)
            }

            val basePart = combine(
                repository.observeGoalsForChild(active.id),
                repository.observeCheckInsForDate(active.id, todayEpoch),
                repository.observeRewardsForChild(active.id),
                repository.observeAllRewards()
            ) { goals, todayCheckIns, childRewards, allRewards ->
                Quadruple(goals, todayCheckIns, childRewards, allRewards)
            }

            val historyPart = combine(
                repository.observeRedemptionsForChild(active.id),
                repository.observeLedgerForChild(active.id),
                _selectedMonth,
                monthCheckInsFlow
            ) { redemptions, ledger, month, monthCheckIns ->
                Quadruple(redemptions, ledger, month, monthCheckIns)
            }

            combine(basePart, historyPart) { base, history ->
                val (goals, todayCheckIns, childRewards, allRewards) = base
                val (redemptions, ledger, month, monthCheckIns) = history

                val completedGoalIds = todayCheckIns.map { it.goalId }.toSet()
                val dayOfWeekValue = today.dayOfWeek.value

                val todayGoals = goals
                    .filter { it.isActive && it.isScheduledForDayOfWeek(dayOfWeekValue) }
                    .map { GoalWithStatus(it, it.id in completedGoalIds) }

                val starsByDay = mutableMapOf<Int, Int>()
                monthCheckIns.forEach { ci ->
                    val dayOfMonth = LocalDate.ofEpochDay(ci.dateEpochDay).dayOfMonth
                    starsByDay[dayOfMonth] = (starsByDay[dayOfMonth] ?: 0) + ci.starsEarned
                }

                StarOwlUiState(
                    isLoading = false,
                    settings = settings,
                    children = children,
                    activeChild = active,
                    todayDate = today,
                    todayGoals = todayGoals,
                    allChildGoals = goals,
                    rewards = childRewards.filter { it.isActive },
                    allRewards = allRewards,
                    redemptions = redemptions,
                    ledger = ledger,
                    selectedMonth = month,
                    monthlyStarsByDay = starsByDay
                )
            }
        }
    }

    val uiState: StateFlow<StarOwlUiState> = childScopedData.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StarOwlUiState()
    )

    fun selectChild(childId: Long) {
        prefs.setActiveChildId(childId)
    }

    fun toggleGoalCheckIn(goal: GoalEntity) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            val completed = repository.toggleCheckIn(
                childId = child.id,
                goal = goal,
                dateEpochDay = LocalDate.now().toEpochDay()
            )
            if (completed) {
                _toastMessage.tryEmit("太棒啦！完成「${goal.title}」，获得 +${goal.stars} ⭐")
            } else {
                _toastMessage.tryEmit("已撤销「${goal.title}」的今日打卡")
            }
        }
    }

    fun adjustStarsManually(delta: Int, note: String) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            repository.adjustStarsManually(child.id, delta, note)
            val prefix = if (delta > 0) "特别奖励 +$delta ⭐" else "约定调整 $delta ⭐"
            _toastMessage.tryEmit(prefix)
        }
    }

    fun redeemReward(reward: RewardEntity) {
        val child = uiState.value.activeChild ?: return
        viewModelScope.launch {
            val result = repository.redeemReward(child.id, reward)
            result.onSuccess {
                _toastMessage.tryEmit("兑换成功！已消耗 ${reward.costStars} ⭐，快找爸妈兑现吧！")
            }.onFailure { err ->
                _toastMessage.tryEmit(err.message ?: "兑换失败")
            }
        }
    }

    fun markRedemptionFulfilled(redemption: RedemptionEntity) {
        viewModelScope.launch {
            repository.markRedemptionFulfilled(redemption)
            _toastMessage.tryEmit("已标记「${redemption.rewardTitleSnapshot}」为已兑现")
        }
    }

    fun saveGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.saveGoal(goal)
            _toastMessage.tryEmit("目标已保存")
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
            _toastMessage.tryEmit("已删除目标「${goal.title}」")
        }
    }

    fun saveReward(reward: RewardEntity) {
        viewModelScope.launch {
            repository.saveReward(reward)
            _toastMessage.tryEmit("奖励已保存")
        }
    }

    fun deleteReward(reward: RewardEntity) {
        viewModelScope.launch {
            repository.deleteReward(reward)
            _toastMessage.tryEmit("已删除奖励「${reward.title}」")
        }
    }

    fun addChild(name: String, avatarEmoji: String, themeColorHex: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val newId = repository.addChild(name, avatarEmoji, themeColorHex)
            prefs.setActiveChildId(newId)
            _toastMessage.tryEmit("已添加孩子档案「$name」")
        }
    }

    fun updateChild(child: ChildProfileEntity) {
        viewModelScope.launch {
            repository.updateChild(child)
            _toastMessage.tryEmit("档案已更新")
        }
    }

    fun deleteChild(child: ChildProfileEntity) {
        if (uiState.value.children.size <= 1) {
            _toastMessage.tryEmit("至少保留一个孩子档案哦")
            return
        }
        viewModelScope.launch {
            repository.deleteChild(child)
            val remaining = uiState.value.children.firstOrNull { it.id != child.id }
            if (remaining != null) {
                prefs.setActiveChildId(remaining.id)
            }
            _toastMessage.tryEmit("已删除档案「${child.name}」")
        }
    }

    fun setMultiChildMode(enabled: Boolean) {
        prefs.setMultiChildMode(enabled)
        _toastMessage.tryEmit(if (enabled) "已开启多孩子模式" else "已切换为单孩子简洁模式")
    }

    fun setParentLockMode(mode: ParentLockMode) {
        prefs.setParentLockMode(mode)
    }

    fun setParentPin(pin: String) {
        prefs.setParentPin(pin)
        _toastMessage.tryEmit("家长密码已更新")
    }

    fun setAllowDeduction(allow: Boolean) {
        prefs.setAllowDeduction(allow)
    }

    fun changeMonth(deltaMonths: Long) {
        _selectedMonth.value = _selectedMonth.value.plusMonths(deltaMonths)
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val res = repository.importBackupJson(json)
            res.onSuccess { count ->
                _toastMessage.tryEmit("恢复成功！共恢复 $count 个孩子档案的数据")
            }.onFailure { e ->
                _toastMessage.tryEmit("导入失败：${e.message}")
            }
        }
    }

    class Factory(
        private val repository: StarOwlRepository,
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StarOwlViewModel(repository, prefs) as T
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
