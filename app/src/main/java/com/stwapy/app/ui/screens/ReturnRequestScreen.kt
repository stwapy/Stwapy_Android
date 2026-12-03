package com.stwapy.app.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReturnRequestScreen(
    navController: NavController,
    orderId: String,
    itemId: String
) {
    val context = LocalContext.current

    var selectedType by remember { mutableStateOf("RETURN") } // RETURN or EXCHANGE
    var selectedReason by remember { mutableStateOf("Item condition does not match description") }
    var isReasonDropdownExpanded by remember { mutableStateOf(false) }
    var comments by remember { mutableStateOf("") }
    var upiIdForRefund by remember { mutableStateOf("student@okhdfcbank") }
    val proofImages = remember { mutableStateListOf<Uri>() }

    var isSubmitting by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            proofImages.addAll(uris.take(4 - proofImages.size))
        }
    }

    val reasons = listOf(
        "Item condition does not match description",
        "Defective / Not working properly",
        "Wrong item delivered",
        "Missing parts or accessories",
        "Semester curriculum changed / No longer needed",
        "Other issue"
    )

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { /* Force explicit button click */ },
            icon = {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(48.dp))
            },
            title = {
                Text(
                    text = if (selectedType == "RETURN") "Return Request Submitted" else "Exchange Request Submitted",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "Your request for Order #$orderId has been registered under Stwapy Campus Buyer Protection. Our campus coordinator will inspect the item at your hostel pickup point.",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        navController.navigate(Screen.OrderTracking.createRoute(orderId)) {
                            popUpTo(Screen.OrderTracking.createRoute(orderId)) { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                ) {
                    Text("View Tracking Status", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Return & Exchange Request", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkCharcoal)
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
            Surface(
                shadowElevation = 16.dp,
                color = PureWhite
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = {
                            if (comments.isBlank() && proofImages.isEmpty()) {
                                Toast.makeText(context, "Please add comments or photo proof", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            isSubmitting = true
                            showSuccessDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                    ) {
                        Text(
                            if (selectedType == "RETURN") "Submit Return & Refund Request" else "Submit Exchange Request",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        },
        containerColor = LightGrayBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Item Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(LightGrayBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Engineering, contentDescription = null, tint = StwapyPurple, modifier = Modifier.size(32.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Casio fx-991EX Scientific Calculator",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = DarkCharcoal,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "Order #$orderId • Item: $itemId", fontSize = 12.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Refund Amount: ₹850", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                    }
                }
            }

            // Resolution Type (Return / Exchange)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select Resolution", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkCharcoal)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Return & Refund Option
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedType = "RETURN" },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedType == "RETURN") StwapyPurpleLight else LightGrayBg
                            ),
                            border = if (selectedType == "RETURN") CardDefaults.outlinedCardBorder().copy(
                                brush = androidx.compose.ui.graphics.SolidColor(StwapyPurple)
                            ) else null
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.CurrencyRupee,
                                    contentDescription = null,
                                    tint = if (selectedType == "RETURN") StwapyPurple else TextMuted
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Refund Money",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedType == "RETURN") StwapyPurple else DarkCharcoal
                                )
                                Text("Return for full UPI refund", fontSize = 10.sp, color = TextMuted)
                            }
                        }

                        // Exchange Option
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedType = "EXCHANGE" },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedType == "EXCHANGE") StwapyPurpleLight else LightGrayBg
                            ),
                            border = if (selectedType == "EXCHANGE") CardDefaults.outlinedCardBorder().copy(
                                brush = androidx.compose.ui.graphics.SolidColor(StwapyPurple)
                            ) else null
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.Autorenew,
                                    contentDescription = null,
                                    tint = if (selectedType == "EXCHANGE") StwapyPurple else TextMuted
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Exchange Item",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedType == "EXCHANGE") StwapyPurple else DarkCharcoal
                                )
                                Text("Replace with working unit", fontSize = 10.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }

            // Reason for Return Dropdown
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Reason for Return", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkCharcoal)

                    ExposedDropdownMenuBox(
                        expanded = isReasonDropdownExpanded,
                        onExpandedChange = { isReasonDropdownExpanded = !isReasonDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedReason,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isReasonDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite,
                                focusedBorderColor = StwapyPurple,
                                unfocusedBorderColor = BorderGray
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = isReasonDropdownExpanded,
                            onDismissRequest = { isReasonDropdownExpanded = false }
                        ) {
                            reasons.forEach { reason ->
                                DropdownMenuItem(
                                    text = { Text(reason, fontSize = 13.sp) },
                                    onClick = {
                                        selectedReason = reason
                                        isReasonDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Additional Comments
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Detailed Problem Description", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkCharcoal)
                    OutlinedTextField(
                        value = comments,
                        onValueChange = { comments = it },
                        placeholder = { Text("e.g. Display backlight flickers or pages are missing in chapter 4...", fontSize = 13.sp, color = TextMuted) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite,
                            focusedBorderColor = StwapyPurple,
                            unfocusedBorderColor = BorderGray
                        )
                    )
                }
            }

            // Photo Proof Capture
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Add Photo Proof (Max 4)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkCharcoal)
                        Text("${proofImages.size}/4 added", fontSize = 12.sp, color = TextMuted)
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Upload Button
                        if (proofImages.size < 4) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(LightGrayBg)
                                        .clickable { photoPickerLauncher.launch("image/*") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.AddAPhoto, contentDescription = "Add Photo", tint = StwapyPurple, modifier = Modifier.size(24.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Add Photo", fontSize = 10.sp, color = StwapyPurple, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }

                        items(proofImages) { uri ->
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
                            ) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Proof",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { proofImages.remove(uri) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(24.dp)
                                        .background(DarkCharcoal.copy(alpha = 0.6f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = PureWhite, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Refund UPI ID (If Return is chosen)
            if (selectedType == "RETURN") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("UPI ID for Instant Refund", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkCharcoal)
                        OutlinedTextField(
                            value = upiIdForRefund,
                            onValueChange = { upiIdForRefund = it },
                            placeholder = { Text("e.g. yourname@oksbi", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = StwapyPurple) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite,
                                focusedBorderColor = StwapyPurple,
                                unfocusedBorderColor = BorderGray
                            )
                        )
                        Text(
                            text = "Refund will be credited automatically once the campus coordinator receives the item.",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}
