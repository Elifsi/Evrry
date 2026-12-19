package com.elifsi.evrry.consumer.model

import kotlinx.serialization.Serializable

/**
 * Gamified Loyalty, Tiered Leagues, Stamp Cards & Vouchers Domain Models
 * Aligned with Supabase Migration 0008 (public.user_loyalty, public.vouchers, public.user_stamp_cards)
 * Platform: Evrry Super App (Consumer Android)
 * Elifsi Technologies Private Limited
 */

enum class LoyaltyLeague(
    val id: String,
    val label: String,
    val minPoints: Int,
    val coinMultiplier: Double,
    val perkDescription: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long
) {
    BRONZE("bronze", "Bronze Explorer", 0, 1.0, "Base 1x points · Standard booking commission", 0xFFCD7F32, 0xFF8C531B),
    SILVER("silver", "Silver Voyager", 800, 1.25, "1.25x points multiplier · 10% off restaurant prep · Priority dispatch", 0xFF94A3B8, 0xFF475569),
    GOLD("gold", "Gold Executive", 2000, 1.5, "1.5x points multiplier · Free delivery on orders > Rs 500 · Instant courier pairing", 0xFFF59E0B, 0xFFD97706),
    PLATINUM("platinum", "Platinum VIP", 5000, 2.0, "2x points multiplier · Dedicated VIP concierge · Zero cancellation fees", 0xFF0284C7, 0xFF0369A1);

    companion object {
        fun fromPoints(points: Int): LoyaltyLeague {
            return when {
                points >= PLATINUM.minPoints -> PLATINUM
                points >= GOLD.minPoints -> GOLD
                points >= SILVER.minPoints -> SILVER
                else -> BRONZE
            }
        }

        fun nextLeague(current: LoyaltyLeague): LoyaltyLeague? {
            return when (current) {
                BRONZE -> SILVER
                SILVER -> GOLD
                GOLD -> PLATINUM
                PLATINUM -> null
            }
        }
    }
}

@Serializable
data class UserLoyaltyState(
    val currentLeague: String = "silver",
    val tierPoints: Int = 840,
    val eCoinsBalance: Int = 320,
    val consecutiveCheckinDays: Int = 4,
    val hasCheckedInToday: Boolean = false,
    val lastCheckinDate: String? = "2026-10-09"
) {
    val league: LoyaltyLeague get() = LoyaltyLeague.fromPoints(tierPoints)
    val nextLeague: LoyaltyLeague? get() = LoyaltyLeague.nextLeague(league)

    val progressToNext: Float
        get() {
            val next = nextLeague ?: return 1f
            val span = next.minPoints - league.minPoints
            if (span <= 0) return 1f
            return ((tierPoints - league.minPoints).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }

    val pointsToNext: Int
        get() {
            val next = nextLeague ?: return 0
            return (next.minPoints - tierPoints).coerceAtLeast(0)
        }
}

@Serializable
data class DigitalStampCard(
    val id: String = "stamp-card-main",
    val vertical: String = "all",
    val currentStamps: Int = 7,
    val totalSlots: Int = 10,
    val rewardTitle: String = "Flat NPR 500 Rebate Voucher",
    val completedSheetsCount: Int = 1
) {
    val isCompleted: Boolean get() = currentStamps >= totalSlots
    val stampsRemaining: Int get() = (totalSlots - currentStamps).coerceAtLeast(0)
}

@Serializable
data class VoucherItem(
    val id: String,
    val code: String,
    val title: String,
    val description: String,
    val discountText: String,               // e.g. "NPR 150 OFF", "FREE DELIVERY"
    val discountType: String,               // "flat_amount", "percentage", "free_delivery"
    val minOrderNpr: Double,
    val applicableVertical: String,         // "all", "food", "grocery", "rides", "hotels"
    val expiryDaysText: String,             // e.g. "Expires in 4 days"
    val isUsed: Boolean = false
)

@Serializable
data class ReferralInfo(
    val referralCode: String = "EVRRY-RAHUL",
    val inviteeRewardNpr: Int = 100,
    val referrerRewardNpr: Int = 150,
    val friendsInvitedCount: Int = 4,
    val totalEarnedNpr: Int = 450,
    val shareUrl: String = "https://evrry.com.np/r/rahul_evrry"
)
