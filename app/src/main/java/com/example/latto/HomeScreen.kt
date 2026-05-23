package com.example.latto

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.google.firebase.auth.FirebaseAuth

data class PrizeItem(
    val id: String,
    val name: String,
    val ticketPrice: String,
    val description: String,
    val videoUrl: String,
    val progress: Float,
    val participants: String
)

data class ResultItem(
    val id: String,
    val winnerName: String,
    val prizeName: String,
    val ticketNumber: String,
    val date: String,
    val winnerImage: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onLogout: () -> Unit) {
    var currentSubScreen by remember { mutableStateOf("home_main") }
    var selectedPrize by remember { mutableStateOf<PrizeItem?>(null) }
    
    val auth = FirebaseAuth.getInstance()
    val userPhone = auth.currentUser?.phoneNumber ?: "User"

    val prizes = listOf(
        PrizeItem(
            "1", "Modern Toyota Vitz 2024", "500 ETB", 
            "አዲስ የ2024 ሞዴል ቶዮታ ቪትዝ መኪና የእርስዎ ሊሆን ይችላል።", 
            "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4", 
            0.25f, "1240/5000"
        ),
        PrizeItem(
            "2", "Luxury Modern House", "700 ETB", 
            "ሙሉ ለሙሉ የተጠናቀቀ ዘመናዊ ቤት በባለሙያዎች የተመረጠ።", 
            "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", 
            0.45f, "4500/10000"
        ),
        PrizeItem(
            "3", "Smart Family Fridge", "150 ETB", 
            "ዘመናዊ እና ሰፊ ስማርት ፍሪጅ ለቤትዎ።", 
            "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4", 
            0.60f, "3000/5000"
        ),
        PrizeItem(
            "4", "Sporty Motorcycle", "300 ETB", 
            "ፈጣን እና ዘመናዊ ሞተር ብስክሌት።", 
            "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4", 
            0.15f, "750/5000"
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 12.dp)) {
                        Icon(
                            Icons.Filled.AccountBalance, 
                            contentDescription = "Logo", 
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                },
                title = { 
                    Text("Latto", fontWeight = FontWeight.ExtraBold, color = Color(0xFF4CAF50), modifier = Modifier.padding(start = 8.dp))
                },
                actions = {
                    IconButton(onClick = { /* Notification action */ }) {
                        BadgedBox(
                            badge = { Badge { Text("3") } }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                        }
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentSubScreen == "home_main",
                    onClick = { currentSubScreen = "home_main"; selectedPrize = null },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = currentSubScreen == "results",
                    onClick = { currentSubScreen = "results" },
                    icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Results") },
                    label = { Text("Results") }
                )
                NavigationBarItem(
                    selected = currentSubScreen == "payment",
                    onClick = { currentSubScreen = "payment" },
                    icon = { Icon(Icons.Default.Payment, contentDescription = "Payment") },
                    label = { Text("Payment") }
                )
                NavigationBarItem(
                    selected = currentSubScreen == "profile",
                    onClick = { currentSubScreen = "profile" },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (selectedPrize != null) {
                PrizeDetailView(selectedPrize!!, onBack = { selectedPrize = null })
            } else {
                when (currentSubScreen) {
                    "home_main" -> HomeMainView(prizes, onPrizeClick = { selectedPrize = it })
                    "results" -> ResultsPageView()
                    "payment" -> SimplePlaceholderPage("Payment & Wallet")
                    "profile" -> ProfilePageView(userPhone, onLogout)
                }
            }
        }
    }
}

@Composable
fun HomeMainView(prizes: List<PrizeItem>, onPrizeClick: (PrizeItem) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        items(prizes) { prize ->
            PrizeCard(prize, onClick = { onPrizeClick(prize) })
        }
    }
}

@Composable
fun PrizeCard(prize: PrizeItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box(modifier = Modifier.height(220.dp).fillMaxWidth()) {
                VideoPlayer(videoUrl = prize.videoUrl)
                
                // Price Tag
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        prize.ticketPrice, 
                        color = Color.White, 
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold
                    )
                }

                // Time Left Tag
                Surface(
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ያበቃል: 24 ሰዓት ቀረው", color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(prize.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(prize.description, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.People, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ተሳታፊዎች", color = Color.Gray)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(prize.participants, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { prize.progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = Color(0xFF4CAF50),
                    trackColor = Color(0xFFE0E0E0)
                )
            }
        }
    }
}

@Composable
fun VideoPlayer(videoUrl: String) {
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(videoUrl)
            setMediaItem(mediaItem)
            prepare()
            repeatMode = Player.REPEAT_MODE_ALL
            volume = 0f // Mute by default for list view
            playWhenReady = true
        }
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun PrizeDetailView(prize: PrizeItem, onBack: () -> Unit) {
    var showPaymentOptions by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.height(300.dp).fillMaxWidth()) {
            VideoPlayer(videoUrl = prize.videoUrl)
            IconButton(onClick = onBack, modifier = Modifier.padding(16.dp).background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(50))) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
        }

        Column(modifier = Modifier.padding(24.dp)) {
            Text(prize.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(prize.ticketPrice, style = MaterialTheme.typography.headlineSmall, color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("Product Details", fontWeight = FontWeight.Bold)
            Text(prize.description)
            
            Spacer(modifier = Modifier.weight(1f))
            
            if (!showPaymentOptions) {
                Button(
                    onClick = { showPaymentOptions = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Buy Ticket Now", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Text("Select Payment Method", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentMethodCard("Telebirr", Icons.Default.AccountBalanceWallet, Modifier.weight(1f))
                    PaymentMethodCard("CBE Birr", Icons.Default.Payments, Modifier.weight(1f))
                    PaymentMethodCard("HelloCash", Icons.Default.Wallet, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun PaymentMethodCard(name: String, icon: ImageVector, modifier: Modifier) {
    Card(
        modifier = modifier.height(80.dp).clickable { /* Handle Payment */ },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF4CAF50))
            Text(name, fontSize = 12.sp)
        }
    }
}

@Composable
fun ResultsPageView() {
    val results = listOf(
        ResultItem("1", "Abebe Kebede", "Modern Toyota Vitz", "T-8821", "2 days ago", Icons.Default.Person),
        ResultItem("2", "Sara Tekle", "Luxury Modern House", "T-1044", "1 week ago", Icons.Default.Person),
        ResultItem("3", "Mohammed Ali", "Smart Family Fridge", "T-3392", "2 weeks ago", Icons.Default.Person)
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "Recent Winners",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4CAF50)
        )
        Text("Real people, real prizes. You could be next!", color = Color.Gray, fontSize = 14.sp)
        
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(results) { result ->
                WinnerCard(result)
            }
        }
    }
}

@Composable
fun WinnerCard(result: ResultItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFE0E0E0))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(60.dp),
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFFE8F5E9)
            ) {
                Icon(
                    result.winnerImage,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp),
                    tint = Color(0xFF4CAF50)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(result.winnerName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Won: ${result.prizeName}", color = Color(0xFF4CAF50), fontWeight = FontWeight.Medium)
                
                Row(modifier = Modifier.padding(top = 4.dp)) {
                    Surface(color = Color.LightGray.copy(alpha = 0.3f), shape = RoundedCornerShape(4.dp)) {
                        Text(
                            "Ticket: ${result.ticketNumber}", 
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontSize = 10.sp,
                            color = Color.DarkGray
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(result.date, fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun ProfilePageView(phone: String, onLogout: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid?.take(8) ?: "N/A"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // User Info Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.AccountCircle,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = Color(0xFF4CAF50)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = "User ID: #$userId", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = phone, color = Color.Gray)
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)

        // Profile Menu Items
        ProfileMenuItem(icon = Icons.Default.QuestionAnswer, title = "Common Questions (FAQs)")
        ProfileMenuItem(icon = Icons.Default.PrivacyTip, title = "Privacy Policy")
        ProfileMenuItem(icon = Icons.Default.Info, title = "About Latto")
        ProfileMenuItem(icon = Icons.Default.SupportAgent, title = "Contact Support")
        ProfileMenuItem(icon = Icons.Default.Settings, title = "App Settings")

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Logout", fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun ProfileMenuItem(icon: ImageVector, title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Handle click */ }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
    }
}

@Composable
fun SimplePlaceholderPage(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(title)
    }
}
