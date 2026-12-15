package com.example.a211140_harith_drnorizal_project1.data

import android.util.Patterns

// LAB 4: DATA CLASS
// Model maklumat app. ViewModel simpan satu AquaFlowUiState, semua skrin baca dari sini.

// Maklumat pengguna
data class UserProfile(
    val name: String,
    val accountNo: String,
    val address: String,
    val meterNo: String,
    val email: String = ""
) {
    // akaun dikira "verified" bila ada email yang sah
    val isVerified: Boolean get() = isValidEmail(email)
}

// Patterns.EMAIL_ADDRESS: corak email yang Android dah sediakan
fun isValidEmail(email: String): Boolean =
    email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()

// Satu bil air bulanan (dipapar dalam Bills + Bill Detail screen)
data class Bill(
    val id: Int,
    val month: String,
    val litresUsed: Int,
    val amount: Double,
    val dueDate: String,
    val isPaid: Boolean
)

// Satu hadiah yang boleh ditebus dengan point (Rewards screen)
data class Reward(
    val title: String,
    val cost: Int
)

// Semua state app dalam satu tempat
data class AquaFlowUiState(
    val profile: UserProfile = DataSource.defaultProfile,
    val todayLitres: Float = 0f,
    val monthLitres: Float = 0f,
    val monthlyGoal: Float = 4500f,
    val points: Int = 260,
    val isRewardsMember: Boolean = false,
    val bills: List<Bill> = DataSource.bills
) {
    // nilai dikira terus dari field di atas (tak perlu simpan berasingan)
    val progress: Float get() = (monthLitres / monthlyGoal).coerceIn(0f, 1f)
    val percentUsed: Int get() = (monthLitres / monthlyGoal * 100).toInt()
    val outstanding: Double get() = bills.filter { !it.isPaid }.sumOf { it.amount }
}
