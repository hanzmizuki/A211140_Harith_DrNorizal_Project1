package com.example.a211140_harith_drnorizal_project1.ui

import androidx.lifecycle.ViewModel
import com.example.a211140_harith_drnorizal_project1.data.AquaFlowUiState
import com.example.a211140_harith_drnorizal_project1.data.DataSource
import com.example.a211140_harith_drnorizal_project1.data.Reward
import com.example.a211140_harith_drnorizal_project1.data.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// LAB 4: VIEWMODEL
class AquaFlowViewModel : ViewModel() {


    private val _uiState = MutableStateFlow(AquaFlowUiState())
    val uiState: StateFlow<AquaFlowUiState> = _uiState.asStateFlow()

    fun addUsage(litres: Float) {
        _uiState.update { state ->
            state.copy(
                todayLitres = state.todayLitres + litres,
                monthLitres = state.monthLitres + litres,
                points = if (state.isRewardsMember) state.points + DataSource.POINTS_LOG_USAGE else state.points
            )
        }
    }

    fun setGoal(goal: Float) {
        _uiState.update { it.copy(monthlyGoal = goal) }
    }

    // Profile screen
    fun updateProfile(profile: UserProfile) {
        _uiState.update { it.copy(profile = profile) }
    }

    // Bill Detail screen
    fun payBill(billId: Int) {
        _uiState.update { state ->
            state.copy(
                bills = state.bills.map { bill ->
                    if (bill.id == billId) bill.copy(isPaid = true) else bill
                },
                points = if (state.isRewardsMember) state.points + DataSource.POINTS_PAY_BILL else state.points
            )
        }
    }

    // Rewards screen
    fun joinRewards() {
        _uiState.update { it.copy(isRewardsMember = true) }
    }

    fun redeem(reward: Reward): Boolean {
        val state = _uiState.value
        if (!state.isRewardsMember || state.points < reward.cost) return false
        _uiState.update { it.copy(points = it.points - reward.cost) }
        return true
    }
}
