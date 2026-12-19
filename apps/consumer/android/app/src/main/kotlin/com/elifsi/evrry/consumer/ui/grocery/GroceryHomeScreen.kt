package com.elifsi.evrry.consumer.ui.grocery

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.elifsi.evrry.consumer.model.*
import com.elifsi.evrry.consumer.ui.theme.*
import com.elifsi.evrry.consumer.viewmodel.ExploreViewModel
import com.elifsi.evrry.consumer.viewmodel.GroceryViewModel

/**
 * Blinkit-Grade Grocery & Express Mart Screen
 * Starts directly with the search bar at the top, followed by Bestsellers and Main Categories.
 * Main category icons transition to dedicated sub-pages with filters and product listings.
 * Platform: Evrry Super App (Consumer Android)
 * Elifsi Technologies Private Limited
 */
@Composable
fun GroceryHomeScreen(
    groceryViewModel: GroceryViewModel,
    exploreViewModel: ExploreViewModel,
    onBack: () -> Unit,
    onNavigateToCart: () -> Unit,
    onStoreClick: (GroceryStore) -> Unit = {}
) {
    val activeHub by groceryViewModel.activeHub.collectAsState()
    val searchQuery by groceryViewModel.searchQuery.collectAsState()
    val cart by exploreViewModel.cart.collectAsState()

    // Sub-page navigation state: null = Main Blinkit categories view, non-null = dedicated category sub-page
    var selectedCategoryForSubPage by remember { mutableStateOf<GroceryCategory?>(null) }
    var selectedSubCategoryFilter by remember { mutableStateOf<String?>(null) }

    val allProducts = remember { GroceryCatalogData.products }
    val bestsellers = remember {
        allProducts.filter { it.isBestseller || it.discountPercent > 10 }.take(8)
    }

    val searchResults = remember(searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else {
            allProducts.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.brand.contains(searchQuery, ignoreCase = true) ||
                        it.tags.any { tag -> tag.contains(searchQuery, ignoreCase = true) } ||
                        (it.titleNe?.contains(searchQuery) ?: false)
            }
        }
    }

    val currentSubPageProducts = remember(selectedCategoryForSubPage, selectedSubCategoryFilter) {
        val cat = selectedCategoryForSubPage ?: return@remember emptyList<GroceryProduct>()
        val catProducts = allProducts.filter { it.categoryId == cat.id }
        if (selectedSubCategoryFilter == null || selectedSubCategoryFilter == "All") {
            catProducts
        } else {
            catProducts.filter { it.subCategory.equals(selectedSubCategoryFilter, ignoreCase = true) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. TOP HEADER & SEARCH BAR (Blinkit-Grade)
            if (selectedCategoryForSubPage == null) {
                // Blinkit Yellow Top Bar & Search
                Surface(
                    color = Color(0xFFFEF08A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Blinkit in",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EvrryDarkCharcoal
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "8 minutes",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        color = EvrryDarkCharcoal
                                    )
                                    Surface(
                                        color = Color(0xFFE0F2FE),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "⚡ 1 km away",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0369A1),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Jhamsikhel, Lalitpur ▾",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            // Top-Right Cart Icon Button with Badge
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.dp, Color(0xFFCBD5E1), CircleShape)
                                    .clickable { onNavigateToCart() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Cart",
                                    tint = if (cart.itemCount > 0) Color(0xFF047857) else EvrryDarkCharcoal,
                                    modifier = Modifier.size(20.dp)
                                )
                                if (cart.itemCount > 0) {
                                    Surface(
                                        color = Color(0xFF047857),
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 2.dp, y = (-2).dp)
                                            .size(18.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (cart.itemCount > 99) "99+" else "${cart.itemCount}",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Search Input Box with Mic Icon
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = EvrryMutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search \"milk, bread, wai wai, eggs...\"",
                                            fontSize = 13.sp,
                                            color = EvrryMutedText
                                        )
                                    }
                                    androidx.compose.foundation.text.BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { groceryViewModel.setSearchQuery(it) },
                                        textStyle = androidx.compose.ui.text.TextStyle(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = EvrryDarkCharcoal
                                        ),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        tint = EvrryMutedText,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { groceryViewModel.setSearchQuery("") }
                                    )
                                } else {
                                    Text("🎙️", fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                // Category Sub-Page Top Header (Blinkit Parity)
                Surface(
                    color = Color.White,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        selectedCategoryForSubPage = null
                                        selectedSubCategoryFilter = null
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = EvrryDarkCharcoal
                                    )
                                }
                                Column {
                                    Text(
                                        text = selectedCategoryForSubPage!!.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EvrryDarkCharcoal
                                    )
                                    Text(
                                        text = "Delivering to : Jhamsikhel ▾",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF047857)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(onClick = { /* Search */ }) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = EvrryDarkCharcoal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF1F5F9))
                                        .clickable { onNavigateToCart() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = "Cart",
                                        tint = if (cart.itemCount > 0) Color(0xFF047857) else EvrryDarkCharcoal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Top Filter Chips Bar (Filters ▾, Sort ▾, Type ▾)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Filters ▾", "Sort ▾", "Type ▾", "In Stock").forEach { filterLabel ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                ) {
                                    Text(
                                        text = filterLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = EvrryDarkCharcoal,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. MAIN BODY: LIVE SEARCH OR CATEGORY SUB-PAGE OR BLINKIT HOME
            if (searchQuery.isNotEmpty()) {
                // LIVE SEARCH RESULTS VIEW
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp)
                ) {
                    Text(
                        text = "Search results for \"$searchQuery\" (${searchResults.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = EvrryDarkCharcoal,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )

                    if (searchResults.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 60.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🔍", fontSize = 42.sp)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "No products found for \"$searchQuery\"",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EvrryDarkCharcoal
                                )
                                Text(
                                    text = "Try searching milk, bread, wai wai, eggs, or apples",
                                    fontSize = 12.sp,
                                    color = EvrryMutedText
                                )
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = if (cart.itemCount > 0) 100.dp else 24.dp)
                        ) {
                            items(searchResults, key = { it.id }) { product ->
                                GroceryProductCard(
                                    product = product,
                                    activeHub = activeHub,
                                    exploreViewModel = exploreViewModel,
                                    groceryViewModel = groceryViewModel
                                )
                            }
                        }
                    }
                }
            } else if (selectedCategoryForSubPage != null) {
                // DEDICATED CATEGORY SUB-PAGE (Blinkit Parity: Left Subcategory Sidebar + Right 2-Column Product Grid)
                val cat = selectedCategoryForSubPage!!
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left Vertical Subcategory Sidebar
                    Column(
                        modifier = Modifier
                            .width(82.dp)
                            .fillMaxHeight()
                            .background(Color.White)
                            .border(BorderStroke(0.5.dp, Color(0xFFE2E8F0)))
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))
                        cat.subcategories.forEach { subCat ->
                            val isSelected = (selectedSubCategoryFilter == subCat) || (subCat == "All" && selectedSubCategoryFilter == null)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedSubCategoryFilter = subCat },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Green active indicator bar
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(48.dp)
                                        .background(if (isSelected) Color(0xFF047857) else Color.Transparent)
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 4.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) Color(0xFFECFDF5) else Color(0xFFF1F5F9),
                                        border = BorderStroke(1.dp, if (isSelected) Color(0xFFA7F3D0) else Color.Transparent),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = when (subCat) {
                                                    "All" -> "🧺"
                                                    "Milk" -> "🥛"
                                                    "Curd & Yogurt" -> "🥣"
                                                    "Paneer & Tofu" -> "🧈"
                                                    "Butter & Ghee" -> "🧈"
                                                    "Eggs & Bread" -> "🥚"
                                                    "Daily Veggies" -> "🥕"
                                                    "Leafy Greens" -> "🥬"
                                                    "Potatoes & Onions" -> "🥔"
                                                    "Fresh Fruits" -> "🍎"
                                                    "Chips & Crisps" -> "🥔"
                                                    "Biscuits & Cookies" -> "🍪"
                                                    "Wai Wai & Chowchow" -> "🍜"
                                                    "Soft Drinks" -> "🥤"
                                                    else -> "📦"
                                                },
                                                fontSize = 18.sp
                                            )
                                        }
                                    }
                                    Text(
                                        text = subCat,
                                        fontSize = 9.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color(0xFF047857) else EvrryMutedText,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        lineHeight = 11.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(100.dp))
                    }

                    // Right Content Area: Green Banner + 2-Column Product Grid
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(Color(0xFFF9FBFC))
                    ) {
                        // Green Seasonal Banner (Blinkit Parity)
                        Surface(
                            color = Color(0xFFDCFCE7),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Fresh ${cat.name}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EvrryDarkCharcoal
                                    )
                                    Text(
                                        text = "Nutritional goodness in every bite",
                                        fontSize = 10.sp,
                                        color = Color(0xFF15803D)
                                    )
                                }
                                Text(cat.emoji, fontSize = 22.sp)
                            }
                        }

                        // 2-Column Product Grid
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(top = 2.dp, bottom = if (cart.itemCount > 0) 100.dp else 24.dp)
                        ) {
                            items(currentSubPageProducts, key = { it.id }) { product ->
                                GroceryProductCard(
                                    product = product,
                                    activeHub = activeHub,
                                    exploreViewModel = exploreViewModel,
                                    groceryViewModel = groceryViewModel
                                )
                            }
                        }
                    }
                }
            } else {
                // BLINKIT HOME VIEW: Bestsellers 2x3 Collage Grid + Express Products
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(top = 10.dp, bottom = if (cart.itemCount > 0) 100.dp else 32.dp)
                ) {
                    // Quick Category Strip (All, Winter, Electronics, Beauty, Gifting...)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val quickCats = listOf(
                                "All" to "🛍️",
                                "Veggies" to "🥦",
                                "Snacks" to "🥨",
                                "Dairy" to "🥛",
                                "Noodles" to "🍜",
                                "Staples" to "🍚",
                                "Drinks" to "🧃"
                            )
                            quickCats.forEach { (name, icon) ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (name == "All") Color(0xFF0F172A) else Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    modifier = Modifier.clickable {
                                        val matched = GroceryCatalogData.categories.find { it.name.contains(name, ignoreCase = true) }
                                        if (matched != null) {
                                            selectedCategoryForSubPage = matched
                                            selectedSubCategoryFilter = null
                                        }
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(icon, fontSize = 12.sp)
                                        Text(
                                            text = name,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (name == "All") Color.White else EvrryDarkCharcoal
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 1. BESTSELLERS 2x3 COLLAGE GRID (Blinkit Parity)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bestsellers",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = EvrryDarkCharcoal
                                )
                                Text(
                                    text = "⚡ 8 mins",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF047857)
                                )
                            }

                            // 2 Rows of 3 Collage Cards (6 categories total)
                            val cats = GroceryCatalogData.categories
                            val collageItems = listOf(
                                Triple(cats.getOrNull(1) ?: cats[0], "+135 more", "Vegetables & Fruits"),
                                Triple(cats.getOrNull(2) ?: cats[0], "+343 more", "Chips & Namkeen"),
                                Triple(cats.getOrNull(0) ?: cats[0], "+152 more", "Bakery & Biscuits"),
                                Triple(cats.getOrNull(4) ?: cats[0], "+124 more", "Oil, Ghee & Masala"),
                                Triple(cats.getOrNull(3) ?: cats[0], "+175 more", "Sweets & Chocolates"),
                                Triple(cats.getOrNull(5) ?: cats[0], "+11 more", "Dairy & Bread")
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                collageItems.chunked(3).forEach { chunk ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        chunk.forEach { (cat, moreCount, label) ->
                                            BlinkitCategoryCollageCard(
                                                category = cat,
                                                displayLabel = label,
                                                moreCountText = moreCount,
                                                sampleImages = GroceryCatalogData.getSampleImagesForCategory(cat.id),
                                                onClick = {
                                                    selectedCategoryForSubPage = cat
                                                    selectedSubCategoryFilter = null
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (chunk.size < 3) {
                                            for (i in 0 until (3 - chunk.size)) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. GROCERY & KITCHEN SECTION
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Grocery & Kitchen",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = EvrryDarkCharcoal
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(bestsellers, key = { it.id }) { product ->
                                    Box(modifier = Modifier.width(160.dp)) {
                                        GroceryProductCard(
                                            product = product,
                                            activeHub = activeHub,
                                            exploreViewModel = exploreViewModel,
                                            groceryViewModel = groceryViewModel
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. PERSISTENT FLOATING BASKET & FREE DELIVERY NUDGE
        if (cart.itemCount > 0) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Free delivery progress bar
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFD1FAE5), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (cart.isFreeDeliveryEligible) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("🎉", fontSize = 12.sp)
                                    Text(
                                        text = "FREE Delivery Unlocked! (Saved Rs 50)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF047857)
                                    )
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("🚚", fontSize = 12.sp)
                                    Text(
                                        text = "Add Rs ${cart.amountNeededForFreeDelivery.toInt()} more for FREE Delivery",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EvrryDarkCharcoal
                                    )
                                }
                            }
                            Text(
                                text = "${(cart.freeDeliveryProgress * 100).toInt()}%",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF047857)
                            )
                        }
                        LinearProgressIndicator(
                            progress = { cart.freeDeliveryProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFF047857),
                            trackColor = Color(0xFFE2E8F0)
                        )
                    }
                }

                // FLOATING BASKET ACTION BAR
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF047857),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToCart() }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = CircleShape
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Basket",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "${cart.itemCount} ${if (cart.itemCount == 1) "ITEM" else "ITEMS"}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White.copy(alpha = 0.85f),
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Rs ${cart.subtotalNpr.toInt()}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "View Basket",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "→",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Express Quick Mart Single-Card Grocery Product Card
 */
@Composable
fun GroceryProductCard(
    product: GroceryProduct,
    activeHub: GroceryHub,
    exploreViewModel: ExploreViewModel,
    groceryViewModel: GroceryViewModel,
    modifier: Modifier = Modifier
) {
    var selectedVariantIndex by remember(product.id) { mutableIntStateOf(0) }

    val activeVariant = if (product.variants.isNotEmpty()) {
        product.variants.getOrNull(selectedVariantIndex) ?: product.variants.first()
    } else null

    val activeItemId = activeVariant?.id ?: product.id
    val currentPrice = activeVariant?.priceNpr ?: product.priceNpr
    val currentMrp = activeVariant?.mrpNpr ?: product.mrpNpr
    val currentPackSize = activeVariant?.packSize ?: product.packSize
    val currentStock = activeVariant?.stockQuantity ?: product.stockQuantity
    val currentDiscount = activeVariant?.discountPercent ?: product.discountPercent

    val catalogItem = remember(product, activeVariant) {
        CatalogItem(
            id = activeItemId,
            vertical = "grocery",
            title = if (activeVariant != null && product.variants.size > 1) "${product.title} (${activeVariant.packSize})" else product.title,
            subtitle = "$currentPackSize • ${product.brand}",
            priceNpr = currentPrice,
            originalPriceNpr = currentMrp,
            vendorName = activeHub.name,
            vendorId = activeHub.id,
            rating = 4.9,
            etaMinutes = activeHub.etaMinutes,
            tags = product.tags
        )
    }

    val currentQty = exploreViewModel.getItemQty(activeItemId)
    val isOutOfStock = currentStock <= 0
    val isLowStock = currentStock in 1..3

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, EvrrySubtleBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            // Product Thumbnail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                val prodImg = product.imageUrl ?: GroceryCatalogData.getCategorySampleImage(product.categoryId)
                AsyncImage(
                    model = if (prodImg.startsWith("http")) prodImg else "https://vsdkaijsiuzommgqibse.supabase.co/storage/v1/object/public/catalog/$prodImg",
                    contentDescription = product.title,
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    contentScale = ContentScale.Crop
                )

                // ETA Tag
                Surface(
                    color = Color.White.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFA7F3D0)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    Text(
                        text = "⚡ 10m",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF047857),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }

                if (currentDiscount > 0) {
                    Surface(
                        color = Color(0xFF047857),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                    ) {
                        Text(
                            text = "$currentDiscount% OFF",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                if (isLowStock) {
                    Surface(
                        color = Color(0xFFFFFBEB),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp)
                    ) {
                        Text(
                            text = "Only $currentStock left",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Pack size or variant selector
            if (product.variants.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    product.variants.forEachIndexed { index, variant ->
                        val isVariantSelected = index == selectedVariantIndex
                        Surface(
                            color = if (isVariantSelected) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isVariantSelected) Color(0xFF10B981) else Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier.clickable { selectedVariantIndex = index }
                        ) {
                            Text(
                                text = variant.packSize,
                                fontSize = 9.sp,
                                fontWeight = if (isVariantSelected) FontWeight.Black else FontWeight.SemiBold,
                                color = if (isVariantSelected) Color(0xFF047857) else EvrryMutedText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            } else {
                Surface(
                    color = Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = currentPackSize,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EvrryMutedText,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Title
            Text(
                text = product.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = EvrryDarkCharcoal,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Price Row + Add Button / Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Rs ${currentPrice.toInt()}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = EvrryDarkCharcoal
                    )
                    if (currentMrp > currentPrice) {
                        Text(
                            text = "Rs ${currentMrp.toInt()}",
                            fontSize = 10.sp,
                            color = EvrryMutedText,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }

                if (isOutOfStock) {
                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EvrrySubtleBorder)
                    ) {
                        Text(
                            text = "Sold Out",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EvrryMutedText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                } else if (currentQty == 0) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF047857)),
                        modifier = Modifier.clickable {
                            if (exploreViewModel.hasConflict(activeHub.id, "grocery")) {
                                exploreViewModel.clearAndAdd(catalogItem)
                            } else {
                                exploreViewModel.addToCart(catalogItem)
                            }
                        }
                    ) {
                        Text(
                            text = "ADD",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF047857),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    Surface(
                        color = Color(0xFF047857),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "−",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier
                                    .clickable { exploreViewModel.removeFromCart(activeItemId) }
                                    .padding(horizontal = 6.dp)
                            )
                            Text(
                                text = "$currentQty",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            Text(
                                text = "+",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier
                                    .clickable {
                                        val canInc = if (activeVariant != null) {
                                            groceryViewModel.canIncrementVariant(activeVariant, product.maxPerOrder, currentQty)
                                        } else {
                                            groceryViewModel.canIncrement(product, currentQty)
                                        }
                                        if (canInc) {
                                            exploreViewModel.addToCart(catalogItem)
                                        }
                                    }
                                    .padding(horizontal = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 2x3 Blinkit-Style Category Collage Card with 4 mini images & item count badge
 */
@Composable
private fun BlinkitCategoryCollageCard(
    category: GroceryCategory,
    displayLabel: String,
    moreCountText: String,
    sampleImages: List<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // 2x2 Mini Image Collage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF8FAFC))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.weight(1f)) {
                        MiniCollageImage(sampleImages.getOrNull(0), Modifier.weight(1f))
                        MiniCollageImage(sampleImages.getOrNull(1), Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.weight(1f)) {
                        MiniCollageImage(sampleImages.getOrNull(2), Modifier.weight(1f))
                        MiniCollageImage(sampleImages.getOrNull(3), Modifier.weight(1f))
                    }
                }

                // Count badge at bottom-left (+135 more)
                Surface(
                    color = Color.White.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFCBD5E1)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(3.dp)
                ) {
                    Text(
                        text = moreCountText,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569),
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                    )
                }
            }

            Text(
                text = displayLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = EvrryDarkCharcoal,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 14.sp,
                modifier = Modifier.heightIn(min = 28.dp)
            )
        }
    }
}

@Composable
private fun MiniCollageImage(imageUrl: String?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(1.5.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFF1F5F9)),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}
