package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppStrings
import com.example.data.Formatters
import com.example.data.NotificationEntity
import com.example.data.VideoWithDetails
import com.example.ui.AppTab
import com.example.ui.theme.SirajulRed
import com.example.ui.theme.VerifiedBlue

fun shareVideo(context: Context, item: VideoWithDetails) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, item.video.title)
        putExtra(
            Intent.EXTRA_TEXT,
            "${item.video.title}\nচ্যানেল: ${item.channel.name}\n— Sirajul YouTube"
        )
    }
    context.startActivity(Intent.createChooser(shareIntent, "শেয়ার করুন"))
}

fun resolveThumbnailDrawable(thumbnailKey: String): Int = when (thumbnailKey) {
    "music" -> R.drawable.img_thumb_music
    "freefire" -> R.drawable.img_thumb_freefire
    "comedy" -> R.drawable.img_thumb_comedy
    "news" -> R.drawable.img_thumb_news
    else -> R.drawable.img_thumb_music
}

@Composable
fun ThumbnailImage(
    thumbnailKey: String,
    thumbnailUri: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val fallbackRes = resolveThumbnailDrawable(thumbnailKey)
    val previewPainter = if (LocalInspectionMode.current) painterResource(fallbackRes) else null
    val model: Any = if (!thumbnailUri.isNullOrBlank()) Uri.parse(thumbnailUri) else fallbackRes

    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = painterResource(fallbackRes),
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun SirajulLogoBadge(
    size: Dp = 34.dp,
    contentDescription: String = "Sirajul YouTube logo",
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ic_sirajul_badge)
    } else null
    AsyncImage(
        model = R.drawable.ic_sirajul_badge,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = painterResource(R.drawable.ic_sirajul_badge),
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun SirajulFullLogo(
    size: Dp = 240.dp,
    contentDescription: String = "Sirajul YouTube",
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sirajul_logo_full)
    } else null
    AsyncImage(
        model = R.drawable.img_sirajul_logo_full,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = painterResource(R.drawable.img_sirajul_logo_full),
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(24.dp))
    )
}

@Composable
fun SirajulBrandLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SirajulLogoBadge(
            size = if (compact) 28.dp else 34.dp,
            contentDescription = "Sirajul YouTube logo"
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Sirajul",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = "YouTube",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            ),
            color = SirajulRed
        )
    }
}

@Composable
fun ChannelAvatar(
    initial: String,
    colorHex: Long,
    size: Dp = 38.dp,
    modifier: Modifier = Modifier,
    borderColor: Color? = null
) {
    val bgColor = Color(colorHex)
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (borderColor != null) Modifier.border(2.dp, borderColor, CircleShape)
                else Modifier
            )
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(bgColor, bgColor.copy(alpha = 0.78f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial.take(2),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.36f).sp
        )
    }
}

@Composable
fun VideoFeedCard(
    item: VideoWithDetails,
    strings: AppStrings,
    onVideoClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onVideoClick)
            .padding(bottom = 16.dp)
            .testTag("video_card_${item.video.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            ThumbnailImage(
                thumbnailKey = item.video.thumbnailKey,
                thumbnailUri = item.video.thumbnailUri,
                contentDescription = item.video.title,
                modifier = Modifier.fillMaxSize()
            )
            if (item.video.isShort) {
                Surface(
                    color = SirajulRed,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = strings.shortsHeader,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (item.isDownloaded) {
                Surface(
                    color = Color.Black.copy(alpha = 0.76f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DownloadDone,
                            contentDescription = strings.downloaded,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.downloaded,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
            Surface(
                color = Color.Black.copy(alpha = 0.82f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Text(
                    text = with(Formatters) { item.video.durationText.toBengaliDigits(strings.isBengali) },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ChannelAvatar(
                initial = item.channel.avatarInitial,
                colorHex = item.channel.avatarColorHex,
                size = 38.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.video.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.channel.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.channel.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Verified",
                            tint = VerifiedBlue,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = " • ${Formatters.formatCount(item.video.viewsCount, strings.isBengali)} ${strings.viewsSuffix} • ${item.video.publishedText}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onMoreClick,
                modifier = Modifier.testTag("video_more_${item.video.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "More options",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun CompactVideoRow(
    item: VideoWithDetails,
    strings: AppStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .width(156.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            ThumbnailImage(
                thumbnailKey = item.video.thumbnailKey,
                thumbnailUri = item.video.thumbnailUri,
                contentDescription = item.video.title,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = Color.Black.copy(alpha = 0.8f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            ) {
                Text(
                    text = with(Formatters) { item.video.durationText.toBengaliDigits(strings.isBengali) },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.video.title,
                style = MaterialTheme.typography.titleSmall.copy(lineHeight = 19.sp),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.channel.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${Formatters.formatCount(item.video.viewsCount, strings.isBengali)} ${strings.viewsSuffix} • ${item.video.publishedText}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SirajulBottomBar(
    currentTab: AppTab,
    strings: AppStrings,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkOverlay = currentTab == AppTab.SHORTS
    val containerColor = if (isDarkOverlay) Color(0xFF0A0A0A) else MaterialTheme.colorScheme.surface
    val activeColor = if (isDarkOverlay) Color.White else SirajulRed
    val inactiveColor = if (isDarkOverlay) Color(0xFFB5B5B5) else MaterialTheme.colorScheme.onSurfaceVariant
    val dividerColor = if (isDarkOverlay) Color(0xFF222222) else MaterialTheme.colorScheme.outline

    Surface(
        color = containerColor,
        tonalElevation = if (isDarkOverlay) 0.dp else 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            HorizontalDivider(thickness = 0.5.dp, color = dividerColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                BottomNavItem(
                    label = strings.navHome,
                    selected = currentTab == AppTab.HOME,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = strings.navHome,
                            tint = if (currentTab == AppTab.HOME) activeColor else inactiveColor,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    onClick = { onTabSelected(AppTab.HOME) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_home")
                )

                BottomNavItem(
                    label = strings.navShorts,
                    selected = currentTab == AppTab.SHORTS,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.SHORTS) Icons.Rounded.Whatshot else Icons.Outlined.SlowMotionVideo,
                            contentDescription = strings.navShorts,
                            tint = if (currentTab == AppTab.SHORTS) activeColor else inactiveColor,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    onClick = { onTabSelected(AppTab.SHORTS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_shorts")
                )

                // Prominent center Plus Upload button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clickable { onTabSelected(AppTab.UPLOAD) }
                        .testTag("nav_upload"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (currentTab == AppTab.UPLOAD) SirajulRed
                                else if (isDarkOverlay) Color.White.copy(alpha = 0.16f)
                                else SirajulRed
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = strings.navUpload,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                BottomNavItem(
                    label = strings.navSubscriptions,
                    selected = currentTab == AppTab.SUBSCRIPTIONS,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.SUBSCRIPTIONS) Icons.Filled.Subscriptions else Icons.Outlined.Subscriptions,
                            contentDescription = strings.navSubscriptions,
                            tint = if (currentTab == AppTab.SUBSCRIPTIONS) activeColor else inactiveColor,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    onClick = { onTabSelected(AppTab.SUBSCRIPTIONS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_subscriptions")
                )

                BottomNavItem(
                    label = strings.navProfile,
                    selected = currentTab == AppTab.PROFILE,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = strings.navProfile,
                            tint = if (currentTab == AppTab.PROFILE) activeColor else inactiveColor,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    onClick = { onTabSelected(AppTab.PROFILE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_profile")
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(56.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon()
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.sp
            ),
            color = if (selected) activeColor else inactiveColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<NotificationEntity>,
    strings: AppStrings,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.notificationsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (notifications.any { !it.isRead }) {
                    TextButton(onClick = onMarkAllRead) {
                        Text(strings.markAllRead, color = SirajulRed)
                    }
                }
            }
            HorizontalDivider()
            if (notifications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.noNotifications,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn {
                    items(notifications, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (!item.isRead) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    item.videoId?.let(onNotificationClick)
                                }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SirajulRed.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = null,
                                    tint = SirajulRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (!item.isRead) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${item.channelName} • ${item.timeText}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoOptionsSheet(
    item: VideoWithDetails,
    strings: AppStrings,
    onPlay: () -> Unit,
    onShare: () -> Unit,
    onToggleDownload: () -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = item.video.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
            HorizontalDivider()
            OptionSheetRow(
                icon = Icons.Filled.PlayArrow,
                label = if (strings.isBengali) "ভিডিও চালান" else "Play video",
                onClick = { onDismiss(); onPlay() }
            )
            OptionSheetRow(
                icon = if (item.isDownloaded) Icons.Filled.DownloadDone else Icons.Filled.Download,
                label = if (item.isDownloaded) strings.downloaded else strings.download,
                onClick = { onDismiss(); onToggleDownload() }
            )
            OptionSheetRow(
                icon = Icons.Filled.Share,
                label = strings.share,
                onClick = { onDismiss(); onShare() }
            )
            if (onDelete != null) {
                OptionSheetRow(
                    icon = Icons.Outlined.DeleteOutline,
                    label = strings.delete,
                    tint = SirajulRed,
                    onClick = { onDismiss(); onDelete() }
                )
            }
        }
    }
}

@Composable
private fun OptionSheetRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = tint)
    }
}
