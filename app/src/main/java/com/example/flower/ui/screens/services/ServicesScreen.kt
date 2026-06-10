package com.example.flower.ui.screens.services

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.flower.ui.components.LuxuryTopBar
import com.example.flower.ui.theme.*

data class MenuItem(val name: String, val price: String, val description: String)

data class HotelService(
    val id: String,
    val icon: ImageVector,
    val name: String,
    val description: String,
    val schedule: String,
    val location: String,
    val imageUrl: String,
    val longDescription: String = "",
    val menu: List<MenuItem> = emptyList()
)

val hotelServices = listOf(
    HotelService(
        id = "dining",
        icon = Icons.Default.Restaurant,
        name = "Fine Dining",
        description = "Experience exquisite culinary delights prepared by our world-class chefs.",
        schedule = "Available 24/7",
        location = "Ground Floor",
        imageUrl = "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d1b?auto=format&fit=crop&w=1000&q=80",
        longDescription = "Our Michelin-starred restaurant offers a unique fusion of local flavors and international techniques. Experience our VIP seating with bespoke leather chairs and a curated atmosphere designed for the most discerning palates.",
        menu = listOf(
            MenuItem("Truffle Risotto", "$45", "Italian carnaroli rice, black truffle, 24-month aged parmesan."),
            MenuItem("Wagyu Beef Steak", "$120", "A5 Grade Wagyu, roasted bone marrow, red wine reduction."),
            MenuItem("Lobster Thermidor", "$85", "Fresh Atlantic lobster, cognac cream, gruyère crust."),
            MenuItem("Caviar Selection", "$150", "Beluga caviar served with traditional accompaniments.")
        )
    ),
    HotelService(
        id = "pool",
        icon = Icons.Default.Pool,
        name = "Infinity Pool",
        description = "Relax in our heated infinity pool with stunning panoramic city views.",
        schedule = "6:00 AM – 10:00 PM",
        location = "Level 30",
        imageUrl = "https://images.unsplash.com/photo-1576013551627-0cc20b96c2a7?auto=format&fit=crop&w=1000&q=80",
        longDescription = "Located on the 30th floor, our glass-walled infinity pool offers the city's most breathtaking 360-degree views. As a VIP guest, enjoy exclusive access to our private 'Sky Cabanas' and complimentary poolside refreshments throughout the day.",
        menu = listOf(
            MenuItem("Private Sky Cabana", "FREE", "Luxury shaded lounge area with premium upholstery."),
            MenuItem("Poolside Beverage", "FREE", "Unlimited fresh juices, cocktails, and sparkling water."),
            MenuItem("Towel & Robe Service", "FREE", "Heated Egyptian cotton towels and silk-lined robes."),
            MenuItem("Sunset Yoga", "FREE", "Private session at the pool deck during golden hour.")
        )
    ),
    HotelService(
        id = "spa",
        icon = Icons.Default.Spa,
        name = "Wellness Spa",
        description = "Rejuvenate your mind and body with our signature treatments and massages.",
        schedule = "9:00 AM – 9:00 PM",
        location = "Level 28",
        imageUrl = "https://images.unsplash.com/photo-1540555700478-4be289fbecef?auto=format&fit=crop&w=1000&q=80",
        longDescription = "Escape to a sanctuary of peace on Level 28. Our Wellness Spa offers a holistic approach to relaxation, featuring organic treatments, aromatic steam rooms, and private therapy suites designed for ultimate privacy and comfort.",
        menu = listOf(
            MenuItem("Signature Gold Massage", "FREE", "90-minute full body massage with 24k gold infused oils."),
            MenuItem("Private Therapy Suite", "FREE", "Exclusive access to our largest treatment room with private sauna."),
            MenuItem("Aromatherapy Session", "FREE", "Custom-blended essential oils based on your personal preference."),
            MenuItem("After-Treatment Tea", "FREE", "Hand-picked herbal teas served with artisanal honey.")
        )
    ),
    HotelService(
        id = "fitness",
        icon = Icons.Default.FitnessCenter,
        name = "Fitness Center",
        description = "Stay active with our state-of-the-art equipment and personal training.",
        schedule = "5:00 AM – 11:00 PM",
        location = "Level 29",
        imageUrl = "https://images.unsplash.com/photo-1540497077202-7c8a3999166f?auto=format&fit=crop&w=1000&q=80",
        longDescription = "Train with a view on Level 29. Our Fitness Center is equipped with the latest Technogym technology and features floor-to-ceiling windows overlooking the city. VIP guests have access to private training zones and specialized wellness coaching.",
        menu = listOf(
            MenuItem("Personal Trainer", "FREE", "One-on-one session with our certified master trainers."),
            MenuItem("Private Workout Pod", "FREE", "Reserve a secluded space for your focused training session."),
            MenuItem("Nutrition Consultation", "FREE", "Bespoke meal planning and dietary analysis."),
            MenuItem("Post-Workout Protein Bar", "FREE", "Selection of premium shakes and energy snacks.")
        )
    ),
    HotelService(
        id = "parking",
        icon = Icons.Default.LocalParking,
        name = "Valet Parking",
        description = "Hassle-free parking service for all our esteemed guests.",
        schedule = "Available 24/7",
        location = "Main Entrance",
        imageUrl = "https://images.unsplash.com/photo-1562624316-646700339083?auto=format&fit=crop&w=1000&q=80",
        longDescription = "Our white-glove valet service ensures your arrival and departure are as smooth as possible. We handle your vehicle with the utmost care, providing secure, climate-controlled parking and basic vehicle maintenance for VIP guests.",
        menu = listOf(
            MenuItem("Climate-Controlled Parking", "FREE", "Vehicle stored in a temperature-regulated premium zone."),
            MenuItem("Express Retrieval", "FREE", "Vehicle ready at the entrance within 3 minutes of request."),
            MenuItem("Interior Detailing", "FREE", "Complimentary vacuuming and leather conditioning during your stay."),
            MenuItem("Battery & Tire Check", "FREE", "Full diagnostic check-up before your departure.")
        )
    )
)

@Composable
fun ServicesScreen(onBack: () -> Unit) {
    var selectedService by remember { mutableStateOf<HotelService?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var confirmedService by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                LuxuryTopBar(title = "Hotel Services", onBack = onBack)
            },
            containerColor = DarkBg
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBg)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Enhance your stay with our premium amenities and dedicated services.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    items(hotelServices) { service ->
                        ServiceRowCard(service, onClick = { selectedService = service })
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = selectedService != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            selectedService?.let { service ->
                ServiceDetailView(
                    service = service,
                    onClose = { selectedService = null },
                    onReserve = {
                        confirmedService = service.name
                        showSuccessDialog = true
                        selectedService = null
                    }
                )
            }
        }

        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { showSuccessDialog = false },
                containerColor = DarkSurface,
                titleContentColor = GoldPrimary,
                textContentColor = TextSecondary,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Success)
                        Spacer(Modifier.width(12.dp))
                        Text("VIP Reservation Confirmed")
                    }
                },
                text = {
                    Text("Your reservation for $confirmedService has been confirmed. As a VIP guest, this service is complimentary and has been added to your stay.")
                },
                confirmButton = {
                    TextButton(onClick = { showSuccessDialog = false }) {
                        Text("EXCELLENT", color = GoldPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
fun ServiceRowCard(service: HotelService, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(GoldPrimary.copy(alpha = 0.1f), shape = androidx.compose.foundation.shape.CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(service.icon, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(24.dp))
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(service.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(service.schedule, style = MaterialTheme.typography.bodySmall, color = TextHint)
            }
            
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextHint)
        }
    }
}

@Composable
fun ServiceDetailView(service: HotelService, onClose: () -> Unit, onReserve: () -> Unit) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(scrollState)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
            AsyncImage(
                model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                    .data(service.imageUrl)
                    .crossfade(true)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                    .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                    .build(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, DarkBg.copy(alpha = 0.5f), DarkBg)
                        )
                    )
            )
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .padding(16.dp)
                    .background(Color.Black.copy(0.4f), CircleShape)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = service.name.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = GoldPrimary,
                letterSpacing = 4.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (service.id == "dining") "Exquisite VIP Dining" else service.name,
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            
            Spacer(Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(service.schedule, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.width(24.dp))
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(service.location, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }

            Spacer(Modifier.height(24.dp))
            
            Text(
                text = service.longDescription.ifEmpty { service.description },
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                lineHeight = 24.sp
            )

            if (service.menu.isNotEmpty()) {
                Spacer(Modifier.height(32.dp))
                Text(
                    text = if (service.id == "dining") "SIGNATURE MENU" else "VIP EXCLUSIVE FEATURES",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))
                
                service.menu.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextHint)
                        }
                        Text(item.price, style = MaterialTheme.typography.titleSmall, color = GoldLight)
                    }
                    HorizontalDivider(color = DarkBorder, thickness = 0.5.dp)
                }
            }
            
            Spacer(Modifier.height(40.dp))
            
            Button(
                onClick = onReserve,
                modifier = Modifier.fillMaxWidth().height(56.dp).padding(bottom = 24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("RESERVE NOW (VIP FREE)", color = DarkBg, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }
        }
    }
}
