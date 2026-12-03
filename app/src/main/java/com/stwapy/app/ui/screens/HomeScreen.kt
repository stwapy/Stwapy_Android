package com.stwapy.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.stwapy.app.R
import com.stwapy.app.StwapyApplication
import com.stwapy.app.data.api.ApiClient
import com.stwapy.app.data.model.Category
import com.stwapy.app.data.model.Institution
import com.stwapy.app.data.model.Listing
import com.stwapy.app.data.model.MockData
import com.stwapy.app.ui.components.BottomTab
import com.stwapy.app.ui.components.StwapyBottomBar
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class FlipkartCampaignBanner(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val gradientColors: List<Color>,
    val icon: ImageVector,
    val ctaText: String
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Core Data State
    var listings by remember { mutableStateOf<List<Listing>>(emptyList()) }
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var allInstitutions by remember { mutableStateOf<List<Institution>>(emptyList()) }

    // ==========================================
    // EXACT FILTERS AS REQUESTED:
    // 1. Sort By: "Newest Listings First", etc.
    // 2. Location / City: "All Locations", etc.
    // 3. Campus / College: "All Institutions", etc.
    // 4. Product Condition: "Any Condition (All)", etc.
    // 5. Price Range (INR ₹): Min, Max, presets (< ₹500, ₹500 - ₹2K, ₹2K - ₹5K, ₹5K+)
    // ==========================================
    var selectedSort by remember { mutableStateOf("Newest Listings First") }
    var selectedLocation by remember { mutableStateOf("All Locations") }
    var selectedCampus by remember { mutableStateOf("All Institutions") }
    var selectedInstitutionId by remember { mutableStateOf<String?>(null) }
    var selectedCondition by remember { mutableStateOf("Any Condition (All)") }
    var minPriceInput by remember { mutableStateOf("") }
    var maxPriceInput by remember { mutableStateOf("") }
    var selectedPricePreset by remember { mutableStateOf<String?>(null) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }

    // Search & UI
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var currentTab by remember { mutableStateOf(BottomTab.HOME) }
    var showFilterSheet by remember { mutableStateOf(false) }

    // College search query inside filter sheet
    var campusFilterSearch by remember { mutableStateOf("") }

    // Wishlist tracker set
    val wishlistedIds = remember { mutableStateListOf<String>() }

    // Reset Function
    fun resetFilters() {
        selectedSort = "Newest Listings First"
        selectedLocation = "All Locations"
        selectedCampus = "All Institutions"
        selectedInstitutionId = null
        selectedCondition = "Any Condition (All)"
        minPriceInput = ""
        maxPriceInput = ""
        selectedPricePreset = null
        selectedCategoryId = null
        campusFilterSearch = ""
        searchQuery = ""
    }

    // Active filter counter
    val activeFilterCount = (if (selectedSort != "Newest Listings First") 1 else 0) +
            (if (selectedLocation != "All Locations") 1 else 0) +
            (if (selectedCampus != "All Institutions") 1 else 0) +
            (if (selectedCondition != "Any Condition (All)") 1 else 0) +
            (if (minPriceInput.isNotBlank() || maxPriceInput.isNotBlank() || selectedPricePreset != null) 1 else 0) +
            (if (selectedCategoryId != null) 1 else 0)

    // Flipkart-Inspired Promotional Banners
    val campaignBanners = remember {
        listOf(
            FlipkartCampaignBanner(
                id = "b1",
                title = "Campus Mega Sale",
                subtitle = "Up to 70% OFF • Bicycles, Lab Coats & Dorm Furniture",
                badge = "LIMITED TIME DEALS",
                gradientColors = listOf(Color(0xFF5423A5), Color(0xFF2E1065)),
                icon = Icons.Default.Bolt,
                ctaText = "Shop Deals"
            ),
            FlipkartCampaignBanner(
                id = "b2",
                title = "Back to College Offers",
                subtitle = "Engineering & Medical Textbooks from Verified Seniors",
                badge = "SEMESTER ESSENTIALS",
                gradientColors = listOf(Color(0xFF1E3A8A), Color(0xFF0F172A)),
                icon = Icons.Default.School,
                ctaText = "Explore Books"
            ),
            FlipkartCampaignBanner(
                id = "b3",
                title = "Engineering Essentials",
                subtitle = "Casio Scientific Calculators, Mini Drafters & Tools",
                badge = "EXAM APPROVED",
                gradientColors = listOf(Color(0xFFEA580C), Color(0xFF9A3412)),
                icon = Icons.Default.Calculate,
                ctaText = "View Tools"
            ),
            FlipkartCampaignBanner(
                id = "b4",
                title = "Books & Stationery Sale",
                subtitle = "Handwritten Semester Notes, Formula Sheets & Drafter Kits",
                badge = "TOP RATED",
                gradientColors = listOf(Color(0xFF047857), Color(0xFF064E3B)),
                icon = Icons.AutoMirrored.Filled.MenuBook,
                ctaText = "Browse Notes"
            ),
            FlipkartCampaignBanner(
                id = "b5",
                title = "Electronics & Gadget Deals",
                subtitle = "Bluetooth Earbuds, Fast Chargers & Study Accessories",
                badge = "CAMPUS EXCLUSIVE",
                gradientColors = listOf(Color(0xFF7C3AED), Color(0xFF4C1D95)),
                icon = Icons.Default.Headphones,
                ctaText = "View Gadgets"
            ),
            FlipkartCampaignBanner(
                id = "b6",
                title = "Second-Hand Marketplace",
                subtitle = "Safe 1-on-1 Student Handover at Campus Cafes & Dorms",
                badge = "100% VERIFIED STUDENTS",
                gradientColors = listOf(Color(0xFF0284C7), Color(0xFF0C4A6E)),
                icon = Icons.Default.VerifiedUser,
                ctaText = "Learn More"
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { campaignBanners.size })

    // Auto-sliding Hero Banner Carousel (3.5s interval)
    LaunchedEffect(pagerState) {
        while (true) {
            delay(3500)
            if (!pagerState.isScrollInProgress) {
                val nextPage = (pagerState.currentPage + 1) % campaignBanners.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    // Load Data & Apply Filters & Sorting
    fun loadData() {
        scope.launch {
            isLoading = true
            try {
                // Fetch Categories
                val catResp = ApiClient.marketplaceService.getCategories()
                categories = if (catResp.isSuccessful && !catResp.body()?.data.isNullOrEmpty()) {
                    catResp.body()?.data ?: MockData.fallbackCategories
                } else {
                    MockData.fallbackCategories
                }

                // Fetch Institutions from backend
                val instResp = ApiClient.marketplaceService.getInstitutions()
                allInstitutions = if (instResp.isSuccessful && !instResp.body()?.data.isNullOrEmpty()) {
                    instResp.body()?.data ?: MockData.fallbackInstitutions
                } else {
                    MockData.fallbackInstitutions
                }

                // Fetch Listings
                val listResp = ApiClient.marketplaceService.getListings(
                    search = if (searchQuery.isBlank()) null else searchQuery,
                    categoryId = selectedCategoryId,
                    institutionId = selectedInstitutionId
                )

                val baseList = if (listResp.isSuccessful && !listResp.body()?.data.isNullOrEmpty()) {
                    listResp.body()?.data ?: MockData.fallbackListings
                } else {
                    MockData.fallbackListings
                }

                // Filter logic
                val filtered = baseList.filter { item ->
                    val matchesCategory = selectedCategoryId == null || item.categoryId == selectedCategoryId

                    val matchesLocation = selectedLocation == "All Locations" ||
                            item.city.contains(selectedLocation, ignoreCase = true) ||
                            item.district.contains(selectedLocation, ignoreCase = true)

                    val matchesCampus = selectedCampus == "All Institutions" ||
                            item.institutionId == selectedInstitutionId ||
                            (item.institutionName?.contains(selectedCampus, ignoreCase = true) == true)

                    val matchesCondition = selectedCondition == "Any Condition (All)" ||
                            item.condition.replace("_", " ").equals(selectedCondition, ignoreCase = true)

                    val matchesSearch = searchQuery.isBlank() ||
                            item.title.contains(searchQuery, ignoreCase = true) ||
                            item.description.contains(searchQuery, ignoreCase = true)

                    val minVal = minPriceInput.toDoubleOrNull()
                    val maxVal = maxPriceInput.toDoubleOrNull()
                    val matchesMin = minVal == null || item.price >= minVal
                    val matchesMax = maxVal == null || item.price <= maxVal

                    matchesCategory && matchesLocation && matchesCampus && matchesCondition && matchesSearch && matchesMin && matchesMax
                }

                // Sorting
                listings = when (selectedSort) {
                    "Price: Low to High" -> filtered.sortedBy { it.price }
                    "Price: High to Low" -> filtered.sortedByDescending { it.price }
                    "Most Popular" -> filtered.sortedByDescending { it.viewCount }
                    else -> filtered.sortedByDescending { it.createdAt } // "Newest Listings First"
                }
            } catch (e: Exception) {
                if (categories.isEmpty()) categories = MockData.fallbackCategories
                if (allInstitutions.isEmpty()) allInstitutions = MockData.fallbackInstitutions

                val filtered = MockData.fallbackListings.filter { item ->
                    val matchesCategory = selectedCategoryId == null || item.categoryId == selectedCategoryId

                    val matchesLocation = selectedLocation == "All Locations" ||
                            item.city.contains(selectedLocation, ignoreCase = true) ||
                            item.district.contains(selectedLocation, ignoreCase = true)

                    val matchesCampus = selectedCampus == "All Institutions" ||
                            item.institutionId == selectedInstitutionId ||
                            (item.institutionName?.contains(selectedCampus, ignoreCase = true) == true)

                    val matchesCondition = selectedCondition == "Any Condition (All)" ||
                            item.condition.replace("_", " ").equals(selectedCondition, ignoreCase = true)

                    val matchesSearch = searchQuery.isBlank() ||
                            item.title.contains(searchQuery, ignoreCase = true) ||
                            item.description.contains(searchQuery, ignoreCase = true)

                    val minVal = minPriceInput.toDoubleOrNull()
                    val maxVal = maxPriceInput.toDoubleOrNull()
                    val matchesMin = minVal == null || item.price >= minVal
                    val matchesMax = maxVal == null || item.price <= maxVal

                    matchesCategory && matchesLocation && matchesCampus && matchesCondition && matchesSearch && matchesMin && matchesMax
                }

                listings = when (selectedSort) {
                    "Price: Low to High" -> filtered.sortedBy { it.price }
                    "Price: High to Low" -> filtered.sortedByDescending { it.price }
                    "Most Popular" -> filtered.sortedByDescending { it.viewCount }
                    else -> filtered.sortedByDescending { it.createdAt }
                }
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(
        selectedSort,
        selectedLocation,
        selectedCampus,
        selectedCondition,
        minPriceInput,
        maxPriceInput,
        selectedCategoryId
    ) {
        loadData()
    }

    Scaffold(
        topBar = {
            // Flipkart-Inspired Nationwide Clean Header
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Stwapy Logo",
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(
                                text = "Stwapy",
                                fontWeight = FontWeight.Black,
                                fontSize = 21.sp,
                                color = StwapyPurple
                            )
                            Text(
                                text = "Campus Student Marketplace",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Chat.route) }) {
                        Icon(
                            Icons.Default.ChatBubbleOutline,
                            contentDescription = "Messages",
                            tint = DarkCharcoal,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    IconButton(onClick = { navController.navigate(Screen.Cart.route) }) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = Color(0xFFEF4444),
                                    contentColor = Color.White
                                ) {
                                    Text("2", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = "Cart",
                                tint = DarkCharcoal,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    IconButton(onClick = { navController.navigate(Screen.Profile.route) }) {
                        if (!StwapyApplication.userAvatarUrl.isNullOrEmpty()) {
                            AsyncImage(
                                model = StwapyApplication.userAvatarUrl,
                                contentDescription = "Profile",
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = "Profile",
                                tint = DarkCharcoal,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        },
        bottomBar = {
            StwapyBottomBar(
                currentTab = currentTab,
                onTabSelected = { tab ->
                    currentTab = tab
                    when (tab) {
                        BottomTab.HOME -> { /* Already on Home */ }
                        BottomTab.EXPLORE -> {
                            navController.navigate(Screen.Search.createRoute(""))
                        }
                        BottomTab.SELL -> navController.navigate(Screen.CreateListing.route)
                        BottomTab.WISHLIST -> navController.navigate(Screen.Wishlist.route)
                        BottomTab.PROFILE -> navController.navigate(Screen.Profile.route)
                    }
                },
                onSellClicked = {
                    navController.navigate(Screen.CreateListing.route)
                }
            )
        },
        containerColor = LightGrayBg
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 1. Search Bar with Filter Button
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable {
                                navController.navigate(Screen.Search.createRoute(searchQuery))
                            },
                        shape = RoundedCornerShape(24.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BorderGray),
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search",
                                tint = StwapyPurple,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (searchQuery.isNotBlank()) searchQuery else "Search books, calculators, drafters...",
                                fontSize = 13.sp,
                                color = if (searchQuery.isNotBlank()) DarkCharcoal else TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (searchQuery.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        loadData()
                                    },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                        }
                    }

                    // Filter Button with Active Badge Count
                    BadgedBox(
                        badge = {
                            if (activeFilterCount > 0) {
                                Badge(
                                    containerColor = StwapyPurple,
                                    contentColor = Color.White
                                ) {
                                    Text("$activeFilterCount", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (activeFilterCount > 0) StwapyPurpleLight else PureWhite,
                            border = BorderStroke(1.2.dp, if (activeFilterCount > 0) StwapyPurple else BorderGray),
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { showFilterSheet = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Tune,
                                    contentDescription = "Filters & Campus",
                                    tint = if (activeFilterCount > 0) StwapyPurple else DarkCharcoal,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Active Filter Summary Chips (if any filter is applied)
            if (activeFilterCount > 0) {
                item {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selectedCampus != "All Institutions") {
                            item {
                                ActiveFilterTag(
                                    label = selectedCampus,
                                    onDismiss = {
                                        selectedCampus = "All Institutions"
                                        selectedInstitutionId = null
                                    }
                                )
                            }
                        }
                        if (selectedLocation != "All Locations") {
                            item {
                                ActiveFilterTag(
                                    label = selectedLocation,
                                    onDismiss = { selectedLocation = "All Locations" }
                                )
                            }
                        }
                        if (selectedSort != "Newest Listings First") {
                            item {
                                ActiveFilterTag(
                                    label = selectedSort,
                                    onDismiss = { selectedSort = "Newest Listings First" }
                                )
                            }
                        }
                        if (selectedCondition != "Any Condition (All)") {
                            item {
                                ActiveFilterTag(
                                    label = selectedCondition,
                                    onDismiss = { selectedCondition = "Any Condition (All)" }
                                )
                            }
                        }
                        if (selectedPricePreset != null) {
                            item {
                                ActiveFilterTag(
                                    label = selectedPricePreset ?: "",
                                    onDismiss = {
                                        selectedPricePreset = null
                                        minPriceInput = ""
                                        maxPriceInput = ""
                                    }
                                )
                            }
                        } else if (minPriceInput.isNotBlank() || maxPriceInput.isNotBlank()) {
                            item {
                                ActiveFilterTag(
                                    label = "₹${minPriceInput.ifBlank { "0" }} - ₹${maxPriceInput.ifBlank { "Max" }}",
                                    onDismiss = {
                                        minPriceInput = ""
                                        maxPriceInput = ""
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 2. Hero Promotional Carousel
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        pageSpacing = 10.dp
                    ) { page ->
                        val banner = campaignBanners[page]
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(banner.gradientColors))
                                    .padding(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxHeight(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color.White.copy(alpha = 0.22f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = banner.icon,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = banner.badge,
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = 0.5.sp
                                            )
                                        }
                                    }

                                    Column {
                                        Text(
                                            text = banner.title,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = banner.subtitle,
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.9f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.White,
                                        modifier = Modifier.clickable {
                                            navController.navigate(Screen.Search.createRoute(banner.title))
                                        }
                                    ) {
                                        Text(
                                            text = banner.ctaText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = banner.gradientColors.first(),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(campaignBanners.size) { index ->
                            val isSelected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .height(5.dp)
                                    .width(if (isSelected) 18.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) StwapyPurple else Color(0xFFCBD5E1))
                            )
                        }
                    }
                }
            }

            // 3. Explore Categories
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Explore Categories",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkCharcoal
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selectedCategoryId != null) {
                                Text(
                                    text = "Clear Category",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StwapyPurple,
                                    modifier = Modifier.clickable { selectedCategoryId = null }
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { navController.navigate(Screen.Categories.route) }
                                ) {
                                    Text(
                                        text = "View All",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StwapyPurple
                                    )
                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = StwapyPurple,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(categories) { cat ->
                            val isSelected = selectedCategoryId == cat.id
                            FlipkartCategoryCard(
                                category = cat,
                                isSelected = isSelected,
                                onClick = {
                                    selectedCategoryId = if (isSelected) null else cat.id
                                }
                            )
                        }
                    }
                }
            }

            // 4. Discover Products Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Discover Products",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkCharcoal
                        )
                        Text(
                            text = "${listings.size} items available from student seniors",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }

                    if (activeFilterCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = StwapyPurpleLight,
                            modifier = Modifier.clickable { resetFilters() }
                        ) {
                            Text(
                                text = "Reset Filters",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StwapyPurple,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // 5. 2-Column Product Grid
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = StwapyPurple)
                    }
                }
            } else if (listings.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.SearchOff,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(50.dp)
                            )
                            Text(
                                text = "No Products Found",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = DarkCharcoal
                            )
                            Text(
                                text = "Try adjusting your price range, campus, or condition filters.",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Button(
                                onClick = { resetFilters() },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                            ) {
                                Text("Reset All Filters", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                val pairs = listings.chunked(2)
                items(pairs) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (listing in rowItems) {
                            Box(modifier = Modifier.weight(1f)) {
                                FlipkartProductCard(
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
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // ==========================================
    // 6. EXACT REQUESTED "FILTERS & CAMPUS" BOTTOM SHEET
    //
    // Filters & Campus
    // Reset
    // Sort By -> Newest Listings First
    // Location / City -> All Locations
    // Campus / College -> All Institutions
    // Product Condition -> Any Condition (All)
    // Price Range (INR ₹) -> ₹ Min, ₹ Max, < ₹500, ₹500 - ₹2K, ₹2K - ₹5K, ₹5K+
    // ==========================================
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PureWhite,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header: Title & Reset Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filters & Campus",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = DarkCharcoal
                    )
                    TextButton(onClick = { resetFilters() }) {
                        Text(
                            text = "Reset",
                            color = StwapyPurple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                HorizontalDivider(color = BorderGray)

                // 1. Sort By
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Sort By",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal
                    )
                    val sortOptions = listOf(
                        "Newest Listings First",
                        "Price: Low to High",
                        "Price: High to Low",
                        "Most Popular"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sortOptions) { option ->
                            val isSel = selectedSort == option
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedSort = option },
                                label = { Text(option, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StwapyPurpleLight,
                                    selectedLabelColor = StwapyPurple
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSel,
                                    borderColor = if (isSel) StwapyPurple else BorderGray
                                )
                            )
                        }
                    }
                }

                // 2. Location / City
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Location / City",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal
                    )
                    val locationOptions = listOf(
                        "All Locations",
                        "Bhubaneswar",
                        "Cuttack",
                        "Rourkela",
                        "Sambalpur",
                        "Berhampur",
                        "Puri",
                        "Balasore",
                        "Kharagpur",
                        "Delhi NCR",
                        "Bengaluru"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(locationOptions) { loc ->
                            val isSel = selectedLocation == loc
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedLocation = loc },
                                label = { Text(loc, fontSize = 12.sp) },
                                leadingIcon = if (loc != "All Locations") {
                                    { Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(13.dp)) }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StwapyPurpleLight,
                                    selectedLabelColor = StwapyPurple,
                                    selectedLeadingIconColor = StwapyPurple
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSel,
                                    borderColor = if (isSel) StwapyPurple else BorderGray
                                )
                            )
                        }
                    }
                }

                // 3. Campus / College
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Campus / College",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkCharcoal
                        )
                        if (selectedCampus != "All Institutions") {
                            Text(
                                text = selectedCampus,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StwapyPurple
                            )
                        }
                    }

                    // Search College input
                    OutlinedTextField(
                        value = campusFilterSearch,
                        onValueChange = { campusFilterSearch = it },
                        placeholder = { Text("Search college by name...", fontSize = 12.sp, color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = StwapyPurple) },
                        trailingIcon = {
                            if (campusFilterSearch.isNotEmpty()) {
                                IconButton(onClick = { campusFilterSearch = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = StwapyPurple,
                            unfocusedBorderColor = BorderGray
                        ),
                        singleLine = true
                    )

                    // Filtered Institutions List with "All Institutions"
                    val filteredInstitutions = remember(campusFilterSearch, allInstitutions) {
                        if (campusFilterSearch.isBlank()) allInstitutions
                        else allInstitutions.filter {
                            it.name.contains(campusFilterSearch, ignoreCase = true) ||
                                    it.shortName.contains(campusFilterSearch, ignoreCase = true) ||
                                    it.city.contains(campusFilterSearch, ignoreCase = true)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp)
                    ) {
                        LazyColumn(modifier = Modifier.padding(4.dp)) {
                            // "All Institutions" option
                            item {
                                val isAllSelected = selectedCampus == "All Institutions"
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedCampus = "All Institutions"
                                            selectedInstitutionId = null
                                        }
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isAllSelected,
                                        onClick = {
                                            selectedCampus = "All Institutions"
                                            selectedInstitutionId = null
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = StwapyPurple)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "All Institutions",
                                        fontSize = 12.sp,
                                        fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = DarkCharcoal
                                    )
                                }
                            }

                            items(filteredInstitutions) { inst ->
                                val isSelected = selectedCampus == inst.shortName || selectedInstitutionId == inst.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedCampus = inst.shortName
                                            selectedInstitutionId = inst.id
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            selectedCampus = inst.shortName
                                            selectedInstitutionId = inst.id
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = StwapyPurple)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = inst.shortName,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = DarkCharcoal
                                        )
                                        Text(
                                            text = "${inst.name} • ${inst.city}",
                                            fontSize = 10.sp,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Product Condition
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Product Condition",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal
                    )
                    val conditionOptions = listOf(
                        "Any Condition (All)",
                        "Brand New",
                        "Like New",
                        "Excellent",
                        "Good",
                        "Fair"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(conditionOptions) { cond ->
                            val isSel = selectedCondition == cond
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedCondition = cond },
                                label = { Text(cond, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StwapyPurpleLight,
                                    selectedLabelColor = StwapyPurple
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSel,
                                    borderColor = if (isSel) StwapyPurple else BorderGray
                                )
                            )
                        }
                    }
                }

                // 5. Price Range (INR ₹)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Price Range (INR ₹)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal
                    )

                    // ₹ Min and ₹ Max inputs side-by-side
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = minPriceInput,
                            onValueChange = {
                                minPriceInput = it
                                selectedPricePreset = null
                            },
                            prefix = {
                                Text("₹ ", fontWeight = FontWeight.Bold, color = DarkCharcoal, fontSize = 13.sp)
                            },
                            label = { Text("Min", fontSize = 11.sp) },
                            placeholder = { Text("0", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        Text("to", fontSize = 12.sp, color = TextMuted, fontWeight = FontWeight.Bold)

                        OutlinedTextField(
                            value = maxPriceInput,
                            onValueChange = {
                                maxPriceInput = it
                                selectedPricePreset = null
                            },
                            prefix = {
                                Text("₹ ", fontWeight = FontWeight.Bold, color = DarkCharcoal, fontSize = 13.sp)
                            },
                            label = { Text("Max", fontSize = 11.sp) },
                            placeholder = { Text("5000+", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                    }

                    // Exact requested Price Range chips: < ₹500, ₹500 - ₹2K, ₹2K - ₹5K, ₹5K+
                    val pricePresets = listOf(
                        "< ₹500",
                        "₹500 - ₹2K",
                        "₹2K - ₹5K",
                        "₹5K+"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(pricePresets) { preset ->
                            val isSel = selectedPricePreset == preset
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    if (isSel) {
                                        selectedPricePreset = null
                                        minPriceInput = ""
                                        maxPriceInput = ""
                                    } else {
                                        selectedPricePreset = preset
                                        when (preset) {
                                            "< ₹500" -> {
                                                minPriceInput = ""
                                                maxPriceInput = "500"
                                            }
                                            "₹500 - ₹2K" -> {
                                                minPriceInput = "500"
                                                maxPriceInput = "2000"
                                            }
                                            "₹2K - ₹5K" -> {
                                                minPriceInput = "2000"
                                                maxPriceInput = "5000"
                                            }
                                            "₹5K+" -> {
                                                minPriceInput = "5000"
                                                maxPriceInput = ""
                                            }
                                        }
                                    }
                                },
                                label = {
                                    Text(
                                        preset,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StwapyPurpleLight,
                                    selectedLabelColor = StwapyPurple
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSel,
                                    borderColor = if (isSel) StwapyPurple else BorderGray
                                )
                            )
                        }
                    }
                }

                // 6. Apply Filters Button
                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                ) {
                    Text(
                        text = "Apply Filters (${listings.size} Products)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// Active Filter Pill Helper
@Composable
fun ActiveFilterTag(label: String, onDismiss: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = StwapyPurpleLight,
        border = BorderStroke(1.dp, StwapyPurple.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = StwapyPurple
            )
            Icon(
                Icons.Default.Close,
                contentDescription = "Remove",
                tint = StwapyPurple,
                modifier = Modifier
                    .size(13.dp)
                    .clickable(onClick = onDismiss)
            )
        }
    }
}

// Category Card Component
@Composable
fun FlipkartCategoryCard(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val categoryIcon: ImageVector = when (category.slug) {
        "books" -> Icons.AutoMirrored.Filled.MenuBook
        "engineering-tools" -> Icons.Default.Build
        "calculators" -> Icons.Default.Calculate
        "electronics" -> Icons.Default.Devices
        "drafting-instruments" -> Icons.Default.Architecture
        "lab-equipment" -> Icons.Default.Science
        "accessories" -> Icons.Default.Headphones
        else -> Icons.Default.Category
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = if (isSelected) StwapyPurple else Color(0xFFF1F5F9),
            border = BorderStroke(1.5.dp, if (isSelected) StwapyPurple else Color(0xFFE2E8F0)),
            modifier = Modifier.size(52.dp),
            shadowElevation = if (isSelected) 3.dp else 1.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = category.name,
                    tint = if (isSelected) Color.White else StwapyPurple,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = category.name,
            fontSize = 10.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) StwapyPurple else DarkCharcoal,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 13.sp
        )
    }
}

// 2-Column Product Card Component
@Composable
fun FlipkartProductCard(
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

            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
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
                        text = listing.institutionName ?: "Campus Senior",
                        fontSize = 10.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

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
