package com.example.flower.navigation

object Routes {
    // Auth
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Main
    const val HOME = "home"
    const val ROOMS = "rooms"
    const val ROOM_DETAIL = "room_detail/{roomId}"
    const val BOOKING = "booking/{roomId}"
    const val PAYMENT = "payment/{roomId}/{bookingId}"
    const val PAYMENT_SUCCESS = "payment_success"
    const val PROFILE = "profile"
    const val MY_BOOKINGS = "my_bookings"
    const val SERVICES = "services"

    // Admin
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_ROOMS = "admin_rooms"
    const val ADMIN_BOOKINGS = "admin_bookings"

    fun roomDetail(roomId: String) = "room_detail/$roomId"
    fun booking(roomId: String) = "booking/$roomId"
    fun payment(roomId: String, bookingId: String) = "payment/$roomId/$bookingId"
}
