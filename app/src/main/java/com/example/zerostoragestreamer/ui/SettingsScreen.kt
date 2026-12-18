package com.example.zerostoragestreamer.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    var showBanner by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.isServerAlive) {
        showBanner = !viewModel.isServerAlive.value
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        if (showBanner) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Alignment.End
            ) {
                Button(onClick = { navController.popBackStack() }) {
                    Text("Retry")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Settings placeholder", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = onBack) {
            Text("Back")
        }
    }
}