package com.stwapy.app.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.stwapy.app.R
import com.stwapy.app.StwapyApplication
import com.stwapy.app.data.api.ApiClient
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.*
import kotlinx.coroutines.launch
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Mode Toggle: true for Register, false for Sign In
    var isRegisterMode by remember { mutableStateOf(true) }

    // Form Fields
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Loading & Error States
    var isLoading by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var networkErrorMessage by remember { mutableStateOf<String?>(null) }

    // Server Config Dialog & Direct Google Sync Prompt
    var showServerSettingsDialog by remember { mutableStateOf(false) }
    var showGoogleAccountDialog by remember { mutableStateOf(false) }
    var customGoogleEmail by remember { mutableStateOf("") }
    var customGoogleName by remember { mutableStateOf("") }
    var customServerUrlInput by remember { mutableStateOf(ApiClient.currentBaseUrl) }
    var isTestingConnection by remember { mutableStateOf(false) }
    var testConnectionResult by remember { mutableStateOf<String?>(null) }

    // Google Sign-In Client Configuration
    @Suppress("DEPRECATION")
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("608344511538-fbu2hkal9nv4qa6slsi9n0mfabfbnngl.apps.googleusercontent.com")
            .requestEmail()
            .requestProfile()
            .build()
    }
    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    // Handler after successful authentication
    fun navigateAfterAuth(
        name: String,
        userEmailAddr: String,
        avatarUrl: String? = null,
        userPhoneNum: String? = null
    ) {
        StwapyApplication.userFullName = name
        StwapyApplication.userEmail = userEmailAddr
        if (!avatarUrl.isNullOrBlank()) StwapyApplication.userAvatarUrl = avatarUrl
        if (!userPhoneNum.isNullOrBlank()) StwapyApplication.userPhone = userPhoneNum

        // If profile is not complete, go directly to Profile Setup
        if (!StwapyApplication.isProfileComplete) {
            navController.navigate(Screen.ProfileSetup.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        } else {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Home.route) { inclusive = true }
            }
        }
    }

    // Helper function to proceed in Offline / Demo Mode
    fun enterDemoMode(
        studentEmail: String = "indrajitjena308@gmail.com",
        studentName: String = "INDRAJIT JENA",
        avatarUrl: String = "https://lh3.googleusercontent.com/a/default-user"
    ) {
        StwapyApplication.authToken = "demo_jwt_${System.currentTimeMillis()}"
        StwapyApplication.currentUserId = "user-student-demo-001"
        StwapyApplication.userFullName = studentName
        StwapyApplication.userEmail = studentEmail
        StwapyApplication.userAvatarUrl = avatarUrl
        StwapyApplication.isOfflineMode = true

        Toast.makeText(
            context,
            "Logged in as $studentName (Demo Mode)",
            Toast.LENGTH_SHORT
        ).show()

        navigateAfterAuth(
            name = studentName,
            userEmailAddr = studentEmail,
            avatarUrl = avatarUrl
        )
    }

    // Helper function to sync Google / Firebase user with Central Backend
    fun syncWithBackend(
        userEmail: String,
        userName: String,
        avatarUrl: String?,
        firebaseUid: String
    ) {
        scope.launch {
            isGoogleLoading = true
            networkErrorMessage = null
            try {
                val payload = mapOf(
                    "email" to userEmail.trim().lowercase(),
                    "fullName" to userName.trim(),
                    "avatarUrl" to (avatarUrl ?: "https://lh3.googleusercontent.com/a/default-user"),
                    "firebaseUid" to firebaseUid,
                    "primaryState" to "OD"
                )
                val resp = ApiClient.apiService.firebaseSync(payload)
                if (resp.isSuccessful) {
                    val data = resp.body()?.data
                    StwapyApplication.authToken = data?.tokens?.accessToken
                    StwapyApplication.currentUserId = data?.user?.id
                    val resolvedName = data?.user?.fullName ?: userName
                    val resolvedEmail = data?.user?.email ?: userEmail
                    val resolvedAvatar = data?.user?.avatarUrl ?: avatarUrl
                    StwapyApplication.userFullName = resolvedName
                    StwapyApplication.userEmail = resolvedEmail
                    StwapyApplication.userAvatarUrl = resolvedAvatar
                    StwapyApplication.isOfflineMode = false

                    Toast.makeText(
                        context,
                        "Welcome $resolvedName!",
                        Toast.LENGTH_SHORT
                    ).show()

                    navigateAfterAuth(
                        name = resolvedName,
                        userEmailAddr = resolvedEmail,
                        avatarUrl = resolvedAvatar
                    )
                } else {
                    val errStr = resp.errorBody()?.string()
                    val msg = try {
                        JSONObject(errStr ?: "").optString("message", resp.message())
                    } catch (e: Exception) {
                        resp.message()
                    }
                    Toast.makeText(context, "Google Sync: $msg", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Backend offline. Logging in via Campus Offline Mode...",
                    Toast.LENGTH_SHORT
                ).show()
                enterDemoMode(
                    studentEmail = userEmail,
                    studentName = userName,
                    avatarUrl = avatarUrl ?: "https://lh3.googleusercontent.com/a/default-user"
                )
            } finally {
                isGoogleLoading = false
                showGoogleAccountDialog = false
            }
        }
    }

    // Google Sign-In Activity Launcher
    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isGoogleLoading = false
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val googleEmail = account?.email ?: ""
                val googleName = account?.displayName ?: googleEmail.split("@").firstOrNull() ?: "Google Student"
                val googleAvatar = account?.photoUrl?.toString()
                val googleId = account?.id ?: "google_${System.currentTimeMillis()}"

                if (googleEmail.isNotBlank()) {
                    syncWithBackend(googleEmail, googleName, googleAvatar, googleId)
                } else {
                    Toast.makeText(context, "No Google email was returned.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: ApiException) {
                if (e.statusCode != 12501) {
                    customGoogleEmail = ""
                    customGoogleName = ""
                    showGoogleAccountDialog = true
                } else {
                    Toast.makeText(context, "Google Sign-In cancelled", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            showGoogleAccountDialog = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isRegisterMode) "Create Account" else "Sign In",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkCharcoal
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkCharcoal)
                    }
                },
                actions = {
                    // Server Settings / Endpoint Configuration
                    IconButton(onClick = { showServerSettingsDialog = true }) {
                        Icon(
                            Icons.Default.Dns,
                            contentDescription = "Server Settings",
                            tint = StwapyPurple
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        },
        containerColor = PureWhite
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Branding Header with Official Stwapy Logo
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "Stwapy Logo",
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )

            // Header Title & Tagline matching prompt
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isRegisterMode) "Create Stwapy Account" else "Sign In to Stwapy",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkCharcoal,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Join the student marketplace for campus commerce",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            // Current Server Indicator Pill
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFF1F5F9),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.clickable { showServerSettingsDialog = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (networkErrorMessage != null) Color(0xFFEF4444) else EmeraldVerified)
                    )
                    Text(
                        text = "Server: ${ApiClient.currentBaseUrl.replace("http://", "").replace("/api/v1/", "")}",
                        fontSize = 11.sp,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Change Server",
                        modifier = Modifier.size(12.dp),
                        tint = Color(0xFF64748B)
                    )
                }
            }

            // Network Error Recovery Card (Displays if connection fails)
            if (networkErrorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFEF2F2),
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Backend Service Connection Failed",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF991B1B)
                            )
                        }
                        Text(
                            text = networkErrorMessage ?: "",
                            fontSize = 12.sp,
                            color = Color(0xFFB91C1C)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { enterDemoMode() },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text("Enter Demo Mode", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { showServerSettingsDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text("Change Server IP", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // ==========================================
            // OPTION 1: SIGN UP / SIGN IN WITH GOOGLE
            // ==========================================
            OutlinedButton(
                onClick = {
                    isGoogleLoading = true
                    networkErrorMessage = null
                    try {
                        val signInIntent = googleSignInClient.signInIntent
                        googleLauncher.launch(signInIntent)
                    } catch (e: Exception) {
                        isGoogleLoading = false
                        showGoogleAccountDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderGray),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = DarkCharcoal
                ),
                enabled = !isGoogleLoading && !isLoading
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isGoogleLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = StwapyPurple
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Connecting to Google...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_google_logo),
                            contentDescription = "Google Logo",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isRegisterMode) "Sign up with Google" else "Sign in with Google",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkCharcoal
                        )
                    }
                }
            }

            // ==========================================
            // DIVIDER: OR REGISTER / SIGN IN WITH EMAIL
            // ==========================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE2E8F0))
                Text(
                    text = if (isRegisterMode) "Or Register with Email" else "Or Sign In with Email",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE2E8F0))
            }

            // ==========================================
            // OPTION 2: EMAIL FORM (REGISTER OR SIGN IN)
            // ==========================================
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // In Register mode: Full Name field
                if (isRegisterMode) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        placeholder = { Text("Enter your full name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = StwapyPurple) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                // Email Address field
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    placeholder = { Text("name@example.com") },
                    leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = StwapyPurple) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // In Register mode: Phone Number (Optional) field
                if (isRegisterMode) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number (Optional)") },
                        placeholder = { Text("+91 9876543210") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                // Password field
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(if (isRegisterMode) "Create Password" else "Password") },
                    placeholder = { Text(if (isRegisterMode) "At least 8 characters" else "Your password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = StwapyPurple) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Action Button: Create Account or Sign In
                Button(
                    onClick = {
                        if (isRegisterMode) {
                            // Validate Registration inputs
                            if (fullName.isBlank()) {
                                Toast.makeText(context, "Please enter your Full Name", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (email.isBlank() || !email.contains("@")) {
                                Toast.makeText(context, "Please enter a valid Email Address", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (password.length < 6) {
                                Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            scope.launch {
                                isLoading = true
                                networkErrorMessage = null
                                try {
                                    val payload = mapOf(
                                        "email" to email.trim().lowercase(),
                                        "password" to password,
                                        "fullName" to fullName.trim(),
                                        "phone" to phone.trim(),
                                        "primaryState" to "OD"
                                    )
                                    val resp = ApiClient.apiService.register(payload)
                                    if (resp.isSuccessful) {
                                        val data = resp.body()?.data
                                        StwapyApplication.authToken = data?.tokens?.accessToken
                                        StwapyApplication.currentUserId = data?.user?.id
                                        val resolvedName = data?.user?.fullName ?: fullName
                                        val resolvedEmail = data?.user?.email ?: email
                                        StwapyApplication.userFullName = resolvedName
                                        StwapyApplication.userEmail = resolvedEmail
                                        StwapyApplication.userAvatarUrl = data?.user?.avatarUrl
                                        if (phone.isNotBlank()) StwapyApplication.userPhone = phone.trim()
                                        StwapyApplication.isOfflineMode = false

                                        Toast.makeText(context, "Account created! Welcome $resolvedName", Toast.LENGTH_SHORT).show()
                                        navigateAfterAuth(
                                            name = resolvedName,
                                            userEmailAddr = resolvedEmail,
                                            avatarUrl = data?.user?.avatarUrl,
                                            userPhoneNum = phone.trim()
                                        )
                                    } else {
                                        val errStr = resp.errorBody()?.string()
                                        val msg = try {
                                            JSONObject(errStr ?: "").optString("message", "Registration failed")
                                        } catch (e: Exception) {
                                            "Registration failed"
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                } catch (e: Exception) {
                                    // Offline Fallback for registration
                                    Toast.makeText(context, "Backend offline. Registering in Campus Offline Mode...", Toast.LENGTH_SHORT).show()
                                    StwapyApplication.authToken = "demo_jwt_${System.currentTimeMillis()}"
                                    StwapyApplication.currentUserId = "user_${System.currentTimeMillis()}"
                                    StwapyApplication.userFullName = fullName.trim()
                                    StwapyApplication.userEmail = email.trim()
                                    if (phone.isNotBlank()) StwapyApplication.userPhone = phone.trim()
                                    StwapyApplication.isOfflineMode = true

                                    navigateAfterAuth(
                                        name = fullName.trim(),
                                        userEmailAddr = email.trim(),
                                        userPhoneNum = phone.trim()
                                    )
                                } finally {
                                    isLoading = false
                                }
                            }
                        } else {
                            // Sign In Mode
                            if (email.isBlank()) {
                                Toast.makeText(context, "Please enter your Email Address", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (password.isBlank()) {
                                Toast.makeText(context, "Please enter your Password", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            scope.launch {
                                isLoading = true
                                networkErrorMessage = null
                                try {
                                    val resp = ApiClient.apiService.login(
                                        mapOf("email" to email.trim(), "password" to password)
                                    )
                                    if (resp.isSuccessful) {
                                        val data = resp.body()?.data
                                        StwapyApplication.authToken = data?.tokens?.accessToken
                                        StwapyApplication.currentUserId = data?.user?.id
                                        val resolvedName = data?.user?.fullName ?: "Student"
                                        val resolvedEmail = data?.user?.email ?: email
                                        StwapyApplication.userFullName = resolvedName
                                        StwapyApplication.userEmail = resolvedEmail
                                        StwapyApplication.userAvatarUrl = data?.user?.avatarUrl
                                        StwapyApplication.isOfflineMode = false

                                        Toast.makeText(context, "Welcome $resolvedName!", Toast.LENGTH_SHORT).show()
                                        navigateAfterAuth(
                                            name = resolvedName,
                                            userEmailAddr = resolvedEmail,
                                            avatarUrl = data?.user?.avatarUrl
                                        )
                                    } else {
                                        val errStr = resp.errorBody()?.string()
                                        val msg = try {
                                            JSONObject(errStr ?: "").optString("message", "Invalid credentials")
                                        } catch (e: Exception) {
                                            "Invalid credentials"
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    val errorDetail = e.message ?: "Could not reach ${ApiClient.currentBaseUrl}"
                                    networkErrorMessage = "Network Connection Error: $errorDetail"
                                    Toast.makeText(
                                        context,
                                        "Network error: Cannot reach backend at ${ApiClient.currentBaseUrl}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple),
                    enabled = !isLoading && !isGoogleLoading
                ) {
                    Text(
                        text = if (isLoading) {
                            if (isRegisterMode) "Creating Account..." else "Signing in..."
                        } else {
                            if (isRegisterMode) "Create Account" else "Sign In"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            // ==========================================
            // FOOTER TOGGLE: SWITCH BETWEEN LOGIN & REGISTER
            // ==========================================
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .clickable {
                        isRegisterMode = !isRegisterMode
                        networkErrorMessage = null
                    }
                    .padding(vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isRegisterMode) "Already have an account? " else "Don't have an account? ",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = if (isRegisterMode) "Sign In here" else "Create Stwapy Account here",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = StwapyPurple
                    )
                }
            }

            // Quick 1-Tap Student Demo Sign In Button
            OutlinedButton(
                onClick = { enterDemoMode() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldVerified),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = EmeraldVerified
                )
            ) {
                Icon(
                    Icons.Default.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Quick Demo Sign In (Indrajit Jena / OUTR)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Campus ID Verified Trust Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = EmeraldVerified,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Verified Student Campus Network",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "Safe handovers at universities & colleges nationwide",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }
    }

    // ==========================================
    // SERVER CONFIGURATION DIALOG
    // Allows switching between Emulator, Physical Device & Custom IP
    // ==========================================
    if (showServerSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showServerSettingsDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Dns, contentDescription = null, tint = StwapyPurple)
                    Text("Backend Server Connection", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Select your target environment or enter custom IP address:",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )

                    // Preset 1: Android Emulator
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                customServerUrlInput = ApiClient.DEFAULT_EMULATOR_URL
                            }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("📱", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Android Emulator", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("http://10.0.2.2:4000/api/v1/", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }

                    // Preset 2: Physical Device USB / ADB Reverse
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                customServerUrlInput = ApiClient.DEFAULT_PHYSICAL_ADB_URL
                            }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🔌", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Physical Phone (ADB Reverse)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("http://127.0.0.1:4000/api/v1/", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = customServerUrlInput,
                        onValueChange = { customServerUrlInput = it },
                        label = { Text("Server API Base URL") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )

                    if (testConnectionResult != null) {
                        Text(
                            text = testConnectionResult ?: "",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (testConnectionResult?.startsWith("Connected") == true) EmeraldVerified else Color(0xFFDC2626)
                        )
                    }

                    // Test connection button
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isTestingConnection = true
                                testConnectionResult = "Testing connection..."
                                try {
                                    ApiClient.updateBaseUrl(customServerUrlInput)
                                    val catResp = ApiClient.marketplaceService.getCategories()
                                    if (catResp.isSuccessful) {
                                        testConnectionResult = "Connected successfully! (HTTP 200 OK)"
                                    } else {
                                        testConnectionResult = "Reached server: HTTP ${catResp.code()}"
                                    }
                                } catch (e: Exception) {
                                    testConnectionResult = "Failed: ${e.message}"
                                } finally {
                                    isTestingConnection = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isTestingConnection
                    ) {
                        Text(if (isTestingConnection) "Testing..." else "Test Server Connection", fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        ApiClient.updateBaseUrl(customServerUrlInput)
                        networkErrorMessage = null
                        showServerSettingsDialog = false
                        Toast.makeText(context, "Server updated to ${ApiClient.currentBaseUrl}", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple)
                ) {
                    Text("Save & Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showServerSettingsDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ==========================================
    // GOOGLE EMAIL SIGN-IN FALLBACK DIALOG
    // Clean, direct prompt for testing when Google Play Services is unconfigured
    // ==========================================
    if (showGoogleAccountDialog) {
        AlertDialog(
            onDismissRequest = {
                showGoogleAccountDialog = false
                isGoogleLoading = false
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            title = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_google_logo),
                        contentDescription = "Google",
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isRegisterMode) "Sign up with Google" else "Sign in with Google",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "Enter your Google / Campus email address to sync:",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = customGoogleEmail,
                        onValueChange = { customGoogleEmail = it },
                        label = { Text("Your Google / College Email") },
                        placeholder = { Text("indrajitjena308@gmail.com") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = customGoogleName,
                        onValueChange = { customGoogleName = it },
                        label = { Text("Your Name (Optional)") },
                        placeholder = { Text("INDRAJIT JENA") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (customGoogleEmail.isNotBlank()) {
                                val name = if (customGoogleName.isNotBlank()) customGoogleName.trim()
                                else customGoogleEmail.substringBefore("@")
                                syncWithBackend(
                                    userEmail = customGoogleEmail.trim(),
                                    userName = name,
                                    avatarUrl = "https://lh3.googleusercontent.com/a/default-user",
                                    firebaseUid = "google_user_${System.currentTimeMillis()}"
                                )
                            } else {
                                Toast.makeText(context, "Please enter your email", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StwapyPurple),
                        enabled = customGoogleEmail.isNotBlank()
                    ) {
                        Text("Continue with Google Sync")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = {
                    showGoogleAccountDialog = false
                    isGoogleLoading = false
                }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }
}
