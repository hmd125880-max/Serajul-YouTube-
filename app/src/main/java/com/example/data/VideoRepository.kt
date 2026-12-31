package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class VideoRepository(private val dao: AppDao) {

    val allChannels: Flow<List<ChannelEntity>> = dao.observeAllChannels()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()

    val allVideosWithDetails: Flow<List<VideoWithDetails>> = combine(
        dao.observeAllVideos(),
        dao.observeAllChannels(),
        dao.observeAllInteractions(),
        dao.observeAllComments()
    ) { videos, channels, interactions, comments ->
        val channelMap = channels.associateBy { it.id }
        val interactionMap = interactions.associateBy { it.videoId }
        val commentCountMap = comments.groupingBy { it.videoId }.eachCount()

        val fallbackChannel = ChannelEntity(
            id = AppDatabase.MY_CHANNEL_ID,
            name = "সিরাজুল হোসেন",
            handle = "@sirajul_official",
            subscribersCount = 128400,
            avatarInitial = "সি",
            avatarColorHex = 0xFFFF0033
        )

        videos.map { video ->
            val interaction = interactionMap[video.id]
            val reaction = interaction?.reaction?.let { raw ->
                ReactionType.entries.firstOrNull { it.name == raw }
            } ?: ReactionType.NONE
            VideoWithDetails(
                video = video,
                channel = channelMap[video.channelId] ?: fallbackChannel,
                reaction = reaction,
                isDownloaded = interaction?.isDownloaded ?: false,
                lastWatchedAt = interaction?.lastWatchedAt ?: 0L,
                commentCount = commentCountMap[video.id] ?: 0
            )
        }
    }

    fun observeComments(videoId: Long): Flow<List<CommentEntity>> =
        dao.observeCommentsForVideo(videoId)

    suspend fun ensureSeeded() {
        if (dao.getVideoCount() == 0) {
            dao.insertChannels(SeedData.channels())
            val ids = dao.insertVideos(SeedData.videos())
            dao.insertComments(SeedData.initialComments(ids))
            dao.insertNotifications(SeedData.initialNotifications(ids))
        }
    }

    suspend fun recordWatch(videoId: Long, saveHistory: Boolean) {
        dao.incrementViews(videoId)
        val existing = dao.getInteraction(videoId)
        if (saveHistory) {
            val updated = existing?.copy(lastWatchedAt = System.currentTimeMillis())
                ?: VideoInteractionEntity(videoId = videoId, lastWatchedAt = System.currentTimeMillis())
            dao.insertInteraction(updated)
        }
    }

    suspend fun toggleReaction(videoId: Long, target: ReactionType) {
        val existing = dao.getInteraction(videoId) ?: VideoInteractionEntity(videoId = videoId)
        val current = ReactionType.entries.firstOrNull { it.name == existing.reaction } ?: ReactionType.NONE
        val next = if (current == target) ReactionType.NONE else target
        dao.insertInteraction(existing.copy(reaction = next.name))
    }

    suspend fun toggleDownload(videoId: Long): Boolean {
        val existing = dao.getInteraction(videoId) ?: VideoInteractionEntity(videoId = videoId)
        val next = !existing.isDownloaded
        dao.insertInteraction(existing.copy(isDownloaded = next))
        return next
    }

    suspend fun toggleSubscription(channelId: String) {
        val channel = dao.getChannelById(channelId) ?: return
        val next = !channel.isSubscribed
        val delta = if (next) 1L else -1L
        dao.updateSubscription(channelId, next, delta)
    }

    suspend fun addComment(videoId: Long, authorName: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val initial = authorName.trim().firstOrNull()?.toString() ?: "সি"
        dao.insertComment(
            CommentEntity(
                videoId = videoId,
                authorName = authorName,
                authorInitial = initial,
                authorColorHex = 0xFFFF0033,
                text = trimmed,
                likesCount = 0,
                timeText = "এইমাত্র"
            )
        )
    }

    suspend fun toggleCommentLike(comment: CommentEntity) {
        val next = !comment.isLikedByMe
        val delta = if (next) 1 else -1
        dao.updateCommentLike(comment.id, next, delta)
    }

    suspend fun uploadVideo(
        title: String,
        description: String,
        category: VideoCategory,
        thumbnailUri: String?,
        videoUri: String?,
        isShort: Boolean,
        authorName: String
    ): Long {
        val thumbKey = when (category) {
            VideoCategory.MUSIC -> "music"
            VideoCategory.FREE_FIRE, VideoCategory.GAMING -> "freefire"
            VideoCategory.COMEDY -> "comedy"
            VideoCategory.NEWS -> "news"
            VideoCategory.ALL -> "music"
        }
        val duration = if (isShort) "0:45" else "3:15"
        val durationSeconds = if (isShort) 45 else 195
        val newId = dao.insertVideo(
            VideoEntity(
                title = title.trim(),
                description = description.trim().ifEmpty { "সিরাজুল ইউটিউবে নতুন আপলোড করা ভিডিও।" },
                channelId = AppDatabase.MY_CHANNEL_ID,
                viewsCount = 1,
                publishedText = "এইমাত্র",
                durationText = duration,
                durationSeconds = durationSeconds,
                categoryId = category.id,
                thumbnailKey = thumbKey,
                thumbnailUri = thumbnailUri,
                videoUri = videoUri,
                isShort = isShort,
                likesCount = 1,
                dislikesCount = 0,
                isUserUploaded = true,
                createdAt = System.currentTimeMillis()
            )
        )
        dao.insertNotification(
            NotificationEntity(
                title = "আপনার নতুন ভিডিও প্রকাশিত হয়েছে: ${title.trim()}",
                channelName = authorName,
                timeText = "এইমাত্র",
                isRead = false,
                videoId = newId
            )
        )
        return newId
    }

    suspend fun deleteVideo(videoId: Long) {
        dao.deleteVideoById(videoId)
    }

    suspend fun clearWatchHistory() {
        dao.clearWatchHistory()
    }

    suspend fun markAllNotificationsRead() {
        dao.markAllNotificationsRead()
    }

    suspend fun updateMyChannelProfile(name: String, handle: String) {
        dao.updateChannelProfile(AppDatabase.MY_CHANNEL_ID, name, handle)
    }
}
