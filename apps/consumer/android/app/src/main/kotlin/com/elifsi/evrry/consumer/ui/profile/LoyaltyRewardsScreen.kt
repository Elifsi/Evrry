package com.elifsi.evrry.consumer.ui.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elifsi.evrry.consumer.model.LoyaltyLeague
import com.elifsi.evrry.consumer.ui.theme.*
import com.elifsi.evrry.consumer.viewmodel.LoyaltyViewModel

/**
 * Dedicated Rewards & Loyalty Tier Screen with Japanese Loyalty Stamp Cards & Daily Check-In Coins
 * Platform: Evrry Super App (Consumer Android)
 * Elifsi Technologies Private Limited
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoyaltyRewardsScreen(
    loyaltyViewModel: LoyaltyViewModel,
    onBack: () -> Unit
) {
    val loyaltyState by loyaltyViewModel.loyaltyState.collectAsState()
    val stampCard by loyaltyViewModel.stampCard.collectAsState()

    var showClaimSuccess by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Rewards & Loyalty",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = EvrryDarkCharcoal
                        )
                        Text(
                            text = "Evrry Club Tier & Retention Rewards",
                            fontSize = 11.sp,
                            color = EvrryMutedText
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = EvrryDarkCharcoal
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF9FBFF))
            )
        },
        containerColor = Color(0xFFF9FBFF)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 48.dp)
        ) {
            // 1. TIER HERO CARD (Exact Balance: 840 Points, Tier: Silver Voyager, 1,160 pts to Gold)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "CURRENT BALANCE",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White.copy(alpha = 0.8f),
                                        letterSpacing = 0.8.sp
                                    )
                                    Text(
                                        text = "${loyaltyState.tierPoints} Points",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("🥈", fontSize = 12.sp)
                                        Text(
                                            text = loyaltyState.league.label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Tier Progress to Gold Executive", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                    Text("${loyaltyState.pointsToNext} pts to next tier", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                LinearProgressIndicator(
                                    progress = { loyaltyState.progressToNext },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = Color(0xFFFBBF24),
                                    trackColor = Color.White.copy(alpha = 0.25f)
                                )
                            }
                        }
                    }
                }
            }

            // 2. LOYALTY STAMP CARD (10-Slot Order Reward Rally)
            item {
                Surface(
                    color = Color(0xFFFFFDF8),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFF2DDB5)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("💮", fontSize = 14.sp)
                                    Text(
                                        text = "LOYALTY STAMP CARD",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFFB45309),
                                        letterSpacing = 0.5.sp
                                    )
                                }
                                Text(
                                    text = "Evrry Food & Mart Orders (6/10)",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EvrryDarkCharcoal
                                )
                            }
                            Surface(
                                color = Color(0xFFFEF3C7),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "Card #1",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "Get 1 stamp with each food or mart order. Collect 10 stamps to unlock your Flat Rs 500 rebate voucher!",
                            fontSize = 12.sp,
                            color = EvrryMutedText,
                            lineHeight = 16.sp
                        )

                        // 10 STAMP SLOTS (2 ROWS OF 5)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Row 1: Stamps 1 to 5
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                for (i in 1..5) {
                                    StampSlot(
                                        index = i,
                                        isStamped = i <= 6,
                                        isFinalReward = false
                                    )
                                }
                            }

                            // Row 2: Stamps 6 to 10
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                for (i in 6..10) {
                                    StampSlot(
                                        index = i,
                                        isStamped = i <= 6,
                                        isFinalReward = i == 10
                                    )
                                }
                            }
                        }

                        // Bottom status
                        Surface(
                            color = Color(0xFFFEF2F2),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECACA)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("🎁", fontSize = 16.sp)
                                Text(
                                    text = "4 more stamps until Flat NPR 500 Voucher unlocks!",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFDC2626)
                                )
                            }
                        }
                    }
                }
            }

            // 3. DAILY CHECK-IN COINS
            item {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EvrrySubtleBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("🪙", fontSize = 14.sp)
                                    Text(
                                        text = "DAILY CHECK-IN COINS",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = EvrryPrimaryBlue,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                                Text(
                                    text = "4-Day Streak Bonus 🔥",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EvrryDarkCharcoal
                                )
                            }

                            Surface(
                                color = Color(0xFFEFF6FF),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("💰", fontSize = 12.sp)
                                    Text(
                                        text = "${loyaltyState.eCoinsBalance} Coins",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EvrryPrimaryBlue
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Check in daily to build your streak and earn free E-Coins redeemable for delivery fee waivers and restaurant discounts.",
                            fontSize = 12.sp,
                            color = EvrryMutedText,
                            lineHeight = 16.sp
                        )

                        // 7-DAY STREAK CALENDAR
                        val days = listOf(
                            Pair("Day 1", 10),
                            Pair("Day 2", 15),
                            Pair("Day 3", 20),
                            Pair("Day 4", 25),
                            Pair("Day 5", 30),
                            Pair("Day 6", 50),
                            Pair("Day 7", 100)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            days.forEachIndexed { idx, (dayLabel, coinValue) ->
                                val dayNum = idx + 1
                                val isPastClaimed = dayNum <= loyaltyState.consecutiveCheckinDays && loyaltyState.hasCheckedInToday || dayNum < loyaltyState.consecutiveCheckinDays
                                val isToday = dayNum == loyaltyState.consecutiveCheckinDays && !loyaltyState.hasCheckedInToday

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isPastClaimed -> Color(0xFFECFDF5)
                                        isToday -> Color(0xFFEFF6FF)
                                        else -> Color(0xFFF8FAFC)
                                    },
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        when {
                                            isPastClaimed -> Color(0xFFA7F3D0)
                                            isToday -> EvrryPrimaryBlue
                                            else -> EvrrySubtleBorder
                                        }
                                    ),
                                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = dayLabel,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = EvrryMutedText
                                        )
                                        Text(
                                            text = if (isPastClaimed) "✓" else "+$coinValue",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                isPastClaimed -> Color(0xFF047857)
                                                isToday -> EvrryPrimaryBlue
                                                else -> EvrryDarkCharcoal
                                            }
                                        )
                                        Text(
                                            text = if (dayNum == 7) "🎁" else "🪙",
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }

                        // CLAIM BUTTON
                        Button(
                            onClick = {
                                if (loyaltyViewModel.claimDailyCheckin()) {
                                    showClaimSuccess = true
                                }
                            },
                            enabled = !loyaltyState.hasCheckedInToday,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EvrryPrimaryBlue,
                                disabledContainerColor = Color(0xFFE2E8F0)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Text(
                                text = if (loyaltyState.hasCheckedInToday) "Checked in for Today ✓" else "Claim Today's +30 E-Coins",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (loyaltyState.hasCheckedInToday) Color(0xFF64748B) else Color.White
                            )
                        }

                        AnimatedVisibility(visible = showClaimSuccess) {
                            Surface(
                                color = Color(0xFFECFDF5),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("🎉", fontSize = 14.sp)
                                    Text(
                                        text = "+30 E-Coins & +15 Tier points added to your balance!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF047857)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. HOW TO EARN POINTS (Mobility 10 pts, Food/Grocery 1 pt per Rs 50, Ratings 50 pts)
            item {
                Text(
                    text = "HOW TO EARN POINTS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = EvrryMutedText,
                    letterSpacing = 0.5.sp
                )
            }

            item {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, EvrrySubtleBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        EarnRuleRow(
                            icon = Icons.Default.DirectionsCar,
                            title = "Mobility Rides",
                            description = "Earn 10 points per completed ride"
                        )
                        HorizontalDivider(color = EvrrySubtleBorder)
                        EarnRuleRow(
                            icon = Icons.Default.Fastfood,
                            title = "Food & Grocery Orders",
                            description = "Earn 1 point for every Rs 50 spent"
                        )
                        HorizontalDivider(color = EvrrySubtleBorder)
                        EarnRuleRow(
                            icon = Icons.Default.RateReview,
                            title = "Ratings & Reviews",
                            description = "Earn 50 points per rated driver/kitchen"
                        )
                    }
                }
            }

            // 5. TIER PRIVILEGES BREAKDOWN
            item {
                Text(
                    text = "TIER PRIVILEGES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = EvrryMutedText,
                    modifier = Modifier.padding(top = 4.dp),
                    letterSpacing = 0.5.sp
                )
            }

            val tiers = listOf(
                TierData(
                    name = "Bronze Explorer",
                    multiplier = "1x Points",
                    benefits = "Base 1x points · Standard booking commission",
                    color = Color(0xFFCD7F32),
                    badge = "🥉"
                ),
                TierData(
                    name = "Silver Voyager (Current Tier)",
                    multiplier = "1.25x Points",
                    benefits = "1.25x points multiplier · 10% off restaurant prep · Priority dispatch",
                    color = Color(0xFF64748B),
                    badge = "🥈"
                ),
                TierData(
                    name = "Gold Executive",
                    multiplier = "1.5x Points",
                    benefits = "1.5x points multiplier · Free delivery on orders > Rs 500 · Instant courier pairing",
                    color = Color(0xFFD97706),
                    badge = "🥇"
                ),
                TierData(
                    name = "Platinum VIP",
                    multiplier = "2x Points",
                    benefits = "2x points multiplier · Dedicated VIP concierge · Zero cancellation fees",
                    color = Color(0xFF2563EB),
                    badge = "💎"
                )
            )

            tiers.forEach { tier ->
                item {
                    Surface(
                        color = if (tier.name.contains("Current")) Color(0xFFF8FAFC) else Color.White,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (tier.name.contains("Current")) 1.5.dp else 1.dp,
                                color = if (tier.name.contains("Current")) EvrryPrimaryBlue else EvrrySubtleBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = tier.color.copy(alpha = 0.12f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(tier.badge, fontSize = 20.sp)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = tier.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = EvrryDarkCharcoal
                                    )
                                    Surface(
                                        color = tier.color.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = tier.multiplier,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tier.color,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = tier.benefits,
                                    fontSize = 12.sp,
                                    color = EvrryMutedText,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class TierData(
    val name: String,
    val multiplier: String,
    val benefits: String,
    val color: Color,
    val badge: String
)

/**
 * Loyalty Reward Stamp Slot
 */
@Composable
private fun StampSlot(
    index: Int,
    isStamped: Boolean,
    isFinalReward: Boolean
) {
    Surface(
        shape = CircleShape,
        color = when {
            isStamped -> Color(0xFFFEF2F2)
            isFinalReward -> Color(0xFFFEF3C7)
            else -> Color(0xFFF8FAFC)
        },
        border = androidx.compose.foundation.BorderStroke(
            width = if (isStamped) 1.5.dp else 1.dp,
            color = when {
                isStamped -> Color(0xFFEF4444)
                isFinalReward -> Color(0xFFF59E0B)
                else -> Color(0xFFCBD5E1)
            }
        ),
        modifier = Modifier.size(54.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isStamped) {
                // Official Red Seal Stamp
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "💮",
                        fontSize = 17.sp
                    )
                    Text(
                        text = "STAMPED",
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFDC2626),
                        letterSpacing = 0.4.sp
                    )
                }
            } else if (isFinalReward) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎁", fontSize = 16.sp)
                    Text("500", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Color(0xFFB45309))
                }
            } else {
                Text(
                    text = "$index",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

@Composable
private fun EarnRuleRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = CircleShape, color = Color(0xFFEFF6FF), modifier = Modifier.size(36.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = EvrryPrimaryBlue, modifier = Modifier.size(18.dp))
            }
        }
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EvrryDarkCharcoal)
            Text(description, fontSize = 11.sp, color = EvrryMutedText)
        }
    }
}
