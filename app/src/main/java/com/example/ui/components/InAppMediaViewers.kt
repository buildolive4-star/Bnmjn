package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.LectureProgress
import com.example.data.VideoLecture
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCampusColors
import kotlinx.coroutines.delay

/**
 * Integrated In-App YouTube Player using YouTube IFrame JS API inside Android WebView.
 * Supports Play/Pause, Playback Speed, Fullscreen toggle, Resume Watching, Progress Bar,
 * Previous/Next lecture navigation, and Firestore completion syncing.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeLecturePlayerDialog(
    lecture: VideoLecture,
    initialProgress: LectureProgress?,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSaveProgress: (positionSeconds: Long, completed: Boolean, speed: Double) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalCampusColors.current
    val context = LocalContext.current

    var isPlaying by remember(lecture.id) { mutableStateOf(true) }
    var isFullscreen by remember { mutableStateOf(false) }
    var playbackSpeed by remember(lecture.id) { mutableDoubleStateOf(initialProgress?.playbackSpeed ?: 1.0) }
    var positionSec by remember(lecture.id) { mutableLongStateOf(initialProgress?.positionSeconds ?: 0L) }
    var completed by remember(lecture.id) { mutableStateOf(initialProgress?.completed ?: false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val durationSec = lecture.durationSeconds.coerceAtLeast(1L)
    val speedOptions = listOf(0.75, 1.0, 1.25, 1.5, 2.0)

    // Periodic progress persistence while watching
    LaunchedEffect(lecture.id, isPlaying) {
        while (isPlaying) {
            delay(5000L)
            if (positionSec < durationSec) {
                positionSec = (positionSec + 5L).coerceAtMost(durationSec)
            }
            if (positionSec >= (durationSec * 0.90).toLong()) {
                completed = true
            }
        }
    }

    DisposableEffect(lecture.id) {
        onDispose {
            onSaveProgress(positionSec, completed, playbackSpeed)
        }
    }

    val safeVideoId = remember(lecture.youtubeVideoId) {
        lecture.youtubeVideoId.replace(Regex("[^a-zA-Z0-9_\\-]"), "")
    }
    val initialStart = remember(lecture.id) { (initialProgress?.positionSeconds ?: 0L).coerceAtMost(durationSec) }

    val embedHtml = remember(safeVideoId, initialStart) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
          <style>
            html, body { margin:0; padding:0; width:100%; height:100%; background:#040712; overflow:hidden; }
            #player { position:absolute; top:0; left:0; width:100%; height:100%; }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script src="https://www.youtube.com/iframe_api"></script>
          <script>
            var ytPlayer;
            function onYouTubeIframeAPIReady() {
              ytPlayer = new YT.Player('player', {
                videoId: '$safeVideoId',
                playerVars: {
                  autoplay: 1,
                  playsinline: 1,
                  rel: 0,
                  modestbranding: 1,
                  start: $initialStart
                },
                events: {
                  onReady: function(e) {
                    e.target.setPlaybackRate($playbackSpeed);
                  },
                  onStateChange: function(e) {
                    if (window.AndroidBridge) {
                      window.AndroidBridge.onStateChange(e.data);
                    }
                  }
                }
              });
            }
            setInterval(function() {
              if (ytPlayer && ytPlayer.getCurrentTime && window.AndroidBridge) {
                var t = Math.floor(ytPlayer.getCurrentTime() || 0);
                window.AndroidBridge.onTimeUpdate(t);
              }
            }, 2000);
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    Dialog(
        onDismissRequest = {
            onSaveProgress(positionSec, completed, playbackSpeed)
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.deepBackground)
                .safeDrawingPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (!isFullscreen) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${lecture.subjectName} • Ch. ${lecture.chapterNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.neonCyan
                        )
                        Text(
                            text = lecture.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { isFullscreen = !isFullscreen },
                        modifier = Modifier.testTag("video_fullscreen_button")
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = "Toggle fullscreen",
                            tint = colors.neonCyan
                        )
                    }
                    IconButton(
                        onClick = {
                            onSaveProgress(positionSec, completed, playbackSpeed)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("video_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close player",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // YouTube IFrame WebView Player
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isFullscreen) Modifier.weight(1f)
                            else Modifier.aspectRatio(16f / 9f)
                        )
                        .padding(horizontal = if (isFullscreen) 0.dp else 16.dp)
                        .clip(RoundedCornerShape(if (isFullscreen) 0.dp else 20.dp))
                        .background(Color.Black)
                        .border(
                            width = if (isFullscreen) 0.dp else 1.dp,
                            color = colors.neonCyan.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(if (isFullscreen) 0.dp else 20.dp)
                        )
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                setBackgroundColor(android.graphics.Color.BLACK)
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.cacheMode = WebSettings.LOAD_DEFAULT
                                webChromeClient = WebChromeClient()
                                webViewClient = WebViewClient()
                                addJavascriptInterface(
                                    object {
                                        @JavascriptInterface
                                        fun onTimeUpdate(sec: Int) {
                                            if (sec > 0) positionSec = sec.toLong()
                                        }

                                        @JavascriptInterface
                                        fun onStateChange(state: Int) {
                                            // 1 = PLAYING, 2 = PAUSED, 0 = ENDED
                                            if (state == 1) isPlaying = true
                                            if (state == 2) isPlaying = false
                                            if (state == 0) {
                                                isPlaying = false
                                                completed = true
                                            }
                                        }
                                    },
                                    "AndroidBridge"
                                )
                                loadDataWithBaseURL("https://www.youtube.com", embedHtml, "text/html", "UTF-8", null)
                                webViewRef = this
                            }
                        },
                        update = { view ->
                            if (view.tag != safeVideoId) {
                                view.tag = safeVideoId
                                view.loadDataWithBaseURL("https://www.youtube.com", embedHtml, "text/html", "UTF-8", null)
                            }
                        }
                    )
                }

                // Controls Panel
                if (!isFullscreen) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Video Progress Scrubber
                        Glass3DCard(
                            accentColor = colors.electricBlue,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatSeconds(positionSec),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.neonCyan
                                )
                                Text(
                                    text = if (initialStart > 0) "Resumed from ${formatSeconds(initialStart)}" else "In-App YouTube Player",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = lecture.durationLabel.ifBlank { formatSeconds(durationSec) },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Slider(
                                value = (positionSec.toFloat() / durationSec.toFloat()).coerceIn(0f, 1f),
                                onValueChange = { fraction ->
                                    val newSec = (fraction * durationSec).toLong()
                                    positionSec = newSec
                                    webViewRef?.evaluateJavascript("if(ytPlayer && ytPlayer.seekTo){ytPlayer.seekTo($newSec, true);}", null)
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = colors.neonCyan,
                                    activeTrackColor = colors.electricBlue,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                                )
                            )

                            // Transport Controls: Previous, Play/Pause, Next
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        onSaveProgress(positionSec, completed, playbackSpeed)
                                        onPrevious()
                                    },
                                    enabled = hasPrevious,
                                    modifier = Modifier.testTag("video_prev_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SkipPrevious,
                                        contentDescription = "Previous lecture",
                                        tint = if (hasPrevious) MaterialTheme.colorScheme.onSurface else colors.textMuted,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(colors.electricBlue)
                                        .clickable {
                                            isPlaying = !isPlaying
                                            val cmd = if (isPlaying) "playVideo" else "pauseVideo"
                                            webViewRef?.evaluateJavascript("if(ytPlayer && ytPlayer.$cmd){ytPlayer.$cmd();}", null)
                                        }
                                        .testTag("video_play_pause_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause video" else "Play video",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        onSaveProgress(positionSec, completed, playbackSpeed)
                                        onNext()
                                    },
                                    enabled = hasNext,
                                    modifier = Modifier.testTag("video_next_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SkipNext,
                                        contentDescription = "Next lecture",
                                        tint = if (hasNext) MaterialTheme.colorScheme.onSurface else colors.textMuted,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }

                        // Playback Speed Selector
                        Glass3DCard(
                            accentColor = colors.neonViolet,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text(
                                text = "PLAYBACK SPEED",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.neonViolet
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                speedOptions.forEach { spd ->
                                    val active = playbackSpeed == spd
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                playbackSpeed = spd
                                                webViewRef?.evaluateJavascript("if(ytPlayer && ytPlayer.setPlaybackRate){ytPlayer.setPlaybackRate($spd);}", null)
                                                onSaveProgress(positionSec, completed, spd)
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (active) colors.neonViolet.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.06f),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (active) colors.neonViolet else Color.White.copy(alpha = 0.12f)
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${spd}x",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Completion & Metadata Card
                        Glass3DCard(
                            accentColor = if (completed) colors.emerald else colors.neonCyan,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = lecture.chapterTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${lecture.teacherName} • Uploaded ${lecture.uploadedDateLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$safeVideoId"))
                                        runCatching { context.startActivity(intent) }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = "Open in YouTube",
                                        tint = colors.neonCyan
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            NeonGlowButton(
                                text = if (completed) "Completed • Mark Incomplete" else "Mark Lecture Completed",
                                icon = if (completed) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                startColor = if (completed) colors.emerald else colors.electricBlue,
                                endColor = if (completed) colors.neonCyan else colors.neonViolet,
                                onClick = {
                                    completed = !completed
                                    onSaveProgress(positionSec, completed, playbackSpeed)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("video_mark_completed_button")
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Integrated In-App Browser for Google Drive PDFs/Documents and Live Online Examinations.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun IntegratedWebViewerDialog(
    title: String,
    subtitle: String,
    url: String,
    allowDownload: Boolean = false,
    examDurationMinutes: Int? = null,
    onDismiss: () -> Unit
) {
    val colors = LocalCampusColors.current
    val context = LocalContext.current
    var loadProgress by remember { mutableFloatStateOf(0.15f) }
    var remainingSeconds by remember(examDurationMinutes) {
        mutableLongStateOf((examDurationMinutes ?: 0) * 60L)
    }

    if (examDurationMinutes != null && examDurationMinutes > 0) {
        LaunchedEffect(examDurationMinutes) {
            while (remainingSeconds > 0) {
                delay(1000L)
                remainingSeconds--
            }
        }
    }

    // Automatically convert Google Drive /view links to embedded /preview for smooth in-app reading
    val resolvedUrl = remember(url) {
        if (url.contains("drive.google.com/file/d/") && url.contains("/view")) {
            url.replace("/view", "/preview")
        } else {
            url
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.deepBackground)
                .safeDrawingPadding()
        ) {
            // Top Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.navySurface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("web_viewer_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close viewer",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.neonCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (examDurationMinutes != null && examDurationMinutes > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.crimson.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, colors.crimson)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Exam timer",
                                tint = colors.crimson,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = formatSeconds(remainingSeconds),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.crimson
                            )
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                }
                if (allowDownload) {
                    IconButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        },
                        modifier = Modifier.testTag("web_viewer_download_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download permitted file",
                            tint = colors.emerald
                        )
                    }
                }
                IconButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    },
                    modifier = Modifier.testTag("web_viewer_external_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open in external browser",
                        tint = colors.neonCyan
                    )
                }
            }

            if (loadProgress < 1f) {
                LinearProgressIndicator(
                    progress = { loadProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = colors.neonCyan,
                    trackColor = colors.navySurface
                )
            }

            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = (newProgress / 100f).coerceIn(0f, 1f)
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean = false
                        }
                        loadUrl(resolvedUrl)
                    }
                }
            )
        }
    }
}

fun formatSeconds(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hrs = safe / 3600
    val mins = (safe % 3600) / 60
    val secs = safe % 60
    return if (hrs > 0) {
        String.format("%d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}
