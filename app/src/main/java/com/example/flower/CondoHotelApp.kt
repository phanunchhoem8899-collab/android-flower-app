package com.example.flower

import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.flower.data.model.*
import com.example.flower.navigation.Routes
import com.example.flower.ui.screens.auth.LoginScreen
import com.example.flower.ui.screens.auth.RegisterScreen
import com.example.flower.ui.screens.auth.SplashScreen
import com.example.flower.ui.screens.booking.BookingScreen
import com.example.flower.ui.screens.booking.MyBookingsScreen
import com.example.flower.ui.screens.home.HomeScreen
import com.example.flower.ui.screens.payment.InvoiceScreen
import com.example.flower.ui.screens.payment.PaymentScreen
import com.example.flower.ui.screens.profile.ProfileScreen
import com.example.flower.ui.screens.rooms.RoomDetailScreen
import com.example.flower.ui.screens.rooms.RoomsScreen
import com.example.flower.ui.screens.services.ServicesScreen
import com.example.flower.ui.theme.CondoHotelTheme

@Composable
fun CondoHotelApp() {
    val navController = rememberNavController()
    var currentUser by remember { mutableStateOf(SampleData.currentUser) }
    val bookings = remember { mutableStateListOf<Booking>().apply { addAll(SampleData.sampleBookings) } }

    CondoHotelTheme {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
        ) {
            composable(Routes.SPLASH) {
                SplashScreen {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoginSuccess = { isAdmin ->
                        currentUser = if (isAdmin) SampleData.adminUser else SampleData.currentUser
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Routes.REGISTER)
                    }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.REGISTER) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate(Routes.LOGIN)
                    }
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    user = currentUser,
                    onNavigateToRooms = { navController.navigate(Routes.ROOMS) },
                    onNavigateToBookings = { navController.navigate(Routes.MY_BOOKINGS) },
                    onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                    onNavigateToServices = { navController.navigate(Routes.SERVICES) },
                    onRoomClick = { roomId -> navController.navigate(Routes.roomDetail(roomId)) }
                )
            }

            composable(Routes.SERVICES) {
                ServicesScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ROOMS) {
                RoomsScreen(
                    onRoomClick = { roomId -> navController.navigate(Routes.roomDetail(roomId)) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.ROOM_DETAIL,
                arguments = listOf(navArgument("roomId") { type = NavType.StringType })
            ) { backStackEntry ->
                val roomId = backStackEntry.arguments?.getString("roomId")
                val room = SampleData.rooms.find { it.id == roomId }
                if (room != null) {
                    RoomDetailScreen(
                        room = room,
                        onBookNow = { navController.navigate(Routes.booking(room.id)) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = Routes.BOOKING,
                arguments = listOf(navArgument("roomId") { type = NavType.StringType })
            ) { backStackEntry ->
                val roomId = backStackEntry.arguments?.getString("roomId")
                val room = SampleData.rooms.find { it.id == roomId }
                if (room != null) {
                    BookingScreen(
                        room = room,
                        onProceedToPayment = { id -> navController.navigate(Routes.payment(id, "B_NEW")) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = Routes.PAYMENT,
                arguments = listOf(
                    navArgument("roomId") { type = NavType.StringType },
                    navArgument("bookingId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val roomId = backStackEntry.arguments?.getString("roomId")
                val room = SampleData.rooms.find { it.id == roomId }
                
                PaymentScreen(
                    amount = (room?.pricePerNight ?: 0.0) * 1.12 * 5,
                    roomName = room?.name ?: "Unknown Room",
                    onPaymentSuccess = {
                        if (room != null) {
                            val newBooking = Booking(
                                id = "B-${System.currentTimeMillis()}",
                                userId = currentUser.id,
                                room = room,
                                checkIn = "2025-06-15",
                                checkOut = "2025-06-20",
                                guests = 2,
                                totalPrice = room.pricePerNight * 5,
                                status = BookingStatus.CONFIRMED,
                                createdAt = "2024-05-30"
                            )
                            bookings.add(0, newBooking)
                        }

                        navController.navigate(Routes.PAYMENT_SUCCESS) {
                            popUpTo(Routes.HOME) { inclusive = false }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PAYMENT_SUCCESS) {
                val latestBooking = bookings.firstOrNull()
                if (latestBooking != null) {
                    InvoiceScreen(
                        user = currentUser,
                        booking = latestBooking,
                        onDone = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(Routes.MY_BOOKINGS) {
                MyBookingsScreen(
                    bookings = bookings,
                    onBack = { navController.popBackStack() },
                    onDeleteBooking = { booking ->
                        bookings.remove(booking)
                    }
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    user = currentUser,
                    onBack = { navController.popBackStack() },
                    onLogout = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
