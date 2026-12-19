package com.example.data

import androidx.annotation.DrawableRes

enum class ActivityCategory(val label: String, val filterKey: String) {
    SPORTS("Sports", "sports"),
    OUTDOOR("Outdoor", "outdoor"),
    EVENTS("Events", "events"),
    SOCIAL("Social", "social"),
    FITNESS("Fitness", "fitness"),
    LEARNING("Learning", "learning"),
}

enum class DateFilter(val label: String) {
    ANY("Any date"),
    WEEKEND("This weekend"),
    SATURDAY("Sat, 20 Dec"),
    SUNDAY("Sun, 21 Dec"),
}

enum class CostFilter(val label: String) {
    ALL("Free & Paid"),
    FREE("Free only"),
    PAID("Paid only"),
}

enum class JoinStatus(val badgeText: String) {
    NONE("Open"),
    PENDING("Host Review Pending"),
    APPROVED("Approved"),
}

data class Participant(
    val id: String,
    val name: String,
    val initials: String,
    val roleLabel: String,
    val avatarUrl: String? = null,
    val isHost: Boolean = false,
)

data class ActivityItem(
    val id: String,
    val title: String,
    val category: ActivityCategory,
    val subCategory: String,
    val skillLevel: String,
    val venue: String,
    val area: String,
    val addressLine: String,
    val distanceKm: Double,
    val dateTag: String, // "saturday" or "sunday"
    val dateDisplay: String,
    val timeDisplay: String,
    val dateFullDisplay: String,
    val costAmount: Int, // 0 for free
    val costLabel: String,
    val costNote: String,
    val maxParticipants: Int,
    val joinedCount: Int,
    val description: String,
    val rules: List<String>,
    val hostName: String,
    val hostInitials: String,
    val hostAvatarUrl: String? = null,
    val hostRating: Double,
    val hostReviewCount: Int,
    val hostActivitiesCount: Int,
    val hostApprovalEta: String,
    val isHostVerified: Boolean,
    val imageUrl: String,
    @DrawableRes val fallbackRes: Int,
    val participants: List<Participant>,
    val joinStatus: JoinStatus = JoinStatus.NONE,
    val isBookmarked: Boolean = false,
    val isHostedByMe: Boolean = false,
    val mapPinX: Float = 0.5f,
    val mapPinY: Float = 0.5f,
) {
    val slotsLeft: Int get() = (maxParticipants - joinedCount).coerceAtLeast(0)
    val isFree: Boolean get() = costAmount == 0
}

data class JoinRequestItem(
    val id: String,
    val activityId: String,
    val applicantName: String,
    val initials: String,
    val avatarUrl: String? = null,
    val area: String,
    val rating: Double,
    val attendedCount: Int,
    val badge: String,
    val message: String,
    val decision: RequestDecision = RequestDecision.PENDING,
)

enum class RequestDecision {
    PENDING,
    APPROVED,
    DECLINED,
}

data class ChatMessage(
    val id: String,
    val senderName: String,
    val senderInitials: String,
    val senderAvatarUrl: String? = null,
    val text: String,
    val timestamp: String,
    val isFromMe: Boolean,
    val isHost: Boolean = false,
)

data class ChatThread(
    val id: String,
    val title: String,
    val subtitleMeta: String,
    val memberCountLabel: String,
    val lastMessagePreview: String,
    val lastTime: String,
    val isGroup: Boolean,
    val activityId: String? = null,
    val imageUrl: String? = null,
    @DrawableRes val fallbackRes: Int? = null,
    val avatarInitials: String = "KT",
    val messages: List<ChatMessage>,
)

enum class NotificationKind {
    APPROVED,
    JOIN_REQUEST,
    REMINDER,
}

data class NotificationItem(
    val id: String,
    val kind: NotificationKind,
    val title: String,
    val body: String,
    val timestamp: String,
    val targetRoute: String,
    val targetActivityId: String? = null,
    val isUnread: Boolean,
)

data class UserProfile(
    val name: String,
    val initials: String,
    val email: String,
    val city: String,
    val neighbourhood: String,
    val bio: String,
    val avatarUrl: String,
    val rating: Double,
    val reviewCount: Int,
    val joinedCount: Int,
    val hostedCount: Int,
    val isVerified: Boolean,
    val interests: Set<String>,
    val showVerifiedBadge: Boolean = true,
    val allowDirectMessages: Boolean = true,
    val blockedUsersCount: Int = 0,
)

data class CreateActivityDraft(
    val title: String = "Sunday Morning Turf 7v7",
    val category: ActivityCategory = ActivityCategory.SPORTS,
    val description: String = "Friendly, fast-paced 7-a-side turf match in Kakkanad. We rotate goalkeepers every 15 minutes so everyone gets plenty of touches.",
    val selectedCoverIndex: Int = 0,
    val date: String = "2026-12-21",
    val time: String = "06:30",
    val venue: String = "Kakkanad Sports Arena, Infopark Expressway",
    val maxParticipants: String = "14",
    val costText: String = "220",
    val skillLevel: String = "Intermediate friendly",
    val rules: String = "Bring turf boots or flat trainers (no metal studs). Cancel at least 6 hours ahead if your plans change.",
)
