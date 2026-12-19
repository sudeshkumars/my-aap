package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ActivityCategory
import com.example.data.ActivityItem
import com.example.data.CostFilter
import com.example.data.DateFilter
import com.example.ui.KrewtideUiState
import com.example.ui.components.CompactActivityCard
import com.example.ui.components.EditorialActivityCard
import com.example.ui.theme.KrewtideThemeTokens
import com.example.ui.theme.MonoLabelStyle

@Composable
fun ExploreActivitiesScreen(
    state: KrewtideUiState,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (ActivityCategory?) -> Unit,
    onDateFilterChange: (DateFilter) -> Unit,
    onMaxDistanceChange: (Int) -> Unit,
    onCostFilterChange: (CostFilter) -> Unit,
    onMapModeChange: (Boolean) -> Unit,
    onActivityClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    val filtered = remember(
        state.activities,
        state.searchQuery,
        state.selectedCategory,
        state.dateFilter,
        state.maxDistanceKm,
        state.costFilter,
    ) {
        state.filteredActivities
    }

    var dateExpanded by remember { mutableStateOf(false) }
    var distExpanded by remember { mutableStateOf(false) }
    var costExpanded by remember { mutableStateOf(false) }

    val filterCategories = remember {
        listOf(null, ActivityCategory.SPORTS, ActivityCategory.OUTDOOR, ActivityCategory.SOCIAL, ActivityCategory.LEARNING)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        // Compact Search + Segmented Toggle Header
        item(key = "explore_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Explore",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "${filtered.size} ${if (filtered.size == 1) "crew" else "crews"} open in Kochi",
                            style = MonoLabelStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Compact List / Map Pill Switcher
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Row(modifier = Modifier.padding(3.dp)) {
                            Surface(
                                onClick = { onMapModeChange(false) },
                                shape = CircleShape,
                                color = if (!state.isMapMode) MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (!state.isMapMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("explore_list_toggle"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.ViewAgenda, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("List", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            Surface(
                                onClick = { onMapModeChange(true) },
                                shape = CircleShape,
                                color = if (state.isMapMode) MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (state.isMapMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("explore_map_toggle"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("Map", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                // Clean Pill Search Input
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Box(modifier = Modifier.weight(1f).padding(vertical = 10.dp)) {
                            if (state.searchQuery.isEmpty()) {
                                Text(
                                    text = "Football, cycling, Fort Kochi, coffee...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            BasicTextField(
                                value = state.searchQuery,
                                onValueChange = onSearchChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth().testTag("explore_search_input"),
                            )
                        }
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Inline Category Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    filterCategories.forEach { cat ->
                        val active = state.selectedCategory == cat
                        Surface(
                            onClick = { onCategoryChange(cat) },
                            shape = CircleShape,
                            color = if (active) ext.electricLime
                            else MaterialTheme.colorScheme.surfaceContainerLowest,
                            contentColor = if (active) ext.onElectricLime
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text(
                                text = cat?.label ?: "All",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            )
                        }
                    }
                }

                // Subtle Filter Pills Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompactDropdownChip(
                        label = state.dateFilter.label,
                        expanded = dateExpanded,
                        options = DateFilter.entries.map { it.label },
                        onToggle = { dateExpanded = !dateExpanded },
                        onSelect = { index ->
                            onDateFilterChange(DateFilter.entries[index])
                            dateExpanded = false
                        },
                    )
                    CompactDropdownChip(
                        label = "≤ ${state.maxDistanceKm} km",
                        expanded = distExpanded,
                        options = listOf("Within 25 km", "Within 10 km", "Within 5 km"),
                        onToggle = { distExpanded = !distExpanded },
                        onSelect = { index ->
                            onMaxDistanceChange(listOf(25, 10, 5)[index])
                            distExpanded = false
                        },
                    )
                    CompactDropdownChip(
                        label = state.costFilter.label,
                        expanded = costExpanded,
                        options = CostFilter.entries.map { it.label },
                        onToggle = { costExpanded = !costExpanded },
                        onSelect = { index ->
                            onCostFilterChange(CostFilter.entries[index])
                            costExpanded = false
                        },
                    )
                }
            }
        }

        if (state.isMapMode) {
            item(key = "kochi_map_card") {
                KochiStylizedMapCard(
                    activities = filtered,
                    onOpenActivity = onActivityClick,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }
        } else if (filtered.isEmpty()) {
            item(key = "explore_empty") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EventBusy,
                            contentDescription = null,
                            tint = ext.categoryOrange,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = "No matching crews",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Widen your distance filter or clear search.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { "explore_${it.id}" }) { activity ->
                EditorialActivityCard(
                    item = activity,
                    height = 246.dp,
                    onClick = { onActivityClick(activity.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 7.dp),
                )
            }
        }
    }
}

@Composable
private fun CompactDropdownChip(
    label: String,
    expanded: Boolean,
    options: List<String>,
    onToggle: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    Box {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(onClick = onToggle),
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = onToggle) {
            options.forEachIndexed { idx, opt ->
                DropdownMenuItem(text = { Text(opt) }, onClick = { onSelect(idx) })
            }
        }
    }
}

/**
 * High-performance stylized Kochi map using drawWithCache so Paths are NOT allocated per frame!
 * Features clickable glowing pins that swap the floating preview card smoothly at the bottom.
 */
@Composable
private fun KochiStylizedMapCard(
    activities: List<ActivityItem>,
    onOpenActivity: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    var selectedId by remember(activities) { mutableStateOf(activities.firstOrNull()?.id) }
    val selectedActivity = remember(activities, selectedId) {
        activities.firstOrNull { it.id == selectedId } ?: activities.firstOrNull()
    }

    val mapBg = if (ext.isDark) Color(0xFF172030) else Color(0xFFEAE7E0)
    val waterColor = if (ext.isDark) Color(0xFF0D1420) else Color(0xFF0F1C36).copy(alpha = 0.11f)
    val gridColor = if (ext.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFF0F1C36).copy(alpha = 0.06f)
    val roadColor = if (ext.isDark) Color(0xFF28354D) else Color.White

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = mapBg,
        modifier = modifier.fillMaxWidth().height(420.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val waterPath = Path().apply {
                        moveTo(size.width * 0.10f, 0f)
                        cubicTo(
                            size.width * 0.28f, size.height * 0.30f,
                            size.width * 0.12f, size.height * 0.62f,
                            size.width * 0.34f, size.height,
                        )
                        lineTo(0f, size.height)
                        lineTo(0f, 0f)
                        close()
                    }
                    val expressway = Path().apply {
                        moveTo(size.width * 0.18f, size.height * 0.78f)
                        quadraticTo(
                            size.width * 0.54f, size.height * 0.42f,
                            size.width * 0.92f, size.height * 0.10f,
                        )
                    }
                    onDrawBehind {
                        drawPath(waterPath, color = waterColor)
                        for (i in 1..4) {
                            val y = size.height * (i / 5f)
                            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
                        }
                        for (i in 1..3) {
                            val x = size.width * (i / 4f)
                            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2f)
                        }
                        drawPath(expressway, color = roadColor, style = Stroke(width = 14f, cap = StrokeCap.Round))
                    }
                },
        ) {
            // Subtle Neighbourhood Labels
            Text(
                text = "KOCHI · ERNAKULAM",
                style = MonoLabelStyle.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
            )

            // Interactive Pins Grid (Clean non-overlapping placement)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 56.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                activities.take(4).chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { act ->
                            val isActive = act.id == selectedActivity?.id
                            val icon = when (act.category) {
                                ActivityCategory.SPORTS -> Icons.Rounded.SportsSoccer
                                ActivityCategory.OUTDOOR -> Icons.Rounded.DirectionsBike
                                ActivityCategory.SOCIAL -> Icons.Rounded.LocalCafe
                                else -> Icons.Rounded.PhotoCamera
                            }
                            Surface(
                                onClick = { selectedId = act.id },
                                shape = CircleShape,
                                color = if (isActive) ext.electricLime else MaterialTheme.colorScheme.surfaceContainerLowest,
                                contentColor = if (isActive) ext.onElectricLime else MaterialTheme.colorScheme.primary,
                                border = BorderStroke(
                                    if (isActive) 2.dp else 1.dp,
                                    if (isActive) ext.electricLime else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isActive) ext.onElectricLime else ext.categoryOrange,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.size(6.dp))
                                    Text(
                                        text = "${act.area.substringBefore(" ")} · ${act.costLabel}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating Selected Activity Preview Card
            if (selectedActivity != null) {
                CompactActivityCard(
                    item = selectedActivity,
                    metaLabel = "${selectedActivity.category.label.uppercase()} · ${selectedActivity.slotsLeft} LEFT",
                    subtitle = "${selectedActivity.venue} · ${selectedActivity.dateDisplay} · ${selectedActivity.costLabel}",
                    onClick = { onOpenActivity(selectedActivity.id) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(14.dp),
                )
            }
        }
    }
}
