package com.example.presucompra.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.presucompra.ui.theme.*

enum class BottomTab {
    Home,
    ActiveList,
    Family,
    Settings
}

@Composable
fun AppBottomNavigation(
    currentTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        // 1. Inicio
        NavigationBarItem(
            selected = currentTab == BottomTab.Home,
            onClick = { onTabSelected(BottomTab.Home) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Inicio"
                )
            },
            label = {
                Text(
                    text = "Inicio",
                    fontWeight = if (currentTab == BottomTab.Home) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ForestGreen,
                selectedTextColor = ForestGreen,
                indicatorColor = ActiveNavPill,
                unselectedIconColor = GrayishGreenText,
                unselectedTextColor = GrayishGreenText
            )
        )

        // 2. Mi lista
        NavigationBarItem(
            selected = currentTab == BottomTab.ActiveList,
            onClick = { onTabSelected(BottomTab.ActiveList) },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = "Mi lista"
                )
            },
            label = {
                Text(
                    text = "Mi lista",
                    fontWeight = if (currentTab == BottomTab.ActiveList) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ForestGreen,
                selectedTextColor = ForestGreen,
                indicatorColor = ActiveNavPill,
                unselectedIconColor = GrayishGreenText,
                unselectedTextColor = GrayishGreenText
            )
        )

        // 3. Familia
        NavigationBarItem(
            selected = currentTab == BottomTab.Family,
            onClick = { onTabSelected(BottomTab.Family) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Familia"
                )
            },
            label = {
                Text(
                    text = "Familia",
                    fontWeight = if (currentTab == BottomTab.Family) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ForestGreen,
                selectedTextColor = ForestGreen,
                indicatorColor = ActiveNavPill,
                unselectedIconColor = GrayishGreenText,
                unselectedTextColor = GrayishGreenText
            )
        )

        // 4. Ajustes
        NavigationBarItem(
            selected = currentTab == BottomTab.Settings,
            onClick = { onTabSelected(BottomTab.Settings) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Ajustes"
                )
            },
            label = {
                Text(
                    text = "Ajustes",
                    fontWeight = if (currentTab == BottomTab.Settings) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ForestGreen,
                selectedTextColor = ForestGreen,
                indicatorColor = ActiveNavPill,
                unselectedIconColor = GrayishGreenText,
                unselectedTextColor = GrayishGreenText
            )
        )
    }
}
