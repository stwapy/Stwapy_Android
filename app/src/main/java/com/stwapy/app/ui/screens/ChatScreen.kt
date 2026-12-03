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
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.stwapy.app.R
import com.stwapy.app.StwapyApplication
import com.stwapy.app.data.api.ApiClient
import com.stwapy.app.data.model.ChatMessage
import com.stwapy.app.data.model.Conversation
import com.stwapy.app.ui.navigation.Screen
import com.stwapy.app.ui.theme.DarkCharcoal
import com.stwapy.app.ui.theme.IndigoPrimary
import com.stwapy.app.ui.theme.PureWhite
import com.stwapy.app.ui.theme.StwapyPurple
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(navController: NavController) {
    var conversations by remember { mutableStateOf<List<Conversation>>(emptyList()) }
    var selectedConv by remember { mutableStateOf<Conversation?>(null) }
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var newMessage by remember { mutableStateOf("") }

    val fallbackConversations = remember {
        listOf(
            Conversation(
                id = "conv-01",
                listingId = "item-mock-001",
                listingTitle = "Higher Engineering Mathematics - B.S. Grewal",
                listingPrice = 450.0,
                listingImage = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400",
                buyerId = "user-student-odisha-003",
                buyerName = "Rohan Patra (KIIT)",
                sellerId = "user-student-outr-004",
                sellerName = "Priya Nayak (OUTR)",
                lastMessageSnippet = "Can we meet at KIIT Campus 6 Food Court at 4 PM?",
                unreadCount = 1
            ),
            Conversation(
                id = "conv-02",
                listingId = "item-mock-002",
                listingTitle = "Casio FX-991CW Scientific Calculator",
                listingPrice = 950.0,
                listingImage = "https://images.unsplash.com/photo-1594980596870-8aa52a78d8cd?w=400",
                buyerId = "user-student-odisha-003",
                buyerName = "Rohan Patra (KIIT)",
                sellerId = "user-student-soa-005",
                sellerName = "Aman Dash (ITER SOA)",
                lastMessageSnippet = "Yes, hard case and battery warranty included!",
                unreadCount = 0
            )
        )
    }

    val fallbackMessages = remember {
        listOf(
            ChatMessage(
                id = "msg-01",
                conversationId = "conv-01",
                senderId = "user-student-outr-004",
                senderName = "Priya Nayak (OUTR)",
                content = "Hi! Is the B.S. Grewal mathematics book still available?",
                createdAt = "10:30 AM"
            ),
            ChatMessage(
                id = "msg-02",
                conversationId = "conv-01",
                senderId = "user-student-odisha-003",
                senderName = "Rohan Patra",
                content = "Yes Priya! It's in like-new condition, no torn pages.",
                createdAt = "10:32 AM"
            ),
            ChatMessage(
                id = "msg-03",
                conversationId = "conv-01",
                senderId = "user-student-outr-004",
                senderName = "Priya Nayak (OUTR)",
                content = "Can we meet at KIIT Campus 6 Food Court at 4 PM for handover?",
                createdAt = "10:35 AM"
            )
        )
    }

    LaunchedEffect(Unit) {
        if (StwapyApplication.authToken.isNullOrEmpty()) {
            navController.navigate(Screen.Login.route)
            return@LaunchedEffect
        }
        try {
            val resp = ApiClient.apiService.getConversations()
            if (resp.isSuccessful && !resp.body()?.data.isNullOrEmpty()) {
                conversations = resp.body()?.data ?: emptyList()
            } else {
                conversations = fallbackConversations
            }
        } catch (e: Exception) {
            conversations = fallbackConversations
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
                        Text(
                            text = if (selectedConv != null) selectedConv!!.sellerName else "Campus Messages",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            color = DarkCharcoal
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedConv != null) {
                            selectedConv = null
                        } else {
                            navController.popBackStack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkCharcoal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (selectedConv == null) {
                // Conversations List
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(conversations) { conv ->
                        ListItem(
                            headlineContent = { Text(conv.listingTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                            supportingContent = { Text(conv.lastMessageSnippet ?: "Tap to open chat", fontSize = 12.sp, color = Color.Gray) },
                            trailingContent = { Text("₹${conv.listingPrice.toInt()}", fontWeight = FontWeight.Black, color = StwapyPurple) },
                            leadingContent = {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFF1EAFE),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.School, contentDescription = null, tint = StwapyPurple, modifier = Modifier.size(24.dp))
                                    }
                                }
                            },
                            modifier = Modifier.clickable {
                                selectedConv = conv
                                messages = fallbackMessages
                            }
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                    }
                }
            } else {
                // Active Chat Screen
                Column(modifier = Modifier.fillMaxSize()) {
                    // Safe Meeting Spot Banner
                    Surface(
                        color = Color(0xFFFFFBEB),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(14.dp))
                            Text(
                                text = "Stwapy Safe Handover: Meet in student lounges or campus food courts.",
                                fontSize = 11.sp,
                                color = Color(0xFF92400E)
                            )
                        }
                    }

                    // Messages List
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(messages) { msg ->
                            val isMe = msg.senderId == "user-student-odisha-003" || msg.senderName.contains("Rohan")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isMe) IndigoPrimary else Color(0xFFF1F5F9)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.widthIn(max = 280.dp)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                        Text(
                                            text = msg.content,
                                            color = if (isMe) Color.White else DarkCharcoal,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = msg.createdAt,
                                            color = if (isMe) Color.White.copy(alpha = 0.7f) else Color.Gray,
                                            fontSize = 9.sp,
                                            modifier = Modifier.align(Alignment.End)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Send Message Input Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newMessage,
                            onValueChange = { newMessage = it },
                            placeholder = { Text("Type campus message...", fontSize = 13.sp) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(20.dp),
                            singleLine = true
                        )

                        IconButton(
                            onClick = {
                                if (newMessage.isNotBlank()) {
                                    val sentText = newMessage.trim()
                                    newMessage = ""
                                    messages = messages + ChatMessage(
                                        id = "msg-${System.currentTimeMillis()}",
                                        conversationId = selectedConv?.id ?: "conv-01",
                                        senderId = "user-student-odisha-003",
                                        senderName = StwapyApplication.userFullName ?: "Student",
                                        content = sentText,
                                        createdAt = "Just now"
                                    )
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .background(StwapyPurple, shape = RoundedCornerShape(12.dp))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = PureWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
