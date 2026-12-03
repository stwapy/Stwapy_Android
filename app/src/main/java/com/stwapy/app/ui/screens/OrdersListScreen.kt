package com.stwapy.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.stwapy.app.R
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.*

data class CampusOrder(
    val id: String,
    val title: String,
    val itemPrice: Double,
    val imageUrl: String,
    val date: String,
    val status: String,
    val campusLocation: String,
    val sellerName: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersListScreen(navController: NavController) {
    val sampleOrders = remember {
        listOf(
            CampusOrder(
                id = "ord-od-8921",
                title = "Casio fx-991EX Classwiz Scientific Calculator",
                itemPrice = 850.0,
                imageUrl = "https://images.unsplash.com/photo-1594980596870-8aa52a78d8cd?auto=format&fit=crop&w=600&q=80",
                date = "28 Oct 2026",
                status = "OUT_FOR_CAMPUS_HANDOVER",
                campusLocation = "Hostel KP-7, KIIT University",
                sellerName = "Aman Mohanty (KIIT)"
            ),
            CampusOrder(
                id = "ord-od-7714",
                title = "Higher Engineering Mathematics - B.S. Grewal (44th Ed)",
                itemPrice = 450.0,
                imageUrl = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=600&q=80",
                date = "24 Oct 2026",
                status = "DELIVERED",
                campusLocation = "ITER Gate 1 / Central Cafeteria",
                sellerName = "Rohan Patra (KIIT)"
            ),
            CampusOrder(
                id = "ord-od-6620",
                title = "Omega Mini Drafter with Canvas Cover & Steel Clamp",
                itemPrice = 280.0,
                imageUrl = "https://images.unsplash.com/photo-1513542789411-b6a5d4f31634?auto=format&fit=crop&w=600&q=80",
                date = "19 Oct 2026",
                status = "DELIVERED",
                campusLocation = "OUTR Bhubaneswar Main Gate",
                sellerName = "Priya Nayak (OUTR)"
            )
        )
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
                        Text("My Campus Orders", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkCharcoal)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkCharcoal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        },
        containerColor = LightGrayBg
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(sampleOrders, key = { it.id }) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Header: Order ID & Date
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ORDER #${order.id.uppercase()}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = TextSecondary,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = order.date,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        HorizontalDivider(color = BorderGray)

                        // Content Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = order.imageUrl,
                                contentDescription = order.title,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = order.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkCharcoal,
                                    maxLines = 2
                                )
                                Text(
                                    text = "₹${order.itemPrice.toInt()}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = StwapyPurple
                                )
                                Text(
                                    text = "📍 ${order.campusLocation}",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }

                        // Status Badge & Action
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isDelivered = order.status == "DELIVERED"
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isDelivered) Color(0xFFECFDF5) else Color(0xFFEFF6FF)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        if (isDelivered) Icons.Default.CheckCircle else Icons.Default.LocalShipping,
                                        contentDescription = null,
                                        tint = if (isDelivered) SuccessGreen else IndigoPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isDelivered) "Delivered & Verified" else "Out for Handover",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDelivered) SuccessGreen else IndigoPrimary
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    navController.navigate(Screen.OrderTracking.createRoute(order.id))
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Track Live", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
