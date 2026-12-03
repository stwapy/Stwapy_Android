package com.stwapy.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.stwapy.app.StwapyApplication
import com.stwapy.app.data.model.MockData
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.*

enum class ProfileAccountType {
    BUYER_ONLY,
    BUYER_AND_SELLER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(navController: NavController) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Current user email
    val userEmail = StwapyApplication.userEmail?.ifBlank { null } ?: "indrajitjena308@gmail.com"

    // Account Type: Default is BUYER_ONLY (no college details required)
    var accountType by remember {
        mutableStateOf(
            if (StwapyApplication.isStudentSeller) ProfileAccountType.BUYER_AND_SELLER
            else ProfileAccountType.BUYER_ONLY
        )
    }

    // Buyer Profile Fields
    var fullName by remember {
        mutableStateOf(
            StwapyApplication.userFullName?.takeIf { it.isNotBlank() && !it.contains("student", ignoreCase = true) }
                ?: "INDRAJIT JENA"
        )
    }
    var phone by remember {
        mutableStateOf(
            StwapyApplication.userPhone?.ifBlank { null } ?: "+918637293703"
        )
    }
    var alternatePhone by remember {
        mutableStateOf(
            StwapyApplication.userAltPhone?.ifBlank { null } ?: "+918637293703"
        )
    }
    var address by remember {
        mutableStateOf(
            StwapyApplication.userAddress?.ifBlank { null }
                ?: "BANGARA Binjharpur JAJPUR Odisha India755016"
        )
    }

    // College Student Seller Fields (Only required if BUYER_AND_SELLER)
    var collegeName by remember {
        mutableStateOf(
            StwapyApplication.userCollegeName?.ifBlank { null }
                ?: "Odisha University of Technology and Research (OUTR), Bhubaneswar"
        )
    }
    var collegeIdNumber by remember {
        mutableStateOf(
            StwapyApplication.userCollegeIdNumber?.ifBlank { null } ?: "7976789087"
        )
    }
    var idCardImageUrl by remember {
        mutableStateOf(
            StwapyApplication.userIdCardImageUrl?.ifBlank { null }
                ?: "https://images.unsplash.com/photo-1544717305-2782549b5136?auto=format&fit=crop&w=600&q=80"
        )
    }

    var showCollegeDropdown by remember { mutableStateOf(false) }
    var collegeSearchQuery by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    fun saveProfile() {
        // 1. Validate Buyer Details (Mandatory for all users)
        if (fullName.isBlank()) {
            Toast.makeText(context, "Please enter your Full Name", Toast.LENGTH_SHORT).show()
            return
        }
        if (phone.isBlank()) {
            Toast.makeText(context, "Please enter your Phone Number", Toast.LENGTH_SHORT).show()
            return
        }
        if (address.isBlank()) {
            Toast.makeText(context, "Please enter your Delivery / Residential Address", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. If Buyer & Seller, validate College Student details
        val isSeller = (accountType == ProfileAccountType.BUYER_AND_SELLER)
        if (isSeller) {
            if (collegeName.isBlank()) {
                Toast.makeText(context, "Please enter your College / Institution Name", Toast.LENGTH_SHORT).show()
                return
            }
            if (collegeIdNumber.isBlank()) {
                Toast.makeText(context, "Please enter your College ID No / Roll No", Toast.LENGTH_SHORT).show()
                return
            }
        }

        isSubmitting = true

        // Persist to SharedPreferences so the user is never asked again on re-login
        StwapyApplication.userFullName = fullName.trim()
        StwapyApplication.userPhone = phone.trim()
        StwapyApplication.userAltPhone = alternatePhone.trim()
        StwapyApplication.userAddress = address.trim()
        StwapyApplication.isStudentSeller = isSeller
        if (isSeller) {
            StwapyApplication.userAccountType = "INSTITUTE_STUDENT"
            StwapyApplication.verificationStatus = "VERIFIED"
            StwapyApplication.userCollegeName = collegeName.trim()
            StwapyApplication.userCollegeIdNumber = collegeIdNumber.trim()
            StwapyApplication.userIdCardImageUrl = idCardImageUrl
        } else {
            StwapyApplication.userAccountType = "NORMAL_USER"
            StwapyApplication.verificationStatus = "NONE"
        }

        // Mark profile setup as complete!
        StwapyApplication.isProfileComplete = true
        isSubmitting = false

        Toast.makeText(
            context,
            "Profile Setup Complete! Welcome $fullName",
            Toast.LENGTH_LONG
        ).show()

        // Navigate to Home and clear ProfileSetup from back stack
        navController.navigate(Screen.Home.route) {
            popUpTo(Screen.Home.route) { inclusive = true }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Complete Your Profile Setup",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = DarkCharcoal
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
        containerColor = LightGrayBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Card with Gradient & Subtitle
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF5423A5), Color(0xFF2E1065))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Complete Your Profile Setup",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Please fill in your details once. You will not be asked again on re-login.",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Segmented Mode Selector: Buyer Only vs Buyer & Seller
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFE2E8F0),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    // Option 1: Buyer Only
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (accountType == ProfileAccountType.BUYER_ONLY) PureWhite else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { accountType = ProfileAccountType.BUYER_ONLY }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.ShoppingBag,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (accountType == ProfileAccountType.BUYER_ONLY) StwapyPurple else Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Buyer Only",
                                fontSize = 13.sp,
                                fontWeight = if (accountType == ProfileAccountType.BUYER_ONLY) FontWeight.Bold else FontWeight.Medium,
                                color = if (accountType == ProfileAccountType.BUYER_ONLY) StwapyPurple else Color(0xFF64748B)
                            )
                        }
                    }

                    // Option 2: Buyer & Seller
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (accountType == ProfileAccountType.BUYER_AND_SELLER) PureWhite else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { accountType = ProfileAccountType.BUYER_AND_SELLER }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.School,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (accountType == ProfileAccountType.BUYER_AND_SELLER) StwapyPurple else Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Buyer & Seller",
                                fontSize = 13.sp,
                                fontWeight = if (accountType == ProfileAccountType.BUYER_AND_SELLER) FontWeight.Bold else FontWeight.Medium,
                                color = if (accountType == ProfileAccountType.BUYER_AND_SELLER) StwapyPurple else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }

            // Account Type Status Box matching exact prompt copy
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (accountType == ProfileAccountType.BUYER_AND_SELLER) StwapyPurpleLight else Color(0xFFF1F5F9),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (accountType == ProfileAccountType.BUYER_AND_SELLER) Icons.Default.School else Icons.Default.ShoppingBag,
                                contentDescription = null,
                                tint = if (accountType == ProfileAccountType.BUYER_AND_SELLER) StwapyPurple else Color(0xFF64748B),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = if (accountType == ProfileAccountType.BUYER_AND_SELLER) "Account: Student (Buyer & Seller)" else "Account: Normal User (Buyer Only)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DarkCharcoal
                        )

                        Text(
                            text = userEmail,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StwapyPurple
                        )

                        Text(
                            text = if (accountType == ProfileAccountType.BUYER_AND_SELLER)
                                "You can buy products and sell textbooks, tech & supplies to fellow college students."
                            else
                                "You can browse, chat with student sellers, and buy items. Selling on Stwapy is reserved for verified college students.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            // Section 1: Buyer Information (Mandatory for both Buyer Only & Buyer & Seller)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Delivery & Contact Details",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoal
                    )

                    // 1. Full Name *
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name *") },
                        placeholder = { Text("INDRAJIT JENA") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = StwapyPurple) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    // 2. Phone Number *
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number *") },
                        placeholder = { Text("+918637293703") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = StwapyPurple) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    // 3. Alternative Phone (Optional)
                    OutlinedTextField(
                        value = alternatePhone,
                        onValueChange = { alternatePhone = it },
                        label = { Text("Alternative Phone") },
                        placeholder = { Text("+918637293703") },
                        supportingText = { Text("Optional", fontSize = 11.sp, color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.PhoneIphone, contentDescription = null, tint = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    // 4. Delivery / Residential Address *
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Delivery / Residential Address *") },
                        placeholder = { Text("BANGARA Binjharpur JAJPUR Odisha India755016") },
                        leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = StwapyOrange) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        minLines = 2,
                        maxLines = 3
                    )
                }
            }

            // Section 2: Student Seller Privileges Section
            // In "Buyer Only" mode, this is a clean invitation toggle
            // In "Buyer & Seller" mode, this is expanded with college details fields
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(
                    1.dp,
                    if (accountType == ProfileAccountType.BUYER_AND_SELLER) StwapyPurple else BorderGray
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header Clickable Row to toggle student seller privileges
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                accountType = if (accountType == ProfileAccountType.BUYER_AND_SELLER) {
                                    ProfileAccountType.BUYER_ONLY
                                } else {
                                    ProfileAccountType.BUYER_AND_SELLER
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (accountType == ProfileAccountType.BUYER_AND_SELLER) StwapyPurpleLight else Color(0xFFF1F5F9),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.School,
                                        contentDescription = null,
                                        tint = if (accountType == ProfileAccountType.BUYER_AND_SELLER) StwapyPurple else Color(0xFF64748B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = "Are you an enrolled college student using this personal email?",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (accountType == ProfileAccountType.BUYER_AND_SELLER) StwapyPurple else DarkCharcoal
                                )
                                Text(
                                    text = "Upload your College ID card to request student seller privileges. Our Admin team will review and verify your account.",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    lineHeight = 15.sp
                                )
                            }
                        }

                        Icon(
                            if (accountType == ProfileAccountType.BUYER_AND_SELLER) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Toggle",
                            tint = StwapyPurple
                        )
                    }

                    // If Buyer & Seller: Render College & ID Card fields
                    if (accountType == ProfileAccountType.BUYER_AND_SELLER) {
                        HorizontalDivider(color = BorderGray)

                        // 1. College / Institution Name *
                        Text(
                            text = "College / Institution Name *",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkCharcoal
                        )
                        OutlinedTextField(
                            value = collegeName,
                            onValueChange = {
                                collegeName = it
                                collegeSearchQuery = it
                                showCollegeDropdown = true
                            },
                            placeholder = { Text("Odisha University of Technology and Research (OUTR), Bhubaneswar") },
                            leadingIcon = { Icon(Icons.Default.School, contentDescription = null, tint = StwapyPurple) },
                            trailingIcon = {
                                IconButton(onClick = { showCollegeDropdown = !showCollegeDropdown }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        // College Suggestions Dropdown
                        if (showCollegeDropdown) {
                            val filteredColleges = remember(collegeSearchQuery) {
                                MockData.fallbackInstitutions.filter {
                                    collegeSearchQuery.isBlank() ||
                                            it.name.contains(collegeSearchQuery, ignoreCase = true) ||
                                            it.shortName.contains(collegeSearchQuery, ignoreCase = true)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 140.dp)
                            ) {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    filteredColleges.forEach { inst ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    collegeName = "${inst.name} (${inst.shortName})"
                                                    showCollegeDropdown = false
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${inst.name} (${inst.shortName})",
                                                fontSize = 11.sp,
                                                color = DarkCharcoal
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2. College ID No / Roll No *
                        Text(
                            text = "College ID No / Roll No *",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkCharcoal
                        )
                        OutlinedTextField(
                            value = collegeIdNumber,
                            onValueChange = { collegeIdNumber = it },
                            placeholder = { Text("7976789087") },
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = StwapyPurple) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        // 3. Upload College ID Card Photo *
                        Text(
                            text = "Upload College ID Card Photo *",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkCharcoal
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (idCardImageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = idCardImageUrl,
                                        contentDescription = "College ID Card Photo",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                                        Text("College ID Photo Attached", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldVerified)
                                    }
                                } else {
                                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = StwapyPurple, modifier = Modifier.size(36.dp))
                                    Text("Attach photo of your valid College ID", fontSize = 11.sp, color = TextSecondary)
                                }

                                OutlinedButton(
                                    onClick = {
                                        idCardImageUrl = "https://images.unsplash.com/photo-1544717305-2782549b5136?auto=format&fit=crop&w=600&q=80"
                                        Toast.makeText(context, "College ID photo selected", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Select / Retake ID Photo", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Save Profile Button
            Button(
                onClick = { saveProfile() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple),
                enabled = !isSubmitting
            ) {
                Text(
                    text = if (isSubmitting) "Saving Profile..." else "Save Profile & Start Shopping",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
