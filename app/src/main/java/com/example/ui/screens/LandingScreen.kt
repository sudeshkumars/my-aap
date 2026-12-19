package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Hiking
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ActivityCategory
import com.example.data.ActivityItem
import com.example.data.StitchAssets
import com.example.ui.components.EditorialActivityCard
import com.example.ui.components.KrewtideBrandLogo
import com.example.ui.components.KrewtideRemoteImage
import com.example.ui.components.MemberAvatar
import com.example.ui.theme.KrewtideThemeTokens

private data class LandingCategoryChip(
    val category: ActivityCategory,
    val icon: ImageVector,
)

@Composable
fun LandingScreen(
    featuredActivities: List<ActivityItem>,
    onSignUpClick: () -> Unit,
    onExploreClick: (String) -> Unit,
    onCategoryClick: (ActivityCategory) -> Unit,
    onOpenHomeClick: () -> Unit,
    onActivityClick: (String) -> Unit,
    onToggleDarkMode: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    val heroScrim = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF0A1428).copy(alpha = 0.72f),
                0.35f to Color(0xFF0A1428).copy(alpha = 0.28f),
                0.62f to Color(0xFF0A1428).copy(alpha = 0.80f),
                1.0f to Color(0xFF0A1428).copy(alpha = 0.98f),
            )
        )
    }

    val categories = remember {
        listOf(
            LandingCategoryChip(ActivityCategory.SPORTS, Icons.Rounded.SportsSoccer),
            LandingCategoryChip(ActivityCategory.OUTDOOR, Icons.Rounded.Hiking),
            LandingCategoryChip(ActivityCategory.SOCIAL, Icons.Rounded.LocalCafe),
            LandingCategoryChip(ActivityCategory.EVENTS, Icons.Rounded.ConfirmationNumber),
            LandingCategoryChip(ActivityCategory.FITNESS, Icons.Rounded.DirectionsRun),
            LandingCategoryChip(ActivityCategory.LEARNING, Icons.Rounded.PhotoCamera),
        )
    }

    val featured = remember(featuredActivities) { featuredActivities.take(3) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        // Full-bleed Immersive Poster Hero
        item(key = "hero_poster") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(540.dp)
                    .background(Color(0xFF0A1428)),
            ) {
                KrewtideRemoteImage(
                    imageUrl = StitchAssets.HERO_KOCHI_CREW,
                    fallbackRes = R.drawable.img_hero_kochi_crew,
                    contentDescription = "Krewtide crew outdoors in Kochi",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(heroScrim),
                )

                // Floating Top Brand Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KrewtideBrandLogo(compact = true, inverted = true)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (onToggleDarkMode != null) {
                            IconButton(
                                onClick = onToggleDarkMode,
                                modifier = Modifier.testTag("landing_theme_toggle"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (ext.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                        contentDescription = if (ext.isDark) "Switch to light mode" else "Switch to dark mode",
                                        tint = if (ext.isDark) ext.electricLime else Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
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
                                    text = "KOCHI · LIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.7.sp,
                                    ),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }

                // Bottom Poster Copy & CTAs
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = buildAnnotatedString {
                            append("Your next\nadventure starts\nwith ")
                            withStyle(SpanStyle(color = ext.electricLime)) {
                                append("people.")
                            }
                        },
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 38.sp,
                            lineHeight = 42.sp,
                            letterSpacing = (-1.1).sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                    )

                    Text(
                        text = "Turf football, sunrise rides, Fort Kochi photo walks, and Sunday filter coffee with verified local hosts.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.84f),
                    )

                    // Overlapping crew avatar stack
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(modifier = Modifier.width(74.dp).height(32.dp)) {
                            MemberAvatar("AM", null, "Arjun", size = 30.dp, borderColor = Color(0xFF0A1428), borderWidth = 2.dp)
                            MemberAvatar("MN", null, "Meera", size = 30.dp, borderColor = Color(0xFF0A1428), borderWidth = 2.dp, modifier = Modifier.offset(x = 20.dp))
                            MemberAvatar("RK", null, "Rohan", size = 30.dp, useLimeAccent = true, borderColor = Color(0xFF0A1428), borderWidth = 2.dp, modifier = Modifier.offset(x = 40.dp))
                        }
                        Text(
                            text = "1,420+ active crew members",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onOpenHomeClick,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.electricLime,
                                contentColor = ext.onElectricLime,
                            ),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(52.dp)
                                .testTag("landing_open_member_home_top"),
                        ) {
                            Text(
                                text = "Explore Kochi",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.padding(start = 6.dp).size(18.dp),
                            )
                        }
                        OutlinedButton(
                            onClick = onSignUpClick,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White.copy(alpha = 0.12f),
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(0.9f)
                                .height(52.dp)
                                .testTag("landing_signup_button"),
                        ) {
                            Text(
                                text = "Sign Up",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
        }

        // Category Quick Rail
        item(key = "landing_categories") {
            Column(
                modifier = Modifier.padding(top = 24.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Pick your vibe",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "28 live",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ext.categoryOrange,
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    categories.forEach { tile ->
                        Surface(
                            onClick = { onCategoryClick(tile.category) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ext.categoryOrangeSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = tile.icon,
                                        contentDescription = null,
                                        tint = ext.onCategoryOrangeSoft,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Text(
                                    text = tile.category.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Section Header
        item(key = "featured_header") {
            Column(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Happening this weekend",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Open slots near Kakkanad, Edappally & Fort Kochi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Individual Lazy Items for smooth recycling
        items(featured, key = { "landing_feat_${it.id}" }) { activity ->
            EditorialActivityCard(
                item = activity,
                height = 236.dp,
                onClick = { onActivityClick(activity.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 7.dp),
            )
        }

        // Compact How It Works Strip
        item(key = "how_it_works") {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = ext.heroSurface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "How Krewtide works",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        listOf(
                            Triple(Icons.Outlined.Explore, "Discover nearby plans", "Sports, outdoor rides, photo walks & coffee."),
                            Triple(Icons.Outlined.VerifiedUser, "Request to join", "Verified hosts keep every crew safe and balanced."),
                            Triple(Icons.Outlined.Forum, "Chat & show up", "Unlock group chat the second you're approved."),
                        ).forEach { (icon, title, desc) ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ext.electricLime.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = ext.electricLime,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { onExploreClick("") },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.electricLime,
                                contentColor = ext.onElectricLime,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .navigationBarsPadding()
                                .testTag("landing_explore_header_button"),
                        ) {
                            Text(
                                text = "Browse All Activities",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
        }
    }
}
