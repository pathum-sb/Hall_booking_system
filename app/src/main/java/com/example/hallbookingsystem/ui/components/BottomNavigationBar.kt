package com.example.hallbookingsystem.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.hallbookingsystem.navigation.Screen
import com.example.hallbookingsystem.model.UserRole

private data class NavItem(val route: String, val label: String, val glyph: String)

@Composable fun BottomNavigationBar(currentRoute: String?, role: UserRole, onNavigate: (String) -> Unit) {
    val items = buildList {
        add(
        NavItem(Screen.DASHBOARD, "Dashboard", "⌂"),
        )
        add(NavItem(Screen.SCHEDULES, "Schedules", "▤"))
        if (role == UserRole.LECTURER) add(NavItem(Screen.BOOK_HALL, "Book Hall", "+"))
        add(
        NavItem(Screen.SETTINGS, "Settings", "⚙"),
        )
    }
    NavigationBar(containerColor = Color(0xFF1E1E1E), contentColor = Color.White) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) onNavigate(item.route) },
                icon = { Text(item.glyph, color = if (selected) Color(0xFF00878A) else Color(0xFFBDBDBD)) },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF00878A), selectedTextColor = Color.White,
                    unselectedIconColor = Color(0xFFBDBDBD), unselectedTextColor = Color(0xFFBDBDBD),
                    indicatorColor = Color(0xFF00878A).copy(alpha = .18f),
                ),
            )
        }
    }
}
