package com.victustune.player.ui.screens.nowplaying

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.victustune.player.data.lyrics.LyricsResult
import com.victustune.player.data.lyrics.TimedLyricLine
import com.victustune.player.data.lyrics.findActiveLyricIndex
import com.victustune.player.data.model.PlaybackProgressState
import com.victustune.player.data.model.Song
import com.victustune.player.ui.components.MarqueeText
import com.victustune.player.ui.components.matteSurface
import com.victustune.player.ui.theme.DesignTokens
import com.victustune.player.ui.theme.TextPrimary
import com.victustune.player.ui.theme.TextSecondary
import com.victustune.player.ui.theme.TextTertiary
import com.victustune.player.ui.theme.VictusIcons
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun LyricsOverlay(
    song: Song,
    isPlaying: Boolean,
    lyricsState: LyricsResult,
    progressStateFlow: StateFlow<PlaybackProgressState>,
    accentColor: Color,
    surfaceTint: Color,
    onTogglePlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onRetry: () -> Unit,
    onNudgeOffset: (Long) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    var copiedJustNow by remember { mutableStateOf(false) }

    LaunchedEffect(copiedJustNow) {
        if (copiedJustNow) {
            delay(1600)
            copiedJustNow = false
        }
    }

    val copyableText = remember(lyricsState) {
        when (lyricsState) {
            is LyricsResult.Synced -> lyricsState.lines.joinToString("\n") { it.text }
            is LyricsResult.Plain -> lyricsState.lyrics
            else -> null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.22f))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Mini-Header: Artwork, Track Meta, Play/Pause, Copy, Retry, Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(song.albumArtUri)
                        .size(144, 144)
                        .precision(Precision.INEXACT)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DesignTokens.InteractiveSurface)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    MarqueeText(
                        text = song.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier
                            .size(36.dp)
                            .matteSurface(
                                cornerRadius = 18.dp,
                                surfaceColor = accentColor.copy(alpha = 0.25f),
                                borderColor = accentColor.copy(alpha = 0.5f)
                            )
                    ) {
                        Icon(
                            imageVector = if (isPlaying) VictusIcons.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (!copyableText.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .matteSurface(
                                    cornerRadius = 16.dp,
                                    surfaceColor = if (copiedJustNow) accentColor.copy(alpha = 0.24f) else DesignTokens.ElevatedSurface
                                )
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(copyableText))
                                    copiedJustNow = true
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (copiedJustNow) {
                                    Icon(
                                        imageVector = Icons.Default.Done,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = if (copiedJustNow) "Copied" else "Copy",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (copiedJustNow) Color.White else TextSecondary
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onRetry,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh lyrics",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close lyrics",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = DesignTokens.HairlineBorder, thickness = 0.75.dp)

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (lyricsState) {
                    is LyricsResult.Idle,
                    is LyricsResult.Loading -> {
                        LyricsLoadingShimmer()
                    }
                    is LyricsResult.Unavailable -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Icon(
                                    imageVector = VictusIcons.Lyrics,
                                    contentDescription = null,
                                    tint = TextTertiary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = lyricsState.message,
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodyLarge,
                                    textAlign = TextAlign.Center
                                )
                                Box(
                                    modifier = Modifier
                                        .matteSurface(
                                            cornerRadius = 20.dp,
                                            surfaceColor = accentColor.copy(alpha = 0.22f),
                                            borderColor = accentColor.copy(alpha = 0.55f)
                                        )
                                        .clickable(onClick = onRetry)
                                        .padding(horizontal = 20.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "Retry",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                    is LyricsResult.Plain -> {
                        PlainLyricsBody(
                            lyrics = lyricsState.lyrics,
                            sourceAttribution = lyricsState.sourceAttribution
                        )
                    }
                    is LyricsResult.Synced -> {
                        SyncedLyricsBody(
                            lines = lyricsState.lines,
                            offsetMs = lyricsState.offsetMs,
                            sourceAttribution = lyricsState.sourceAttribution,
                            progressStateFlow = progressStateFlow,
                            accentColor = accentColor,
                            onSeek = onSeek,
                            onNudgeOffset = onNudgeOffset
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncedLyricsBody(
    lines: List<TimedLyricLine>,
    offsetMs: Long,
    sourceAttribution: String?,
    progressStateFlow: StateFlow<PlaybackProgressState>,
    accentColor: Color,
    onSeek: (Long) -> Unit,
    onNudgeOffset: (Long) -> Unit
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val progressState by progressStateFlow.collectAsStateWithLifecycle()

    // Isolated active-line derivation: emits only when active line changes across position ticks
    val activeIndex by remember(lines, offsetMs) {
        derivedStateOf {
            val adjustedPos = progressState.currentPositionMs - offsetMs
            findActiveLyricIndex(lines, adjustedPos)
        }
    }

    var isAutoScrollPaused by remember(lines) { mutableStateOf(false) }
    var isUserScrolling by remember(lines) { mutableStateOf(false) }

    // Detect explicit manual drag gestures cleanly so programmatic scroll doesn't unblur
    LaunchedEffect(listState) {
        listState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) {
                isAutoScrollPaused = true
                isUserScrolling = true
            }
        }
    }

    // Hold readable unblurred state while manually scrolling plus a ~2s grace delay
    LaunchedEffect(listState.isScrollInProgress, isAutoScrollPaused) {
        if (listState.isScrollInProgress && isAutoScrollPaused) {
            isUserScrolling = true
        } else if (isUserScrolling) {
            delay(2000L)
            isUserScrolling = false
        }
    }

    val isScrollUnblurred = isAutoScrollPaused || isUserScrolling

    // Smooth auto-scroll toward upper-center while auto-sync is active
    LaunchedEffect(activeIndex, isAutoScrollPaused) {
        if (!isAutoScrollPaused && lines.isNotEmpty() && activeIndex in lines.indices) {
            listState.animateScrollToItem(
                index = (activeIndex - 2).coerceAtLeast(0),
                scrollOffset = 0
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalFadingEdgeMask(),
                contentPadding = PaddingValues(start = 24.dp, top = 128.dp, end = 24.dp, bottom = 220.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                itemsIndexed(
                    items = lines,
                    key = { index, line -> "${index}_${line.startTimeMs}" },
                    contentType = { _, _ -> "synced_lyric_line" }
                ) { index, line ->
                    val distanceFromActive = abs(index - activeIndex)
                    val isCurrent = distanceFromActive == 0

                    val targetBlurDp = when {
                        isScrollUnblurred -> 0.dp
                        distanceFromActive == 0 -> 0.dp
                        distanceFromActive == 1 -> 2.2.dp
                        else -> 4.2.dp
                    }
                    val targetAlpha = when {
                        distanceFromActive == 0 -> 1.0f
                        isScrollUnblurred -> 0.72f
                        distanceFromActive == 1 -> 0.50f
                        else -> 0.34f
                    }
                    val targetScale = when {
                        distanceFromActive == 0 -> 1.0f
                        isScrollUnblurred -> 0.98f
                        distanceFromActive == 1 -> 0.96f
                        else -> 0.93f
                    }

                    val blurPxState = animateFloatAsState(
                        targetValue = with(density) { targetBlurDp.toPx() },
                        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                        label = "lyricBlurPx"
                    )
                    val alphaState = animateFloatAsState(
                        targetValue = targetAlpha,
                        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                        label = "lyricAlpha"
                    )
                    val scaleState = animateFloatAsState(
                        targetValue = targetScale,
                        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                        label = "lyricScale"
                    )

                    Text(
                        text = line.text,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 27.sp,
                            lineHeight = 35.sp,
                            letterSpacing = (-0.4).sp,
                            fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Bold,
                            shadow = if (isCurrent) {
                                Shadow(
                                    color = Color.White.copy(alpha = 0.28f),
                                    blurRadius = 10f
                                )
                            } else {
                                null
                            }
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                val s = scaleState.value
                                val b = blurPxState.value
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                scaleX = s
                                scaleY = s
                                alpha = alphaState.value
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    renderEffect = if (b > 0.5f) {
                                        BlurEffect(b, b, TileMode.Decal)
                                    } else {
                                        null
                                    }
                                }
                            }
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isAutoScrollPaused = false
                                isUserScrolling = false
                                onSeek((line.startTimeMs + offsetMs).coerceAtLeast(0L))
                            }
                            .padding(vertical = 2.dp)
                    )
                }

                if (!sourceAttribution.isNullOrBlank()) {
                    item(key = "attribution", contentType = "attribution") {
                        Text(
                            text = sourceAttribution,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary,
                            modifier = Modifier.padding(top = 18.dp)
                        )
                    }
                }
            }

            // Floating "Sync" pill when user scrolls manually
            androidx.compose.animation.AnimatedVisibility(
                visible = isAutoScrollPaused,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matteSurface(
                            cornerRadius = 20.dp,
                            surfaceColor = DesignTokens.InteractiveSurface,
                            borderColor = accentColor.copy(alpha = 0.6f)
                        )
                        .clickable {
                            isAutoScrollPaused = false
                            isUserScrolling = false
                            coroutineScope.launch {
                                listState.animateScrollToItem(
                                    index = (activeIndex - 2).coerceAtLeast(0),
                                    scrollOffset = 0
                                )
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = VictusIcons.Sync,
                            contentDescription = "Resume sync",
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Sync",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Compact -0.5s / +0.5s Timing Offset Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .matteSurface(cornerRadius = 20.dp, surfaceColor = DesignTokens.ElevatedSurface)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OffsetChip(label = "-0.5s") {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNudgeOffset(-500L)
                }
                Text(
                    text = formatOffsetLabel(offsetMs),
                    color = if (offsetMs == 0L) TextSecondary else accentColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                OffsetChip(label = "+0.5s") {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNudgeOffset(500L)
                }
            }
        }
    }
}

@Composable
private fun PlainLyricsBody(
    lyrics: String,
    sourceAttribution: String?
) {
    val paragraphs = remember(lyrics) { lyrics.lines() }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .verticalFadingEdgeMask(),
        contentPadding = PaddingValues(start = 24.dp, top = 40.dp, end = 24.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        itemsIndexed(
            items = paragraphs,
            key = { index, _ -> index },
            contentType = { _, _ -> "plain_lyric_line" }
        ) { _, line ->
            if (line.isBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
            } else {
                Text(
                    text = line,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 26.sp,
                        lineHeight = 34.sp,
                        letterSpacing = (-0.4).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (!sourceAttribution.isNullOrBlank()) {
            item(key = "attribution", contentType = "attribution") {
                Text(
                    text = sourceAttribution,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary,
                    modifier = Modifier.padding(top = 20.dp, bottom = 32.dp)
                )
            }
        }
    }
}

private fun Modifier.verticalFadingEdgeMask(): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.10f to Color.Black,
                0.86f to Color.Black,
                1.0f to Color.Transparent
            ),
            blendMode = BlendMode.DstIn
        )
    }

@Composable
private fun LyricsLoadingShimmer() {
    val transition = rememberInfiniteTransition(label = "lyricsShimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lyricsShimmerAlpha"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        listOf(0.75f, 0.92f, 0.64f, 0.85f, 0.58f, 0.88f, 0.70f).forEach { fraction ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(22.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = alpha))
            )
        }
    }
}

@Composable
private fun OffsetChip(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun formatOffsetLabel(offsetMs: Long): String {
    if (offsetMs == 0L) return "Timing 0.0s"
    val sec = offsetMs / 1000.0
    return String.format("Timing %+.1fs", sec)
}
