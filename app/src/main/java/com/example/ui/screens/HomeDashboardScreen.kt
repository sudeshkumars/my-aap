package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Hiking
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityCategory
import com.example.data.JoinStatus
import com.example.ui.KrewtideUiState
import com.example.ui.components.EditorialActivityCard
import com.example.ui.components.KrewtideRemoteImage
import com.example.ui.components.NumberedTrendingRow
import com.example.ui.components.UpcomingCrewCard
import com.example.ui.theme.KrewtideThemeTokens
import com.example.ui.theme.MonoLabelStyle

private data class HomeCatTile(
    val label: String,
    val category: ActivityCategory,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
)

@Composable
fun HomeDashboardScreen(
    state: KrewtideUiState,
    onCitySelected: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onCategoryClick: (ActivityCategory?) -> Unit,
    onExploreClick: () -> Unit,
    onActivityClick: (String) -> Unit,
    onOpenChatForActivity: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    var cityMenuExpanded by remember { mutableStateOf(false) }

    val catTiles = remember(ext.isDark) {
        if (ext.isDark) {
            listOf(
                HomeCatTile("Sports", ActivityCategory.SPORTS, Icons.Rounded.SportsSoccer, Color(0xFFFFB59D), Color(0xFF3A1E15)),
                HomeCatTile("Outdoor", ActivityCategory.OUTDOOR, Icons.Rounded.Hiking, Color(0xFF86EFAC), Color(0xFF132E20)),
                HomeCatTile("Social", ActivityCategory.SOCIAL, Icons.Rounded.LocalCafe, Color(0xFFFCD34D), Color(0xFF332610)),
                HomeCatTile("Fitness", ActivityCategory.FITNESS, Icons.Rounded.DirectionsRun, Color(0xFFD7FF82), Color(0xFF25320C)),
                HomeCatTile("Learning", ActivityCategory.LEARNING, Icons.Rounded.PhotoCamera, Color(0xFF93C5FD), Color(0xFF162440)),
            )
        } else {
            listOf(
                HomeCatTile("Sports", ActivityCategory.SPORTS, Icons.Rounded.SportsSoccer, Color(0xFF832700), Color(0xFFFFEDE8)),
                HomeCatTile("Outdoor", ActivityCategory.OUTDOOR, Icons.Rounded.Hiking, Color(0xFF14532D), Color(0xFFDCFCE7)),
                HomeCatTile("Social", ActivityCategory.SOCIAL, Icons.Rounded.LocalCafe, Color(0xFF4B2800), Color(0xFFFEF3C7)),
                HomeCatTile("Fitness", ActivityCategory.FITNESS, Icons.Rounded.DirectionsRun, Color(0xFF253500), Color(0xFFECFAC2)),
                HomeCatTile("Learning", ActivityCategory.LEARNING, Icons.Rounded.PhotoCamera, Color(0xFF1E3A8A), Color(0xFFDBEAFE)),
            )
        }
    }

    val upcoming = remember(state.activities) {
        state.activities.filter { it.joinStatus == JoinStatus.APPROVED || it.joinStatus == JoinStatus.PENDING }
    }
    val nextSpotlight = remember(upcoming, state.activities) {
        upcoming.firstOrNull { it.joinStatus == JoinStatus.APPROVED } ?: state.activities.first()
    }
    val recommended = remember(state.activities) {
        val ids = setOf("turf_7v7", "filter_coffee_chat", "athirappilly_ride", "badminton_doubles")
        state.activities.filter { it.id in ids }.ifEmpty { state.activities.take(3) }
    }
    val trending = remember(state.activities) {
        state.activities.take(3)
    }

    val spotlightScrim = remember(ext.heroSurface) {
        Brush.horizontalGradient(
            colorStops = arrayOf(
                0.0f to ext.heroSurface,
                0.56f to ext.heroSurface.copy(alpha = 0.90f),
                1.0f to ext.heroSurface.copy(alpha = 0.35f),
            )
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        // Editorial Greeting + Quick Search Trigger
        item(key = "home_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { cityMenuExpanded = true }
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Selected city",
                                tint = ext.categoryOrange,
                                modifier = Modifier.size(17.dp),
                            )
                            Text(
                                text = state.selectedCity,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = cityMenuExpanded,
                            onDismissRequest = { cityMenuExpanded = false },
                        ) {
                            listOf("Kochi · Ernakulam", "Bengaluru", "Mumbai").forEach { city ->
                                DropdownMenuItem(
                                    text = { Text(city) },
                                    onClick = {
                                        onCitySelected(city)
                                        cityMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onExploreClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("home_search_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search activities",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Search",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Hey ${state.userProfile.name.substringBefore(" ")},",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "14 new crews near you.",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.7).sp,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Next Up Dark Navy Spotlight Card
        item(key = "home_spotlight") {
            Surface(
                onClick = { onActivityClick(nextSpotlight.id) },
                shape = RoundedCornerShape(24.dp),
                color = ext.heroSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .padding(horizontal = 20.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    KrewtideRemoteImage(
                        imageUrl = nextSpotlight.imageUrl,
                        fallbackRes = nextSpotlight.fallbackRes,
                        contentDescription = nextSpotlight.title,
                        modifier = Modifier
                            .width(210.dp)
                            .fillMaxSize()
                            .align(Alignment.CenterEnd),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(spotlightScrim),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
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
                                text = "NEXT UP · ${nextSpotlight.dateDisplay.uppercase()}",
                                style = MonoLabelStyle.copy(fontWeight = FontWeight.Bold),
                                color = ext.electricLime,
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = nextSpotlight.title,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                            )
                            Text(
                                text = "${nextSpotlight.venue} · ${nextSpotlight.timeDisplay.substringBefore(" –")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.80f),
                            )
                        }

                        Surface(
                            onClick = { onOpenChatForActivity(nextSpotlight.id) },
                            shape = CircleShape,
                            color = ext.electricLime,
                            contentColor = ext.onElectricLime,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "Open Crew Chat",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category Icon Rail
        item(key = "home_cats") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                catTiles.forEach { tile ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onCategoryClick(tile.category) }
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(tile.bg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = tile.icon,
                                contentDescription = tile.label,
                                tint = tile.tint,
                                modifier = Modifier.size(25.dp),
                            )
                        }
                        Text(
                            text = tile.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        // Picked For You Horizontal Carousel
        item(key = "picked_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = ext.categoryOrange,
                        modifier = Modifier.size(19.dp),
                    )
                    Text(
                        text = "Picked for you",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                TextButton(onClick = onExploreClick) {
                    Text("See all", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item(key = "picked_carousel") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(recommended, key = { "carousel_${it.id}" }) { activity ->
                    EditorialActivityCard(
                        item = activity,
                        height = 290.dp,
                        onClick = { onActivityClick(activity.id) },
                        modifier = Modifier.width(268.dp),
                    )
                }
            }
        }

        // Your Upcoming Crew
        item(key = "upcoming_header") {
            Text(
                text = "Your schedule",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 10.dp),
            )
        }

        items(upcoming, key = { "upcoming_${it.id}" }) { activity ->
            UpcomingCrewCard(
                item = activity,
                onActionClick = { onActivityClick(activity.id) },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
            )
        }

        // Trending Numbered List
        item(key = "trending_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 24.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Trending in Kochi",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                TextButton(onClick = onExploreClick) {
                    Text("Map", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        itemsIndexed(trending, key = { _, it -> "trend_${it.id}" }) { idx, activity ->
            NumberedTrendingRow(
                index = idx + 1,
                item = activity,
                onClick = { onActivityClick(activity.id) },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
            )
        }
    }
}
