package com.example.flower.ui.screens.payment

import androidx.compose.animation.*
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.flower.data.model.PaymentMethod
import com.example.flower.ui.components.*
import com.example.flower.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PaymentScreen(
    amount: Double,
    roomName: String,
    onPaymentSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var selectedMethod by remember { mutableStateOf(PaymentMethod.CREDIT_CARD) }
    var guestName by remember { mutableStateOf("") }
    var guestAge by remember { mutableStateOf("") }
    var guestPhone by remember { mutableStateOf("") }
    var checkInTime by remember { mutableStateOf("") }
    var guestType by remember { mutableStateOf("Couple") }
    var cardNumber by remember { mutableStateOf("") }
    var cardName by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        topBar = { LuxuryTopBar(title = "Payment", onBack = onBack) },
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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
            // Amount to pay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.horizontalGradient(listOf(GoldDark.copy(0.3f), GoldPrimary.copy(0.1f))))
                    .padding(20.dp)
            ) {
                Column {
                    Text("Amount Due", style = MaterialTheme.typography.bodyLarge, color = GoldLight)
                    Text(
                        "$${"%.2f".format(amount)}",
                        style = MaterialTheme.typography.displayMedium.copy(color = GoldPrimary)
                    )
                    Text("$roomName · 5 nights", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }

            // Guest Information Form for Safety & Security
            Text("Guest Information", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LuxuryTextField(
                        value = guestName,
                        onValueChange = { guestName = it },
                        label = "GUEST FULL NAME",
                        leadingIcon = Icons.Default.Person
                    )
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LuxuryTextField(
                            value = guestAge,
                            onValueChange = { if (it.length <= 3) guestAge = it.filter { c -> c.isDigit() } },
                            label = "AGE",
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Number
                        )
                        LuxuryTextField(
                            value = guestPhone,
                            onValueChange = { guestPhone = it },
                            label = "PHONE NUMBER",
                            leadingIcon = Icons.Default.Phone,
                            modifier = Modifier.weight(2f),
                            keyboardType = KeyboardType.Phone
                        )
                    }

                    LuxuryTextField(
                        value = checkInTime,
                        onValueChange = { checkInTime = it },
                        label = "ESTIMATED CHECK-IN TIME",
                        leadingIcon = Icons.Default.AccessTime
                    )

                    Spacer(Modifier.height(4.dp))
                    Text("Traveling with:", style = MaterialTheme.typography.labelLarge, color = GoldLight)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Family", "Couple", "Friends").forEach { type ->
                            val isSelected = guestType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) GoldPrimary.copy(0.2f) else DarkSurface)
                                    .border(1.dp, if (isSelected) GoldPrimary else DarkBorder, RoundedCornerShape(12.dp))
                                    .clickable { guestType = type }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type.uppercase(),
                                    color = if (isSelected) GoldPrimary else TextSecondary,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }

            // Payment method selection
            Text("Payment Method", style = MaterialTheme.typography.headlineSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PaymentMethodOption(
                    icon = Icons.Default.CreditCard,
                    label = "Card",
                    selected = selectedMethod == PaymentMethod.CREDIT_CARD,
                    onClick = { selectedMethod = PaymentMethod.CREDIT_CARD },
                    modifier = Modifier.weight(1f)
                )
                PaymentMethodOption(
                    icon = Icons.Default.AccountBalance,
                    label = "Bank",
                    selected = selectedMethod == PaymentMethod.BANK_TRANSFER,
                    onClick = { selectedMethod = PaymentMethod.BANK_TRANSFER },
                    modifier = Modifier.weight(1f)
                )
                PaymentMethodOption(
                    icon = Icons.Default.Wallet,
                    label = "Wallet",
                    selected = selectedMethod == PaymentMethod.WALLET,
                    onClick = { selectedMethod = PaymentMethod.WALLET },
                    modifier = Modifier.weight(1f)
                )
                PaymentMethodOption(
                    icon = Icons.Default.QrCode,
                    label = "KHQR",
                    selected = selectedMethod == PaymentMethod.KHQR,
                    onClick = { selectedMethod = PaymentMethod.KHQR },
                    modifier = Modifier.weight(1f)
                )
            }

            // KHQR Display
            AnimatedVisibility(visible = selectedMethod == PaymentMethod.KHQR) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GoldPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Blue Header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(Color(0xFF003D7C))
                        )
                        
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Acleda Bank Logo Placeholder
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = DarkBg,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "ACLEDA BANK",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = DarkBg,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                    )
                                )
                            }
                            
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "Scan. Pay. Done.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkBg.copy(0.7f)
                            )
                            Spacer(Modifier.height(16.dp))
                            
                            // QR Code
                            Box(
                                modifier = Modifier
                                    .size(260.dp)
                                    .border(1.dp, DarkBg.copy(0.1f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val qrResId = remember<Int> {
                                    context.resources.getIdentifier("khqr_code", "drawable", context.packageName)
                                }

                                if (qrResId != 0) {
                                    Image(
                                        painter = painterResource(id = qrResId),
                                        contentDescription = "KHQR Code",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Default.QrCode,
                                            contentDescription = "QR Code Placeholder",
                                            modifier = Modifier.size(100.dp),
                                            tint = DarkBg.copy(0.3f)
                                        )
                                        Text(
                                            "Add khqr_code.png to drawable folder",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DarkBg.copy(0.5f)
                                        )
                                    }
                                }
                            }
                            
                            Spacer(Modifier.height(24.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text("Member of", style = MaterialTheme.typography.bodySmall, color = DarkBg.copy(0.6f))
                                    Text(
                                        "KHQR",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = Color.Red,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold
                                        )
                                    )
                                }
                                Text(
                                    "hotline: 023 994 444",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DarkBg.copy(0.6f)
                                )
                            }
                        }
                    }
                }
            }

            // Card form
            AnimatedVisibility(visible = selectedMethod == PaymentMethod.CREDIT_CARD) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Card preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF2A2008), GoldDark, Color(0xFF1A1208)))
                            )
                            .padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("FLOWER CONDO", style = MaterialTheme.typography.labelLarge)
                                Icon(Icons.Default.CreditCard, tint = GoldLight, contentDescription = null, modifier = Modifier.size(32.dp))
                            }
                            Column {
                                Text(
                                    text = if (cardNumber.isNotEmpty()) cardNumber.chunked(4).joinToString(" ") else "•••• •••• •••• ••••",
                                    style = MaterialTheme.typography.headlineSmall.copy(color = GoldLight),
                                    letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(cardName.ifEmpty { "YOUR NAME" }, style = MaterialTheme.typography.bodyMedium.copy(color = GoldLight.copy(0.7f)))
                                    Text(expiry.ifEmpty { "MM/YY" }, style = MaterialTheme.typography.bodyMedium.copy(color = GoldLight.copy(0.7f)))
                                }
                            }
                        }
                    }

                    LuxuryTextField(
                        value = cardNumber,
                        onValueChange = { if (it.length <= 16) cardNumber = it.filter { c -> c.isDigit() } },
                        label = "Card Number",
                        leadingIcon = Icons.Default.CreditCard,
                        keyboardType = KeyboardType.Number
                    )
                    LuxuryTextField(
                        value = cardName,
                        onValueChange = { cardName = it.uppercase() },
                        label = "Cardholder Name",
                        leadingIcon = Icons.Default.Person
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LuxuryTextField(
                            value = expiry,
                            onValueChange = { if (it.length <= 5) expiry = it },
                            label = "MM/YY",
                            modifier = Modifier.weight(1f)
                        )
                        LuxuryTextField(
                            value = cvv,
                            onValueChange = { if (it.length <= 3) cvv = it.filter { c -> c.isDigit() } },
                            label = "CVV",
                            isPassword = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = selectedMethod == PaymentMethod.BANK_TRANSFER) {
                Card(colors = CardDefaults.cardColors(containerColor = DarkCard), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Bank Transfer Details", style = MaterialTheme.typography.titleLarge)
                        HorizontalDivider(color = DarkBorder)
                        BankRow("Bank Name", "Luxury International Bank")
                        BankRow("Account Name", "Flower Condo Co., Ltd.")
                        BankRow("Account Number", "1234-5678-9012")
                        BankRow("Reference", "BKG-2025-NEW")
                    }
                }
            }

            AnimatedVisibility(visible = selectedMethod == PaymentMethod.WALLET) {
                Card(colors = CardDefaults.cardColors(containerColor = DarkCard), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Wallet Balance", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(8.dp))
                        Text("$2,500.00", style = MaterialTheme.typography.headlineMedium.copy(color = GoldPrimary))
                        Text("Available balance", style = MaterialTheme.typography.bodyMedium, color = TextHint)
                    }
                }
            }

            // Security note
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Success.copy(0.08f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = Success, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("256-bit SSL encrypted · PCI DSS compliant", style = MaterialTheme.typography.bodyMedium, color = Success)
            }

            GoldButton(
                text = if (selectedMethod == PaymentMethod.KHQR) "I Have Paid" else "Pay $${"%.2f".format(amount)}",
                onClick = {
                    scope.launch {
                        isProcessing = true
                        delay(2000)
                        isProcessing = false
                        onPaymentSuccess()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                isLoading = isProcessing
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}
}

@Composable
private fun PaymentMethodOption(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) GoldPrimary.copy(0.15f) else DarkCard)
            .border(
                width = if (selected) 1.dp else 0.5.dp,
                color = if (selected) GoldPrimary else DarkBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) GoldPrimary else TextHint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = if (selected) GoldPrimary else TextSecondary)
    }
}

@Composable
private fun BankRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextHint)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
