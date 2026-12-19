package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.R
import com.example.data.ActivityCategory
import com.example.data.ActivityItem
import com.example.data.ChatMessage
import com.example.data.ChatThread
import com.example.data.CostFilter
import com.example.data.CreateActivityDraft
import com.example.data.DateFilter
import com.example.data.JoinRequestItem
import com.example.data.JoinStatus
import com.example.data.KrewtideSampleData
import com.example.data.NotificationItem
import com.example.data.Participant
import com.example.data.RequestDecision
import com.example.data.StitchAssets
import com.example.data.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class KrewtideUiState(
    val userProfile: UserProfile = KrewtideSampleData.initialProfile,
    val selectedCity: String = "Kochi · Ernakulam",
    val activities: List<ActivityItem> = KrewtideSampleData.initialActivities,
    val joinRequests: List<JoinRequestItem> = KrewtideSampleData.initialJoinRequests,
    val chats: List<ChatThread> = KrewtideSampleData.initialChats,
    val selectedChatId: String = "chat_turf",
    val notifications: List<NotificationItem> = KrewtideSampleData.initialNotifications,
    // Explore filters
    val searchQuery: String = "",
    val selectedCategory: ActivityCategory? = null,
    val dateFilter: DateFilter = DateFilter.ANY,
    val maxDistanceKm: Int = 25,
    val costFilter: CostFilter = CostFilter.ALL,
    val isMapMode: Boolean = false,
    // Create Activity draft
    val createDraft: CreateActivityDraft = CreateActivityDraft(),
    // Transient feedback
    val snackbarMessage: String? = null,
) {
    val unreadNotificationCount: Int get() = notifications.count { it.isUnread }
    val pendingRequestCount: Int get() = joinRequests.count { it.decision == RequestDecision.PENDING }

    val filteredActivities: List<ActivityItem>
        get() {
            val q = searchQuery.trim().lowercase()
            return activities.filter { item ->
                val matchesCat = selectedCategory == null || item.category == selectedCategory
                val matchesQ = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.venue.lowercase().contains(q) ||
                    item.area.lowercase().contains(q) ||
                    item.category.label.lowercase().contains(q) ||
                    item.subCategory.lowercase().contains(q)
                val matchesDate = when (dateFilter) {
                    DateFilter.ANY, DateFilter.WEEKEND -> true
                    DateFilter.SATURDAY -> item.dateTag == "saturday"
                    DateFilter.SUNDAY -> item.dateTag == "sunday"
                }
                val matchesDist = item.distanceKm <= maxDistanceKm.toDouble()
                val matchesCost = when (costFilter) {
                    CostFilter.ALL -> true
                    CostFilter.FREE -> item.isFree
                    CostFilter.PAID -> !item.isFree
                }
                matchesCat && matchesQ && matchesDate && matchesDist && matchesCost
            }
        }

    val upcomingJoinedActivities: List<ActivityItem>
        get() = activities.filter { it.joinStatus == JoinStatus.APPROVED || it.joinStatus == JoinStatus.PENDING }

    val managedActivity: ActivityItem
        get() = activities.firstOrNull { it.id == "turf_7v7" } ?: activities.first()

    val selectedChat: ChatThread
        get() = chats.firstOrNull { it.id == selectedChatId } ?: chats.first()
}

class KrewtideViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(KrewtideUiState())
    val uiState: StateFlow<KrewtideUiState> = _uiState.asStateFlow()

    fun selectCity(city: String) {
        _uiState.update { it.copy(selectedCity = city) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: ActivityCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectDateFilter(filter: DateFilter) {
        _uiState.update { it.copy(dateFilter = filter) }
    }

    fun selectMaxDistance(km: Int) {
        _uiState.update { it.copy(maxDistanceKm = km) }
    }

    fun selectCostFilter(filter: CostFilter) {
        _uiState.update { it.copy(costFilter = filter) }
    }

    fun setMapMode(mapMode: Boolean) {
        _uiState.update { it.copy(isMapMode = mapMode) }
    }

    fun toggleBookmark(activityId: String) {
        _uiState.update { state ->
            val updated = state.activities.map { item ->
                if (item.id == activityId) item.copy(isBookmarked = !item.isBookmarked) else item
            }
            val toggled = updated.firstOrNull { it.id == activityId }
            val msg = if (toggled?.isBookmarked == true) "Activity saved" else "Removed from saved"
            state.copy(activities = updated, snackbarMessage = msg)
        }
    }

    fun toggleJoinRequest(activityId: String) {
        _uiState.update { state ->
            val updated = state.activities.map { item ->
                if (item.id == activityId) {
                    val nextStatus = if (item.joinStatus == JoinStatus.NONE) JoinStatus.PENDING else JoinStatus.NONE
                    item.copy(joinStatus = nextStatus)
                } else {
                    item
                }
            }
            val item = updated.firstOrNull { it.id == activityId }
            val msg = when (item?.joinStatus) {
                JoinStatus.PENDING -> "Join request sent to ${item.hostName}"
                JoinStatus.NONE -> "Join request withdrawn"
                else -> null
            }
            state.copy(activities = updated, snackbarMessage = msg)
        }
    }

    fun decideJoinRequest(requestId: String, approve: Boolean) {
        _uiState.update { state ->
            val target = state.joinRequests.firstOrNull { it.id == requestId } ?: return@update state
            if (target.decision != RequestDecision.PENDING) return@update state

            val updatedRequests = state.joinRequests.map { req ->
                if (req.id == requestId) {
                    req.copy(decision = if (approve) RequestDecision.APPROVED else RequestDecision.DECLINED)
                } else {
                    req
                }
            }

            val updatedActivities = if (approve) {
                state.activities.map { act ->
                    if (act.id == target.activityId) {
                        val newParticipant = Participant(
                            id = "approved_${target.id}",
                            name = target.applicantName,
                            initials = target.initials,
                            roleLabel = "Just approved",
                            avatarUrl = target.avatarUrl,
                        )
                        act.copy(
                            joinedCount = (act.joinedCount + 1).coerceAtMost(act.maxParticipants),
                            participants = act.participants + newParticipant,
                        )
                    } else {
                        act
                    }
                }
            } else {
                state.activities
            }

            state.copy(
                joinRequests = updatedRequests,
                activities = updatedActivities,
                snackbarMessage = if (approve) "${target.applicantName} added to crew" else "Request from ${target.applicantName} declined",
            )
        }
    }

    fun selectChat(chatId: String) {
        _uiState.update { it.copy(selectedChatId = chatId) }
    }

    fun openChatForActivity(activityId: String) {
        _uiState.update { state ->
            val matching = state.chats.firstOrNull { it.activityId == activityId }
            if (matching != null) state.copy(selectedChatId = matching.id) else state
        }
    }

    fun sendMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            val newMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                senderName = state.userProfile.name,
                senderInitials = state.userProfile.initials,
                senderAvatarUrl = state.userProfile.avatarUrl,
                text = trimmed,
                timestamp = "Just now",
                isFromMe = true,
            )
            val updatedChats = state.chats.map { thread ->
                if (thread.id == state.selectedChatId) {
                    thread.copy(
                        messages = thread.messages + newMsg,
                        lastMessagePreview = trimmed,
                        lastTime = "Now",
                    )
                } else {
                    thread
                }
            }
            state.copy(chats = updatedChats)
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isUnread = false) },
                snackbarMessage = "All notifications marked read",
            )
        }
    }

    fun markNotificationRead(notificationId: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map {
                    if (it.id == notificationId) it.copy(isUnread = false) else it
                },
            )
        }
    }

    fun updateEmail(email: String) {
        _uiState.update { it.copy(userProfile = it.userProfile.copy(email = email)) }
    }

    fun toggleInterest(interest: String) {
        _uiState.update { state ->
            val current = state.userProfile.interests
            val next = if (current.contains(interest)) current - interest else current + interest
            state.copy(userProfile = state.userProfile.copy(interests = next))
        }
    }

    fun updateCityAndNeighbourhood(city: String, neighbourhood: String) {
        _uiState.update {
            it.copy(
                userProfile = it.userProfile.copy(city = city, neighbourhood = neighbourhood),
                selectedCity = city.substringBefore(","),
            )
        }
    }

    fun updateBio(bio: String) {
        _uiState.update { it.copy(userProfile = it.userProfile.copy(bio = bio)) }
    }

    fun toggleShowVerifiedBadge(enabled: Boolean) {
        _uiState.update { it.copy(userProfile = it.userProfile.copy(showVerifiedBadge = enabled)) }
    }

    fun toggleAllowDirectMessages(enabled: Boolean) {
        _uiState.update { it.copy(userProfile = it.userProfile.copy(allowDirectMessages = enabled)) }
    }

    fun updateDraft(transform: (CreateActivityDraft) -> CreateActivityDraft) {
        _uiState.update { it.copy(createDraft = transform(it.createDraft)) }
    }

    fun publishDraftActivity(): String {
        val draft = _uiState.value.createDraft
        val newId = "created_${System.currentTimeMillis()}"
        val coverChoices = listOf(
            StitchAssets.IMG_TURF_FOOTBALL to R.drawable.img_turf_football,
            StitchAssets.IMG_ATHIRAPPILLY_RIDE to R.drawable.img_athirappilly_ride,
            StitchAssets.IMG_FORT_KOCHI_WALK to R.drawable.img_fort_kochi_walk,
        )
        val (imgUrl, fallback) = coverChoices.getOrElse(draft.selectedCoverIndex) { coverChoices.first() }
        val parsedCost = draft.costText.filter { it.isDigit() }.toIntOrNull() ?: 0
        val parsedMax = draft.maxParticipants.filter { it.isDigit() }.toIntOrNull()?.coerceIn(2, 50) ?: 14
        val newActivity = ActivityItem(
            id = newId,
            title = draft.title.trim().ifEmpty { "Weekend Crew Activity" },
            category = draft.category,
            subCategory = draft.category.label,
            skillLevel = draft.skillLevel,
            venue = draft.venue.substringBefore(",").trim().ifEmpty { "Kochi Meetup Point" },
            area = draft.venue.substringAfter(",", "Kochi").trim(),
            addressLine = draft.venue.trim().ifEmpty { "Kochi, Kerala" },
            distanceKm = 2.4,
            dateTag = "sunday",
            dateDisplay = "Sun, 21 Dec",
            timeDisplay = "${draft.time.ifEmpty { "06:30" }} IST",
            dateFullDisplay = draft.date.ifEmpty { "Sun, 21 Dec 2026" },
            costAmount = parsedCost,
            costLabel = if (parsedCost == 0) "Free" else "₹$parsedCost",
            costNote = if (parsedCost == 0) "Free community meetup" else "Shared venue split",
            maxParticipants = parsedMax,
            joinedCount = 1,
            description = draft.description.trim().ifEmpty { "Join our crew in Kochi for a great weekend session!" },
            rules = draft.rules.split(".").map { it.trim() }.filter { it.isNotEmpty() },
            hostName = _uiState.value.userProfile.name,
            hostInitials = _uiState.value.userProfile.initials,
            hostAvatarUrl = _uiState.value.userProfile.avatarUrl,
            hostRating = _uiState.value.userProfile.rating,
            hostReviewCount = _uiState.value.userProfile.reviewCount,
            hostActivitiesCount = _uiState.value.userProfile.hostedCount + 1,
            hostApprovalEta = "You are the host",
            isHostVerified = true,
            imageUrl = imgUrl,
            fallbackRes = fallback,
            participants = listOf(
                Participant(
                    id = "host_me",
                    name = _uiState.value.userProfile.name,
                    initials = _uiState.value.userProfile.initials,
                    roleLabel = "Host · Organizer",
                    avatarUrl = _uiState.value.userProfile.avatarUrl,
                    isHost = true,
                ),
            ),
            joinStatus = JoinStatus.APPROVED,
            isHostedByMe = true,
        )
        _uiState.update { state ->
            state.copy(
                activities = listOf(newActivity) + state.activities,
                userProfile = state.userProfile.copy(hostedCount = state.userProfile.hostedCount + 1),
                snackbarMessage = "Activity published to Kochi!",
            )
        }
        return newId
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
