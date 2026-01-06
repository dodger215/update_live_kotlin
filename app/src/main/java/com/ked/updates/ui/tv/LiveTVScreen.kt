package com.ked.updates.ui.tv

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.PlayerView
import com.google.common.util.concurrent.MoreExecutors
import com.ked.updates.data.media.PlaybackService

@OptIn(UnstableApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LiveTVScreen(viewModel: LiveTVViewModel) {
    val liveTVData by viewModel.liveTVData.collectAsState()
    val context = LocalContext.current
    
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }

    LaunchedEffect(liveTVData) {
        liveTVData?.video_url?.let { url ->
            val mediaItem = MediaItem.fromUri(url)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Live TV", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (liveTVData != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                layoutParams = FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = liveTVData?.title ?: "3News Live",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = { 
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(liveTVData?.video_url))
                        context.startActivity(intent)
                    }) {
                        Text("Watch Video")
                    }
                    OutlinedButton(onClick = { 
                        try {
                            val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
                            val controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
                            controllerFuture.addListener({
                                val controller = controllerFuture.get()
                                val mediaItem = MediaItem.fromUri(liveTVData!!.video_url)
                                controller.setMediaItem(mediaItem)
                                controller.prepare()
                                controller.play()
                                Toast.makeText(context, "Playing audio in background...", Toast.LENGTH_SHORT).show()
                            }, MoreExecutors.directExecutor())
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error starting background audio", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Text("Audio Only")
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
