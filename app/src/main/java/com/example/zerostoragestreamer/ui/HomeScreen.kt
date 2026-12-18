package com.example.zerostoragestreamer.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyArrangement
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Top
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Hero Banner", fontSize = 24.sp, color = androidx.compose.ui.graphics.Color.White)
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = LazyArrangement.spacedBy(8.dp)
        ) {
            items(["Recently Added", "Movies", "TV Shows"]) { title ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    elevation = 4.dp
                ) {
                    Text("$title", fontSize = 18.sp, color = androidx.compose.ui.graphics.Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}