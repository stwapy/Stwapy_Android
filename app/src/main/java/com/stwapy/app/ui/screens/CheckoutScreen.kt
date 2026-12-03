package com.stwapy.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.stwapy.app.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(navController: NavController) {
    val context = LocalContext.current
    var selectedPaymentMethod by remember { mutableStateOf("UPI") }
    var selectedAddressIndex by remember { mutableStateOf(0) }
    var isPlacingOrder by remember { mutableStateOf(false) }

    val addresses = listOf(
        "Hostel KP-7, Room 304, KIIT University Campus, Patia, Bhubaneswar - 751024",
        "OUTR Campus Boys Hostel 2, Ghatikia, Bhubaneswar - 751003"
    )

    val payableAmount = 1100.0

    fun triggerUpiPayment() {
        val upiUri = Uri.parse("upi://pay?pa=stwapy.pay@hdfcbank&pn=StwapyTechnologies&am=$payableAmount&cu=INR&tn=OrderPayment")
        val upiIntent = Intent(Intent.ACTION_VIEW, upiUri)
        try {
            val chooser = Intent.createChooser(upiIntent, "Pay with UPI")
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "No UPI App found. Simulating payment confirmation...", Toast.LENGTH_SHORT).show()
            // Navigate to Order Confirmation
            navController.navigate(Screen.OrderConfirmation.createRoute("ord-od-8921"))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout & Payment", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 16.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Amount", fontSize = 12.sp, color = Color.Gray)
                        Text("₹${payableAmount.toInt()}", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    }
                    Button(
                        onClick = {
                            isPlacingOrder = true
                            if (selectedPaymentMethod == "UPI") {
                                triggerUpiPayment()
                            } else {
                                navController.navigate(Screen.OrderConfirmation.createRoute("ord-od-8921"))
                            }
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .width(180.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (selectedPaymentMethod == "COD") "Confirm Order" else "Pay Now",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8FAFC)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Delivery Address Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Delivery Address", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            TextButton(onClick = { /* Add address bottom sheet */ }) {
                                Text("+ Add New", fontSize = 13.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        addresses.forEachIndexed { index, address ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedAddressIndex == index) MaterialTheme.colorScheme.primary else Color(0xFFE2E8F0),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .background(if (selectedAddressIndex == index) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else Color.Transparent)
                                    .clickable { selectedAddressIndex = index }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedAddressIndex == index,
                                    onClick = { selectedAddressIndex = index }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(address, fontSize = 13.sp, lineHeight = 18.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            // 2. Payment Method Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Select Payment Method", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        val methods = listOf(
                            Triple("UPI", "UPI Apps (GPay, PhonePe, Paytm)", Icons.Default.QrCode),
                            Triple("CARD", "Credit / Debit Card", Icons.Default.CreditCard),
                            Triple("COD", "Cash on Campus Delivery (COD)", Icons.Default.LocalShipping)
                        )

                        methods.forEach { (code, title, icon) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedPaymentMethod == code) MaterialTheme.colorScheme.primary else Color(0xFFE2E8F0),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .background(if (selectedPaymentMethod == code) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else Color.Transparent)
                                    .clickable { selectedPaymentMethod = code }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(title, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                RadioButton(
                                    selected = selectedPaymentMethod == code,
                                    onClick = { selectedPaymentMethod = code }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            // 3. Security & Trust Badge
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.VerifiedUser,
                        contentDescription = "Secure",
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "100% Verified Campus Delivery & 7-Day Refund Guarantee",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}
