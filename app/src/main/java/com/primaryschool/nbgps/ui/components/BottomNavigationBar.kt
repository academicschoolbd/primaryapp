package com.primaryschool.nbgps.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.primaryschool.nbgps.ui.navigation.BOTTOM_NAV_ITEMS
import com.primaryschool.nbgps.ui.navigation.BottomNavDestination

@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    onItemSelected: (BottomNavDestination) -> Unit
) {
    val ctx = LocalContext.current
    NavigationBar {
        BOTTOM_NAV_ITEMS.forEach { dest ->
            val labelResId = ctx.resources.getIdentifier(
                dest.labelResName, "string", ctx.packageName
            )
            val label = if (labelResId != 0) ctx.getString(labelResId) else dest.route

            NavigationBarItem(
                selected = currentRoute == dest.route,
                onClick = { onItemSelected(dest) },
                icon = { Icon(dest.icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}
