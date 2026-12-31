package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDatabase
import com.example.data.AppStrings
import com.example.data.ChannelEntity
import com.example.data.Formatters
import com.example.data.ReactionType
import com.example.data.UserSettings
import com.example.data.VideoWithDetails
import com.example.ui.ProfileSectionFilter
import com.example.ui.components.ChannelAvatar
import com.example.ui.components.CompactVideoRow
import com.example.ui.components.SirajulLogoBadge
import com.example.ui.components.ThumbnailImage
import com.example.ui.theme.SirajulRed
import com.example.ui.theme.VerifiedBlue

@Composable
fun ProfileScreen(
    settings: UserSettings,
    myChannel: ChannelEntity?,
    allVideos: List<VideoWithDetails>,
    strings: AppStrings,
    onSettingsClick: () -> Unit,
    onUploadClick: () -> Unit,
    onVideoClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val myVideos = remember(allVideos) {
        allVideos.filter { it.video.isUserUploaded || it.channel.id == AppDatabase.MY_CHANNEL_ID }
    }
    val historyVideos = remember(allVideos) {
        allVideos.filter { it.lastWatchedAt > 0L }.sortedByDescending { it.lastWatchedAt }
    }
    val likedVideos = remember(allVideos) {
        allVideos.filter { it.reaction == ReactionType.LIKE }
    }
    val downloadedVideos = remember(allVideos) {
        allVideos.filter { it.isDownloaded }
    }

    var selectedFilter by remember { mutableStateOf(ProfileSectionFilter.MY_VIDEOS) }

    val displayedVideos = when (selectedFilter) {
        ProfileSectionFilter.MY_VIDEOS -> myVideos
        ProfileSectionFilter.HISTORY -> historyVideos
        ProfileSectionFilter.LIKED -> likedVideos
        ProfileSectionFilter.DOWNLOADS -> downloadedVideos
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Top bar with Settings gear button in top corner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SirajulLogoBadge(size = 32.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.navProfile,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("profile_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = strings.settings,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(25.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Hero Profile Card
            item(key = "profile_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    SirajulRed.copy(alpha = 0.12f),
                                    MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(18.dp),
                                tonalElevation = 2.dp,
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SirajulLogoBadge(
                                        size = 60.dp,
                                        contentDescription = settings.userName
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = settings.userName,
                                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Verified",
                                        tint = VerifiedBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = settings.userHandle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${Formatters.formatCount(myChannel?.subscribersCount ?: 128400, strings.isBengali)} ${strings.subscribersSuffix} • ${Formatters.formatCount(myVideos.size.toLong(), strings.isBengali)} ${if (strings.isBengali) "ভিডিও" else "videos"}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SirajulRed
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                color = SirajulRed,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clickable(onClick = onUploadClick)
                                    .testTag("profile_upload_cta")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.navUpload,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clickable(onClick = onSettingsClick)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.settings,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Horizontal History Preview
            if (historyVideos.isNotEmpty()) {
                item(key = "history_strip") {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.history,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = strings.viewAll,
                                style = MaterialTheme.typography.labelLarge,
                                color = SirajulRed,
                                modifier = Modifier.clickable {
                                    selectedFilter = ProfileSectionFilter.HISTORY
                                }
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(historyVideos.take(6), key = { "hist_${it.video.id}" }) { item ->
                                Column(
                                    modifier = Modifier
                                        .width(148.dp)
                                        .clickable { onVideoClick(item.video.id) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(10.dp))
                                    ) {
                                        ThumbnailImage(
                                            thumbnailKey = item.video.thumbnailKey,
                                            thumbnailUri = item.video.thumbnailUri,
                                            contentDescription = item.video.title,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .background(SirajulRed)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.video.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Library Section Tabs: My Videos, History, Liked Videos, Downloads
            item(key = "filter_chips") {
                Column(modifier = Modifier.padding(top = 18.dp, bottom = 6.dp)) {
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            ProfileStatChip(
                                icon = Icons.Filled.VideoLibrary,
                                label = strings.myVideos,
                                count = myVideos.size,
                                selected = selectedFilter == ProfileSectionFilter.MY_VIDEOS,
                                strings = strings,
                                onClick = { selectedFilter = ProfileSectionFilter.MY_VIDEOS }
                            )
                        }
                        item {
                            ProfileStatChip(
                                icon = Icons.Filled.History,
                                label = strings.history,
                                count = historyVideos.size,
                                selected = selectedFilter == ProfileSectionFilter.HISTORY,
                                strings = strings,
                                onClick = { selectedFilter = ProfileSectionFilter.HISTORY }
                            )
                        }
                        item {
                            ProfileStatChip(
                                icon = Icons.Filled.ThumbUp,
                                label = strings.likedVideos,
                                count = likedVideos.size,
                                selected = selectedFilter == ProfileSectionFilter.LIKED,
                                strings = strings,
                                onClick = { selectedFilter = ProfileSectionFilter.LIKED }
                            )
                        }
                        item {
                            ProfileStatChip(
                                icon = Icons.Filled.DownloadDone,
                                label = strings.downloads,
                                count = downloadedVideos.size,
                                selected = selectedFilter == ProfileSectionFilter.DOWNLOADS,
                                strings = strings,
                                onClick = { selectedFilter = ProfileSectionFilter.DOWNLOADS }
                            )
                        }
                    }
                }
            }

            if (displayedVideos.isEmpty()) {
                item(key = "empty_filter") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = when (selectedFilter) {
                                ProfileSectionFilter.MY_VIDEOS -> Icons.Filled.VideoLibrary
                                ProfileSectionFilter.HISTORY -> Icons.Filled.History
                                ProfileSectionFilter.LIKED -> Icons.Filled.ThumbUp
                                ProfileSectionFilter.DOWNLOADS -> Icons.Filled.DownloadDone
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (strings.isBengali) "এখানে এখনো কোনো ভিডিও নেই" else "No videos here yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(displayedVideos, key = { "prof_${selectedFilter.name}_${it.video.id}" }) { item ->
                    CompactVideoRow(
                        item = item,
                        strings = strings,
                        onClick = { onVideoClick(item.video.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatChip(
    icon: ImageVector,
    label: String,
    count: Int,
    selected: Boolean,
    strings: AppStrings,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) SirajulRed else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .height(44.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$label (${Formatters.formatCount(count.toLong(), strings.isBengali)})",
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
