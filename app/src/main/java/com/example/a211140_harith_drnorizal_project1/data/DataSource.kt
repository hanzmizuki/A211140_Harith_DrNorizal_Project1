package com.example.a211140_harith_drnorizal_project1.data

//data permulaan
object DataSource {

    val defaultProfile = UserProfile(
        name = "John Smith",
        accountNo = "ASI12313",
        address = "No. 12, Jalan Air Jernih, Bangi",
        meterNo = "MTR-0098712",
        email = ""
    )

    val bills = listOf(
        Bill(id = 1, month = "October 2026", litresUsed = 4120, amount = 45.20, dueDate = "15 Nov 2026", isPaid = false),
        Bill(id = 2, month = "September 2026", litresUsed = 3870, amount = 38.90, dueDate = "15 Oct 2026", isPaid = true),
        Bill(id = 3, month = "August 2026", litresUsed = 4410, amount = 47.60, dueDate = "15 Sep 2026", isPaid = true),
        Bill(id = 4, month = "July 2026", litresUsed = 3950, amount = 40.10, dueDate = "15 Aug 2026", isPaid = true)
    )

    val rewards = listOf(
        Reward(title = "RM 2 bill rebate", cost = 100),
        Reward(title = "RM 5 bill rebate", cost = 220),
        Reward(title = "Water-saving shower head", cost = 400)
    )


    const val POINTS_LOG_USAGE = 5
    const val POINTS_PAY_BILL = 10
}
