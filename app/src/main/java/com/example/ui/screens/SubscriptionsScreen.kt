package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppDatabase
import com.example.data.AppStrings
import com.example.data.ChannelEntity
import com.example.data.Formatters
import com.example.data.VideoWithDetails
import com.example.ui.components.ChannelAvatar
import com.example.ui.components.SirajulBrandLogo
import com.example.ui.components.VideoFeedCard
import com.example.ui.components.VideoOptionsSheet
import com.example.ui.components.shareVideo
import com.example.ui.theme.SirajulRed

@Composable
fun SubscriptionsScreen(
    allChannels: List<ChannelEntity>,
    subscriptionVideos: List<VideoWithDetails>,
    selectedChannelId: String?,
    strings: AppStrings,
    onChannelSelected: (String?) -> Unit,
    onToggleSubscribe: (String) -> Unit,
    onVideoClick: (Long) -> Unit,
    onToggleDownload: (Long) -> Unit,
    onDeleteVideo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val subscribedChannels = remember(allChannels) { allChannels.filter { it.isSubscribed } }
    val discoverChannels = remember(allChannels) {
        allChannels.filter { !it.isSubscribed && it.id != AppDatabase.MY_CHANNEL_ID }
    }
    var optionsVideo by remember { mutableStateOf<VideoWithDetails?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SirajulBrandLogo()
            Text(
                text = strings.navSubscriptions,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (subscribedChannels.isEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Subscriptions,
                            contentDescription = null,
                            tint = SirajulRed.copy(alpha = 0.7f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = strings.noSubscriptionsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.noSubscriptionsDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(discoverChannels, key = { it.id }) { channel ->
                    DiscoverChannelRow(
                        channel = channel,
                        strings = strings,
                        onSubscribeClick = { onToggleSubscribe(channel.id) }
                    )
                }
            }
        } else {
            // Subscribed Channels Avatars Row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(subscribedChannels, key = { it.id }) { channel ->
                    val isSelected = selectedChannelId == channel.id
                    Column(
                        modifier = Modifier
                            .width(68.dp)
                            .clickable { onChannelSelected(channel.id) }
                            .testTag("sub_channel_${channel.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box {
                            ChannelAvatar(
                                initial = channel.avatarInitial,
                                colorHex = channel.avatarColorHex,
                                size = 54.dp,
                                borderColor = if (isSelected) SirajulRed else null
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(13.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(SirajulRed)
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = channel.name,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) SirajulRed else MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                item(key = "all_btn") {
                    Column(
                        modifier = Modifier
                            .width(68.dp)
                            .clickable { onChannelSelected(null) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selectedChannelId == null) SirajulRed.copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.viewAll.take(3),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selectedChannelId == null) SirajulRed else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = strings.allChannels,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
            ) {
                items(subscriptionVideos, key = { it.video.id }) { item ->
                    VideoFeedCard(
                        item = item,
                        strings = strings,
                        onVideoClick = { onVideoClick(item.video.id) },
                        onMoreClick = { optionsVideo = item }
                    )
                }

                if (discoverChannels.isNotEmpty() && selectedChannelId == null) {
                    item(key = "discover_header") {
                        Text(
                            text = if (strings.isBengali) "আরও চ্যানেল" else "Discover channels",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                    items(discoverChannels, key = { "disc_${it.id}" }) { channel ->
                        DiscoverChannelRow(
                            channel = channel,
                            strings = strings,
                            onSubscribeClick = { onToggleSubscribe(channel.id) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }

    optionsVideo?.let { selected ->
        VideoOptionsSheet(
            item = selected,
            strings = strings,
            onPlay = { onVideoClick(selected.video.id) },
            onShare = { shareVideo(context, selected) },
            onToggleDownload = { onToggleDownload(selected.video.id) },
            onDelete = if (selected.video.isUserUploaded) { { onDeleteVideo(selected.video.id) } } else null,
            onDismiss = { optionsVideo = null }
        )
    }
}

@Composable
private fun DiscoverChannelRow(
    channel: ChannelEntity,
    strings: AppStrings,
    onSubscribeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChannelAvatar(
                initial = channel.avatarInitial,
                colorHex = channel.avatarColorHex,
                size = 44.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${Formatters.formatCount(channel.subscribersCount, strings.isBengali)} ${strings.subscribersSuffix}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                color = if (channel.isSubscribed) MaterialTheme.colorScheme.surface else SirajulRed,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .height(48.dp)
                    .padding(vertical = 4.dp)
                    .clickable(onClick = onSubscribeClick)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (channel.isSubscribed) strings.subscribed else strings.subscribe,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (channel.isSubscribed) MaterialTheme.colorScheme.onSurface else Color.White
                    )
                }
            }
        }
    }
}
