package com.stwapy.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.stwapy.app.R
import com.stwapy.app.data.api.ApiClient
import com.stwapy.app.data.model.Listing
import com.stwapy.app.data.model.MockData
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(navController: NavController, listingId: String) {
    val context = LocalContext.current
    var listing by remember { mutableStateOf<Listing?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isFavorited by remember { mutableStateOf(false) }

    LaunchedEffect(listingId) {
        try {
            val resp = ApiClient.apiService.getListingDetails(listingId)
            if (resp.isSuccessful && resp.body()?.data != null) {
                listing = resp.body()?.data
                isFavorited = listing?.isFavoritedByMe == true
            } else {
                listing = MockData.fallbackListings.find { it.id == listingId }
            }
        } catch (e: Exception) {
            listing = MockData.fallbackListings.find { it.id == listingId }
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text("Product Details", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkCharcoal)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkCharcoal)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        isFavorited = !isFavorited
                        Toast.makeText(
                            context,
                            if (isFavorited) "Saved to Wishlist!" else "Removed from Wishlist",
                            Toast.LENGTH_SHORT
                        ).show()
                    }) {
                        Icon(
                            if (isFavorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorited) Color(0xFFEF4444) else TextMuted
                        )
                    }
                    IconButton(onClick = { navController.navigate(Screen.Cart.route) }) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Cart", tint = StwapyPurple)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = PureWhite
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Chat with Seller Button
                    OutlinedButton(
                        onClick = {
                            navController.navigate(Screen.Chat.route)
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, StwapyPurple),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = StwapyPurple, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chat / Offer", color = StwapyPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    // Buy Now Button
                    Button(
                        onClick = {
                            Toast.makeText(context, "Proceeding to Campus Checkout", Toast.LENGTH_SHORT).show()
                            navController.navigate(Screen.Checkout.route)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StwapyOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.FlashOn, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Buy Now", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PureWhite)
                    }
                }
            }
        },
        containerColor = PureWhite
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = StwapyPurple)
            }
        } else if (listing == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Product details not available.", color = TextSecondary)
            }
        } else {
            val item = listing!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Product Image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(Color(0xFFF1F5F9))
                ) {
                    AsyncImage(
                        model = item.images.firstOrNull()?.url ?: "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=600",
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SuccessGreenLight,
                        modifier = Modifier
                            .padding(14.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = item.condition.replace("_", " "),
                            color = SuccessGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Details Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Price & Title
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "₹${item.price.toInt()}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = StwapyPurple
                        )
                        if (item.isNegotiable) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StwapyOrangeLight
                            ) {
                                Text(
                                    text = "Negotiable",
                                    fontSize = 11.sp,
                                    color = StwapyOrange,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = item.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal
                    )

                    HorizontalDivider(color = BorderGray)

                    // Campus Meetup & Safe Zone Card (from Website Specs)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = EmeraldVerified.copy(alpha = 0.15f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(20.dp))
                                }
                            }
                            Column {
                                Text(
                                    text = "Campus Safe Handover Zone",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkCharcoal
                                )
                                Text(
                                    text = "Always inspect item in campus food courts or library lounges before payment.",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    // Seller Card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = LightGrayBg),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = item.sellerName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = DarkCharcoal
                                )
                                if (item.sellerVerificationStatus == "VERIFIED") {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SuccessGreenLight
                                    ) {
                                        Text(
                                            text = "Verified Student",
                                            color = SuccessGreen,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "🎓 Campus: ${item.institutionName ?: "Campus Hub"}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )

                            Text(
                                text = "📍 Safe Meeting Spot: ${item.meetingArea} (${item.city})",
                                fontSize = 12.sp,
                                color = DarkCharcoal,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Description
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Description",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DarkCharcoal
                        )
                        Text(
                            text = item.description,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
