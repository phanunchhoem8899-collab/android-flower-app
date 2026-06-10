package com.example.flower.ui.screens.payment

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flower.data.model.Booking
import com.example.flower.data.model.User
import com.example.flower.ui.components.GoldButton
import com.example.flower.ui.components.GoldDivider
import com.example.flower.ui.components.LuxuryTopBar
import com.example.flower.ui.theme.*

@Composable
fun InvoiceScreen(
    user: com.example.flower.data.model.User,
    booking: com.example.flower.data.model.Booking,
    onDone: () -> Unit
) {
    Scaffold(
        topBar = {
            LuxuryTopBar(
                title = "Booking Confirmation",
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = GoldPrimary)
                    }
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = GoldPrimary)
                    }
                }
            )
        },
        containerColor = DarkBg,
        bottomBar = {
            Box(modifier = Modifier.padding(24.dp).navigationBarsPadding()) {
                GoldButton(
                    text = "Back to Home",
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Success Icon
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Success,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Payment Successful",
                style = MaterialTheme.typography.headlineMedium,
                color = Success
            )
            Text(
                "Your reservation is confirmed",
                style = MaterialTheme.typography.bodyLarge,
                color = TextHint
            )

            Spacer(Modifier.height(32.dp))

            // Invoice Card
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(0.5.dp, DarkBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "FLOWER CONDO",
                                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                                color = GoldPrimary
                            )
                            Text("Luxury Living", style = MaterialTheme.typography.bodySmall, color = TextHint)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("INVOICE", style = MaterialTheme.typography.titleMedium)
                            Text("#INV-2025-001", style = MaterialTheme.typography.bodySmall, color = TextHint)
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    GoldDivider()
                    Spacer(Modifier.height(24.dp))

                    // Details
                    InvoiceRow("Guest", user.name)
                    InvoiceRow("Room", booking.room.name)
                    InvoiceRow("Dates", "${booking.checkIn} - ${booking.checkOut}")
                    InvoiceRow("Guests", "${booking.guests} Persons")
                    InvoiceRow("Status", "PAID", color = Success)

                    Spacer(Modifier.height(24.dp))
                    GoldDivider()
                    Spacer(Modifier.height(24.dp))

                    // Amount
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Amount", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "$${"%.2f".format(booking.totalPrice)}",
                            style = MaterialTheme.typography.headlineMedium.copy(color = GoldPrimary)
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // Footer note
            Text(
                "A copy of this invoice has been sent to your email: ${user.email}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextHint,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun InvoiceRow(label: String, value: String, color: Color = TextPrimary) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = TextHint)
        Text(value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = color)
    }
}
