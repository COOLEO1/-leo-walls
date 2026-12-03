package com.leowalls.app

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF111310)
private val Panel = Color(0xFF1B1E19)
private val Muted = Color(0xFF9B9F94)
private val Lime = Color(0xFFD2E58A)
private val Paper = Color(0xFFF0F0E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("leo_walls", MODE_PRIVATE)
        setContent {
            var selectedName by remember {
                mutableStateOf(prefs.getString("video_name", "No video selected") ?: "No video selected")
            }
            val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                uri?.let {
                    contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    val name = it.lastPathSegment?.substringAfterLast('/') ?: "Your video"
                    prefs.edit().putString("video_uri", it.toString()).putString("video_name", name).apply()
                    selectedName = name
                }
            }
            LeoWallsScreen(
                selectedName = selectedName,
                onImport = { picker.launch(arrayOf("video/mp4", "video/*")) },
                onApply = {
                    startActivity(Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                        putExtra(
                            WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                            ComponentName(this@MainActivity, VideoWallpaperService::class.java)
                        )
                    })
                }
            )
        }
    }
}

@Composable
private fun LeoWallsScreen(selectedName: String, onImport: () -> Unit, onApply: () -> Unit) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("LEO / WALLS", color = Paper, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.4.sp)
                        Text("MOTION, WITH INTENTION.", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                    Box(
                        modifier = Modifier.size(38.dp).background(Lime, RoundedCornerShape(50)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = Ink)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("Make your screen", color = Paper, fontSize = 31.sp, lineHeight = 35.sp, fontWeight = FontWeight.SemiBold)
                    Text("feel alive.", color = Lime, fontSize = 39.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold)
                    Text("A considered collection of moving images. Your phone, your atmosphere.", color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
                }

                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f).background(
                        Brush.linearGradient(listOf(Color(0xFF30392B), Color(0xFF171D19), Color(0xFF34352A))),
                        RoundedCornerShape(28.dp)
                    ).padding(20.dp)
                ) {
                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                        Text("YOUR CANVAS", color = Lime, fontSize = 9.sp, letterSpacing = 2.3.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(7.dp))
                        Text("Bring a little\nmovement home.", color = Paper, fontSize = 25.sp, lineHeight = 29.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(7.dp))
                        Text("IMPORT A VIDEO TO BEGIN", color = Muted, fontSize = 9.sp, letterSpacing = 1.7.sp)
                    }
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Lime.copy(alpha = .85f), modifier = Modifier.align(Alignment.TopEnd).size(38.dp))
                }

                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Text("YOUR WALLPAPER", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(42.dp).background(Color(0xFF2B3326), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = Lime)
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(selectedName, color = Paper, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                            Text(if (selectedName == "No video selected") "Choose a video from your phone" else "Ready to preview", color = Muted, fontSize = 11.sp)
                        }
                        Icon(Icons.Rounded.ArrowOutward, contentDescription = null, tint = Muted)
                    }
                    Button(
                        onClick = onImport,
                        modifier = Modifier.fillMaxWidth().height(53.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("  Choose a video", fontWeight = FontWeight.Bold, letterSpacing = .2.sp)
                    }
                    Button(
                        onClick = onApply,
                        modifier = Modifier.fillMaxWidth().height(51.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = Paper)
                    ) {
                        Text("Preview & apply live wallpaper", fontWeight = FontWeight.Medium)
                    }
                    Text("LEO WALLS  /  EARLY ACCESS  ·  FREE, ALWAYS", color = Muted, fontSize = 9.sp, letterSpacing = 1.1.sp)
                }
            }
        }
    }
}
