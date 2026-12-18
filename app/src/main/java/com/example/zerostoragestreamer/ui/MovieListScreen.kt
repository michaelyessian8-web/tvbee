package com.example.zerostoragestreamer.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun MovieListScreen(navController: NavController, items: List<com.example.zerostoragestreamer.data.model.MediaItem>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
    ) {
        items(items) { media ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                elevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .padding(8.dp)
                        .height(80.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = androidx.compose.ui.loadedImageAsState(
                            model = media.posterUrl,
                            placeholder = androidx.compose.ui.ImageBitmap.Companion.emptyBitmap()
                        ).value,
                        contentDescription = null,
                        modifier = Modifier
                            .size(100.dp)
                            .aspectRatio(0.75f),
                        contentScale = androidx.compose.ui.unit.ContentScale.Crop
                    )
                    Text(
                        text = media.title,
                        style = androidx.compose.material3.TextStyle(
                            fontSize = 18.sp,
                            color = androidx.compose.ui.graphics.Color.White
                        ),
                        modifier = Modifier
                            .padding(start = 8.dp, top = 4.dp)
                    )
                }
            }
        }
    }
}