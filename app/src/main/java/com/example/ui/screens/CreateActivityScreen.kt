package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityCategory
import com.example.data.CreateActivityDraft
import com.example.data.StitchAssets
import com.example.ui.components.KrewtideRemoteImage
import com.example.ui.components.SuccessBadge
import com.example.ui.theme.KrewtideThemeTokens
import com.example.ui.theme.MonoPriceStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateActivityScreen(
    draft: CreateActivityDraft,
    onDraftChange: ((CreateActivityDraft) -> CreateActivityDraft) -> Unit,
    onPublish: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    var step by remember { mutableIntStateOf(1) }

    BackHandler {
        if (step > 1) step -= 1 else onBack()
    }

    val covers = remember {
        listOf(
            StitchAssets.IMG_TURF_FOOTBALL to R.drawable.img_turf_football,
            StitchAssets.IMG_ATHIRAPPILLY_RIDE to R.drawable.img_athirappilly_ride,
            StitchAssets.IMG_FORT_KOCHI_WALK to R.drawable.img_fort_kochi_walk,
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
    ) {
        // Contextual Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().statusBarsPadding(),
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(onClick = onBack, modifier = Modifier.testTag("create_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "  Back",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = "Create Activity",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Text(
                            text = "Step $step of 3",
                            style = MonoPriceStyle,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Step Progress Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    Triple(1, "01", "Basics"),
                    Triple(2, "02", "Time & Place"),
                    Triple(3, "03", "Publish"),
                ).forEach { (idx, num, label) ->
                    val active = idx == step
                    Surface(
                        onClick = { step = idx },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        border = if (active) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(num, style = MaterialTheme.typography.labelSmall)
                            Text(label, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        }
                    }
                }
            }

            // Form Card
            AnimatedContent(targetState = step, label = "create_step") { currentStep ->
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        when (currentStep) {
                            1 -> {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "What are we doing?",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = "Give your activity a clear title and pick a category so the right crew in Kochi finds it.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                CreateInputField(
                                    label = "Activity title",
                                    value = draft.title,
                                    onValueChange = { value -> onDraftChange { it.copy(title = value) } },
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Category", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        ActivityCategory.entries.forEach { cat ->
                                            val selected = draft.category == cat
                                            Surface(
                                                onClick = { onDraftChange { it.copy(category = cat) } },
                                                shape = CircleShape,
                                                color = if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surfaceContainerLowest,
                                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.onSurface,
                                                border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier.minimumInteractiveComponentSize(),
                                            ) {
                                                Text(
                                                    text = cat.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                CreateInputField(
                                    label = "Description",
                                    value = draft.description,
                                    minLines = 3,
                                    onValueChange = { value -> onDraftChange { it.copy(description = value) } },
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Cover photo", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        covers.forEachIndexed { idx, (url, fallback) ->
                                            val selected = draft.selectedCoverIndex == idx
                                            Surface(
                                                onClick = { onDraftChange { it.copy(selectedCoverIndex = idx) } },
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outlineVariant,
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(16f / 10f)
                                                    .alpha(if (selected) 1f else 0.72f),
                                            ) {
                                                KrewtideRemoteImage(
                                                    imageUrl = url,
                                                    fallbackRes = fallback,
                                                    contentDescription = "Cover option ${idx + 1}",
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    Button(
                                        onClick = { step = 2 },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ext.electricLime,
                                            contentColor = ext.onElectricLime,
                                        ),
                                        modifier = Modifier.testTag("create_next_step2"),
                                    ) {
                                        Text("Next: Time & Place", style = MaterialTheme.typography.labelLarge)
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.padding(start = 6.dp).size(18.dp))
                                    }
                                }
                            }

                            2 -> {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "When and where?",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = "Pick a clear public meeting point in Kochi and set your crew capacity.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        CreateInputField(
                                            label = "Date",
                                            value = draft.date,
                                            onValueChange = { value -> onDraftChange { it.copy(date = value) } },
                                        )
                                    }
                                    Box(modifier = Modifier.weight(1f)) {
                                        CreateInputField(
                                            label = "Start time",
                                            value = draft.time,
                                            onValueChange = { value -> onDraftChange { it.copy(time = value) } },
                                        )
                                    }
                                }

                                CreateInputField(
                                    label = "Meeting location",
                                    value = draft.venue,
                                    onValueChange = { value -> onDraftChange { it.copy(venue = value) } },
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        CreateInputField(
                                            label = "Max crew",
                                            value = draft.maxParticipants,
                                            onValueChange = { value -> onDraftChange { it.copy(maxParticipants = value) } },
                                        )
                                    }
                                    Box(modifier = Modifier.weight(1f)) {
                                        CreateInputField(
                                            label = "Cost (₹)",
                                            value = draft.costText,
                                            onValueChange = { value -> onDraftChange { it.copy(costText = value) } },
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    OutlinedButton(
                                        onClick = { step = 1 },
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    ) {
                                        Text("Back", color = MaterialTheme.colorScheme.primary)
                                    }
                                    Button(
                                        onClick = { step = 3 },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ext.electricLime,
                                            contentColor = ext.onElectricLime,
                                        ),
                                        modifier = Modifier.testTag("create_next_step3"),
                                    ) {
                                        Text("Next: Crew & Rules", style = MaterialTheme.typography.labelLarge)
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.padding(start = 6.dp).size(18.dp))
                                    }
                                }
                            }

                            else -> {
                                var skillExpanded by remember { mutableStateOf(false) }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Skill level & participation rules",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = "Set expectations so everyone shows up prepared.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Skill level", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Box {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier.fillMaxWidth().clickable { skillExpanded = true },
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(draft.skillLevel, style = MaterialTheme.typography.bodyMedium)
                                                Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                                            }
                                        }
                                        DropdownMenu(expanded = skillExpanded, onDismissRequest = { skillExpanded = false }) {
                                            listOf("All levels welcome", "Intermediate friendly", "Competitive / Experienced").forEach { option ->
                                                DropdownMenuItem(
                                                    text = { Text(option) },
                                                    onClick = {
                                                        onDraftChange { it.copy(skillLevel = option) }
                                                        skillExpanded = false
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }

                                CreateInputField(
                                    label = "Participation rules",
                                    value = draft.rules,
                                    minLines = 3,
                                    onValueChange = { value -> onDraftChange { it.copy(rules = value) } },
                                )

                                // Ready to publish summary card
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Ready to publish",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.tertiary,
                                            )
                                            SuccessBadge(text = "Host Approval On")
                                        }
                                        Text(
                                            text = "${draft.title.ifBlank { "Weekend Activity" }} · ${draft.venue.substringBefore(",")}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = "${draft.date} · ${draft.time} · ${draft.maxParticipants} max crew · ${if (draft.costText.filter { it.isDigit() }.toIntOrNull() ?: 0 == 0) "Free" else "₹${draft.costText.filter { it.isDigit() }}"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    OutlinedButton(
                                        onClick = { step = 2 },
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    ) {
                                        Text("Back", color = MaterialTheme.colorScheme.primary)
                                    }
                                    Button(
                                        onClick = onPublish,
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ext.electricLime,
                                            contentColor = ext.onElectricLime,
                                        ),
                                        modifier = Modifier.testTag("create_publish_button"),
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Text("  Publish Activity", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateInputField(
    label: String,
    value: String,
    minLines: Int = 1,
    onValueChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = minLines == 1,
            minLines = minLines,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
