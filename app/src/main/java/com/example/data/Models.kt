package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class VideoCategory(val id: String, val labelBn: String, val labelEn: String) {
    ALL("all", "সব", "All"),
    MUSIC("music", "গান", "Music"),
    GAMING("gaming", "গেমিং", "Gaming"),
    FREE_FIRE("free_fire", "ফ্রি ফায়ার", "Free Fire"),
    COMEDY("comedy", "কমেডি", "Comedy"),
    NEWS("news", "খবর", "News");

    fun label(isBengali: Boolean): String = if (isBengali) labelBn else labelEn

    companion object {
        fun fromId(id: String): VideoCategory =
            entries.firstOrNull { it.id == id } ?: MUSIC

        val uploadCategories: List<VideoCategory>
            get() = entries.filter { it != ALL }
    }
}

enum class ReactionType {
    NONE,
    LIKE,
    DISLIKE
}

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val handle: String,
    val subscribersCount: Long,
    val avatarInitial: String,
    val avatarColorHex: Long,
    val isSubscribed: Boolean = false,
    val isVerified: Boolean = true
)

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val channelId: String,
    val viewsCount: Long,
    val publishedText: String,
    val durationText: String,
    val durationSeconds: Int,
    val categoryId: String,
    val thumbnailKey: String,
    val thumbnailUri: String? = null,
    val videoUri: String? = null,
    val isShort: Boolean = false,
    val likesCount: Long = 0,
    val dislikesCount: Long = 0,
    val isUserUploaded: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: Long,
    val authorName: String,
    val authorInitial: String,
    val authorColorHex: Long,
    val text: String,
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val timeText: String = "এইমাত্র",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "video_interactions")
data class VideoInteractionEntity(
    @PrimaryKey val videoId: Long,
    val reaction: String = ReactionType.NONE.name,
    val isDownloaded: Boolean = false,
    val lastWatchedAt: Long = 0L
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val channelName: String,
    val timeText: String,
    val isRead: Boolean = false,
    val videoId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class VideoWithDetails(
    val video: VideoEntity,
    val channel: ChannelEntity,
    val reaction: ReactionType,
    val isDownloaded: Boolean,
    val lastWatchedAt: Long,
    val commentCount: Int
) {
    val displayLikes: Long
        get() = video.likesCount + if (reaction == ReactionType.LIKE) 1 else 0

    val displayDislikes: Long
        get() = video.dislikesCount + if (reaction == ReactionType.DISLIKE) 1 else 0
}

data class UserSettings(
    val darkMode: Boolean = false,
    val language: String = "bn",
    val notificationsEnabled: Boolean = true,
    val privateMode: Boolean = false,
    val userName: String = "সিরাজুল হোসেন",
    val userHandle: String = "@sirajul_official",
    val userEmail: String = "sirajulhosen4321@gmail.com",
    val isLoggedIn: Boolean = true
) {
    val isBengali: Boolean get() = language == "bn"
}
