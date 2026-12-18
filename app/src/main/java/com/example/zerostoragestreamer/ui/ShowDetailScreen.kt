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
fun ShowDetailScreen(
    navController: NavController,
    tmdbId: Int,
    seasonNumber: Int?,
    items: List<com.example.zerostoragestreamer.data.model.MediaItem>
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            elevation = 4.dp
        ) {
            Image(
                painter = androidx.compose.ui.loadedImageAsState(
                    model = "https://via.placeholder.com/300x200",
                    placeholder = androidx.compose.ui.ImageBitmap.Companion.emptyBitmap()
                ).value,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentScale = androidx.compose.ui.unit.ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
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
                            .height(60.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${media.seasonNumber?.let { "S$it " } ?: ""}${media.episodeNumber?.let { "E$it" } ?: ""}",
                            style = androidx.compose.material3.TextStyle(
                                fontSize = 16.sp,
                                color = androidx.compose.ui.graphics.Color.White
                            )
                        )
                        Text(
                            text = media.title,
                            style = androidx.compose.material3.TextStyle(
                                fontSize = 18.sp,
                                color = androidx.compose.ui.graphics.Color.White
                            ),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }
    }
}