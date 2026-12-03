package com.stwapy.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.stwapy.app.ui.components.BottomTab
import com.stwapy.app.ui.components.StwapyBottomBar
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.*

data class CategoryMeta(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val itemCount: Int,
    val gradientColors: List<Color>,
    val subcategories: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(navController: NavController) {
    var expandedCategoryId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val allCategories = remember {
        listOf(
            CategoryMeta(
                id = "cat-books",
                name = "Engineering & Medical Books",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                itemCount = 342,
                gradientColors = listOf(Color(0xFF6366F1), Color(0xFF4F46E5)),
                subcategories = listOf(
                    "First Year Common Core",
                    "Computer Science & IT",
                    "Mechanical & Civil",
                    "Electrical & Electronics",
                    "Medical & Anatomy",
                    "Law & MBA Notes"
                )
            ),
            CategoryMeta(
                id = "cat-tools",
                name = "Engineering Lab Tools",
                icon = Icons.Default.Build,
                itemCount = 188,
                gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFD97706)),
                subcategories = listOf(
                    "Digital Multimeters",
                    "Breadboards & Jumpers",
                    "Soldering Iron Kits",
                    "Arduino & ESP32 Starter Kits",
                    "Component Organizers"
                )
            ),
            CategoryMeta(
                id = "cat-calculators",
                name = "Scientific Calculators",
                icon = Icons.Default.Calculate,
                itemCount = 95,
                gradientColors = listOf(Color(0xFF10B981), Color(0xFF059669)),
                subcategories = listOf(
                    "Casio fx-991EX Classwiz",
                    "Casio fx-991MS Standard",
                    "Casio fx-82MS Foundation",
                    "TI Graphing Calculators"
                )
            ),
            CategoryMeta(
                id = "cat-electronics",
                name = "Hostel Electronics",
                icon = Icons.Default.Devices,
                itemCount = 215,
                gradientColors = listOf(Color(0xFF3B82F6), Color(0xFF2563EB)),
                subcategories = listOf(
                    "ANC Earbuds & Headphones",
                    "Laptop Stands & Coolers",
                    "Surge Protectors & Extensions",
                    "USB-C Cables & Fast Chargers",
                    "External Hard Drives"
                )
            ),
            CategoryMeta(
                id = "cat-drafting",
                name = "Drafting & Architecture",
                icon = Icons.Default.Architecture,
                itemCount = 74,
                gradientColors = listOf(Color(0xFF8B5CF6), Color(0xFF7C3AED)),
                subcategories = listOf(
                    "Mini Drafters with Clamps",
                    "Engineering Drawing Boards",
                    "T-Scales & Set Squares",
                    "Rotring Technical Pens",
                    "Drawing Sheet Tubes"
                )
            ),
            CategoryMeta(
                id = "cat-lab",
                name = "Lab Aprons & Kits",
                icon = Icons.Default.Science,
                itemCount = 112,
                gradientColors = listOf(Color(0xFFEC4899), Color(0xFFDB2777)),
                subcategories = listOf(
                    "100% Pure Cotton Lab Coats",
                    "Medical Dissection Kits",
                    "Anti-Fog Safety Goggles",
                    "Chemistry Reagent Flasks"
                )
            ),
            CategoryMeta(
                id = "cat-mobility",
                name = "Bicycles & Mobility",
                icon = Icons.Default.PedalBike,
                itemCount = 48,
                gradientColors = listOf(Color(0xFF14B8A6), Color(0xFF0D9488)),
                subcategories = listOf(
                    "Geared Mountain Bikes",
                    "Single Speed City Cycles",
                    "Cycle Number Combination Locks",
                    "LED Bike Headlights & Bells"
                )
            ),
            CategoryMeta(
                id = "cat-dorm",
                name = "Hostel Room Essentials",
                icon = Icons.Default.Hotel,
                itemCount = 163,
                gradientColors = listOf(Color(0xFFF97316), Color(0xFFEA580C)),
                subcategories = listOf(
                    "Adjustable LED Study Lamps",
                    "Electric Travel Kettles",
                    "Foldable Mattress & Cushions",
                    "Laundry Bags & Hangers",
                    "Door Shoe Organizers"
                )
            )
        )
    }

    val filteredCategories = remember(searchQuery) {
        if (searchQuery.isBlank()) allCategories
        else allCategories.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.subcategories.any { sub -> sub.contains(searchQuery, ignoreCase = true) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Browse Categories", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkCharcoal)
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
                        BottomTab.EXPLORE -> { /* Already in Category / Explore */ }
                        BottomTab.SELL -> navController.navigate(Screen.CreateListing.route)
                        BottomTab.WISHLIST -> navController.navigate(Screen.Wishlist.route)
                        BottomTab.PROFILE -> navController.navigate(Screen.Profile.route)
                    }
                },
                onSellClicked = { navController.navigate(Screen.CreateListing.route) }
            )
        },
        containerColor = LightGrayBg
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Search Input
            item(span = { GridItemSpan(2) }) {
                Column(modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search 8+ student categories...", fontSize = 13.sp, color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = StwapyPurple) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite,
                            focusedBorderColor = StwapyPurple,
                            unfocusedBorderColor = BorderGray
                        )
                    )
                }
            }

            // Categories Grid
            items(filteredCategories, key = { it.id }) { cat ->
                val isExpanded = expandedCategoryId == cat.id

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expandedCategoryId = if (isExpanded) null else cat.id
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Icon with Gradient Circle
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(cat.gradientColors)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                cat.icon,
                                contentDescription = cat.name,
                                tint = PureWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Text(
                            text = cat.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DarkCharcoal,
                            minLines = 2,
                            maxLines = 2
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${cat.itemCount} items",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                            Icon(
                                if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = StwapyPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Expandable Subcategory Drawer
                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HorizontalDivider(color = BorderGray, thickness = 0.8.dp)

                                cat.subcategories.forEach { sub ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(StwapyPurpleLight.copy(alpha = 0.5f))
                                            .clickable {
                                                navController.navigate(Screen.Search.createRoute(sub))
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = sub,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = DarkCharcoal,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            Icons.Default.ArrowOutward,
                                            contentDescription = null,
                                            tint = StwapyPurple,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Spacing
            item(span = { GridItemSpan(2) }) {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
