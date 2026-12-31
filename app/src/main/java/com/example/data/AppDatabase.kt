package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChannelEntity::class,
        VideoEntity::class,
        CommentEntity::class,
        VideoInteractionEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        const val MY_CHANNEL_ID = "ch_sirajul"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sirajul_youtube.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object SeedData {
    fun channels(): List<ChannelEntity> = listOf(
        ChannelEntity(
            id = AppDatabase.MY_CHANNEL_ID,
            name = "সিরাজুল হোসেন",
            handle = "@sirajul_official",
            subscribersCount = 128400,
            avatarInitial = "সি",
            avatarColorHex = 0xFFFF0033,
            isSubscribed = false,
            isVerified = true
        ),
        ChannelEntity(
            id = "ch_sur_bangla",
            name = "সুর বাংলা স্টুডিও",
            handle = "@surbangla",
            subscribersCount = 842000,
            avatarInitial = "সু",
            avatarColorHex = 0xFFD97706,
            isSubscribed = true,
            isVerified = true
        ),
        ChannelEntity(
            id = "ch_ff_king",
            name = "বাংলা এফএফ গেমার",
            handle = "@banglaffgamer",
            subscribersCount = 524000,
            avatarInitial = "বা",
            avatarColorHex = 0xFF0EA5E9,
            isSubscribed = true,
            isVerified = true
        ),
        ChannelEntity(
            id = "ch_adda_tv",
            name = "ঢাকা আড্ডা টিভি",
            handle = "@dhakaaddatv",
            subscribersCount = 319500,
            avatarInitial = "ঢা",
            avatarColorHex = 0xFF10B981,
            isSubscribed = true,
            isVerified = true
        ),
        ChannelEntity(
            id = "ch_somoy_live",
            name = "দেশ খবর ২৪",
            handle = "@deshkhobor24",
            subscribersCount = 1450000,
            avatarInitial = "দে",
            avatarColorHex = 0xFFDC2626,
            isSubscribed = false,
            isVerified = true
        ),
        ChannelEntity(
            id = "ch_pro_gaming",
            name = "টার্বো গেমিং বিডি",
            handle = "@turbogamingbd",
            subscribersCount = 267800,
            avatarInitial = "টা",
            avatarColorHex = 0xFF7C3AED,
            isSubscribed = false,
            isVerified = true
        )
    )

    fun videos(): List<VideoEntity> {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        return listOf(
            // Long-form videos
            VideoEntity(
                title = "মন ছুঁয়ে যাওয়া নতুন বাংলা অ্যাকোস্টিক গান | লাইভ স্টুডিও সেশন ২০২৬",
                description = "সুর বাংলা স্টুডিও থেকে সরাসরি পরিবেশিত নতুন বাংলা অ্যাকোস্টিক গানের আসর। গিটার ও হারমোনিয়ামের মায়াবী সুরে সন্ধ্যাটা উপভোগ করুন। ভালো লাগলে লাইক, কমেন্ট ও সাবস্ক্রাইব করতে ভুলবেন না!",
                channelId = "ch_sur_bangla",
                viewsCount = 482300,
                publishedText = "২ ঘণ্টা আগে",
                durationText = "5:42",
                durationSeconds = 342,
                categoryId = VideoCategory.MUSIC.id,
                thumbnailKey = "music",
                isShort = false,
                likesCount = 24800,
                dislikesCount = 310,
                createdAt = now - 2 * hour
            ),
            VideoEntity(
                title = "Free Fire গ্র্যান্ডমাস্টার র‍্যাঙ্ক পুশ! ১ বনাম ৪ ক্লাচ গেমপ্লে | অসাধারণ হেডশট",
                description = "নতুন সিজনে গ্র্যান্ডমাস্টার র‍্যাঙ্কে অবিশ্বাস্য ১ বনাম ৪ ক্লাচ ও ওয়ান ট্যাপ হেডশট! সম্পূর্ণ সেটিংস ও সেন্সিটিভিটি ভিডিওর ভেতরে দেখানো হয়েছে।",
                channelId = "ch_ff_king",
                viewsCount = 915400,
                publishedText = "৫ ঘণ্টা আগে",
                durationText = "11:28",
                durationSeconds = 688,
                categoryId = VideoCategory.FREE_FIRE.id,
                thumbnailKey = "freefire",
                isShort = false,
                likesCount = 61200,
                dislikesCount = 940,
                createdAt = now - 5 * hour
            ),
            VideoEntity(
                title = "চায়ের দোকানের সেরা আড্ডা | বন্ধুদের মজার কমেডি নাটক পর্ব ০৯",
                description = "প্রতিদিনের চায়ের দোকানের সেই চিরচেনা হাস্যরস আর বন্ধুদের মজার খুনসুটি নিয়ে আমাদের নতুন কমেডি পর্ব। শেষ পর্যন্ত না দেখলে দারুণ টুইস্ট মিস করবেন!",
                channelId = "ch_adda_tv",
                viewsCount = 264100,
                publishedText = "১ দিন আগে",
                durationText = "14:15",
                durationSeconds = 855,
                categoryId = VideoCategory.COMEDY.id,
                thumbnailKey = "comedy",
                isShort = false,
                likesCount = 19400,
                dislikesCount = 220,
                createdAt = now - 24 * hour
            ),
            VideoEntity(
                title = "আজকের প্রধান খবর: ঢাকা মেট্রো ও প্রযুক্তিতে নতুন অগ্রগতি | রাতের বুলেটিন",
                description = "দেশ ও বিদেশের সর্বশেষ গুরুত্বপূর্ণ সংবাদ, অর্থনীতি, প্রযুক্তি ও খেলাধুলার আপডেট নিয়ে আজকের রাতের বিশেষ সংবাদ বুলেটিন।",
                channelId = "ch_somoy_live",
                viewsCount = 740800,
                publishedText = "৩ ঘণ্টা আগে",
                durationText = "8:54",
                durationSeconds = 534,
                categoryId = VideoCategory.NEWS.id,
                thumbnailKey = "news",
                isShort = false,
                likesCount = 12600,
                dislikesCount = 415,
                createdAt = now - 3 * hour
            ),
            VideoEntity(
                title = "সেরা মোবাইল গেমিং টিপস ২০২৬ — কম র‍্যামের ফোনেও ল্যাগ ছাড়া খেলুন!",
                description = "৩ জিবি বা ৪ জিবি র‍্যামের অ্যান্ড্রয়েড ফোনে কীভাবে ফ্রি ফায়ার ও অন্যান্য গেম স্মুথলি ৬০ এফপিএসে খেলবেন তার সম্পূর্ণ গাইড।",
                channelId = "ch_pro_gaming",
                viewsCount = 188900,
                publishedText = "২ দিন আগে",
                durationText = "9:12",
                durationSeconds = 552,
                categoryId = VideoCategory.GAMING.id,
                thumbnailKey = "freefire",
                isShort = false,
                likesCount = 14300,
                dislikesCount = 180,
                createdAt = now - 48 * hour
            ),
            VideoEntity(
                title = "সন্ধ্যার রবীন্দ্র ও লোকগানের ফিউশন | মন জুড়ানো লাইভ কনসার্ট",
                description = "বাংলা লোকগান ও আধুনিক গিটারের অপূর্ব মেলবন্ধন। হেডফোন লাগিয়ে শুনলে অসাধারণ অনুভূতি পাবেন।",
                channelId = "ch_sur_bangla",
                viewsCount = 329400,
                publishedText = "৩ দিন আগে",
                durationText = "7:05",
                durationSeconds = 425,
                categoryId = VideoCategory.MUSIC.id,
                thumbnailKey = "music",
                isShort = false,
                likesCount = 22100,
                dislikesCount = 150,
                createdAt = now - 72 * hour
            ),
            VideoEntity(
                title = "আমার চ্যানেলের নতুন আপডেট ও আপনাদের জন্য দারুণ সারপ্রাইজ!",
                description = "হ্যালো বন্ধুরা! সিরাজুল ইউটিউব চ্যানেলে নতুন ধরনের টেক, মিউজিক ও এন্টারটেইনমেন্ট ভিডিও আসছে। আপনার মতামত কমেন্টে জানান।",
                channelId = AppDatabase.MY_CHANNEL_ID,
                viewsCount = 54200,
                publishedText = "৪ দিন আগে",
                durationText = "4:20",
                durationSeconds = 260,
                categoryId = VideoCategory.COMEDY.id,
                thumbnailKey = "comedy",
                isShort = false,
                likesCount = 4850,
                dislikesCount = 35,
                isUserUploaded = true,
                createdAt = now - 96 * hour
            ),
            VideoEntity(
                title = "Free Fire কাস্টম রুম টুর্নামেন্ট ফাইনাল | ৫০,০০০ ডায়মন্ড চ্যালেঞ্জ",
                description = "বাংলাদেশের সেরা স্কোয়াডগুলোর অংশগ্রহণে জমজমাট কাস্টম রুম ফাইনাল ম্যাচ! কে জিতলো আজকের বুইয়াহ?",
                channelId = "ch_ff_king",
                viewsCount = 612000,
                publishedText = "৫ দিন আগে",
                durationText = "16:38",
                durationSeconds = 998,
                categoryId = VideoCategory.FREE_FIRE.id,
                thumbnailKey = "freefire",
                isShort = false,
                likesCount = 42900,
                dislikesCount = 610,
                createdAt = now - 120 * hour
            ),
            VideoEntity(
                title = "প্রযুক্তি ও স্মার্টফোন বাজারে নতুন চমক | আজকের বিশেষ প্রতিবেদন",
                description = "এ বছরের সেরা বাজেট স্মার্টফোন, এআই ফিচার ও ইন্টারনেট গতির নতুন তথ্য নিয়ে আমাদের বিশেষ বিশ্লেষণ।",
                channelId = "ch_somoy_live",
                viewsCount = 215000,
                publishedText = "১ সপ্তাহ আগে",
                durationText = "6:45",
                durationSeconds = 405,
                categoryId = VideoCategory.NEWS.id,
                thumbnailKey = "news",
                isShort = false,
                likesCount = 9800,
                dislikesCount = 190,
                createdAt = now - 168 * hour
            ),
            // Vertical Shorts
            VideoEntity(
                title = "৩০ সেকেন্ডে অসাধারণ গিটার সোলো! #বাংলাগান #Shorts",
                description = "রাতের স্টুডিওতে ছোট্ট একটা গিটার কাভার। কেমন লাগলো জানাবেন!",
                channelId = "ch_sur_bangla",
                viewsCount = 1240000,
                publishedText = "৪ ঘণ্টা আগে",
                durationText = "0:32",
                durationSeconds = 32,
                categoryId = VideoCategory.MUSIC.id,
                thumbnailKey = "music",
                isShort = true,
                likesCount = 98400,
                dislikesCount = 420,
                createdAt = now - 4 * hour
            ),
            VideoEntity(
                title = "শেষ সেকেন্ডে অবিশ্বাস্য ওয়ান ট্যাপ হেডশট! #FreeFire #Shorts",
                description = "এমন ক্লাচ আগে দেখেছেন? বন্ধুদের সাথে শেয়ার করুন!",
                channelId = "ch_ff_king",
                viewsCount = 2310000,
                publishedText = "৬ ঘণ্টা আগে",
                durationText = "0:28",
                durationSeconds = 28,
                categoryId = VideoCategory.FREE_FIRE.id,
                thumbnailKey = "freefire",
                isShort = true,
                likesCount = 185000,
                dislikesCount = 890,
                createdAt = now - 6 * hour
            ),
            VideoEntity(
                title = "যখন বন্ধু বলে আজ বিল আমি দেবো! 😂 #কমেডি #Shorts",
                description = "প্রতিটা বন্ধু গ্রুপে এমন একজন থাকেই! মেনশন করুন আপনার বন্ধুকে।",
                channelId = "ch_adda_tv",
                viewsCount = 892000,
                publishedText = "১ দিন আগে",
                durationText = "0:41",
                durationSeconds = 41,
                categoryId = VideoCategory.COMEDY.id,
                thumbnailKey = "comedy",
                isShort = true,
                likesCount = 73500,
                dislikesCount = 310,
                createdAt = now - 20 * hour
            ),
            VideoEntity(
                title = "রাতের আলোয় অপরূপ ঢাকা শহর! ✨ #বাংলাদেশ #Shorts",
                description = "ড্রোন ক্যামেরায় তোলা ঢাকার রাতের অসাধারণ দৃশ্য।",
                channelId = "ch_somoy_live",
                viewsCount = 654000,
                publishedText = "২ দিন আগে",
                durationText = "0:25",
                durationSeconds = 25,
                categoryId = VideoCategory.NEWS.id,
                thumbnailKey = "news",
                isShort = true,
                likesCount = 44200,
                dislikesCount = 210,
                createdAt = now - 40 * hour
            ),
            VideoEntity(
                title = "নতুন গেমিং সেটআপ ট্যুর — মাত্র ১৫ সেকেন্ডে! #Gaming #Shorts",
                description = "ছোট্ট রুমে কীভাবে সুন্দর গেমিং সেটআপ বানালাম দেখে নিন।",
                channelId = "ch_pro_gaming",
                viewsCount = 418000,
                publishedText = "৩ দিন আগে",
                durationText = "0:19",
                durationSeconds = 19,
                categoryId = VideoCategory.GAMING.id,
                thumbnailKey = "freefire",
                isShort = true,
                likesCount = 29100,
                dislikesCount = 120,
                createdAt = now - 60 * hour
            )
        )
    }

    fun initialComments(videoIds: List<Long>): List<CommentEntity> {
        if (videoIds.isEmpty()) return emptyList()
        val first = videoIds.getOrElse(0) { 1L }
        val second = videoIds.getOrElse(1) { first }
        val third = videoIds.getOrElse(2) { first }
        val shortFirst = videoIds.getOrElse(9) { first }
        return listOf(
            CommentEntity(
                videoId = first,
                authorName = "রাফি আহমেদ",
                authorInitial = "রা",
                authorColorHex = 0xFF2563EB,
                text = "অসাধারণ গায়কি! বারবার শুনছি, মনটা একদম শান্ত হয়ে গেল। ❤️",
                likesCount = 142,
                timeText = "১ ঘণ্টা আগে"
            ),
            CommentEntity(
                videoId = first,
                authorName = "নুসরাত জাহান",
                authorInitial = "নু",
                authorColorHex = 0xFFDB2777,
                text = "গিটারের সুরটা দারুণ হয়েছে! আরও এমন লাইভ সেশন চাই।",
                likesCount = 58,
                timeText = "৪৫ মিনিট আগে"
            ),
            CommentEntity(
                videoId = second,
                authorName = "তানভীর গেমার",
                authorInitial = "তা",
                authorColorHex = 0xFF059669,
                text = "ভাই আপনার ওয়ান ট্যাপ হেডশট লেভেলই আলাদা! সেন্সিটিভিটি দিয়ে উপকার হলো 🔥",
                likesCount = 215,
                timeText = "৩ ঘণ্টা আগে"
            ),
            CommentEntity(
                videoId = third,
                authorName = "মাহমুদ হাসান",
                authorInitial = "মা",
                authorColorHex = 0xFF7C3AED,
                text = "হাসতে হাসতে পেট ব্যথা হয়ে গেল 😂 চায়ের দোকানের পর্বটা সেরা!",
                likesCount = 94,
                timeText = "৫ ঘণ্টা আগে"
            ),
            CommentEntity(
                videoId = shortFirst,
                authorName = "সাব্বির ইসলাম",
                authorInitial = "সা",
                authorColorHex = 0xFFEA580C,
                text = "মাত্র ৩০ সেকেন্ডেই মন জয় করে নিলেন! 🔥",
                likesCount = 87,
                timeText = "২ ঘণ্টা আগে"
            )
        )
    }

    fun initialNotifications(videoIds: List<Long>): List<NotificationEntity> = listOf(
        NotificationEntity(
            title = "সুর বাংলা স্টুডিও নতুন ভিডিও আপলোড করেছে: নতুন বাংলা অ্যাকোস্টিক গান",
            channelName = "সুর বাংলা স্টুডিও",
            timeText = "২ ঘণ্টা আগে",
            isRead = false,
            videoId = videoIds.getOrNull(0)
        ),
        NotificationEntity(
            title = "বাংলা এফএফ গেমার: Free Fire গ্র্যান্ডমাস্টার র‍্যাঙ্ক পুশ!",
            channelName = "বাংলা এফএফ গেমার",
            timeText = "৫ ঘণ্টা আগে",
            isRead = false,
            videoId = videoIds.getOrNull(1)
        ),
        NotificationEntity(
            title = "ঢাকা আড্ডা টিভি নতুন কমেডি পর্ব প্রকাশ করেছে",
            channelName = "ঢাকা আড্ডা টিভি",
            timeText = "১ দিন আগে",
            isRead = true,
            videoId = videoIds.getOrNull(2)
        )
    )
}
