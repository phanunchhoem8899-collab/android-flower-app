package com.example.flower.data.model

// ─── User ───────────────────────────────────────────
import java.util.Locale

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val avatarUrl: String = "",
    val isAdmin: Boolean = false,
    val loyaltyPoints: Int = 0,
    val memberSince: String = "2024"
)

// ─── Room ───────────────────────────────────────────
enum class RoomType { STUDIO, ONE_BED, TWO_BED, PENTHOUSE }
enum class RoomStatus { AVAILABLE, BOOKED, MAINTENANCE }

data class Room(
    val id: String,
    val name: String,
    val type: RoomType,
    val floor: Int,
    val unit: String,
    val pricePerNight: Double,
    val maxGuests: Int,
    val sqm: Int,
    val description: String,
    val amenities: List<String>,
    val imageUrl: String = "",
    val status: RoomStatus = RoomStatus.AVAILABLE,
    val rating: Float = 4.8f,
    val reviewCount: Int = 0
)

// ─── Booking ─────────────────────────────────────────
enum class BookingStatus { PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED }

data class Booking(
    val id: String,
    val userId: String,
    val room: Room,
    val checkIn: String,
    val checkOut: String,
    val guests: Int,
    val totalPrice: Double,
    val status: BookingStatus = BookingStatus.PENDING,
    val specialRequests: String = "",
    val createdAt: String = ""
)

// ─── Payment ─────────────────────────────────────────
enum class PaymentMethod { CREDIT_CARD, BANK_TRANSFER, CRYPTO, WALLET, KHQR }
enum class PaymentStatus { PENDING, PAID, REFUNDED, FAILED }

data class Payment(
    val id: String,
    val bookingId: String,
    val amount: Double,
    val method: PaymentMethod,
    val status: PaymentStatus,
    val transactionId: String = "",
    val paidAt: String = ""
)

// ─── Admin Stats ──────────────────────────────────────
data class HotelStats(
    val totalRooms: Int,
    val occupiedRooms: Int,
    val totalRevenue: Double,
    val monthlyRevenue: Double,
    val totalGuests: Int,
    val pendingBookings: Int,
    val occupancyRate: Float
)

// ─── Sample Data ──────────────────────────────────────
object SampleData {

    private fun generateRooms(): List<Room> {
        val types = RoomType.entries
        val names = listOf(
            "Grand Studio", "Deluxe One Bedroom", "Premium Two Bedroom", "Sky Penthouse", 
            "Garden Studio", "Executive One Bedroom", "Royal Suite", "Ocean View Studio",
            "Family Loft", "Minimalist One Bed", "Presidential Penthouse", "Cozy Corner Studio",
            "Zen Studio", "Modern Loft", "Luxury Suite", "Urban Studio", "Terrace Suite",
            "Boutique One Bed", "Panorama Penthouse", "Sunset Studio"
        )
        
        // 20 Ultra-Stable Verified Luxury Room IDs
        val ids = listOf(
            "1611892440504-42a792e24d32", "1582719478250-c89cae4dc85b", "1540518614846-7eded433c457", "1566665797739-1674de7a421a",
            "1590490359683-658d3d23f972", "1560448204-e02f11c3d0e2", "1598928506311-c55ded91a20c", "1536376073347-da2766c32a27",
            "1522771739844-6a9f6d5f14af", "1618221195710-dd6b41faaea6", "1502672260266-1c1ef2d93688", "1554995207-c18c203602cb",
            "1560185127-6a430584b9c3", "1522701780521-59bd1392688b", "1512918766671-5600111f8c8a", "1512917774080-9991f1c4c750",
            "1512914890251-2f96a9b0bbe2", "1493809842364-78817add7ffb", "1505693314120-0d443867821c", "1578683010236-d716f9759678"
        )

        return names.mapIndexed { index, name ->
            val typeIndex = index % types.size
            val floor = 1 + (index / 4)
            val unit = String.format(Locale.US, "%02d%02d", floor, (index % 10) + 1)
            
            Room(
                id = "R${String.format(Locale.US, "%03d", index + 1)}",
                name = name,
                type = types[typeIndex],
                floor = floor,
                unit = unit,
                pricePerNight = 150.0 + (index * 25.0),
                maxGuests = 2 + (index % 6),
                sqm = 40 + (index * 5),
                description = "Experience the ultimate luxury in our $name. Designed for the most discerning guests, featuring premium amenities and stunning views.",
                amenities = listOf("King Bed", "Smart Home", "Mini Bar", "Designer Bath", "High-speed Wi-Fi"),
                imageUrl = "https://images.unsplash.com/photo-${ids[index % ids.size]}?auto=format&fit=crop&w=400&q=40",
                status = if (index % 7 == 0) RoomStatus.BOOKED else RoomStatus.AVAILABLE,
                rating = 4.5f + (index % 5) * 0.1f,
                reviewCount = 10 + index * 5
            )
        }
    }

    val rooms = generateRooms()

    val currentUser = User(
        id = "U001", name = "Alexandra Chen",
        email = "nunchhoem@gmail.com", phone = "+1 (555) 012-3456",
        isAdmin = false, loyaltyPoints = 2840, memberSince = "2022"
    )

    val adminUser = User(
        id = "A001", name = "Marcus Laurent",
        email = "m.laurent@condohotel.com", phone = "+1 (555) 987-6543",
        isAdmin = true, loyaltyPoints = 0, memberSince = "2019"
    )

    val sampleBookings = listOf(
        Booking(
            id = "B001", userId = "U001", room = rooms[1],
            checkIn = "2025-06-15", checkOut = "2025-06-20",
            guests = 2, totalPrice = 1600.0,
            status = BookingStatus.CONFIRMED, createdAt = "2025-05-20"
        ),
        Booking(
            id = "B002", userId = "U001", room = rooms[0],
            checkIn = "2025-03-10", checkOut = "2025-03-13",
            guests = 1, totalPrice = 540.0,
            status = BookingStatus.CHECKED_OUT, createdAt = "2025-02-28"
        )
    )

    val hotelStats = HotelStats(
        totalRooms = 20, occupiedRooms = 7,
        totalRevenue = 240_500.0, monthlyRevenue = 86_400.0,
        totalGuests = 42, pendingBookings = 4,
        occupancyRate = 0.35f
    )
}
