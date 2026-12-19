package com.elifsi.evrry.consumer.ui.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.elifsi.evrry.consumer.model.FoodCatalogData
import com.elifsi.evrry.consumer.model.GroceryCatalogData
import com.elifsi.evrry.consumer.model.GroceryStore
import com.elifsi.evrry.consumer.model.Restaurant
import com.elifsi.evrry.consumer.ui.theme.*
import com.elifsi.evrry.consumer.viewmodel.ChatMessage
import com.elifsi.evrry.consumer.viewmodel.HomeViewModel
import com.elifsi.evrry.consumer.viewmodel.VoiceState

/**
 * Evrry Home Screen (Consumer Android)
 * Core Focus: Food Delivery & Grocery Mart ONLY (Finance, Rides, Super Pass removed)
 * - Location indicator & realigned QR Scanner in top bar
 * - 2-Service core grid: Food Delivery & Grocery Mart with direct navigation
 * - Vertically scrollable feed of merchant listings modeled after Grab app layout
 * - Floating side pop-up for Ellie AI Concierge with crystal-clear high-contrast text
 * Elifsi Technologies Private Limited
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeAgentScreen(
    viewModel: HomeViewModel,
    displayName: String = "Rahul",
    cartItemCount: Int = 0,
    onNavigateToFood: () -> Unit,
    onNavigateToGrocery: () -> Unit,
    onNavigateToRides: () -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onProfileClick: () -> Unit,
    onNavigateToAi: () -> Unit = {},
    onCartClick: () -> Unit = {},
    onMenuClick: () -> Unit = {}
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // 1. TOP HEADER (Location & Realigned Scanner & Profile)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF0038A8), EvrryPrimaryBlue)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Location Picker
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onNavigateToExplore() }
                                .padding(vertical = 4.dp, horizontal = 4.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Location",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "DELIVERING TO",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Kathmandu Valley",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Right Actions: Realigned QR Scanner & Profile Avatar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clickable { onNavigateToScanner() },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = "Scan QR",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clickable { onProfileClick() },
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.25f),
                                border = BorderStroke(1.5.dp, Color.White)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = displayName.take(1).uppercase(),
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. CORE FOCUS: FOOD & MART (Direct Navigation Tiles)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // FOOD DELIVERY TILE
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onNavigateToFood() },
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFFFFF7ED),
                                border = BorderStroke(1.5.dp, Color(0xFFFFEDD5)),
                                shadowElevation = 1.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(46.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFFEA580C)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Restaurant,
                                                    contentDescription = "Food Delivery",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = Color(0xFFDC2626),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "30 MINS",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "Food Delivery",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EvrryDarkCharcoal
                                        )
                                        Text(
                                            text = "Momo, Pizza & Kitchens",
                                            fontSize = 12.sp,
                                            color = Color(0xFF78350F),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            // GROCERY MART TILE
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onNavigateToGrocery() },
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFFECFDF5),
                                border = BorderStroke(1.5.dp, Color(0xFFA7F3D0)),
                                shadowElevation = 1.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(46.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFF059669)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.ShoppingBag,
                                                    contentDescription = "Grocery Mart",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = Color(0xFF047857),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "10 MINS",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "Grocery Mart",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EvrryDarkCharcoal
                                        )
                                        Text(
                                            text = "Blinkit 10m & Supermarkets",
                                            fontSize = 12.sp,
                                            color = Color(0xFF065F46),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. VERTICALLY SCROLLABLE FEED OF MERCHANT LISTINGS (Grab-style vertical feed)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Popular Kitchens Near You",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = EvrryDarkCharcoal
                    )
                    Text(
                        text = "See All ›",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EvrryPrimaryBlue,
                        modifier = Modifier.clickable { onNavigateToFood() }
                    )
                }
            }

            // 2-Column Grab-style Restaurant Feed
            val restaurants = FoodCatalogData.restaurants
            restaurants.chunked(2).forEach { pair ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Grab2ColumnCard(
                            title = pair[0].name,
                            imageUrl = pair[0].imageUrl,
                            rating = pair[0].rating,
                            offer = pair[0].offer ?: "20% off",
                            distanceOrEta = "${pair[0].deliveryEtaMinutes}m • ${pair[0].area.substringBefore(",")}",
                            isFood = true,
                            onClick = onNavigateToFood,
                            modifier = Modifier.weight(1f)
                        )
                        if (pair.size > 1) {
                            Grab2ColumnCard(
                                title = pair[1].name,
                                imageUrl = pair[1].imageUrl,
                                rating = pair[1].rating,
                                offer = pair[1].offer ?: "15% off",
                                distanceOrEta = "${pair[1].deliveryEtaMinutes}m • ${pair[1].area.substringBefore(",")}",
                                isFood = true,
                                onClick = onNavigateToFood,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Supermarkets & Express Marts",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = EvrryDarkCharcoal
                    )
                    Text(
                        text = "See All ›",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EvrryPrimaryBlue,
                        modifier = Modifier.clickable { onNavigateToGrocery() }
                    )
                }
            }

            // 2-Column Grab-style Supermarket Feed
            val stores = GroceryCatalogData.partnerStores
            stores.chunked(2).forEach { pair ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Grab2ColumnCard(
                            title = pair[0].name,
                            imageUrl = pair[0].imageUrl,
                            rating = pair[0].rating,
                            offer = pair[0].badge,
                            distanceOrEta = "${pair[0].distanceKm}km • ${pair[0].area.substringBefore(",")}",
                            isFood = false,
                            onClick = onNavigateToGrocery,
                            modifier = Modifier.weight(1f)
                        )
                        if (pair.size > 1) {
                            Grab2ColumnCard(
                                title = pair[1].name,
                                imageUrl = pair[1].imageUrl,
                                rating = pair[1].rating,
                                offer = pair[1].badge,
                                distanceOrEta = "${pair[1].distanceKm}km • ${pair[1].area.substringBefore(",")}",
                                isFood = false,
                                onClick = onNavigateToGrocery,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 4. FLOATING DEDICATED AI CONCIERGE BUTTON (Right Edge Side Button)
        Surface(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 0.dp)
                .shadow(10.dp, RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
                .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
                .clickable { onNavigateToAi() },
            color = EvrryPrimaryBlue
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF004CE8), Color(0xFF06B6D4))
                        )
                    )
                    .padding(start = 14.dp, end = 18.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Ellie AI",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * 2-Column Grab-style Card for Home Feed (Parity with Grab App)
 */
@Composable
private fun Grab2ColumnCard(
    title: String,
    imageUrl: String?,
    rating: Double,
    offer: String?,
    distanceOrEta: String,
    isFood: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shadowElevation = 2.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .background(Color(0xFFF1F5F9))
            ) {
                if (!imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(if (isFood) "🍽️" else "🏪", fontSize = 28.sp)
                    }
                }

                // Orange discount banner overlay on top-left (exactly like Grab)
                if (!offer.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp),
                        color = Color(0xFFEA580C)
                    ) {
                        Text(
                            text = offer,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = EvrryDarkCharcoal,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp,
                    modifier = Modifier.heightIn(min = 34.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("★", fontSize = 11.sp, color = Color(0xFFEAB308))
                        Text(
                            text = "$rating",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EvrryDarkCharcoal
                        )
                    }

                    Text("•", color = Color(0xFFCBD5E1), fontSize = 11.sp)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(if (isFood) "🍴" else "🛒", fontSize = 10.sp)
                        Text(
                            text = distanceOrEta,
                            fontSize = 11.sp,
                            color = Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}


