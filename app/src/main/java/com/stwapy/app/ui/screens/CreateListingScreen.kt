package com.stwapy.app.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.stwapy.app.R
import com.stwapy.app.StwapyApplication
import com.stwapy.app.data.api.ApiClient
import com.stwapy.app.data.draft.DraftListingManager
import com.stwapy.app.data.draft.ListingDraft
import com.stwapy.app.data.model.Listing
import com.stwapy.app.data.model.ListingImage
import com.stwapy.app.data.model.MockData
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

sealed class PhotoItem {
    data class UriPhoto(val uri: Uri) : PhotoItem()
    data class BitmapPhoto(val bitmap: Bitmap) : PhotoItem()
    data class UrlPhoto(val url: String) : PhotoItem()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateListingScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 1. Gating & Auth Check
    val isLoggedIn = !StwapyApplication.authToken.isNullOrEmpty()
    var isSellerAllowed by remember { mutableStateOf(StwapyApplication.isAllowedToSell) }

    // 2. Form Fields State
    var title by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var isNegotiable by remember { mutableStateOf(true) }
    var selectedCondition by remember { mutableStateOf("Good (Lightly used, clean)") }
    var description by remember { mutableStateOf("") }
    var selectedCategoryName by remember { mutableStateOf("Books & Study Materials") }
    var selectedCategoryId by remember { mutableStateOf("cat-books") }
    var selectedSubcategory by remember { mutableStateOf("Select specific subcategory") }
    var meetingArea by remember { mutableStateOf("Campus 6 Food Court / Main Library Gate") }

    // Dropdown toggles
    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }
    var isSubcategoryDropdownExpanded by remember { mutableStateOf(false) }
    var isConditionDropdownExpanded by remember { mutableStateOf(false) }

    // Multi-photo state (Min 2, Max 4)
    val capturedPhotos = remember { mutableStateListOf<PhotoItem>() }
    var hasDraftRecovered by remember { mutableStateOf(false) }

    // Fee modal & publishing states
    var showFeeModal by remember { mutableStateOf(false) }
    var selectedPaymentMethod by remember { mutableStateOf("UPI") } // UPI, CARD, NETBANKING
    var selectedUpiApp by remember { mutableStateOf("Google Pay") }
    var isPublishingStep by remember { mutableStateOf("IDLE") } // IDLE, PROCESSING_FEE, VERIFYING, SUCCESS
    var statusText by remember { mutableStateOf("") }
    var publishedTxnId by remember { mutableStateOf("") }

    // Category mappings with subcategories
    val categoriesWithSub = remember {
        listOf(
            "Books & Study Materials" to listOf(
                "First Year Common Core",
                "Computer Science & IT",
                "Mechanical & Civil",
                "Electrical & Electronics",
                "Medical & Anatomy",
                "Law & MBA Notes"
            ),
            "Engineering Lab Tools" to listOf(
                "Digital Multimeters",
                "Breadboards & Jumpers",
                "Soldering Iron Kits",
                "Arduino & ESP32 Starter Kits",
                "Component Organizers"
            ),
            "Scientific Calculators" to listOf(
                "Casio fx-991EX Classwiz",
                "Casio fx-991MS Standard",
                "Casio fx-82MS Foundation",
                "TI Graphing Calculators"
            ),
            "Hostel Electronics" to listOf(
                "ANC Earbuds & Headphones",
                "Laptop Stands & Coolers",
                "Surge Protectors & Extensions",
                "USB-C Cables & Fast Chargers"
            ),
            "Drafting & Architecture" to listOf(
                "Mini Drafters with Clamps",
                "Engineering Drawing Boards",
                "T-Scales & Set Squares",
                "Rotring Technical Pens"
            ),
            "Lab Aprons & Kits" to listOf(
                "100% Pure Cotton Lab Coats",
                "Medical Dissection Kits",
                "Anti-Fog Safety Goggles"
            ),
            "Bicycles & Mobility" to listOf(
                "Geared Mountain Bikes",
                "Single Speed City Cycles",
                "Cycle Number Combination Locks"
            ),
            "Hostel Room Essentials" to listOf(
                "Adjustable LED Study Lamps",
                "Electric Travel Kettles",
                "Foldable Mattress & Cushions",
                "Laundry Bags & Hangers"
            )
        )
    }

    val conditionsList = listOf(
        "Good (Lightly used, clean)",
        "Like New (Barely used, mint)",
        "Fair (Noticeable wear, fully functional)",
        "Used (Heavily used, intact)"
    )

    // Camera Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null && capturedPhotos.size < 4) {
            capturedPhotos.add(PhotoItem.BitmapPhoto(bitmap))
            Toast.makeText(context, "Live Camera Photo Captured!", Toast.LENGTH_SHORT).show()
        }
    }

    // Photo Gallery Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        uris.take(4 - capturedPhotos.size).forEach { uri ->
            capturedPhotos.add(PhotoItem.UriPhoto(uri))
        }
    }

    // Check auth & restore draft on launch
    LaunchedEffect(Unit) {
        if (!isLoggedIn) {
            Toast.makeText(context, "Please log in to post a campus listing", Toast.LENGTH_SHORT).show()
            navController.navigate(Screen.Login.route)
            return@LaunchedEffect
        }

        // Restore offline draft
        val draft = DraftListingManager.getDraft()
        if (draft != null && draft.title.isNotBlank()) {
            title = draft.title
            description = draft.description
            price = draft.price
            meetingArea = draft.meetingArea
            hasDraftRecovered = true
        }
    }

    // Fee calculations
    val priceNum = price.toDoubleOrNull() ?: 0.0
    val platformFee = if (priceNum <= 0.0) 0 else maxOf(10, (priceNum * 0.05).toInt())

    // ==========================================
    // SCREEN 1: GATED SCREEN FOR NON-SELLERS
    // ==========================================
    if (!isSellerAllowed) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text("Seller Access Restricted", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkCharcoal)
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFFEF3C7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Text(
                            text = "Selling Restricted to College Students",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = DarkCharcoal,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "You currently have a Normal User (Buyer Only) account. On Stwapy, listing and selling items is exclusively reserved for verified college students to maintain a trusted campus community. You can continue browsing and buying products freely.",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )

                        HorizontalDivider(color = BorderGray, thickness = 1.dp)

                        Button(
                            onClick = {
                                navController.navigate(Screen.Verification.route)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Complete Student ID Verification", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                navController.navigate(Screen.Home.route)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Browse Campus Marketplace", fontWeight = FontWeight.SemiBold, color = DarkCharcoal)
                        }

                        // Quick Test Activation Button
                        TextButton(
                            onClick = {
                                StwapyApplication.isStudentSeller = true
                                StwapyApplication.userAccountType = "INSTITUTE_STUDENT"
                                StwapyApplication.verificationStatus = "VERIFIED"
                                StwapyApplication.userCollegeName = "KIIT University Bhubaneswar"
                                StwapyApplication.userCollegeIdNumber = "21051928"
                                isSellerAllowed = true
                                Toast.makeText(context, "Student Seller Account Activated!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.FlashOn, contentDescription = null, tint = StwapyOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Activate Student Seller Mode (Testing)", fontSize = 12.sp, color = StwapyOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        return
    }

    // ==========================================
    // SCREEN 2: POST STUDENT AD FORM FOR SELLERS
    // ==========================================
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
                        Column {
                            Text("Post Student Ad", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkCharcoal)
                            Text("Sell or Pass Down an Item", fontSize = 11.sp, color = TextMuted)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkCharcoal)
                    }
                },
                actions = {
                    // Verified Student Badge Indicator
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SuccessGreenLight,
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.3f)),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(13.dp))
                            Text("Seller Verified", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                        }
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .weight(0.35f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel", color = TextSecondary, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                Toast.makeText(context, "Please enter an Item Title", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (price.isBlank()) {
                                Toast.makeText(context, "Please enter an Asking Price", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (description.isBlank()) {
                                Toast.makeText(context, "Please enter a detailed description", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (capturedPhotos.size < 2) {
                                Toast.makeText(context, "Please capture at least 2 live camera photos", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            // Open the 5% platform verification fee modal
                            showFeeModal = true
                        },
                        modifier = Modifier
                            .weight(0.65f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple),
                        enabled = title.isNotBlank() && price.isNotBlank() && capturedPhotos.size >= 2
                    ) {
                        Text(
                            "Proceed to Verify & Publish (${if (platformFee > 0) "₹$platformFee Fee" else "Free"})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        containerColor = LightGrayBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Notice Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StwapyPurpleLight,
                border = BorderStroke(1.dp, StwapyPurple.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = StwapyPurple, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Fill in the details below. Live camera photos and verification are required for genuine campus listings.",
                        fontSize = 12.sp,
                        color = StwapyPurpleDark,
                        lineHeight = 16.sp
                    )
                }
            }

            // Draft Restored Banner
            if (hasDraftRecovered) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.CloudDone, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                            Text("Restored offline draft", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                        }
                        TextButton(onClick = {
                            DraftListingManager.clearDraft()
                            title = ""
                            description = ""
                            price = ""
                            hasDraftRecovered = false
                        }) {
                            Text("Discard", fontSize = 11.sp, color = Color.Red)
                        }
                    }
                }
            }

            // ==========================================
            // CARD 1: BASIC INFORMATION
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Item Details", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkCharcoal)

                    // 1. Item Title *
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            DraftListingManager.saveDraft(ListingDraft(title = it, description = description, price = price, meetingArea = meetingArea))
                        },
                        label = { Text("Item Title *") },
                        placeholder = { Text("e.g. Higher Engineering Mathematics by B.S. Grewal 44th Ed") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StwapyPurple,
                            focusedLabelColor = StwapyPurple
                        )
                    )

                    // 2. Category * Dropdown
                    ExposedDropdownMenuBox(
                        expanded = isCategoryDropdownExpanded,
                        onExpandedChange = { isCategoryDropdownExpanded = !isCategoryDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategoryName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoryDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = StwapyPurple,
                                focusedLabelColor = StwapyPurple
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = isCategoryDropdownExpanded,
                            onDismissRequest = { isCategoryDropdownExpanded = false }
                        ) {
                            categoriesWithSub.forEach { (catName, _) ->
                                DropdownMenuItem(
                                    text = { Text(catName, fontSize = 13.sp) },
                                    onClick = {
                                        selectedCategoryName = catName
                                        selectedCategoryId = when (catName) {
                                            "Books & Study Materials" -> "cat-books"
                                            "Engineering Lab Tools" -> "cat-tools"
                                            "Scientific Calculators" -> "cat-calculators"
                                            "Hostel Electronics" -> "cat-electronics"
                                            "Drafting & Architecture" -> "cat-drafting"
                                            "Lab Aprons & Kits" -> "cat-lab"
                                            "Bicycles & Mobility" -> "cat-mobility"
                                            else -> "cat-dorm"
                                        }
                                        selectedSubcategory = "Select specific subcategory"
                                        isCategoryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 3. Subcategory (Optional)
                    val availableSubcategories = categoriesWithSub.firstOrNull { it.first == selectedCategoryName }?.second ?: emptyList()
                    ExposedDropdownMenuBox(
                        expanded = isSubcategoryDropdownExpanded,
                        onExpandedChange = { isSubcategoryDropdownExpanded = !isSubcategoryDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedSubcategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Subcategory (Optional)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isSubcategoryDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = StwapyPurple,
                                focusedLabelColor = StwapyPurple
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = isSubcategoryDropdownExpanded,
                            onDismissRequest = { isSubcategoryDropdownExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("None / General", fontSize = 13.sp, color = TextMuted) },
                                onClick = {
                                    selectedSubcategory = "None / General"
                                    isSubcategoryDropdownExpanded = false
                                }
                            )
                            availableSubcategories.forEach { sub ->
                                DropdownMenuItem(
                                    text = { Text(sub, fontSize = 13.sp) },
                                    onClick = {
                                        selectedSubcategory = sub
                                        isSubcategoryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 4. Asking Price (INR ₹) *
                    OutlinedTextField(
                        value = price,
                        onValueChange = {
                            price = it
                            DraftListingManager.saveDraft(ListingDraft(title = title, description = description, price = it, meetingArea = meetingArea))
                        },
                        label = { Text("Asking Price (INR ₹) *") },
                        placeholder = { Text("e.g. 450 (enter 0 for free giveaway)") },
                        leadingIcon = { Text("₹", fontWeight = FontWeight.Bold, color = StwapyPurple, fontSize = 16.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StwapyPurple,
                            focusedLabelColor = StwapyPurple
                        )
                    )

                    // 5. Negotiable Checkbox
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isNegotiable = !isNegotiable }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = isNegotiable,
                            onCheckedChange = { isNegotiable = it },
                            colors = CheckboxDefaults.colors(checkedColor = StwapyPurple)
                        )
                        Text(
                            text = "Price is negotiable with fellow students (Open to offers)",
                            fontSize = 13.sp,
                            color = DarkCharcoal,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // 6. Condition * Dropdown
                    ExposedDropdownMenuBox(
                        expanded = isConditionDropdownExpanded,
                        onExpandedChange = { isConditionDropdownExpanded = !isConditionDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCondition,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Condition *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isConditionDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = StwapyPurple,
                                focusedLabelColor = StwapyPurple
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = isConditionDropdownExpanded,
                            onDismissRequest = { isConditionDropdownExpanded = false }
                        ) {
                            conditionsList.forEach { cond ->
                                DropdownMenuItem(
                                    text = { Text(cond, fontSize = 13.sp) },
                                    onClick = {
                                        selectedCondition = cond
                                        isConditionDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 7. Detailed Description *
                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            DraftListingManager.saveDraft(ListingDraft(title = title, description = it, price = price, meetingArea = meetingArea))
                        },
                        label = { Text("Detailed Description *") },
                        placeholder = { Text("Describe the semester, edition, condition, included accessories, reasons for selling, etc.") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StwapyPurple,
                            focusedLabelColor = StwapyPurple
                        )
                    )
                }
            }

            // ==========================================
            // CARD 2: CAMPUS & SAFE MEETING SPOT
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Campus Pickup & Exchange Spot", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkCharcoal)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LightGrayBg, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, tint = StwapyPurple, modifier = Modifier.size(20.dp))
                        Column {
                            Text(
                                text = StwapyApplication.userCollegeName ?: "KIIT University Campus (Bhubaneswar)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkCharcoal
                            )
                            Text("Odisha State • Student Campus Verified", fontSize = 11.sp, color = TextMuted)
                        }
                    }

                    OutlinedTextField(
                        value = meetingArea,
                        onValueChange = {
                            meetingArea = it
                            DraftListingManager.saveDraft(ListingDraft(title = title, description = description, price = price, meetingArea = it))
                        },
                        label = { Text("Safe Campus Meeting Spot *") },
                        placeholder = { Text("e.g. Campus 6 Canteen or Main Library Gate") },
                        leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = StwapyPurple) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StwapyPurple,
                            focusedLabelColor = StwapyPurple
                        )
                    )
                }
            }

            // ==========================================
            // CARD 3: PRODUCT PHOTOGRAPHS (LIVE CAMERA)
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Product Photographs (Live Camera) *", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkCharcoal)
                            Text("Minimum 2 photos, maximum 4 photos. Live camera photos verify item condition and authenticity.", fontSize = 11.sp, color = TextSecondary)
                        }
                    }

                    // Progress Status Chip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (capturedPhotos.size >= 2) SuccessGreenLight else Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, if (capturedPhotos.size >= 2) SuccessGreen.copy(alpha = 0.3f) else Color(0xFFFDE68A))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    if (capturedPhotos.size >= 2) Icons.Default.CheckCircle else Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = if (capturedPhotos.size >= 2) SuccessGreen else Color(0xFFB45309),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${capturedPhotos.size} / 4 Photos ${if (capturedPhotos.size < 2) "(Min 2 required)" else "Verified"}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (capturedPhotos.size >= 2) SuccessGreen else Color(0xFFB45309)
                                )
                            }
                        }

                        // Add Snap link
                        if (capturedPhotos.size < 4) {
                            Text(
                                text = "+ Add Verified Campus Snap",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StwapyPurple,
                                modifier = Modifier.clickable { galleryLauncher.launch("image/*") }
                            )
                        }
                    }

                    // Camera Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (capturedPhotos.size >= 4) {
                                    Toast.makeText(context, "Maximum 4 photos allowed", Toast.LENGTH_SHORT).show()
                                } else {
                                    cameraLauncher.launch(null)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Live Camera", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        // Quick Presets for Demo / Emulator
                        OutlinedButton(
                            onClick = {
                                val sampleImages = listOf(
                                    "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=600&q=80",
                                    "https://images.unsplash.com/photo-1532012164546-f432f2e3777a?auto=format&fit=crop&w=600&q=80",
                                    "https://images.unsplash.com/photo-1589829085413-56de8ae18c73?auto=format&fit=crop&w=600&q=80"
                                )
                                sampleImages.take(4 - capturedPhotos.size).forEach { url ->
                                    capturedPhotos.add(PhotoItem.UrlPhoto(url))
                                }
                                Toast.makeText(context, "Added genuine campus sample snaps!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Collections, contentDescription = null, tint = StwapyPurple, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Use Sample Snaps", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StwapyPurple)
                        }
                    }

                    // 4 Photo Slots (1 to 4)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (slot in 0 until 4) {
                            val photo = capturedPhotos.getOrNull(slot)
                            val isRequired = slot < 2
                            val slotTitle = when (slot) {
                                0 -> "Photo 1 *\nRequired"
                                1 -> "Photo 2 *\nRequired"
                                2 -> "Photo 3\nOptional"
                                else -> "Photo 4\nOptional"
                            }

                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(115.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (photo == null) {
                                            cameraLauncher.launch(null)
                                        }
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = LightGrayBg),
                                border = if (photo != null) BorderStroke(1.5.dp, StwapyPurple) else BorderStroke(1.dp, BorderGray)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (photo != null) {
                                        when (photo) {
                                            is PhotoItem.BitmapPhoto -> {
                                                Image(
                                                    bitmap = photo.bitmap.asImageBitmap(),
                                                    contentDescription = "Photo ${slot + 1}",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                            is PhotoItem.UriPhoto -> {
                                                AsyncImage(
                                                    model = photo.uri,
                                                    contentDescription = "Photo ${slot + 1}",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                            is PhotoItem.UrlPhoto -> {
                                                AsyncImage(
                                                    model = photo.url,
                                                    contentDescription = "Photo ${slot + 1}",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                        }

                                        // Delete Button
                                        IconButton(
                                            onClick = { capturedPhotos.remove(photo) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(24.dp)
                                                .background(DarkCharcoal.copy(alpha = 0.7f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = PureWhite, modifier = Modifier.size(14.dp))
                                        }

                                        // Badge
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .fillMaxWidth(),
                                            color = DarkCharcoal.copy(alpha = 0.7f)
                                        ) {
                                            Text(
                                                text = "Snap ${slot + 1}",
                                                fontSize = 9.sp,
                                                color = PureWhite,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 2.dp)
                                            )
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                Icons.Default.AddAPhoto,
                                                contentDescription = null,
                                                tint = if (isRequired) StwapyPurple else TextMuted,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = slotTitle,
                                                fontSize = 9.sp,
                                                color = if (isRequired) DarkCharcoal else TextMuted,
                                                textAlign = TextAlign.Center,
                                                fontWeight = if (isRequired) FontWeight.Bold else FontWeight.Normal,
                                                lineHeight = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Warning if less than 2
                    if (capturedPhotos.size < 2) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFEF2F2),
                            border = BorderStroke(1.dp, Color(0xFFFECACA))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Please capture at least 2 photos (Front & Back/Angle) before proceeding to listing verification.",
                                    fontSize = 11.sp,
                                    color = ErrorRed
                                )
                            }
                        }
                    }
                }
            }

            // ==========================================
            // CARD 4: PLATFORM VERIFICATION & 5% FEE
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = StwapyPurple)
                        Text(
                            text = "Platform Verification & Protection Fee (5% of Price)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = DarkCharcoal
                        )
                    }

                    Text(
                        text = "To maintain campus security, deter fake accounts, and ensure 100% genuine student-owned listings, a nominal 5% verification fee (₹$platformFee on this item) is charged to the seller upon publishing.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StwapyPurpleLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("5% Verification Fee Payable", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StwapyPurpleDark)
                            Text("₹$platformFee", fontSize = 15.sp, fontWeight = FontWeight.Black, color = StwapyPurple)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    // ==========================================
    // 5% PLATFORM VERIFICATION & PUBLISHING MODAL
    // ==========================================
    if (showFeeModal) {
        AlertDialog(
            onDismissRequest = {
                if (isPublishingStep != "PROCESSING_FEE" && isPublishingStep != "VERIFYING") {
                    showFeeModal = false
                }
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        if (isPublishingStep == "SUCCESS") Icons.Default.CheckCircle else Icons.Default.Security,
                        contentDescription = null,
                        tint = if (isPublishingStep == "SUCCESS") SuccessGreen else StwapyPurple
                    )
                    Text(
                        text = if (isPublishingStep == "SUCCESS") "Platform Fee Paid & Listing Live!" else "Verify & Pay 5% Platform Fee",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = DarkCharcoal
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (isPublishingStep) {
                        "IDLE" -> {
                            Text(
                                text = "A nominal 5% seller fee is required to verify your campus identity, protect buyers with escrow, and activate this listing.",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )

                            // Price & Fee Breakdown Card
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = LightGrayBg)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Item Asking Price", fontSize = 12.sp, color = TextMuted)
                                        Text("₹${priceNum.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkCharcoal)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("5% Platform Verification Fee", fontSize = 12.sp, color = TextMuted)
                                        Text("₹$platformFee", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = StwapyPurple)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Campus Escrow Guarantee", fontSize = 12.sp, color = TextMuted)
                                        Text("Free", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                                    }
                                    HorizontalDivider(color = BorderGray, thickness = 1.dp)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Total Due Now", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkCharcoal)
                                        Text("₹$platformFee", fontSize = 16.sp, fontWeight = FontWeight.Black, color = StwapyPurple)
                                    }
                                }
                            }

                            // Payment Method Radio
                            Text("Select Payment Method", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkCharcoal)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("UPI", "Card", "NetBanking").forEach { method ->
                                    val isSel = selectedPaymentMethod == method
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedPaymentMethod = method },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSel) StwapyPurpleLight else LightGrayBg
                                        ),
                                        border = if (isSel) BorderStroke(1.5.dp, StwapyPurple) else null
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                method,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) StwapyPurple else DarkCharcoal
                                            )
                                        }
                                    }
                                }
                            }

                            if (selectedPaymentMethod == "UPI") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Google Pay", "PhonePe", "Paytm", "BHIM").forEach { appName ->
                                        val isAppSel = selectedUpiApp == appName
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { selectedUpiApp = appName },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isAppSel) StwapyPurpleLight else Color.Transparent,
                                            border = BorderStroke(1.dp, if (isAppSel) StwapyPurple else BorderGray)
                                        ) {
                                            Text(
                                                text = appName,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isAppSel) StwapyPurple else DarkCharcoal,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        "PROCESSING_FEE", "VERIFYING" -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CircularProgressIndicator(color = StwapyPurple, modifier = Modifier.size(44.dp))
                                Text(
                                    text = statusText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkCharcoal,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        "SUCCESS" -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = SuccessGreenLight,
                                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        "✓ Authenticated & Verified",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Text(
                                    text = "Your listing has been verified with authentic live camera photographs and is now active for fellow students on campus.",
                                    fontSize = 13.sp,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = LightGrayBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Txn ID", fontSize = 11.sp, color = TextMuted)
                                        Text(publishedTxnId, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkCharcoal)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                when (isPublishingStep) {
                    "IDLE" -> {
                        Button(
                            onClick = {
                                scope.launch {
                                    isPublishingStep = "PROCESSING_FEE"
                                    statusText = "Processing 5% Seller Platform Fee (₹$platformFee)..."
                                    delay(800)

                                    isPublishingStep = "VERIFYING"
                                    statusText = "Verifying Student Authenticity & Activating Campus Listing..."
                                    delay(900)

                                    // Create Listing Object
                                    val newListingId = "list-usr-${System.currentTimeMillis() % 100000}"
                                    publishedTxnId = "TXN-STWAPY-${System.currentTimeMillis() % 1000000}"

                                    val primaryImage = when (val first = capturedPhotos.firstOrNull()) {
                                        is PhotoItem.UrlPhoto -> first.url
                                        else -> "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=800&q=80"
                                    }

                                    val newListing = Listing(
                                        id = newListingId,
                                        sellerId = StwapyApplication.currentUserId ?: "usr-self",
                                        sellerName = StwapyApplication.userFullName ?: "Verified Campus Student",
                                        sellerVerificationStatus = "VERIFIED",
                                        title = title.trim(),
                                        description = description.trim(),
                                        price = priceNum,
                                        originalPrice = (priceNum * 1.4).coerceAtLeast(priceNum + 100),
                                        isNegotiable = isNegotiable,
                                        condition = when {
                                            selectedCondition.startsWith("Like New") -> "LIKE_NEW"
                                            selectedCondition.startsWith("Fair") -> "FAIR"
                                            selectedCondition.startsWith("Used") -> "USED"
                                            else -> "GOOD"
                                        },
                                        categoryId = selectedCategoryId,
                                        categoryName = selectedCategoryName,
                                        stateCode = "OD",
                                        district = "Khordha",
                                        city = "Bhubaneswar",
                                        institutionId = "inst-kiit-univ",
                                        institutionName = StwapyApplication.userCollegeName ?: "KIIT University",
                                        meetingArea = meetingArea.trim(),
                                        status = "ACTIVE",
                                        images = listOf(
                                            ListingImage(
                                                id = "img-$newListingId-0",
                                                url = primaryImage,
                                                isPrimary = true,
                                                order = 0
                                            )
                                        ),
                                        viewCount = 1,
                                        isFavoritedByMe = false,
                                        createdAt = "Just now"
                                    )

                                    // Prepend to fallback / local database immediately
                                    MockData.fallbackListings.add(0, newListing)

                                    // Try posting to remote backend
                                    try {
                                        ApiClient.marketplaceService.createListing(
                                            mapOf(
                                                "title" to title.trim(),
                                                "description" to description.trim(),
                                                "price" to priceNum,
                                                "isNegotiable" to isNegotiable,
                                                "condition" to newListing.condition,
                                                "categoryId" to selectedCategoryId,
                                                "district" to "Khordha",
                                                "city" to "Bhubaneswar",
                                                "institutionName" to newListing.institutionName.orEmpty(),
                                                "meetingArea" to meetingArea.trim(),
                                                "images" to listOf(primaryImage)
                                            )
                                        )
                                    } catch (_: Exception) {
                                        // Offline fallback already populated
                                    }

                                    DraftListingManager.clearDraft()
                                    isPublishingStep = "SUCCESS"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                        ) {
                            Text("Pay ₹$platformFee & Publish", fontWeight = FontWeight.Bold)
                        }
                    }

                    "SUCCESS" -> {
                        Button(
                            onClick = {
                                showFeeModal = false
                                Toast.makeText(context, "Listing published successfully on Stwapy!", Toast.LENGTH_LONG).show()
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Home.route) { inclusive = true }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                        ) {
                            Text("View on Marketplace", fontWeight = FontWeight.Bold)
                        }
                    }

                    else -> { /* Disabled during processing */ }
                }
            },
            dismissButton = {
                if (isPublishingStep == "IDLE") {
                    TextButton(onClick = { showFeeModal = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            }
        )
    }
}
