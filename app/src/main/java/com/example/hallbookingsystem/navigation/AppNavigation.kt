package com.example.hallbookingsystem.navigation

import android.net.Uri
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.*
import com.example.hallbookingsystem.HallReservationApp
import com.example.hallbookingsystem.ui.components.LoadingIndicator
import com.example.hallbookingsystem.ui.components.BottomNavigationBar
import com.example.hallbookingsystem.ui.screens.*
import com.example.hallbookingsystem.viewmodel.AppViewModelFactory
import com.example.hallbookingsystem.viewmodel.AuthViewModel
import com.example.hallbookingsystem.viewmodel.ScheduleViewModel
import com.example.hallbookingsystem.viewmodel.BookingViewModel
import com.example.hallbookingsystem.model.UserRole

@Composable fun AppNavigation() {
    val context = LocalContext.current.applicationContext as HallReservationApp
    val auth: AuthViewModel = viewModel(factory = AppViewModelFactory(context.container))
    val state by auth.uiState.collectAsStateWithLifecycle()
    val scheduleViewModel: ScheduleViewModel = viewModel(factory = AppViewModelFactory(context.container))
    val scheduleState by scheduleViewModel.uiState.collectAsStateWithLifecycle()
    val bookingViewModel: BookingViewModel = viewModel(factory = AppViewModelFactory(context.container))
    val bookingState by bookingViewModel.uiState.collectAsStateWithLifecycle()
    if (state.isInitializing) { LoadingIndicator(); return }
    val nav = rememberNavController()
    val start = if (state.currentUser != null) Screen.DASHBOARD else Screen.WELCOME
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    LaunchedEffect(state.currentUser) {
        val route = nav.currentDestination?.route
        if (state.currentUser == null && (route in setOf(Screen.DASHBOARD, Screen.SCHEDULES, Screen.CALENDAR, Screen.SETTINGS, Screen.RESERVATION, Screen.BOOK_HALL, Screen.HALL_CALENDAR, Screen.BOOKING_FORM) || route?.startsWith("hall_calendar/") == true || route?.startsWith("booking_form/") == true)) {
            nav.navigate(Screen.WELCOME) { popUpTo(nav.graph.findStartDestination().id) { inclusive = true }; launchSingleTop = true }
        } else if (state.currentUser?.role != UserRole.LECTURER && (route == Screen.BOOK_HALL || route?.startsWith("hall_calendar/") == true || route?.startsWith("booking_form/") == true)) {
            nav.navigate(Screen.DASHBOARD) { popUpTo(Screen.DASHBOARD) { inclusive = false }; launchSingleTop = true }
        } else if (state.currentUser != null && nav.currentDestination?.route in setOf(Screen.WELCOME, Screen.LOGIN, Screen.REGISTER)) {
            nav.navigate(Screen.DASHBOARD) { popUpTo(nav.graph.findStartDestination().id) { inclusive = true }; launchSingleTop = true }
        }
    }
    LaunchedEffect(state.registrationSuccess) { if (state.registrationSuccess) { auth.consumeRegistrationSuccess(); nav.navigate(Screen.LOGIN) { popUpTo(Screen.REGISTER) { inclusive = true }; launchSingleTop = true } } }
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            val user = state.currentUser
            if (user != null && currentRoute in setOf(Screen.DASHBOARD, Screen.SCHEDULES, Screen.BOOK_HALL, Screen.SETTINGS) && (currentRoute != Screen.BOOK_HALL || user.role == UserRole.LECTURER)) {
                BottomNavigationBar(currentRoute, user.role) { route ->
                    nav.navigate(route) {
                        popUpTo(Screen.DASHBOARD) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        },
    ) { innerPadding ->
    NavHost(navController = nav, startDestination = start, modifier = androidx.compose.ui.Modifier.padding(innerPadding)) {
        composable(Screen.WELCOME) { WelcomeScreen({ nav.navigate(Screen.LOGIN) }, { nav.navigate(Screen.REGISTER) }) }
        composable(Screen.LOGIN) { LoginScreen(state, auth::login, auth::clearError, { nav.navigate(Screen.REGISTER) }) }
        composable(Screen.REGISTER) { RegisterScreen(state, auth::register, auth::clearError, { nav.navigate(Screen.LOGIN) }) }
        composable(Screen.DASHBOARD) {
            val user = state.currentUser
            if (user == null) LaunchedEffect(Unit) { nav.navigate(Screen.WELCOME) { popUpTo(0) } }
            else DashboardScreen(scheduleState, user.id, scheduleViewModel::loadDashboard, scheduleViewModel::selectDashboardCourse,
                { id -> nav.navigate("reservation/$id") })
        }
        composable(Screen.SCHEDULES) {
            val user = state.currentUser
            if (user == null) LaunchedEffect(Unit) { nav.navigate(Screen.WELCOME) { popUpTo(0) } }
            else ScheduleScreen(scheduleState, user.id, scheduleViewModel::loadAllSchedules, scheduleViewModel::selectAllSchedulesCourse,
                { id -> nav.navigate("reservation/$id") })
        }
        composable(Screen.SETTINGS) {
            val user = state.currentUser
            if (user == null) LaunchedEffect(Unit) { nav.navigate(Screen.WELCOME) { popUpTo(0) } }
            else SettingsScreen(user) {
                auth.logout()
                nav.navigate(Screen.WELCOME) { popUpTo(0) { inclusive = true }; launchSingleTop = true }
            }
        }
        composable(Screen.BOOK_HALL) {
            val user = state.currentUser
            if (user == null) LaunchedEffect(Unit) { nav.navigate(Screen.WELCOME) { popUpTo(0) { inclusive = true } } }
            else if (user.role != UserRole.LECTURER) LaunchedEffect(Unit) { nav.navigate(Screen.DASHBOARD) { popUpTo(Screen.DASHBOARD) { inclusive = false }; launchSingleTop = true } }
            else BookHallScreen(
                state = bookingState,
                onLoadHalls = bookingViewModel::loadHalls,
                onSearch = bookingViewModel::searchAvailableHalls,
                onBrowseHall = { id -> nav.navigate("hall_calendar/$id") },
                onSearchHall = { id, date, start, end -> nav.navigate("booking_form/$id/${Uri.encode(date)}/${Uri.encode(start)}/${Uri.encode(end)}") },
            )
        }
        composable(Screen.HALL_CALENDAR, arguments = listOf(navArgument("hallId") { type = NavType.LongType })) { entry ->
            val user = state.currentUser
            if (user == null) LaunchedEffect(Unit) { nav.navigate(Screen.WELCOME) { popUpTo(0) { inclusive = true } } }
            else if (user.role != UserRole.LECTURER) LaunchedEffect(Unit) { nav.navigate(Screen.DASHBOARD) { popUpTo(Screen.DASHBOARD) { inclusive = false }; launchSingleTop = true } }
            else {
                val hallId = entry.arguments?.getLong("hallId") ?: 0L
                HallCalendarScreen(hallId, bookingState, { nav.popBackStack() }, bookingViewModel::loadHallCalendar, bookingViewModel::changeCalendarMonth, bookingViewModel::selectCalendarDate,
                    { id, date, start, end -> nav.navigate("booking_form/$id/${Uri.encode(date)}/${Uri.encode(start)}/${Uri.encode(end)}") })
            }
        }
        composable(Screen.BOOKING_FORM, arguments = listOf(
            navArgument("hallId") { type = NavType.LongType }, navArgument("date") { type = NavType.StringType },
            navArgument("startTime") { type = NavType.StringType }, navArgument("endTime") { type = NavType.StringType },
        )) { entry ->
            val user = state.currentUser
            if (user == null) LaunchedEffect(Unit) { nav.navigate(Screen.WELCOME) { popUpTo(0) { inclusive = true } } }
            else if (user.role != UserRole.LECTURER) LaunchedEffect(Unit) { nav.navigate(Screen.DASHBOARD) { popUpTo(Screen.DASHBOARD) { inclusive = false }; launchSingleTop = true } }
            else {
                val hallId = entry.arguments?.getLong("hallId") ?: 0L
                val date = entry.arguments?.getString("date").orEmpty()
                val start = entry.arguments?.getString("startTime").orEmpty()
                val end = entry.arguments?.getString("endTime").orEmpty()
                BookingFormScreen(hallId, date, start, end, user, bookingState, { nav.popBackStack() }, bookingViewModel::loadHalls, bookingViewModel::submitBooking, bookingViewModel::clearError) { scheduleId ->
                    bookingViewModel.consumeBookingSuccess()
                    scheduleViewModel.refreshSchedules()
                    nav.navigate("reservation/$scheduleId") { popUpTo(Screen.BOOK_HALL) { inclusive = true }; launchSingleTop = true }
                }
            }
        }
        // Calendar remains outside this phase and is not exposed as a destination or tab.
        composable(Screen.RESERVATION, arguments = listOf(navArgument("scheduleId") { type = NavType.LongType })) { entry ->
            if (state.currentUser == null) LaunchedEffect(Unit) { nav.navigate(Screen.WELCOME) { popUpTo(0) { inclusive = true } } }
            else {
                val scheduleId = entry.arguments?.getLong("scheduleId") ?: 0L
                LaunchedEffect(scheduleId) { scheduleViewModel.loadScheduleDetails(scheduleId) }
                ReservationDetailsScreen(
                    state = scheduleState, currentUser = state.currentUser, bookingState = bookingState,
                    onBack = { nav.popBackStack() }, onCancelBooking = bookingViewModel::cancelBooking,
                    onConsumeCancelSuccess = bookingViewModel::consumeCancelSuccess,
                    onReloadSchedule = scheduleViewModel::loadScheduleDetails,
                    onRefreshSchedules = scheduleViewModel::refreshSchedules,
                )
            }
        }
    }
    }
}
