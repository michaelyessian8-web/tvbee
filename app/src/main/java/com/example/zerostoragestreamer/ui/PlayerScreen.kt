package com.example.zerostoragestreamer.ui

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.rememberAsState
import androidx.navigation.NavController
import com.example.zerostoragestreamer.player.LibVLCPlayer
import com.example.zerostoragestreamer.repository.TorrServerRepository
import kotlinx.coroutines.launch

@Composable
fun PlayerScreen(
    navController: NavController,
    context: Context,
    streamUrl: String,
    hash: String,
    repository: TorrServerRepository,
    onBack: () -> Unit
) {
    val player by remember { mutableStateOf<LibVLCPlayer?>(null) }

    DisposableEffect(Unit) {
        player = LibVLCPlayer(context)
        player?.play(streamUrl)
        onDispose {
            player?.release()
            repository.releaseStream(hash)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Now Playing") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Color.Black)
            ) {
                Text("Video placeholder", color = androidx.compose.ui.graphics.Color.White)
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = { /* pause */ }) {
                    Text("Pause")
                }
                Button(onClick = { /* rewind */ }) {
                    Text("Rewind 10s")
                }
                Button(onClick = { /* ffwd */ }) {
                    Text("Fast-Forward 10s")
                }
            }
        }
    }
}