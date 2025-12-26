package com.rewardgaming.app.data

data class UserProfile(
    val email: String = "",
    val interests: List<String> = emptyList(),
    val premiumActive: Boolean = false,
    val premiumExpireAt: Long? = null,
    val xpMonth: Long = 0,
    val completionRate: Double = 0.0,
)
