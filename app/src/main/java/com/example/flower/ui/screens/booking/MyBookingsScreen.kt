package com.example.flower.ui.screens.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flower.data.model.*
import com.example.flower.ui.components.*
import com.example.flower.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun MyBookingsScreen(
    bookings: List<Booking>,
    onBack: () -> Unit,
    onDeleteBooking: (Booking) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Upcoming", "Past", "Cancelled")
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val filteredBookings by remember(selectedTab, bookings) {
        derivedStateOf {
            when (selectedTab) {
                0 -> bookings.filter { it.status in listOf(BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN, BookingStatus.PENDING) }
                1 -> bookings.filter { it.status == BookingStatus.CHECKED_OUT }
                2 -> bookings.filter { it.status == BookingStatus.CANCELLED }
                else -> bookings
            }
        }
    }

    Scaffold(
        topBar = {
            LuxuryTopBar(
                title = "My Reservations",
                onBack = onBack,
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            isRefreshing = true
                            kotlinx.coroutines.delay(800)
                            isRefreshing = false
                        }
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = GoldPrimary)
                    }
                }
            )
        },
        containerColor = DarkBg
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Luxury Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = DarkSurface,
                contentColor = GoldPrimary,
                divider = { GoldDivider() },
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = GoldPrimary,
                        height = 3.dp
                    )
                }
            ) {
                tabs.forEachIndexed { idx, tab ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = tab.uppercase(),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                    letterSpacing = 1.sp
                                ),
                                color = if (selectedTab == idx) GoldPrimary else TextHint
                            )
                        }
                    )
                }
            }

            if (isRefreshing) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GoldPrimary, strokeWidth = 3.dp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    if (filteredBookings.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillParentMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ReceiptLong, 
                                        contentDescription = null, 
                                        tint = DarkBorder, 
                                        modifier = Modifier.size(100.dp)
                                    )
                                    Spacer(Modifier.height(24.dp))
                                    Text(
                                        "No Reservations Found", 
                                        style = MaterialTheme.typography.titleLarge, 
                                        color = TextHint
                                    )
                                    Text(
                                        "Your luxury journey starts here", 
                                        style = MaterialTheme.typography.bodyMedium, 
                                        color = TextHint.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredBookings, key = { it.id }) { booking ->
                            BookingCard(
                                booking = booking,
                                onDelete = { onDeleteBooking(booking) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingCard(
    booking: Booking,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = DarkCard,
            title = { Text("Remove from History", color = GoldPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Do you want to remove this reservation record? This cannot be undone.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete()
                    showDeleteDialog = false
                }) {
                    Text("Remove Record", color = Error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Keep It", color = TextHint)
                }
            }
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.room.name, 
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Booking Ref: #${booking.id}", 
                        style = MaterialTheme.typography.bodySmall, 
                        color = TextHint
                    )
                }
                StatusBadge(
                    text = booking.status.name.replace("_", " "),
                    color = when (booking.status) {
                        BookingStatus.CONFIRMED -> Success
                        BookingStatus.CHECKED_IN -> GoldPrimary
                        BookingStatus.CHECKED_OUT -> TextHint
                        BookingStatus.CANCELLED -> Error
                        else -> Warning
                    }
                )
            }

            Spacer(Modifier.height(20.dp))
            GoldDivider()
            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BookingInfoBox(Icons.AutoMirrored.Filled.Login, "Check-in", booking.checkIn)
                BookingInfoBox(Icons.AutoMirrored.Filled.Logout, "Check-out", booking.checkOut)
                BookingInfoBox(Icons.Default.Groups, "Guests", "${booking.guests} Pax")
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface)
                    .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("TOTAL INVESTMENT", style = MaterialTheme.typography.labelSmall, color = TextHint, letterSpacing = 1.sp)
                    Text(
                        "$${"%,.0f".format(booking.totalPrice)}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = GoldPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
                
                if (booking.status == BookingStatus.CANCELLED || booking.status == BookingStatus.CHECKED_OUT) {
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Error.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Delete", tint = Error, modifier = Modifier.size(20.dp))
                    }
                } else {
                    GoldOutlinedButton(
                        text = "Details",
                        onClick = { /* Navigate to detail */ },
                        modifier = Modifier.height(36.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingInfoBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextHint)
        }
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
    }
}
