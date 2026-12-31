package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.AppStrings
import com.example.data.CommentEntity
import com.example.data.Formatters
import com.example.data.ReactionType
import com.example.data.VideoWithDetails
import com.example.ui.components.ChannelAvatar
import com.example.ui.components.ThumbnailImage
import com.example.ui.components.shareVideo
import com.example.ui.theme.SirajulRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortsScreen(
    shorts: List<VideoWithDetails>,
    initialVideoId: Long?,
    activeComments: List<CommentEntity>,
    userName: String,
    strings: AppStrings,
    onRequestComments: (Long?) -> Unit,
    onLikeClick: (Long) -> Unit,
    onDislikeClick: (Long) -> Unit,
    onSubscribeClick: (String) -> Unit,
    onAddComment: (Long, String) -> Unit,
    onToggleCommentLike: (CommentEntity) -> Unit,
    onUploadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    if (shorts.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.emptySearch,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }
        return
    }

    val initialIndex = remember(initialVideoId, shorts) {
        if (initialVideoId == null) 0
        else shorts.indexOfFirst { it.video.id == initialVideoId }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { shorts.size })
    var commentSheetVideo by remember { mutableStateOf<VideoWithDetails?>(null) }
    var commentDraft by remember { mutableStateOf("") }

    LaunchedEffect(commentSheetVideo?.video?.id) {
        onRequestComments(commentSheetVideo?.video?.id)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("shorts_pager")
        ) { page ->
            val item = shorts[page]
            val isCurrentPage = pagerState.currentPage == page
            var isPlaying by remember(page) { mutableStateOf(true) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { isPlaying = !isPlaying }
            ) {
                if (!item.video.videoUri.isNullOrBlank()) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoURI(Uri.parse(item.video.videoUri))
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    if (isCurrentPage && isPlaying) start()
                                }
                            }
                        },
                        update = { view ->
                            if (isCurrentPage && isPlaying && !view.isPlaying) view.start()
                            else if ((!isCurrentPage || !isPlaying) && view.isPlaying) view.pause()
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val infiniteTransition = rememberInfiniteTransition(label = "short_motion_$page")
                    val scale by infiniteTransition.animateFloat(
                        initialValue = 1.02f,
                        targetValue = if (isCurrentPage && isPlaying) 1.12f else 1.02f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(9000, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "short_scale_$page"
                    )
                    ThumbnailImage(
                        thumbnailKey = item.video.thumbnailKey,
                        thumbnailUri = item.video.thumbnailUri,
                        contentDescription = item.video.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                    )
                }

                // Cinematic gradient scrims
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                // Pause indicator
                if (!isPlaying) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.White,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }

                // Right-side floating action rail: Like, Dislike, Comment, Share
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ShortActionButton(
                        icon = if (item.reaction == ReactionType.LIKE) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        label = Formatters.formatCount(item.displayLikes, strings.isBengali),
                        tint = if (item.reaction == ReactionType.LIKE) SirajulRed else Color.White,
                        onClick = { onLikeClick(item.video.id) },
                        modifier = Modifier.testTag("short_like_${item.video.id}")
                    )
                    ShortActionButton(
                        icon = if (item.reaction == ReactionType.DISLIKE) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
                        label = strings.dislike,
                        tint = if (item.reaction == ReactionType.DISLIKE) SirajulRed else Color.White,
                        onClick = { onDislikeClick(item.video.id) }
                    )
                    ShortActionButton(
                        icon = Icons.AutoMirrored.Filled.Comment,
                        label = Formatters.formatCount(item.commentCount.toLong(), strings.isBengali),
                        tint = Color.White,
                        onClick = { commentSheetVideo = item },
                        modifier = Modifier.testTag("short_comment_${item.video.id}")
                    )
                    ShortActionButton(
                        icon = Icons.Filled.Share,
                        label = strings.share,
                        tint = Color.White,
                        onClick = { shareVideo(context, item) },
                        modifier = Modifier.testTag("short_share_${item.video.id}")
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = "Audio",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Bottom-left metadata & Subscribe button
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(0.78f)
                        .padding(start = 16.dp, bottom = 24.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChannelAvatar(
                            initial = item.channel.avatarInitial,
                            colorHex = item.channel.avatarColorHex,
                            size = 36.dp,
                            borderColor = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.channel.handle,
                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            color = if (item.channel.isSubscribed) Color.White.copy(alpha = 0.24f) else SirajulRed,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .height(34.dp)
                                .clickable { onSubscribeClick(item.channel.id) }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (item.channel.isSubscribed) strings.subscribed else strings.subscribe,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = item.video.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            lineHeight = 22.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${item.channel.name} • আসল অডিও",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Floating Shorts top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = strings.shortsHeader,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            IconButton(
                onClick = onUploadClick,
                modifier = Modifier.testTag("shorts_upload_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.AddCircleOutline,
                    contentDescription = strings.navUpload,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }

    commentSheetVideo?.let { sheetVideo ->
        ModalBottomSheet(
            onDismissRequest = { commentSheetVideo = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.comments} (${Formatters.formatCount(activeComments.size.toLong(), strings.isBengali)})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    if (activeComments.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.noCommentsYet,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(activeComments, key = { it.id }) { comment ->
                            CommentItemRow(
                                comment = comment,
                                strings = strings,
                                onLikeClick = { onToggleCommentLike(comment) }
                            )
                        }
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChannelAvatar(
                        initial = userName.firstOrNull()?.toString() ?: "সি",
                        colorHex = 0xFFFF0033,
                        size = 34.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (commentDraft.isEmpty()) {
                                Text(
                                    text = strings.writeCommentHint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BasicTextField(
                                value = commentDraft,
                                onValueChange = { commentDraft = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(SirajulRed),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            if (commentDraft.isNotBlank()) {
                                onAddComment(sheetVideo.video.id, commentDraft)
                                commentDraft = ""
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = strings.send,
                            tint = if (commentDraft.isNotBlank()) SirajulRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.36f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            fontSize = 11.sp
        )
    }
}
