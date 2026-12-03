package com.stwapy.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.stwapy.app.R
import com.stwapy.app.StwapyApplication
import com.stwapy.app.data.api.ApiClient
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.EmeraldVerified
import com.stwapy.app.ui.theme.IndigoPrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var universityName by remember { mutableStateOf("") }
    var studentIdNumber by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var documentUrl by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var isSubmitted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (StwapyApplication.authToken.isNullOrEmpty()) {
            Toast.makeText(context, "Please log in first to submit verification", Toast.LENGTH_SHORT).show()
            navController.navigate(Screen.Login.route)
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
                        Text("Student ID Verification", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Trust Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFEEF2FF),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7D2FE))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(IndigoPrimary, shape = RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White)
                    }
                    Column {
                        Text(
                            text = "Get Verified Student Badge",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = IndigoPrimary
                        )
                        Text(
                            text = "Verified students get 3x higher response rates and instant campus buyer trust.",
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            if (isSubmitted) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldVerified,
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = "Verification Submitted!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = EmeraldVerified
                        )
                        Text(
                            text = "Your college credentials have been sent to Odisha State moderators. Review typically completes within 24 hours.",
                            fontSize = 13.sp,
                            color = Color.DarkGray,
                            lineHeight = 18.sp
                        )
                        Button(
                            onClick = { navController.navigate(Screen.Home.route) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified)
                        ) {
                            Text("Back to Marketplace", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = universityName,
                    onValueChange = { universityName = it },
                    label = { Text("College / University Name") },
                    placeholder = { Text("e.g. KIIT University, OUTR, IIT Bhubaneswar") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.School, contentDescription = null) }
                )

                OutlinedTextField(
                    value = studentIdNumber,
                    onValueChange = { studentIdNumber = it },
                    label = { Text("Student Roll / Registration No.") },
                    placeholder = { Text("e.g. 21051234") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) }
                )

                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Degree & Department") },
                    placeholder = { Text("e.g. B.Tech Computer Science 3rd Year") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Book, contentDescription = null) }
                )

                OutlinedTextField(
                    value = documentUrl,
                    onValueChange = { documentUrl = it },
                    label = { Text("College ID Document URL / Photo Link") },
                    placeholder = { Text("https://example.com/id-card.jpg") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                    supportingText = {
                        Text("Visible only to verified Odisha state moderators for KYC compliance.")
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (universityName.isBlank() || studentIdNumber.isBlank()) {
                            Toast.makeText(context, "Please fill in university and roll number", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        scope.launch {
                            isSubmitting = true
                            try {
                                val body = mapOf(
                                    "institution" to universityName,
                                    "studentIdNumber" to studentIdNumber,
                                    "department" to department,
                                    "documentUrl" to documentUrl.ifBlank { "https://images.unsplash.com/photo-1544717305-2782549b5136" }
                                )
                                val resp = ApiClient.apiService.submitVerification(body)
                                if (resp.isSuccessful) {
                                    StwapyApplication.isStudentSeller = true
                                    StwapyApplication.userAccountType = "INSTITUTE_STUDENT"
                                    StwapyApplication.verificationStatus = "VERIFIED"
                                    StwapyApplication.userCollegeName = universityName.trim()
                                    StwapyApplication.userCollegeIdNumber = studentIdNumber.trim()
                                    isSubmitted = true
                                } else {
                                    Toast.makeText(context, "Submission failed: ${resp.message()}", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            } finally {
                                isSubmitting = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                    enabled = !isSubmitting
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Shield, contentDescription = null)
                            Text("Submit for Verification", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}
