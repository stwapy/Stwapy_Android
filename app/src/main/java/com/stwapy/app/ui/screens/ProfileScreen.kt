package com.stwapy.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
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
import com.stwapy.app.StwapyApplication
import com.stwapy.app.ui.components.BottomTab
import com.stwapy.app.ui.components.StwapyBottomBar
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val isLoggedIn = !StwapyApplication.authToken.isNullOrEmpty()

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
                        Text("Student Profile", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkCharcoal)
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
        bottomBar = {
            StwapyBottomBar(
                currentTab = BottomTab.PROFILE,
                onTabSelected = { tab ->
                    when (tab) {
                        BottomTab.HOME -> navController.navigate(Screen.Home.route)
                        BottomTab.EXPLORE -> navController.navigate(Screen.Search.createRoute(""))
                        BottomTab.SELL -> navController.navigate(Screen.CreateListing.route)
                        BottomTab.WISHLIST -> navController.navigate(Screen.Wishlist.route)
                        BottomTab.PROFILE -> { /* Current */ }
                    }
                },
                onSellClicked = { navController.navigate(Screen.CreateListing.route) }
            )
        },
        containerColor = LightGrayBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(IndigoPrimary),
                contentAlignment = Alignment.Center
            ) {
                if (!StwapyApplication.userAvatarUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = StwapyApplication.userAvatarUrl,
                        contentDescription = "User Avatar",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }

            if (isLoggedIn) {
                Text(
                    text = StwapyApplication.userFullName ?: "Odisha Student Account",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = DarkCharcoal
                )

                if (!StwapyApplication.userEmail.isNullOrEmpty()) {
                    Text(
                        text = StwapyApplication.userEmail ?: "",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFECFDF5),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA7F3D0))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                        Text(
                            text = "State: Odisha (OD) • Campus Verified",
                            color = EmeraldVerified,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Premier Seller Hub Access Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(Screen.SellerHub.route) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, StwapyPurpleLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(StwapyPurpleLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, tint = StwapyPurple, modifier = Modifier.size(26.dp))
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Student Seller Hub", fontWeight = FontWeight.Black, fontSize = 15.sp, color = DarkCharcoal)
                                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFECFDF5)) {
                                    Text("ACTIVE", fontSize = 9.sp, fontWeight = FontWeight.Black, color = EmeraldVerified, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            Text(
                                "Manage campus dispatches, 7-day returns & bank/UPI escrow",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = StwapyPurple)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Navigation options
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextButton(
                            onClick = { navController.navigate(Screen.SellerHub.route) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Inventory2, contentDescription = null, tint = StwapyPurple)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("My Campus Listings & Seller Hub", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = DarkCharcoal)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                        }

                        HorizontalDivider(color = Color(0xFFF1F5F9))

                        TextButton(
                            onClick = { navController.navigate(Screen.ProfileSetup.route) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, tint = StwapyPurple)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Edit Profile & Address Details", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = DarkCharcoal)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                        }

                        HorizontalDivider(color = Color(0xFFF1F5F9))

                        TextButton(
                            onClick = { navController.navigate(Screen.OrdersList.route) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = IndigoPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("My Orders & Deliveries", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = DarkCharcoal)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                        }

                        HorizontalDivider(color = Color(0xFFF1F5F9))

                        TextButton(
                            onClick = { navController.navigate(Screen.Wishlist.route) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFEF4444))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("My Saved Wishlist", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = DarkCharcoal)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                        }

                        HorizontalDivider(color = Color(0xFFF1F5F9))

                        TextButton(
                            onClick = { navController.navigate(Screen.Chat.route) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = StwapyPurple)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("My Campus Conversations", modifier = Modifier.weight(1f), color = DarkCharcoal)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                        }

                        HorizontalDivider(color = Color(0xFFF1F5F9))

                        TextButton(
                            onClick = { navController.navigate(Screen.Verification.route) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = EmeraldVerified)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Verify Student College ID", color = EmeraldVerified, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                        }

                        HorizontalDivider(color = Color(0xFFF1F5F9))

                        TextButton(
                            onClick = {
                                StwapyApplication.clearSession()
                                navController.navigate(Screen.Home.route)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Color.Red)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Sign Out", color = Color.Red, modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                Text(
                    text = "You are currently browsing as a guest.",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { navController.navigate(Screen.Login.route) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                ) {
                    Text("Log In or Register", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
