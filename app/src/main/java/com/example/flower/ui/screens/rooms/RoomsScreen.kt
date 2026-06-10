package com.example.flower.ui.screens.rooms

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import com.example.flower.data.model.*
import com.example.flower.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun RoomsScreen(
    onRoomClick: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Studio", "1 bed", "2 bed", "Penthouse")

    var listEntered by remember { mutableStateOf(false) }
    LaunchedEffect(selectedFilter) {
        listEntered = false
        delay(50)
        listEntered = true
    }

    val filteredRooms = remember(selectedFilter) {
        when (selectedFilter) {
            "Studio"    -> SampleData.rooms.filter { it.type == RoomType.STUDIO }
            "1 bed"     -> SampleData.rooms.filter { it.type == RoomType.ONE_BED }
            "2 bed"     -> SampleData.rooms.filter { it.type == RoomType.TWO_BED }
            "Penthouse" -> SampleData.rooms.filter { it.type == RoomType.PENTHOUSE }
            else        -> SampleData.rooms
        }
    }

    Scaffold(
        containerColor = DarkBg,
        topBar = { RoomsTopBar(onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search & Filter Section (Static)
            Column(
                modifier = Modifier
                    .background(DarkBg)
                    .padding(bottom = 8.dp)
            ) {
                SearchBar(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
                FilterChipsRow(
                    filters = filters,
                    selected = selectedFilter,
                    onSelect = { selectedFilter = it }
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                // Results Info
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Experience Luxury",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldPrimary
                            )
                            Text(
                                text = "${filteredRooms.size} Collections",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                        SortButton()
                    }
                }

                // Room cards
                itemsIndexed(filteredRooms, key = { _, r -> r.id }) { idx, room ->
                    AnimatedVisibility(
                        visible = listEntered,
                        enter = fadeIn(tween(400, delayMillis = idx * 60)) +
                                slideInVertically(
                                    tween(400, delayMillis = idx * 60, easing = FastOutSlowInEasing),
                                    initialOffsetY = { it / 4 }
                                )
                    ) {
                        RoomCard(
                            room = room,
                            onClick = { onRoomClick(room.id) },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomsTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(40.dp)
                .background(DarkCard, CircleShape)
                .border(1.dp, DarkBorder, CircleShape)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = GoldPrimary, modifier = Modifier.size(20.dp))
        }
        
        Text(
            text = "FLOWER CONDO",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            ),
            color = TextPrimary
        )

        IconButton(
            onClick = {},
            modifier = Modifier
                .size(40.dp)
                .background(DarkCard, CircleShape)
                .border(1.dp, DarkBorder, CircleShape)
        ) {
            Icon(Icons.Default.Tune, contentDescription = "Filter", tint = GoldPrimary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SearchBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(Icons.Default.Search, null, tint = GoldPrimary, modifier = Modifier.size(20.dp))
        Text(
            text = "Search our luxury suites...",
            style = MaterialTheme.typography.bodyMedium,
            color = TextHint,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun FilterChipsRow(
    filters: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(filters) { filter ->
            val isSelected = filter == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) GoldPrimary else DarkCard)
                    .border(1.dp, if (isSelected) GoldPrimary else DarkBorder, RoundedCornerShape(12.dp))
                    .clickable { onSelect(filter) }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = filter,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.Black else TextSecondary
                    )
                )
            }
        }
    }
}

@Composable
private fun SortButton() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
            .clickable {}
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.AutoMirrored.Filled.Sort, null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
        Text(
            "Sort", 
            style = MaterialTheme.typography.labelLarge, 
            color = TextPrimary
        )
    }
}

@Composable
private fun RoomCard(room: Room, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(room.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = room.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                // Dark Gradient for readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )

                // Status Badge
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Success.copy(alpha = 0.9f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "AVAILABLE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }

                // Price Badge
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "$${room.pricePerNight.toInt()}",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldPrimary
                        )
                    )
                    Text(
                        text = "per night",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = room.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RoomFeature(Icons.Default.Layers, "Floor ${room.floor}")
                    RoomFeature(Icons.Default.AspectRatio, "${room.sqm}m²")
                    RoomFeature(Icons.Default.Groups, "${room.maxGuests} Guests")
                }

                Spacer(Modifier.height(16.dp))
                
                // Amenities Tags
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    room.amenities.take(3).forEach { amenity ->
                        Box(
                            modifier = Modifier
                                .background(DarkSurface, RoundedCornerShape(6.dp))
                                .border(0.5.dp, DarkBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(amenity, fontSize = 10.sp, color = TextSecondary)
                        }
                    }
                    if (room.amenities.size > 3) {
                        Text(
                            "+${room.amenities.size - 3}",
                            fontSize = 10.sp,
                            color = GoldPrimary,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomFeature(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = GoldPrimary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
