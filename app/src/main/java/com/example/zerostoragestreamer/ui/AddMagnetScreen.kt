package com.example.zerostoragestreamer.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun AddMagnetScreen(
    navController: NavController,
    viewModel: AddMagnetViewModel,
    onBack: () -> Unit
) {
    var magnetUri by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text("Paste Magnet URI:", fontSize = 18.sp)
        OutlinedTextField(
            value = magnetUri,
            onValueChange = { magnetUri = it },
            label = { Text("Magnet URI") },
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.OutlinedTextFieldColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFF161B26)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                isLoading = true
                errorMessage = ""
                viewModel.parseMagnetAndSearch(magnetUri)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) Text("Parsing...") else Text("Parse Magnet")
        }
        if (errorMessage != "") {
            Text(errorMessage, color = androidx.compose.ui.graphics.Color.Red)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }

    LaunchedEffect(viewModel.magnetResult) {
        viewModel.magnetResult.collect { result ->
            when (result) {
                is Result.Success -> {
                    navController.navigate("home")
                }
                is Result.Failure -> {
                    errorMessage = (result.exceptionOrNull()?.message ?: "Unknown error")
                }
            }
            isLoading = false
        }
    }
}