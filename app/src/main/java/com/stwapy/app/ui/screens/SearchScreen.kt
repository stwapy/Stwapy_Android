package com.stwapy.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.stwapy.app.data.api.ApiClient
import com.stwapy.app.data.model.Listing
import com.stwapy.app.data.model.MockData
import com.stwapy.app.ui.components.BottomTab
import com.stwapy.app.ui.components.StwapyBottomBar
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.*
import kotlinx.coroutines.launch

enum class SortOption(val displayName: String) {
    RELEVANCE("Relevance (Default)"),
    TOP_SELLING("Top Selling"),
    PRICE_LOW_TO_HIGH("Price: Low to High"),
    PRICE_HIGH_TO_LOW("Price: High to Low"),
    NEWEST_FIRST("Newest First"),
    RANDOM("Random Products")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavController,
    initialQuery: String = ""
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf(initialQuery) }
    var activeSort by remember { mutableStateOf(SortOption.RELEVANCE) }
    var showSortDropdown by remember { mutableStateOf(false) }
    var searchResults by remember { mutableStateOf<List<Listing>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var hasSearched by remember { mutableStateOf(initialQuery.isNotBlank()) }

    val wishlistedIds = remember { mutableStateListOf<String>() }

    val quickSuggestions = listOf(
        "Engineering Mathematics",
        "Casio Calculator",
        "Mini Drafter",
        "Lab Coat",
        "Arduino Kit",
        "Earbuds",
        "Bicycle",
        "Study Lamp"
    )

    fun performSearch(query: String) {
        hasSearched = true
        scope.launch {
            isLoading = true
            try {
                val resp = ApiClient.marketplaceService.getListings(
                    search = if (query.isBlank()) null else query.trim()
                )
                val baseList = if (resp.isSuccessful && !resp.body()?.data.isNullOrEmpty()) {
                    resp.body()?.data ?: emptyList()
                } else {
                    // Fallback to searching mock database
                    MockData.fallbackListings.filter { item ->
                        query.isBlank() ||
                                item.title.contains(query, ignoreCase = true) ||
                                item.description.contains(query, ignoreCase = true) ||
                                item.categoryName.contains(query, ignoreCase = true)
                    }
                }

                // Apply Sorting
                searchResults = when (activeSort) {
                    SortOption.RELEVANCE -> baseList
                    SortOption.TOP_SELLING -> baseList.sortedByDescending { it.viewCount }
                    SortOption.PRICE_LOW_TO_HIGH -> baseList.sortedBy { it.price }
                    SortOption.PRICE_HIGH_TO_LOW -> baseList.sortedByDescending { it.price }
                    SortOption.NEWEST_FIRST -> baseList.sortedByDescending { it.createdAt }
                    SortOption.RANDOM -> baseList.shuffled()
                }
            } catch (e: Exception) {
                val filtered = MockData.fallbackListings.filter { item ->
                    query.isBlank() ||
                            item.title.contains(query, ignoreCase = true) ||
                            item.description.contains(query, ignoreCase = true) ||
                            item.categoryName.contains(query, ignoreCase = true)
                }
                searchResults = when (activeSort) {
                    SortOption.RELEVANCE -> filtered
                    SortOption.TOP_SELLING -> filtered.sortedByDescending { it.viewCount }
                    SortOption.PRICE_LOW_TO_HIGH -> filtered.sortedBy { it.price }
                    SortOption.PRICE_HIGH_TO_LOW -> filtered.sortedByDescending { it.price }
                    SortOption.NEWEST_FIRST -> filtered.sortedByDescending { it.createdAt }
                    SortOption.RANDOM -> filtered.shuffled()
                }
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        if (initialQuery.isNotBlank()) {
            performSearch(initialQuery)
        } else {
            // Load trending products initially
            performSearch("")
        }
    }

    LaunchedEffect(activeSort) {
        if (searchResults.isNotEmpty()) {
            searchResults = when (activeSort) {
                SortOption.RELEVANCE -> searchResults
                SortOption.TOP_SELLING -> searchResults.sortedByDescending { it.viewCount }
                SortOption.PRICE_LOW_TO_HIGH -> searchResults.sortedBy { it.price }
                SortOption.PRICE_HIGH_TO_LOW -> searchResults.sortedByDescending { it.price }
                SortOption.NEWEST_FIRST -> searchResults.sortedByDescending { it.createdAt }
                SortOption.RANDOM -> searchResults.shuffled()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            performSearch(it)
                        },
                        placeholder = {
                            Text(
                                "Search books, drafters, calculators...",
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = StwapyPurple)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    performSearch("")
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite,
                            focusedBorderColor = StwapyPurple,
                            unfocusedBorderColor = BorderGray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        singleLine = true
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkCharcoal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        },
        bottomBar = {
            StwapyBottomBar(
                currentTab = BottomTab.EXPLORE,
                onTabSelected = { tab ->
                    when (tab) {
                        BottomTab.HOME -> navController.navigate(Screen.Home.route)
                        BottomTab.EXPLORE -> { /* Current */ }
                        BottomTab.SELL -> navController.navigate(Screen.CreateListing.route)
                        BottomTab.WISHLIST -> navController.navigate(Screen.Wishlist.route)
                        BottomTab.PROFILE -> navController.navigate(Screen.Profile.route)
                    }
                },
                onSellClicked = { navController.navigate(Screen.CreateListing.route) }
            )
        },
        containerColor = LightGrayBg
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Quick Suggestion Chips
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickSuggestions) { term ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (searchQuery == term) StwapyPurpleLight else PureWhite,
                            border = BorderStroke(1.dp, if (searchQuery == term) StwapyPurple else BorderGray),
                            modifier = Modifier.clickable {
                                searchQuery = term
                                performSearch(term)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = if (searchQuery == term) StwapyPurple else TextMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = term,
                                    fontSize = 12.sp,
                                    fontWeight = if (searchQuery == term) FontWeight.Bold else FontWeight.Medium,
                                    color = if (searchQuery == term) StwapyPurple else DarkCharcoal
                                )
                            }
                        }
                    }
                }
            }

            // Results Header & Sorting Bar
            item {
                Surface(
                    color = PureWhite,
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (searchQuery.isBlank()) "All Discoveries" else "Results for \"$searchQuery\"",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkCharcoal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${searchResults.size} Products Found",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        // Sorting Dropdown Button
                        Box {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF1F5F9),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.clickable { showSortDropdown = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Sort,
                                        contentDescription = null,
                                        tint = StwapyPurple,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = activeSort.displayName.substringBefore(" ("),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DarkCharcoal
                                    )
                                    Icon(
                                        Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        tint = DarkCharcoal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showSortDropdown,
                                onDismissRequest = { showSortDropdown = false }
                            ) {
                                SortOption.values().forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option.displayName,
                                                fontSize = 13.sp,
                                                fontWeight = if (activeSort == option) FontWeight.Bold else FontWeight.Normal,
                                                color = if (activeSort == option) StwapyPurple else DarkCharcoal
                                            )
                                        },
                                        onClick = {
                                            activeSort = option
                                            showSortDropdown = false
                                        },
                                        leadingIcon = {
                                            if (activeSort == option) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = StwapyPurple,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Products Grid (2-column Flipkart layout)
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = StwapyPurple)
                    }
                }
            } else if (searchResults.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.SearchOff,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(54.dp)
                            )
                            Text(
                                text = "No products found for \"$searchQuery\"",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = DarkCharcoal
                            )
                            Text(
                                text = "Try searching for generic terms like 'Calculator', 'Maths Book', 'Drafter', or 'Earbuds'.",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    searchQuery = ""
                                    performSearch("")
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                            ) {
                                Text("View All Campus Products", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Render in pairs for 2-column Flipkart grid
                val pairs = searchResults.chunked(2)
                items(pairs) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (listing in rowItems) {
                            Box(modifier = Modifier.weight(1f)) {
                                SearchProductGridCard(
                                    listing = listing,
                                    isWishlisted = wishlistedIds.contains(listing.id),
                                    onWishlistToggle = {
                                        if (wishlistedIds.contains(listing.id)) {
                                            wishlistedIds.remove(listing.id)
                                            Toast.makeText(context, "Removed from saved items", Toast.LENGTH_SHORT).show()
                                        } else {
                                            wishlistedIds.add(listing.id)
                                            Toast.makeText(context, "Saved to Wishlist!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onClick = {
                                        navController.navigate(Screen.ListingDetail.createRoute(listing.id))
                                    }
                                )
                            }
                        }
                        // If odd number in row, add empty spacer
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }
}

@Composable
fun SearchProductGridCard(
    listing: Listing,
    isWishlisted: Boolean,
    onWishlistToggle: () -> Unit,
    onClick: () -> Unit
) {
    val origPrice = listing.originalPrice ?: (listing.price * 1.35)
    val discountPercent = if (origPrice > listing.price) {
        (((origPrice - listing.price) / origPrice) * 100).toInt()
    } else 0

    val reliableImageUrl = remember(listing.images, listing.title) {
        val raw = listing.images.firstOrNull()?.url
        if (raw.isNullOrBlank() || raw.contains("cloudinary.com/demo") || raw.contains("localhost") || raw.contains("example.com")) {
            when {
                listing.title.contains("Math", ignoreCase = true) || listing.title.contains("Book", ignoreCase = true) || listing.title.contains("Notes", ignoreCase = true) ->
                    "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=600&q=80"
                listing.title.contains("Calculator", ignoreCase = true) || listing.title.contains("Casio", ignoreCase = true) ->
                    "https://images.unsplash.com/photo-1587145820266-a5951ee6f620?w=600&q=80"
                listing.title.contains("Drafter", ignoreCase = true) || listing.title.contains("Drawing", ignoreCase = true) ->
                    "https://images.unsplash.com/photo-1581092160607-ee22621dd758?w=600&q=80"
                listing.title.contains("Earbuds", ignoreCase = true) || listing.title.contains("Headphone", ignoreCase = true) ->
                    "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=600&q=80"
                listing.title.contains("Laptop", ignoreCase = true) || listing.title.contains("Dell", ignoreCase = true) || listing.title.contains("MacBook", ignoreCase = true) ->
                    "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=600&q=80"
                listing.title.contains("Cycle", ignoreCase = true) || listing.title.contains("Bicycle", ignoreCase = true) ->
                    "https://images.unsplash.com/photo-1485965120184-e220f721d03e?w=600&q=80"
                else -> "https://images.unsplash.com/photo-1532012164546-f432f2e3777a?w=600&q=80"
            }
        } else {
            raw
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Product Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .background(Color(0xFFF1F5F9))
            ) {
                AsyncImage(
                    model = reliableImageUrl,
                    contentDescription = listing.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Condition Badge (Top Left)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SuccessGreenLight,
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        text = listing.condition.replace("_", " "),
                        color = SuccessGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Wishlist Heart Icon (Top Right)
                Surface(
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.9f),
                    modifier = Modifier
                        .padding(8.dp)
                        .size(30.dp)
                        .align(Alignment.TopEnd)
                        .clickable(onClick = onWishlistToggle)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Save",
                            tint = if (isWishlisted) Color(0xFFEF4444) else Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Body
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Title (2 lines max)
                Text(
                    text = listing.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkCharcoal,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )

                // Campus
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        Icons.Default.School,
                        contentDescription = null,
                        tint = StwapyPurple,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = listing.institutionName ?: "Campus Verified",
                        fontSize = 10.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Price, Original Price, Discount % (Flipkart Style)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "₹${listing.price.toInt()}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = DarkCharcoal
                    )

                    if (origPrice > listing.price) {
                        Text(
                            text = "₹${origPrice.toInt()}",
                            fontSize = 11.sp,
                            color = TextMuted,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }

                    if (discountPercent > 0) {
                        Text(
                            text = "$discountPercent% off",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A34A)
                        )
                    }
                }
            }
        }
    }
}
