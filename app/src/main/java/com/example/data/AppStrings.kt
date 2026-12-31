package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class AppStrings(
    val isBengali: Boolean,
    val appTitle: String = "Sirajul YouTube",
    val navHome: String = if (isBengali) "হোম" else "Home",
    val navShorts: String = if (isBengali) "শর্টস" else "Shorts",
    val navUpload: String = if (isBengali) "আপলোড" else "Upload",
    val navSubscriptions: String = if (isBengali) "সাবস্ক্রিপশন" else "Subscriptions",
    val navProfile: String = if (isBengali) "প্রোফাইল" else "Profile",
    val searchHint: String = if (isBengali) "Sirajul YouTube-এ খুঁজুন..." else "Search Sirajul YouTube...",
    val notificationsTitle: String = if (isBengali) "নোটিফিকেশন" else "Notifications",
    val markAllRead: String = if (isBengali) "সব পড়া হয়েছে" else "Mark all read",
    val noNotifications: String = if (isBengali) "এখনো কোনো নোটিফিকেশন নেই" else "No notifications yet",
    val viewsSuffix: String = if (isBengali) "ভিউ" else "views",
    val subscribersSuffix: String = if (isBengali) "সাবস্ক্রাইবার" else "subscribers",
    val subscribe: String = if (isBengali) "সাবস্ক্রাইব" else "Subscribe",
    val subscribed: String = if (isBengali) "সাবস্ক্রাইব করা" else "Subscribed",
    val like: String = if (isBengali) "লাইক" else "Like",
    val dislike: String = if (isBengali) "ডিসলাইক" else "Dislike",
    val share: String = if (isBengali) "শেয়ার" else "Share",
    val download: String = if (isBengali) "ডাউনলোড" else "Download",
    val downloaded: String = if (isBengali) "ডাউনলোড করা" else "Downloaded",
    val comments: String = if (isBengali) "মন্তব্য" else "Comments",
    val writeCommentHint: String = if (isBengali) "একটি মন্তব্য লিখুন..." else "Add a comment...",
    val send: String = if (isBengali) "পাঠান" else "Send",
    val relatedVideos: String = if (isBengali) "সম্পর্কিত ভিডিও" else "Related videos",
    val noCommentsYet: String = if (isBengali) "প্রথম মন্তব্যটি আপনি লিখুন!" else "Be the first to comment!",
    val descriptionMore: String = if (isBengali) "...আরও" else "...more",
    val descriptionLess: String = if (isBengali) "কম দেখুন" else "Show less",
    val shortsHeader: String = if (isBengali) "শর্টস" else "Shorts",
    val uploadTitle: String = if (isBengali) "ভিডিও আপলোড করুন" else "Upload Video",
    val videoTitleLabel: String = if (isBengali) "ভিডিওর শিরোনাম" else "Video title",
    val videoDescLabel: String = if (isBengali) "বিবরণ" else "Description",
    val selectCategory: String = if (isBengali) "ক্যাটাগরি নির্বাচন করুন" else "Select category",
    val pickThumbnail: String = if (isBengali) "থাম্বনেইল নির্বাচন করুন" else "Pick thumbnail",
    val pickVideoFile: String = if (isBengali) "ভিডিও ফাইল যোগ করুন (ঐচ্ছিক)" else "Attach video file (optional)",
    val videoSelected: String = if (isBengali) "ভিডিও ফাইল যুক্ত হয়েছে" else "Video file attached",
    val uploadAsShort: String = if (isBengali) "শর্টস হিসেবে আপলোড করুন" else "Upload as Short",
    val publishButton: String = if (isBengali) "আপলোড করুন" else "Publish Video",
    val uploadSuccess: String = if (isBengali) "ভিডিও সফলভাবে আপলোড হয়েছে!" else "Video uploaded successfully!",
    val titleRequired: String = if (isBengali) "অনুগ্রহ করে ভিডিওর শিরোনাম লিখুন" else "Please enter a video title",
    val allChannels: String = if (isBengali) "সব চ্যানেল" else "All channels",
    val noSubscriptionsTitle: String = if (isBengali) "কোনো চ্যানেল সাবস্ক্রাইব করা নেই" else "No subscribed channels yet",
    val noSubscriptionsDesc: String = if (isBengali) "আপনার প্রিয় চ্যানেলগুলো সাবস্ক্রাইব করলে নতুন ভিডিও এখানে দেখাবে।" else "Subscribe to channels to see their latest videos here.",
    val myVideos: String = if (isBengali) "আমার ভিডিও" else "My Videos",
    val history: String = if (isBengali) "ইতিহাস" else "History",
    val likedVideos: String = if (isBengali) "লাইক করা ভিডিও" else "Liked Videos",
    val downloads: String = if (isBengali) "ডাউনলোড" else "Downloads",
    val settings: String = if (isBengali) "সেটিংস" else "Settings",
    val viewAll: String = if (isBengali) "সব দেখুন" else "View all",
    val account: String = if (isBengali) "অ্যাকাউন্ট" else "Account",
    val privacy: String = if (isBengali) "প্রাইভেসি" else "Privacy",
    val privateHistory: String = if (isBengali) "ইতিহাস গোপন রাখুন" else "Pause watch history",
    val clearHistory: String = if (isBengali) "ইতিহাস মুছে ফেলুন" else "Clear watch history",
    val language: String = if (isBengali) "ভাষা" else "Language",
    val darkMode: String = if (isBengali) "ডার্ক মোড" else "Dark mode",
    val notifications: String = if (isBengali) "নোটিফিকেশন" else "Notifications",
    val logout: String = if (isBengali) "লগ আউট" else "Log out",
    val cancel: String = if (isBengali) "বাতিল" else "Cancel",
    val save: String = if (isBengali) "সংরক্ষণ" else "Save",
    val confirm: String = if (isBengali) "নিশ্চিত করুন" else "Confirm",
    val logoutConfirm: String = if (isBengali) "আপনি কি আপনার অ্যাকাউন্ট থেকে লগ আউট করতে চান?" else "Are you sure you want to log out?",
    val signInAgain: String = if (isBengali) "আবার প্রবেশ করুন" else "Sign in again",
    val signedOutTitle: String = if (isBengali) "আপনি লগ আউট করেছেন" else "You are signed out",
    val signedOutDesc: String = if (isBengali) "আপনার ভিডিও, ইতিহাস ও সাবস্ক্রিপশন দেখতে আবার লগ ইন করুন।" else "Sign back in to access your videos, history, and subscriptions.",
    val emptySearch: String = if (isBengali) "কোনো ভিডিও পাওয়া যায়নি" else "No videos found",
    val delete: String = if (isBengali) "মুছে ফেলুন" else "Delete",
    val offlineSavedMsg: String = if (isBengali) "অফলাইনে দেখার জন্য ডাউনলোড হয়েছে" else "Saved for offline viewing",
    val offlineRemovedMsg: String = if (isBengali) "ডাউনলোড থেকে সরানো হয়েছে" else "Removed from downloads",
    val historyClearedMsg: String = if (isBengali) "দেখার ইতিহাস মুছে ফেলা হয়েছে" else "Watch history cleared",
    val localDataNote: String = if (isBengali) "সব ডেটা আপনার ফোনেই নিরাপদে সংরক্ষিত আছে।" else "All data is stored locally on your device."
)

object Formatters {
    private val bnDigits = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )

    fun String.toBengaliDigits(isBengali: Boolean): String =
        if (!isBengali) this else buildString(length) {
            for (ch in this@toBengaliDigits) append(bnDigits[ch] ?: ch)
        }

    fun formatCount(count: Long, isBengali: Boolean): String {
        val raw = when {
            count >= 1_000_000 -> {
                val valNum = count / 1_000_000.0
                if (valNum % 1.0 == 0.0) "${valNum.toInt()}${if (isBengali) " মি." else "M"}"
                else String.format("%.1f%s", valNum, if (isBengali) " মি." else "M")
            }
            count >= 100_000 && isBengali -> {
                val lakh = count / 100_000.0
                String.format("%.1f লাখ", lakh).replace(".0 ", " ")
            }
            count >= 1_000 -> {
                val k = count / 1_000.0
                if (k >= 100 || k % 1.0 == 0.0) "${k.toInt()}${if (isBengali) " হা." else "K"}"
                else String.format("%.1f%s", k, if (isBengali) " হা." else "K")
            }
            else -> count.toString()
        }
        return raw.toBengaliDigits(isBengali)
    }

    fun formatDuration(seconds: Int, isBengali: Boolean): String {
        val safe = seconds.coerceAtLeast(0)
        val m = safe / 60
        val s = safe % 60
        return String.format("%d:%02d", m, s).toBengaliDigits(isBengali)
    }
}
