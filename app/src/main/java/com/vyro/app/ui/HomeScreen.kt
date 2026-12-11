package com.vyro.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vyro.app.UiState

private data class DemoPost(val user: String, val place: String, val caption: String, val likes: String, val comments: String)

private val demoStories = listOf("Your Story", "Travel", "Design", "Tech", "Nature")
private val demoPosts = listOf(
    DemoPost("alex.moon", "Tokyo, Japan", "Dream bigger. 🚀", "247K", "3,421"),
    DemoPost("sara.lens", "Reykjavik, Iceland", "Light travels further than noise.", "98K", "1,208"),
    DemoPost("noor.studio", "Dubai, UAE", "Create. Share. Explode.", "412K", "6,730")
)

private data class Tab(val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("Home", Icons.Outlined.Home),
    Tab("Search", Icons.Outlined.Search),
    Tab("Create", Icons.Outlined.AddBox),
    Tab("Reels", Icons.Outlined.VideoLibrary),
    Tab("Profile", Icons.Outlined.Person)
)

@Composable
fun HomeScreen(state: UiState, onCheckApi: () -> Unit, onLogout: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf(0) }

    Scaffold(
        containerColor = VyroColors.Black,
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VyroWordmark(markSize = 30.dp, textSize = 20.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Icon(Icons.Outlined.AddBox, contentDescription = "New post")
                    Icon(Icons.Outlined.Search, contentDescription = "Search")
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = VyroColors.Black, tonalElevation = 0.dp) {
                tabs.forEachIndexed { i, tab ->
                    NavigationBarItem(
                        selected = selected == i,
                        onClick = { selected = i },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = VyroColors.White,
                            unselectedIconColor = VyroColors.Silver.copy(alpha = 0.6f),
                            indicatorColor = VyroColors.Border
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (selected) {
                0 -> FeedTab()
                4 -> ProfileTab(state, onCheckApi, onLogout)
                else -> Placeholder(tabs[selected].label)
            }
        }
    }
}

@Composable
private fun FeedTab() {
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(demoStories) { name -> Story(name, isOwn = name == "Your Story") }
            }
        }
        item { DemoBadge() }
        items(demoPosts) { Post(it) }
    }
}

@Composable
private fun Story(name: String, isOwn: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(66.dp).border(1.5.dp, VyroColors.Silver, CircleShape).padding(4.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(VyroColors.Graphite, VyroColors.Black))),
            contentAlignment = Alignment.Center
        ) {
            if (isOwn) Icon(Icons.Outlined.Add, contentDescription = null)
            else VyroMark(28.dp, Modifier.alpha(0.5f))
        }
        Spacer(Modifier.height(4.dp))
        Text(name, fontSize = 11.sp, color = VyroColors.Silver)
    }
}

@Composable
private fun DemoBadge() {
    Text(
        "DEMO CONTENT — real posts arrive in Sprint 02",
        color = VyroColors.Silver.copy(alpha = 0.7f), fontSize = 10.sp, letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

@Composable
private fun Post(post: DemoPost) {
    Column(Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(VyroColors.Graphite),
                contentAlignment = Alignment.Center
            ) { Text(post.user.first().uppercase(), fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(post.user, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(post.place, color = VyroColors.Silver, fontSize = 11.sp)
            }
            Icon(Icons.Outlined.MoreHoriz, contentDescription = "More")
        }
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f)
                .background(Brush.verticalGradient(listOf(VyroColors.Graphite, VyroColors.Black))),
            contentAlignment = Alignment.Center
        ) { VyroMark(110.dp, Modifier.alpha(0.35f)) }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Like")
            Spacer(Modifier.width(16.dp))
            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment")
            Spacer(Modifier.width(16.dp))
            Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Share")
            Spacer(Modifier.weight(1f))
            Icon(Icons.Outlined.BookmarkBorder, contentDescription = "Save")
        }
        Text("${post.likes} likes", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
        Text("${post.user}  ${post.caption}", fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp))
        Text("View all ${post.comments} comments", color = VyroColors.Silver, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp))
    }
}

@Composable
private fun ProfileTab(state: UiState, onCheckApi: () -> Unit, onLogout: () -> Unit) {
    val me = state.me
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(72.dp).clip(CircleShape).border(1.5.dp, VyroColors.Silver, CircleShape),
                contentAlignment = Alignment.Center
            ) { VyroMark(38.dp) }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(me?.profile?.displayName ?: "…", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(me?.username?.let { "@$it" } ?: "", color = VyroColors.Silver)
                Text(me?.email ?: "", color = VyroColors.Silver, fontSize = 12.sp)
            }
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = VyroColors.Surface),
            border = BorderStroke(1.dp, VyroColors.Border),
            shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SYSTEM STATUS", color = VyroColors.Silver, letterSpacing = 2.sp, fontSize = 11.sp)
                Text(state.apiStatus, fontSize = 15.sp)
                Button(onClick = onCheckApi, shape = RoundedCornerShape(12.dp)) { Text("CHECK API CONNECTION", fontWeight = FontWeight.Bold) }
            }
        }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)) {
            Text("LOG OUT", color = VyroColors.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Placeholder(label: String) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        VyroMark(72.dp, Modifier.alpha(0.5f))
        Spacer(Modifier.height(12.dp))
        Text(label.uppercase(), letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
        Text("Coming in Sprint 02", color = VyroColors.Silver, fontSize = 13.sp)
    }
}
