package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.data.ActivityItem
import com.example.data.JoinStatus
import com.example.ui.components.CrewSlotProgressBar
import com.example.ui.components.KrewtideRemoteImage
import com.example.ui.components.MemberAvatar
import com.example.ui.components.SuccessBadge
import com.example.ui.theme.KrewtideThemeTokens
import com.example.ui.theme.MonoLabelStyle
import com.example.ui.theme.MonoPriceStyle

@Composable
fun ActivityDetailsScreen(
    activity: ActivityItem,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleJoinRequest: () -> Unit,
    onOpenChat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    val heroScrim = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.Black.copy(alpha = 0.52f),
                0.32f to Color.Transparent,
                0.72f to Color.Transparent,
                1.0f to Color(0xFF0A1428).copy(alpha = 0.65f),
            )
        )
    }

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            // Full-bleed edge-to-edge hero cover + overlapping rounded cream sheet
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp),
                    ) {
                        KrewtideRemoteImage(
                            imageUrl = activity.imageUrl,
                            fallbackRes = activity.fallbackRes,
                            contentDescription = activity.title,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(heroScrim),
                        )

                        // Floating translucent Back + Bookmark controls
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("details_back_button"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0F1C36).copy(alpha = 0.62f))
                                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }

                            IconButton(
                                onClick = onToggleBookmark,
                                modifier = Modifier.testTag("details_bookmark_button"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (activity.isBookmarked) ext.electricLime
                                            else Color(0xFF0F1C36).copy(alpha = 0.62f)
                                        )
                                        .border(
                                            1.dp,
                                            if (activity.isBookmarked) ext.electricLime else Color.White.copy(alpha = 0.22f),
                                            CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (activity.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = if (activity.isBookmarked) "Remove bookmark" else "Save activity",
                                        tint = if (activity.isBookmarked) ext.onElectricLime else Color.White,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }

                        // Floating category tag resting above sheet edge
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 20.dp, end = 20.dp, bottom = 40.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ext.electricLime,
                                contentColor = ext.onElectricLime,
                            ) {
                                Text(
                                    text = activity.category.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp,
                                    ),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF0F1C36).copy(alpha = 0.72f),
                                contentColor = Color.White,
                            ) {
                                Text(
                                    text = activity.skillLevel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }

                    // Overlapping cream sheet header
                    Surface(
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 282.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = activity.title,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.5).sp,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = activity.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // 2x2 Tonal Info Tiles + Cost Strip
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DetailInfoTile(
                            icon = Icons.Outlined.CalendarToday,
                            label = "DATE",
                            value = activity.dateDisplay,
                            subValue = activity.dateFullDisplay,
                            modifier = Modifier.weight(1f),
                        )
                        DetailInfoTile(
                            icon = Icons.Outlined.Schedule,
                            label = "TIME",
                            value = activity.timeDisplay.substringBefore(" –"),
                            subValue = activity.timeDisplay,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DetailInfoTile(
                            icon = Icons.Outlined.LocationOn,
                            label = "MEETUP",
                            value = activity.area,
                            subValue = "${activity.venue} · ${activity.distanceKm} km",
                            modifier = Modifier.weight(1f),
                        )
                        DetailInfoTile(
                            icon = null,
                            label = "ENTRY",
                            value = activity.costLabel,
                            subValue = activity.costNote,
                            accentValue = activity.isFree,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Host Profile Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            MemberAvatar(
                                initials = activity.hostInitials,
                                avatarUrl = activity.hostAvatarUrl,
                                contentDescription = activity.hostName,
                                size = 54.dp,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = activity.hostName,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    if (activity.isHostVerified) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = "Verified Host",
                                            tint = ext.success,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "${activity.hostActivitiesCount} hosted · ${activity.hostRating} ★ (${activity.hostReviewCount} reviews)",
                                    style = MonoLabelStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = activity.hostApprovalEta,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
            }

            // Crew Joined Card with Progress Bar & Overlapping Avatar Stack
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Crew Going (${activity.joinedCount}/${activity.maxParticipants})",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Surface(
                                shape = CircleShape,
                                color = ext.electricLimeSoft,
                                contentColor = ext.onElectricLimeSoft,
                            ) {
                                Text(
                                    text = "${activity.slotsLeft} left",
                                    style = MonoPriceStyle.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        CrewSlotProgressBar(
                            joined = activity.joinedCount,
                            max = activity.maxParticipants,
                            barColor = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        )

                        // Overlapping avatar preview strip
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(modifier = Modifier.height(34.dp)) {
                                activity.participants.take(5).forEachIndexed { idx, member ->
                                    MemberAvatar(
                                        initials = member.initials,
                                        avatarUrl = member.avatarUrl,
                                        contentDescription = member.name,
                                        size = 34.dp,
                                        borderColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        borderWidth = 2.dp,
                                        modifier = Modifier.offset(x = (idx * 22).dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.size(((activity.participants.take(5).size - 1).coerceAtLeast(0) * 22).dp, 1.dp))
                            Text(
                                text = "${activity.participants.firstOrNull()?.name?.substringBefore(" ") ?: "Host"} & ${activity.joinedCount - 1} others locked in",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            activity.participants.forEachIndexed { idx, member ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    MemberAvatar(
                                        initials = member.initials,
                                        avatarUrl = member.avatarUrl,
                                        contentDescription = member.name,
                                        size = 40.dp,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = member.name,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = member.roleLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (member.isHost) {
                                        SuccessBadge(text = "Host")
                                    }
                                }
                                if (idx < activity.participants.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                        modifier = Modifier.padding(start = 52.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Safety & Guidelines Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Safety & guidelines",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        activity.rules.forEach { rule ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 7.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(ext.categoryOrange),
                                )
                                Text(
                                    text = rule,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Action Bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = activity.costLabel,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = when (activity.joinStatus) {
                                JoinStatus.APPROVED -> "You're in"
                                JoinStatus.PENDING -> "Pending approval"
                                JoinStatus.NONE -> "${activity.slotsLeft} slots open"
                            },
                            style = MonoLabelStyle,
                            color = when (activity.joinStatus) {
                                JoinStatus.APPROVED -> ext.success
                                JoinStatus.PENDING -> ext.categoryOrange
                                JoinStatus.NONE -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }

                    when (activity.joinStatus) {
                        JoinStatus.APPROVED -> {
                            Button(
                                onClick = onOpenChat,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("details_open_chat_button"),
                            ) {
                                Icon(Icons.Outlined.Forum, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("  Open Crew Chat", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                        JoinStatus.PENDING -> {
                            Button(
                                onClick = onToggleJoinRequest,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("details_join_button"),
                            ) {
                                Text("Withdraw Request", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                        JoinStatus.NONE -> {
                            Button(
                                onClick = onToggleJoinRequest,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ext.electricLime,
                                    contentColor = ext.onElectricLime,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("details_join_button"),
                            ) {
                                Text("Request to Join", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoTile(
    icon: ImageVector?,
    label: String,
    value: String,
    subValue: String,
    accentValue: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ext.categoryOrange,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = label,
                    style = MonoLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (accentValue) ext.success else MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subValue,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
