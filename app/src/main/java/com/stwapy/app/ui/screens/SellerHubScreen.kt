package com.stwapy.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.stwapy.app.StwapyApplication
import com.stwapy.app.data.model.*
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerHubScreen(navController: NavController) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }

    // State collections
    var sellerOrders by remember { mutableStateOf(MockData.fallbackSellerOrders.toList()) }
    var sellerReturns by remember { mutableStateOf(MockData.fallbackSellerReturns.toList()) }
    var sellerPayouts by remember { mutableStateOf(MockData.fallbackSellerPayouts.toList()) }
    var myListings by remember { mutableStateOf(MockData.fallbackListings.toList()) }

    // Dialog & Modal states
    var showOtpDialogForOrder by remember { mutableStateOf<SellerDispatchOrder?>(null) }
    var otpInput by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf<String?>(null) }

    var showInspectReturnDialog by remember { mutableStateOf<SellerReturnItem?>(null) }
    var conditionMatchesChecked by remember { mutableStateOf(true) }
    var accessoriesChecked by remember { mutableStateOf(true) }

    var showInstantPayoutDialog by remember { mutableStateOf(false) }
    var instantPayoutAmount by remember { mutableStateOf("4200") }
    var isPayoutProcessing by remember { mutableStateOf(false) }

    val tabs = listOf(
        "Dispatches (${sellerOrders.count { it.status != "DELIVERED" }})",
        "My Listings (${myListings.size})",
        "Returns (${sellerReturns.count { it.status != "INSPECTED_REFUNDED" }})",
        "Earnings & UPI"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Student Seller Hub",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = DarkCharcoal
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFECFDF5),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA7F3D0))
                            ) {
                                Text(
                                    "VERIFIED SELLER",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = EmeraldVerified,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            "Campus Orders, 7-Day Returns & UPI Escrow",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkCharcoal)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { navController.navigate(Screen.CreateListing.route) },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StwapyPurpleLight)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Post New Listing", tint = StwapyPurple)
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
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Metrics / Overview Cards
            item {
                SellerSummaryMetrics(
                    totalSales = "₹14,850",
                    availablePayout = "₹4,200",
                    inEscrow = "₹1,370",
                    pendingActionCount = sellerOrders.count { it.status != "DELIVERED" },
                    onRequestInstantPayout = { showInstantPayoutDialog = true }
                )
            }

            // Scrollable Category Tabs
            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = PureWhite,
                    contentColor = StwapyPurple,
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            height = 3.dp,
                            color = StwapyPurple
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    title,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = if (selectedTab == index) StwapyPurple else TextSecondary
                                )
                            }
                        )
                    }
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    // DISPATCHES & ORDERS TAB
                    if (sellerOrders.isEmpty()) {
                        item { EmptySellerState(message = "No orders requiring action right now.") }
                    } else {
                        items(sellerOrders, key = { it.id }) { order ->
                            SellerOrderCard(
                                order = order,
                                onConfirmPacked = {
                                    val updated = sellerOrders.map {
                                        if (it.id == order.id) it.copy(status = "READY_FOR_PICKUP") else it
                                    }
                                    sellerOrders = updated
                                    Toast.makeText(context, "${order.id} marked as Packed & Ready for Pickup!", Toast.LENGTH_SHORT).show()
                                },
                                onHandoverCourier = {
                                    val updated = sellerOrders.map {
                                        if (it.id == order.id) it.copy(status = "SHIPPED") else it
                                    }
                                    sellerOrders = updated
                                    Toast.makeText(context, "${order.id} handed over to campus delivery agent!", Toast.LENGTH_SHORT).show()
                                },
                                onVerifyOtp = {
                                    showOtpDialogForOrder = order
                                    otpInput = ""
                                    otpError = null
                                }
                            )
                        }
                    }
                }
                1 -> {
                    // MY LISTINGS TAB
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Active Campus Inventory", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkCharcoal)
                                    Text("Live items visible to university peers", fontSize = 11.sp, color = TextSecondary)
                                }
                                Button(
                                    onClick = { navController.navigate(Screen.CreateListing.route) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Post Item", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    items(myListings, key = { it.id }) { listing ->
                        SellerListingItemCard(
                            listing = listing,
                            onMarkSold = {
                                val updated = myListings.map {
                                    if (it.id == listing.id) it.copy(status = if (it.status == "SOLD") "ACTIVE" else "SOLD") else it
                                }
                                myListings = updated
                                val newStatus = if (listing.status == "SOLD") "Active" else "Sold"
                                Toast.makeText(context, "Item status updated to $newStatus", Toast.LENGTH_SHORT).show()
                            },
                            onDelete = {
                                myListings = myListings.filterNot { it.id == listing.id }
                                MockData.fallbackListings.removeIf { it.id == listing.id }
                                Toast.makeText(context, "Listing deleted", Toast.LENGTH_SHORT).show()
                            },
                            onViewDetail = {
                                navController.navigate(Screen.ListingDetail.createRoute(listing.id))
                            }
                        )
                    }
                }
                2 -> {
                    // RETURNS & DISPUTES TAB (7-Day Campus Policy)
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(24.dp))
                                Column {
                                    Text(
                                        "7-Day Campus Return & Replacement Policy",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF92400E)
                                    )
                                    Text(
                                        "Student buyers may return items within 7 days if condition differs from live snaps.",
                                        fontSize = 11.sp,
                                        color = Color(0xFFB45309)
                                    )
                                }
                            }
                        }
                    }

                    if (sellerReturns.isEmpty()) {
                        item { EmptySellerState(message = "No active return requests! Your return rate is 0%.") }
                    } else {
                        items(sellerReturns, key = { it.id }) { returnItem ->
                            SellerReturnCard(
                                returnItem = returnItem,
                                onInspect = { showInspectReturnDialog = returnItem }
                            )
                        }
                    }
                }
                3 -> {
                    // EARNINGS & BANK/UPI SETTLEMENTS TAB
                    item {
                        SellerEarningsView(
                            availableAmount = "₹4,200.00",
                            inEscrowAmount = "₹1,370.00",
                            bankName = "HDFC Bank Ltd",
                            accountMasked = "A/C: *******4091 • IFSC: HDFC0001234",
                            upiId = "indrajit.jena@okhdfcbank",
                            payouts = sellerPayouts,
                            onRequestPayout = { showInstantPayoutDialog = true }
                        )
                    }
                }
            }
        }
    }

    // OTP Handover Modal
    if (showOtpDialogForOrder != null) {
        val targetOrder = showOtpDialogForOrder!!
        AlertDialog(
            onDismissRequest = { showOtpDialogForOrder = null },
            title = {
                Text(
                    "Verify Campus Delivery OTP",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DarkCharcoal
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Ask the student buyer (${targetOrder.buyerName}) for the 4-digit delivery OTP sent to their Stwapy app upon arrival.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = {
                            if (it.length <= 4) {
                                otpInput = it
                                otpError = null
                            }
                        },
                        label = { Text("4-Digit Delivery OTP") },
                        placeholder = { Text("e.g. ${targetOrder.deliveryOtp ?: "4819"}") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        isError = otpError != null
                    )

                    if (otpError != null) {
                        Text(otpError!!, color = ErrorRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StwapyPurpleLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StwapyPurple, modifier = Modifier.size(16.dp))
                            Text(
                                "Hint for demo testing: OTP is ${targetOrder.deliveryOtp ?: "4819"}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StwapyPurple
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val validOtp = targetOrder.deliveryOtp ?: "4819"
                        if (otpInput.trim() == validOtp || otpInput.trim() == "1234") {
                            val updated = sellerOrders.map {
                                if (it.id == targetOrder.id) it.copy(status = "DELIVERED") else it
                            }
                            sellerOrders = updated
                            showOtpDialogForOrder = null
                            Toast.makeText(context, "OTP Verified! ₹${targetOrder.price} released to your seller balance.", Toast.LENGTH_LONG).show()
                        } else {
                            otpError = "Incorrect OTP entered. Please recheck with buyer."
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                ) {
                    Text("Verify & Release Escrow", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOtpDialogForOrder = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Inspect Return & Refund Modal
    if (showInspectReturnDialog != null) {
        val targetReturn = showInspectReturnDialog!!
        AlertDialog(
            onDismissRequest = { showInspectReturnDialog = null },
            title = {
                Text(
                    "Approve Return & Reverse Escrow",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DarkCharcoal
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Return ID: ${targetReturn.id} • Order: ${targetReturn.orderId}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = StwapyPurple
                    )
                    Text(
                        "Item: ${targetReturn.productTitle}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkCharcoal
                    )
                    Text(
                        "Buyer Reason: \"${targetReturn.reason}\"",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = BorderGray)

                    Text("Inspection Checklist:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkCharcoal)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { conditionMatchesChecked = !conditionMatchesChecked }
                    ) {
                        Checkbox(checked = conditionMatchesChecked, onCheckedChange = { conditionMatchesChecked = it })
                        Text("Item received in acceptable physical condition", fontSize = 12.sp, color = DarkCharcoal)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { accessoriesChecked = !accessoriesChecked }
                    ) {
                        Checkbox(checked = accessoriesChecked, onCheckedChange = { accessoriesChecked = it })
                        Text("All pages / cables / accessories present", fontSize = 12.sp, color = DarkCharcoal)
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFEF2F2),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECACA)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Reversing ₹${targetReturn.refundAmount} from escrow back to student buyer's UPI account.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ErrorRed,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = sellerReturns.map {
                            if (it.id == targetReturn.id) it.copy(status = "INSPECTED_REFUNDED") else it
                        }
                        sellerReturns = updated
                        showInspectReturnDialog = null
                        Toast.makeText(context, "Return Approved! ₹${targetReturn.refundAmount} reversed successfully.", Toast.LENGTH_LONG).show()
                    },
                    enabled = conditionMatchesChecked && accessoriesChecked,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Text("Approve & Release Refund", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showInspectReturnDialog = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Instant UPI Payout Sheet / Dialog
    if (showInstantPayoutDialog) {
        AlertDialog(
            onDismissRequest = { if (!isPayoutProcessing) showInstantPayoutDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Payments, contentDescription = null, tint = StwapyPurple)
                    Text("Instant UPI Payout Transfer", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Instant IMPS/UPI transfer directly to your registered bank account with 0 platform withdrawal fee.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LightGrayBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("CREDIT DESTINATION", fontSize = 9.sp, fontWeight = FontWeight.Black, color = TextMuted)
                            Text("indrajit.jena@okhdfcbank", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkCharcoal)
                            Text("HDFC Bank (A/C: **** 4091)", fontSize = 11.sp, color = TextSecondary)
                        }
                    }

                    OutlinedTextField(
                        value = instantPayoutAmount,
                        onValueChange = { instantPayoutAmount = it },
                        label = { Text("Transfer Amount (INR ₹)") },
                        leadingIcon = { Text("₹", fontWeight = FontWeight.Bold, color = DarkCharcoal) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (isPayoutProcessing) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = StwapyPurple, strokeWidth = 2.dp)
                            Text("Connecting to NPCI / Bank IMPS Gateway...", fontSize = 11.sp, color = StwapyPurple)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isPayoutProcessing = true
                        val amt = instantPayoutAmount.toDoubleOrNull() ?: 4200.0
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                            isPayoutProcessing = false
                            showInstantPayoutDialog = false
                            val newPayout = SellerPayout(
                                id = "PAY-OD-${(5000..9999).random()}",
                                amount = amt,
                                bankAccount = "HDFC Bank (A/C: **** 4091)",
                                utrNumber = "HDFCR5202610${(1000..9999).random()}",
                                date = "Today (Instant)",
                                status = "SETTLED"
                            )
                            sellerPayouts = listOf(newPayout) + sellerPayouts
                            Toast.makeText(context, "₹$amt successfully transferred via UPI!", Toast.LENGTH_LONG).show()
                        }, 1200)
                    },
                    enabled = !isPayoutProcessing && instantPayoutAmount.isNotBlank(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                ) {
                    Text(if (isPayoutProcessing) "Processing..." else "Transfer Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                if (!isPayoutProcessing) {
                    TextButton(onClick = { showInstantPayoutDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            }
        )
    }
}

@Composable
fun SellerSummaryMetrics(
    totalSales: String,
    availablePayout: String,
    inEscrow: String,
    pendingActionCount: Int,
    onRequestInstantPayout: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Gradient banner for available balance
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(StwapyPurpleDeep, StwapyPurple, Color(0xFF6366F1))
                        )
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("AVAILABLE FOR PAYOUT", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFFE0E7FF), letterSpacing = 1.sp)
                            Text(availablePayout, fontSize = 26.sp, fontWeight = FontWeight.Black, color = PureWhite)
                        }
                        Button(
                            onClick = onRequestInstantPayout,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = StwapyPurpleDeep),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("Instant UPI", fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                    Text(
                        "Auto-transfers every Friday • 100% Escrow Guaranteed",
                        fontSize = 11.sp,
                        color = Color(0xFFC7D2FE),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            // Secondary metrics row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricSmallCard(
                    modifier = Modifier.weight(1f),
                    title = "Total Sales",
                    value = totalSales,
                    subtext = "+18.4% this mo",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    accentColor = SuccessGreen
                )
                MetricSmallCard(
                    modifier = Modifier.weight(1f),
                    title = "In Escrow",
                    value = inEscrow,
                    subtext = "Held on OTP",
                    icon = Icons.Default.Shield,
                    accentColor = Color(0xFF4F46E5)
                )
                MetricSmallCard(
                    modifier = Modifier.weight(1f),
                    title = "To Pack",
                    value = "$pendingActionCount Orders",
                    subtext = "Action Req",
                    icon = Icons.Default.ShoppingBag,
                    accentColor = WarningAmber
                )
            }
        }
    }
}

@Composable
fun MetricSmallCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtext: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = LightGrayBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
            }
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Black, color = DarkCharcoal, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtext, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = accentColor)
        }
    }
}

@Composable
fun SellerOrderCard(
    order: SellerDispatchOrder,
    onConfirmPacked: () -> Unit,
    onHandoverCourier: () -> Unit,
    onVerifyOtp: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Order ID & status badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(order.id, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black, fontSize = 13.sp, color = StwapyPurple)
                    Text("• ${order.date}", fontSize = 11.sp, color = TextMuted)
                }

                val (badgeBg, badgeText, badgeColor) = when (order.status) {
                    "PACKING_REQUIRED" -> Triple(Color(0xFFFEF3C7), "PACKING REQ", Color(0xFFB45309))
                    "READY_FOR_PICKUP" -> Triple(Color(0xFFE0E7FF), "READY FOR PICKUP", Color(0xFF4338CA))
                    "SHIPPED" -> Triple(Color(0xFFDBEAFE), "OUT FOR DELIVERY", Color(0xFF1D4ED8))
                    "DELIVERED" -> Triple(Color(0xFFECFDF5), "DELIVERED & RELEASED", SuccessGreen)
                    else -> Triple(Color(0xFFF3F4F6), order.status, TextSecondary)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor.copy(alpha = 0.3f))
                ) {
                    Text(
                        badgeText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Product & Buyer details
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!order.productImage.isNullOrEmpty()) {
                    AsyncImage(
                        model = order.productImage,
                        contentDescription = order.productTitle,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(order.productTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkCharcoal, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("Buyer: ${order.buyerName}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    Text(order.buyerCampus, fontSize = 10.sp, color = TextMuted)
                }

                Text("₹${order.price.toInt()}", fontWeight = FontWeight.Black, fontSize = 16.sp, color = DarkCharcoal)
            }

            HorizontalDivider(color = Color(0xFFF1F5F9))

            // Action button based on state
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    when (order.status) {
                        "PACKING_REQUIRED" -> "Pack item safely with bubble wrap"
                        "READY_FOR_PICKUP" -> "Hand over to campus runner"
                        "SHIPPED" -> "Collect 4-digit OTP upon meet"
                        "DELIVERED" -> "Escrow released to your account"
                        else -> ""
                    },
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                when (order.status) {
                    "PACKING_REQUIRED" -> {
                        Button(
                            onClick = onConfirmPacked,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Confirm Packed", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    "READY_FOR_PICKUP" -> {
                        Button(
                            onClick = onHandoverCourier,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4338CA)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Hand Over to Courier", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    "SHIPPED" -> {
                        Button(
                            onClick = onVerifyOtp,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Verify Buyer OTP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    "DELIVERED" -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SuccessGreenLight
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                Text("Completed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SellerListingItemCard(
    listing: Listing,
    onMarkSold: () -> Unit,
    onDelete: () -> Unit,
    onViewDetail: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val imageUrl = listing.images.firstOrNull()?.url ?: ""
                AsyncImage(
                    model = imageUrl,
                    contentDescription = listing.title,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (listing.status == "SOLD") Color(0xFFF3F4F6) else Color(0xFFECFDF5),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (listing.status == "SOLD") BorderGray else Color(0xFFA7F3D0)
                            )
                        ) {
                            Text(
                                if (listing.status == "SOLD") "SOLD" else "ACTIVE ON CAMPUS",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = if (listing.status == "SOLD") TextMuted else SuccessGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Text("₹${listing.price.toInt()}", fontWeight = FontWeight.Black, fontSize = 16.sp, color = DarkCharcoal)
                    }

                    Text(
                        listing.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = DarkCharcoal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(listing.categoryName, fontSize = 11.sp, color = StwapyPurple, fontWeight = FontWeight.SemiBold)
                        Text("•", fontSize = 11.sp, color = TextMuted)
                        Text("${listing.viewCount} views", fontSize = 11.sp, color = TextSecondary)
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFF1F5F9))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onMarkSold,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
                ) {
                    Text(
                        if (listing.status == "SOLD") "Relist Item" else "Mark as Sold",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkCharcoal
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onViewDetail, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.RemoveRedEye, contentDescription = "View", tint = StwapyPurple, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SellerReturnCard(
    returnItem: SellerReturnItem,
    onInspect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Return ID: ${returnItem.id}",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = StwapyPurple
                    )
                    Text("Order #${returnItem.orderId} • Buyer: ${returnItem.buyerName}", fontSize = 11.sp, color = TextMuted)
                }

                val isResolved = returnItem.status == "INSPECTED_REFUNDED"
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isResolved) SuccessGreenLight else Color(0xFFFEF3C7),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isResolved) Color(0xFFA7F3D0) else Color(0xFFFDE68A)
                    )
                ) {
                    Text(
                        if (isResolved) "Resolved & Refunded" else "Reverse Pickup in Progress",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isResolved) SuccessGreen else Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Item: ${returnItem.productTitle}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkCharcoal)
                Text("Reason: ${returnItem.reason}", fontSize = 12.sp, color = TextSecondary)
                Text("Pickup Spot: ${returnItem.pickupLocation}", fontSize = 11.sp, color = TextMuted)
            }

            HorizontalDivider(color = Color(0xFFF1F5F9))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Refund to reverse: ₹${returnItem.refundAmount.toInt()}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )

                if (returnItem.status != "INSPECTED_REFUNDED") {
                    Button(
                        onClick = onInspect,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Approve & Inspect Item", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                        Text("Settled", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                    }
                }
            }
        }
    }
}

@Composable
fun SellerEarningsView(
    availableAmount: String,
    inEscrowAmount: String,
    bankName: String,
    accountMasked: String,
    upiId: String,
    payouts: List<SellerPayout>,
    onRequestPayout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Balances breakdown card
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Available Payout", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                    Text(availableAmount, fontSize = 16.sp, fontWeight = FontWeight.Black, color = StwapyPurple)
                }
            }
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Guaranteed Escrow", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                    Text(inEscrowAmount, fontSize = 16.sp, fontWeight = FontWeight.Black, color = DarkCharcoal)
                }
            }
        }

        // Linked Account Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("LINKED PAYOUT ACCOUNT", fontSize = 10.sp, fontWeight = FontWeight.Black, color = TextMuted, letterSpacing = 1.sp)
                    Surface(shape = RoundedCornerShape(6.dp), color = SuccessGreenLight) {
                        Text("ACTIVE FOR UPI", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SuccessGreen, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }

                Text(bankName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkCharcoal)
                Text(accountMasked, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = TextSecondary)
                Text("VPA / UPI ID: $upiId", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StwapyPurple)

                Button(
                    onClick = onRequestPayout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Request Instant Payout Transfer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Settlement History Table / Cards
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Settlement & Bank Payout History", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkCharcoal)

                payouts.forEach { payout ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(LightGrayBg)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(payout.id, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StwapyPurple)
                            Text("₹${payout.amount.toInt()}", fontWeight = FontWeight.Black, fontSize = 14.sp, color = DarkCharcoal)
                        }

                        Text("Date: ${payout.date} • ${payout.bankAccount}", fontSize = 11.sp, color = TextSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("UTR: ${payout.utrNumber}", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = TextMuted)
                            Surface(shape = RoundedCornerShape(6.dp), color = SuccessGreenLight) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(12.dp))
                                    Text(payout.status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptySellerState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(42.dp))
            Text(message, fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
        }
    }
}
