package com.example.flower.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.flower.data.model.*
import com.example.flower.ui.components.*
import com.example.flower.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    user: User,
    onNavigateToRooms: () -> Unit,
    onNavigateToBookings: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToServices: () -> Unit,
    onRoomClick: (String) -> Unit
) {
    val featuredRooms = SampleData.rooms.take(6)
    val state = remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Hero Header
        item {
            AnimatedVisibility(
                visible = state.value,
                enter = fadeIn(tween(800)) + slideInVertically(tween(800)) { -it / 2 }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    // Background Image
                    AsyncImage(
                        model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                            .data("https://images.unsplash.com/photo-1542314831-068cd1dbfeeb?auto=format&fit=crop&w=1000&q=80")
                            .crossfade(true)
                            .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                            .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                            .build(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Dark Overlay Gradient
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.6f),
                                        Color.Black.copy(alpha = 0.2f),
                                        DarkBg
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "FLOWER CONDO",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        letterSpacing = 4.sp, fontSize = 10.sp
                                    )
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                IconButton(onClick = {}) {
                                    Icon(Icons.Default.Notifications, contentDescription = null, tint = TextSecondary)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(GoldDark)
                                        .clickable { onNavigateToProfile() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = user.name.take(2).uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(color = GoldLight)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        Text(
                            text = "Good Evening,",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextHint
                        )
                        Text(
                            text = user.name.split(" ").first(),
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Spacer(Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${user.loyaltyPoints} loyalty points",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GoldPrimary
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions
        item {
            AnimatedVisibility(
                visible = state.value,
                enter = fadeIn(tween(800, 200)) + slideInVertically(tween(800, 200)) { it / 2 }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAction(
                        icon = Icons.Default.Search,
                        label = "Browse\nRooms",
                        onClick = onNavigateToRooms,
                        modifier = Modifier.weight(1f)
                    )
                    QuickAction(
                        icon = Icons.Default.BookOnline,
                        label = "My\nBookings",
                        onClick = onNavigateToBookings,
                        modifier = Modifier.weight(1f)
                    )
                    QuickAction(
                        icon = Icons.Default.Spa,
                        label = "Services",
                        onClick = onNavigateToServices,
                        modifier = Modifier.weight(1f)
                    )
                    QuickAction(
                        icon = Icons.Default.Person,
                        label = "Profile",
                        onClick = onNavigateToProfile,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item { Spacer(Modifier.height(32.dp)) }

        // Active Booking Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(GoldDark.copy(0.4f), GoldPrimary.copy(0.2f)))
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Upcoming Stay", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(4.dp))
                            Text("Deluxe One Bedroom", style = MaterialTheme.typography.titleLarge)
                            Text("Jun 15 – Jun 20, 2025", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { onNavigateToBookings() }
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(32.dp)) }

        // Featured Rooms
        item {
            SectionHeader(
                title = "Featured Rooms",
                subtitle = "Handpicked for you",
                action = "See all",
                onActionClick = onNavigateToRooms,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(16.dp))
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(featuredRooms) { room ->
                    RoomCard(room = room, onClick = { onRoomClick(room.id) })
                }
            }
        }

        item { Spacer(Modifier.height(32.dp)) }

        // Hotel Services
        item {
            SectionHeader(
                title = "Hotel Services",
                action = "See all",
                onActionClick = onNavigateToServices,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(16.dp))
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ServiceItem(Icons.Default.Restaurant, "Fine Dining", "Available 24/7", onNavigateToServices)
                ServiceItem(Icons.Default.Pool, "Infinity Pool", "Level 30 · Open 6AM–10PM", onNavigateToServices)
                ServiceItem(Icons.Default.Spa, "Wellness Spa", "Bookings required", onNavigateToServices)
                ServiceItem(Icons.Default.FitnessCenter, "Fitness Center", "Open 5AM–11PM", onNavigateToServices)
                ServiceItem(Icons.Default.LocalParking, "Valet Parking", "Complimentary for guests", onNavigateToServices)
            }
        }
    }
}

@Composable
private fun QuickAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        label = "action_scale"
    )

    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(DarkCard)
            .clickable { 
                isPressed = true
                onClick()
                // Reset scale after small delay could be handled, but simple click is fine here
            }
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(GoldPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
            color = TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
    
    // Simple state reset for visual feedback
    LaunchedEffect(isPressed) {
        if (isPressed) {
            delay(100)
            isPressed = false
        }
    }
}

@Composable
private fun RoomCard(room: Room, onClick: () -> Unit) {
    var isFav by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .width(260.dp)
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Room image with fallback
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                        .data(room.imageUrl)
                        .crossfade(true)
                        .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                        .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                        .build(),
                    contentDescription = room.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    placeholder = androidx.compose.ui.res.painterResource(android.R.drawable.ic_menu_gallery),
                    error = androidx.compose.ui.res.painterResource(android.R.drawable.ic_menu_report_image)
                )
                
                // Overlay Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                            )
                        )
                )

                // Top badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = room.status.name,
                        color = if (room.status == RoomStatus.AVAILABLE) Success else Warning
                    )
                    HeartButton(
                        isFavorite = isFav,
                        onToggle = { isFav = it }
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = room.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Floor ${room.floor} · Unit ${room.unit}", style = MaterialTheme.typography.bodyMedium, color = TextHint)
                }
                
                Spacer(Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$${room.pricePerNight.toInt()}",
                            style = MaterialTheme.typography.headlineSmall.copy(color = GoldPrimary, fontWeight = FontWeight.Bold)
                        )
                        Text(" /night", style = MaterialTheme.typography.bodySmall, color = TextHint)
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = room.rating.toString(),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceItem(icon: ImageVector, name: String, detail: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DarkCard)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(GoldPrimary.copy(0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = TextHint)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextHint)
    }
}

// Extension for modifier usage
@Composable
private fun SectionHeader(title: String, subtitle: String? = null, action: String? = null, onActionClick: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = TextHint) }
        }
        action?.let {
            Text(it, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable { onActionClick?.invoke() })
        }
    }
}
