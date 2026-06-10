package com.example.flower.ui.screens.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.flower.data.model.Room
import com.example.flower.ui.components.*
import com.example.flower.ui.theme.*

@Composable
fun BookingScreen(
    room: Room,
    onProceedToPayment: (String) -> Unit,
    onBack: () -> Unit
) {
    var checkIn by remember { mutableStateOf("Jun 15, 2025") }
    var checkOut by remember { mutableStateOf("Jun 20, 2025") }
    var guests by remember { mutableStateOf(2) }
    var specialRequests by remember { mutableStateOf("") }
    val nights = 5
    val total = room.pricePerNight * nights
    val tax = total * 0.12
    val grandTotal = total + tax

    Scaffold(
        topBar = {
            LuxuryTopBar(title = "Reserve Room", onBack = onBack)
        },
        bottomBar = {
            Surface(color = DarkSurface) {
                Column(modifier = Modifier.navigationBarsPadding().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "$${"%.0f".format(grandTotal)}",
                            style = MaterialTheme.typography.headlineMedium.copy(color = GoldPrimary)
                        )
                    }
                    Text("Incl. taxes & fees", style = MaterialTheme.typography.bodyMedium, color = TextHint)
                    Spacer(Modifier.height(12.dp))
                    GoldButton(
                        text = "Proceed to Payment",
                        onClick = { onProceedToPayment(room.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        containerColor = DarkBg
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Room summary card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.verticalGradient(listOf(GoldDark.copy(0.3f), Color(0xFF050510)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Hotel, tint = GoldPrimary.copy(0.6f), modifier = Modifier.size(36.dp), contentDescription = null)
                        }
                        Column {
                            Text(room.name, style = MaterialTheme.typography.titleLarge)
                            Text("Floor ${room.floor} · Unit ${room.unit}", style = MaterialTheme.typography.bodyMedium, color = TextHint)
                            Spacer(Modifier.height(4.dp))
                            Text("$${room.pricePerNight.toInt()}/night", style = MaterialTheme.typography.bodyMedium, color = GoldPrimary)
                        }
                    }
                }

                // Date selection
                Text("Select Dates", style = MaterialTheme.typography.headlineSmall)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DateField(
                        label = "Check-in",
                        value = checkIn,
                        icon = Icons.Default.CalendarToday,
                        onClick = {},
                        modifier = Modifier.weight(1f)
                    )
                    DateField(
                        label = "Check-out",
                        value = checkOut,
                        icon = Icons.Default.CalendarToday,
                        onClick = {},
                        modifier = Modifier.weight(1f)
                    )
                }

                // Guests
                Text("Guests", style = MaterialTheme.typography.headlineSmall)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkCard)
                        .border(0.5.dp, DarkBorder, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Number of Guests", style = MaterialTheme.typography.titleMedium)
                        Text("Max ${room.maxGuests} guests", style = MaterialTheme.typography.bodyMedium, color = TextHint)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        IconButton(
                            onClick = { if (guests > 1) guests-- },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Remove, tint = GoldPrimary, contentDescription = null)
                        }
                        Text("$guests", style = MaterialTheme.typography.headlineSmall)
                        IconButton(
                            onClick = { if (guests < room.maxGuests) guests++ },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Add, tint = GoldPrimary, contentDescription = null)
                        }
                    }
                }

                // Special requests
                Text("Special Requests", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = specialRequests,
                    onValueChange = { specialRequests = it },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    placeholder = { Text("Late check-in, high floor, anniversary decoration...", color = TextHint) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        unfocusedContainerColor = DarkCard,
                        focusedContainerColor = DarkCard
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                // Price breakdown
                Text("Price Summary", style = MaterialTheme.typography.headlineSmall)
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PriceRow("$${room.pricePerNight.toInt()} × $nights nights", "$${"%.0f".format(total)}")
                        PriceRow("Service fee", "$${"%.0f".format(total * 0.05)}")
                        PriceRow("Taxes (12%)", "$${"%.0f".format(tax)}")
                        HorizontalDivider(color = DarkBorder)
                        PriceRow("Total", "$${"%.0f".format(grandTotal)}", isTotal = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun DateField(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(DarkCard)
            .border(0.5.dp, DarkBorder, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextHint)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String, isTotal: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = if (isTotal) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge)
        Text(
            value,
            style = if (isTotal) MaterialTheme.typography.titleLarge.copy(color = GoldPrimary)
            else MaterialTheme.typography.bodyLarge
        )
    }
}
