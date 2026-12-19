package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.ActivityItem
import com.example.data.JoinStatus
import com.example.ui.theme.KrewtideThemeTokens
import com.example.ui.theme.MonoLabelStyle
import com.example.ui.theme.MonoPriceStyle

@Composable
fun KrewtideBrandLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    inverted: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val ext = KrewtideThemeTokens.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (onClick != null) Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onClick) else Modifier
            )
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 28.dp else 32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (inverted) ext.electricLime else MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "K",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (inverted) ext.onElectricLime else ext.electricLime,
            )
        }
        Text(
            text = "KREWTIDE",
            style = (if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge)
                .copy(letterSpacing = 0.6.sp, fontWeight = FontWeight.Bold),
            color = if (inverted) Color.White else MaterialTheme.colorScheme.primary,
            maxLines = 1,
        )
    }
}

/**
 * Fast, off-main-thread image renderer using Coil + optimized nodpi drawables.
 * Avoids synchronous full-res painterResource() stalls and blocking remote fetches.
 */
@Composable
fun KrewtideRemoteImage(
    imageUrl: String?,
    @DrawableRes fallbackRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val request = remember(fallbackRes, context) {
        ImageRequest.Builder(context)
            .data(fallbackRes)
            .allowRgb565(true)
            .crossfade(false)
            .memoryCacheKey("local_nodpi_$fallbackRes")
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainer),
    )
}

@Composable
fun MemberAvatar(
    initials: String,
    avatarUrl: String?,
    contentDescription: String,
    size: Dp = 40.dp,
    useLimeAccent: Boolean = false,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 0.dp,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    val palette = remember(initials, useLimeAccent) {
        if (useLimeAccent) {
            ext.electricLime to ext.onElectricLime
        } else {
            when (initials.hashCode().and(3)) {
                0 -> Color(0xFF0F1C36) to Color(0xFFB8F226)
                1 -> Color(0xFFF26B3A) to Color(0xFFFFFFFF)
                2 -> Color(0xFF1B6E3A) to Color(0xFFDCFCE7)
                else -> Color(0xFF24304B) to Color(0xFFEDF0FF)
            }
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.first)
            .then(
                if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials.take(2).uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).coerceIn(10f, 24f).sp,
            ),
            color = palette.second,
        )
    }
}

@Composable
fun KrewtideAppTopBar(
    avatarUrl: String,
    userInitials: String,
    unreadCount: Int,
    isNotificationsActive: Boolean = false,
    isProfileActive: Boolean = false,
    onLogoClick: () -> Unit,
    onCreateClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onToggleDarkMode: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                KrewtideBrandLogo(compact = true, onClick = onLogoClick)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    Surface(
                        onClick = onCreateClick,
                        shape = CircleShape,
                        color = ext.electricLime,
                        contentColor = ext.onElectricLime,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("top_create_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Host",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                            )
                        }
                    }

                    if (onToggleDarkMode != null) {
                        IconButton(
                            onClick = onToggleDarkMode,
                            modifier = Modifier.testTag("top_theme_toggle"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (ext.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = if (ext.isDark) "Switch to light mode" else "Switch to dark mode",
                                    tint = if (ext.isDark) ext.electricLime else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }

                    Box(contentAlignment = Alignment.TopEnd) {
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.testTag("top_notifications_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isNotificationsActive) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceContainerLow
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = if (isNotificationsActive) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (unreadCount > 0 && !isNotificationsActive) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 9.dp, end = 9.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(ext.categoryOrange)
                                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onProfileClick)
                            .padding(3.dp)
                            .testTag("top_profile_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        MemberAvatar(
                            initials = userInitials,
                            avatarUrl = avatarUrl,
                            contentDescription = "Your profile",
                            size = 36.dp,
                            borderColor = if (isProfileActive) MaterialTheme.colorScheme.primary else Color.Transparent,
                            borderWidth = if (isProfileActive) 2.dp else 0.dp,
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
        }
    }
}

@Composable
fun CategoryPill(
    text: String,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = ext.categoryOrangeSoft,
        contentColor = ext.onCategoryOrangeSoft,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            maxLines = 1,
        )
    }
}

@Composable
fun PricePill(
    costLabel: String,
    accentLime: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = if (accentLime) ext.electricLime else ext.heroSurface.copy(alpha = 0.92f),
        contentColor = if (accentLime) ext.onElectricLime else Color.White,
    ) {
        Text(
            text = costLabel,
            style = MonoPriceStyle.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            maxLines = 1,
        )
    }
}

@Composable
fun SoftLimeBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = ext.electricLimeSoft,
        contentColor = ext.onElectricLimeSoft,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
        )
    }
}

@Composable
fun SuccessBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = ext.successContainer,
        contentColor = ext.onSuccessContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
        )
    }
}

@Composable
fun CrewSlotProgressBar(
    joined: Int,
    max: Int,
    barColor: Color = KrewtideThemeTokens.colors.electricLime,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    modifier: Modifier = Modifier,
) {
    val ratio = remember(joined, max) {
        if (max <= 0) 0f else (joined.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(ratio)
                .clip(CircleShape)
                .background(barColor),
        )
    }
}

/**
 * High-contrast editorial photo card with bottom scrim gradient and overlaid metadata.
 * Replaces dull white-box stacked cards for Home carousels and Explore feeds.
 */
@Composable
fun EditorialActivityCard(
    item: ActivityItem,
    height: Dp = 248.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    val scrimBrush = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.Black.copy(alpha = 0.18f),
                0.40f to Color.Transparent,
                0.70f to Color(0xFF0A1428).copy(alpha = 0.72f),
                1.0f to Color(0xFF0A1428).copy(alpha = 0.94f),
            )
        )
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0F1C36),
        modifier = modifier
            .height(height)
            .testTag("activity_card_${item.id}"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            KrewtideRemoteImage(
                imageUrl = item.imageUrl,
                fallbackRes = item.fallbackRes,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimBrush),
            )

            // Top floating chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                    contentColor = Color(0xFF0F1C36),
                ) {
                    Text(
                        text = item.category.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                PricePill(costLabel = item.costLabel, accentLime = item.isFree)
            }

            // Bottom editorial overlay
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.3).sp,
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${item.venue} · ${item.dateDisplay} · ${item.timeDisplay.substringBefore(" –")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.84f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(ext.electricLime),
                        )
                        Text(
                            text = "${item.slotsLeft} slots left",
                            style = MonoLabelStyle.copy(fontWeight = FontWeight.SemiBold),
                            color = ext.electricLime,
                        )
                    }
                    Text(
                        text = "${item.joinedCount}/${item.maxParticipants} going",
                        style = MonoLabelStyle,
                        color = Color.White.copy(alpha = 0.82f),
                    )
                }
            }
        }
    }
}

@Composable
fun ActivityCard(
    item: ActivityItem,
    showDistance: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) = EditorialActivityCard(
    item = item,
    height = 244.dp,
    onClick = onClick,
    modifier = modifier.fillMaxWidth(),
)

@Composable
fun NumberedTrendingRow(
    index: Int,
    item: ActivityItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = index.toString().padStart(2, '0'),
                style = MonoPriceStyle.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                color = ext.categoryOrange,
                modifier = Modifier.width(24.dp),
            )
            KrewtideRemoteImage(
                imageUrl = item.imageUrl,
                fallbackRes = item.fallbackRes,
                contentDescription = item.title,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp)),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "${item.category.label.uppercase()} · ${item.costLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.5.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${item.area} · ${item.dateDisplay} · ${item.slotsLeft} left",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun CompactActivityCard(
    item: ActivityItem,
    metaLabel: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            KrewtideRemoteImage(
                imageUrl = item.imageUrl,
                fallbackRes = item.fallbackRes,
                contentDescription = item.title,
                modifier = Modifier
                    .width(86.dp)
                    .height(74.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = metaLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun UpcomingCrewCard(
    item: ActivityItem,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    val isApproved = item.joinStatus == JoinStatus.APPROVED
    val stripeColor = if (isApproved) ext.success else ext.categoryOrange

    Surface(
        onClick = onActionClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Sharp vertical accent bar
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(114.dp)
                    .background(stripeColor),
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (isApproved) {
                        SuccessBadge(text = "Approved · Going")
                    } else {
                        SoftLimeBadge(text = "Pending Review")
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${item.dateDisplay} · ${item.timeDisplay.substringBefore(" –")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
                MemberAvatar(
                    initials = item.hostInitials,
                    avatarUrl = item.hostAvatarUrl,
                    contentDescription = "Host ${item.hostName}",
                    size = 42.dp,
                )
            }
        }
    }
}
