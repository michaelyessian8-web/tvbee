package com.example.zerostoragestreamer.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.align
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NavigationRail(
    items: List<NavigationItem>,
    selectedItem: NavigationItem?,
    onItemClick: (NavigationItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusedItem by remember { mutableStateOf(items.firstOrNull()) }

    Box(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            items.forEach { item ->
                NavigationItemButton(
                    item = item,
                    isFocused = item == focusedItem,
                    onClick = { focusedItem = item; onItemClick(item) },
                    modifier = Modifier
                        .weight(1f)
                        .focusable(isFocused = item == focusedItem)
                        .padding(4.dp)
                )
            }
        }
    }
}

@Composable
private fun NavigationItemButton(
    item: NavigationItem,
    isFocused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textStyle = if (isFocused) MaterialTheme.typography.titleMedium.copy(color = Color(0xFFE50914)) else MaterialTheme.typography.bodyMedium
    Text(
        text = item.label,
        style = textStyle,
        modifier = modifier
            .clickable(onClick = onClick)
            .background(
                color = if (isFocused) Color(0xFF161B26) else Color.Transparent,
                shape = MaterialTheme.shapes.medium
            )
    )
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null
)