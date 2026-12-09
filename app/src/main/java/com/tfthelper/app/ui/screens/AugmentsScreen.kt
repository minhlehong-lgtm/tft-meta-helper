package com.tfthelper.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tfthelper.app.model.Augment
import com.tfthelper.app.model.AugmentComparisonResult
import com.tfthelper.app.model.AugmentTier
import com.tfthelper.app.ui.theme.AugmentGold
import com.tfthelper.app.ui.theme.AugmentPrismatic
import com.tfthelper.app.ui.theme.AugmentSilver
import com.tfthelper.app.ui.theme.TftGold
import com.tfthelper.app.ui.theme.TftSurface
import com.tfthelper.app.ui.theme.TftSurfaceAlt
import com.tfthelper.app.ui.theme.TftTeal
import com.tfthelper.app.ui.theme.TftTextSecondary
import com.tfthelper.app.viewmodel.TftUiState

@Composable
fun AugmentsScreen(
    state: TftUiState,
    filteredAugments: List<Augment>,
    comparisonResults: List<AugmentComparisonResult>,
    onTierSelected: (AugmentTier?) -> Unit,
    onSearchChanged: (String) -> Unit,
    onToggleRecommended: () -> Unit,
    onRoundChanged: (String) -> Unit,
    onSelectAugmentForSlot: (Int, String) -> Unit,
    onClearComparison: () -> Unit
) {
    var modeIndex by remember { mutableIntStateOf(0) } // 0: So sánh 3 lõi, 1: Danh sách lõi
    var pickingSlot by remember { mutableStateOf<Int?>(null) }
    var pickerSearch by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Chọn Lõi Công Nghệ",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf("So sánh 3 lõi", "Danh sách Lõi").forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = modeIndex == idx,
                    onClick = { modeIndex = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2)
                ) {
                    Text(label)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (modeIndex == 0) {
            AugmentComparisonView(
                state = state,
                results = comparisonResults,
                onRoundChanged = onRoundChanged,
                onOpenSlotPicker = { pickingSlot = it },
                onClearComparison = onClearComparison
            )
        } else {
            AugmentListView(
                state = state,
                filteredAugments = filteredAugments,
                onTierSelected = onTierSelected,
                onSearchChanged = onSearchChanged,
                onToggleRecommended = onToggleRecommended
            )
        }
    }

    pickingSlot?.let { slotIdx ->
        val candidates = state.database.augments.filter {
            pickerSearch.isBlank() || it.name.contains(pickerSearch, ignoreCase = true)
        }
        AlertDialog(
            onDismissRequest = { pickingSlot = null },
            containerColor = TftSurface,
            title = { Text("Chọn Lõi cho ô #${slotIdx + 1}") },
            text = {
                Column(modifier = Modifier.height(340.dp)) {
                    OutlinedTextField(
                        value = pickerSearch,
                        onValueChange = { pickerSearch = it },
                        placeholder = { Text("Tìm tên lõi...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(candidates, key = { it.id }) { aug ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectAugmentForSlot(slotIdx, aug.id)
                                        pickerSearch = ""
                                        pickingSlot = null
                                    },
                                color = TftSurfaceAlt,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(aug.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    Text(aug.tier.label, color = augmentTierColor(aug.tier), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingSlot = null }) { Text("Đóng") }
            }
        )
    }
}

@Composable
private fun AugmentComparisonView(
    state: TftUiState,
    results: List<AugmentComparisonResult>,
    onRoundChanged: (String) -> Unit,
    onOpenSlotPicker: (Int) -> Unit,
    onClearComparison: () -> Unit
) {
    val augMap = remember(state.database.augments) { state.database.augments.associateBy { it.id } }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("2-1", "3-2", "4-2").forEach { round ->
                        FilterChip(
                            selected = state.selectedAugmentRound == round,
                            onClick = { onRoundChanged(round) },
                            label = { Text("Vòng $round") }
                        )
                    }
                }
                if (state.augmentComparisonIds.any { it.isNotBlank() }) {
                    TextButton(onClick = onClearComparison) {
                        Text("Đặt lại", color = TftTextSecondary)
                    }
                }
            }
        }

        // 3 thẻ lõi đặt cạnh nhau giống trong game
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (slot in 0 until 3) {
                    val augId = state.augmentComparisonIds.getOrNull(slot).orEmpty()
                    val aug = augMap[augId]
                    val isTopPick = results.firstOrNull()?.augment?.id == augId && aug != null
                    val borderColor = when {
                        isTopPick -> TftGold
                        aug != null -> augmentTierColor(aug.tier)
                        else -> TftSurfaceAlt
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(132.dp)
                            .clickable { onOpenSlotPicker(slot) },
                        color = if (isTopPick) TftGold.copy(alpha = 0.14f) else TftSurface,
                        border = BorderStroke(if (isTopPick) 2.dp else 1.dp, borderColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (aug != null) {
                                Text(
                                    text = if (isTopPick) "★ NÊN LẤY" else aug.tier.label,
                                    color = if (isTopPick) TftGold else augmentTierColor(aug.tier),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = aug.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Avg #${aug.avgPlace}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TftTeal
                                )
                            } else {
                                Text(
                                    text = "Lõi #${slot + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TftTextSecondary
                                )
                                Text(
                                    text = "+ Chạm để chọn",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TftTeal
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }
        }

        if (results.isEmpty()) {
            item {
                Surface(color = TftSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Chọn tối đa 3 lõi vừa xuất hiện trong game để app xếp hạng và phân tích nên lấy hay nên Reroll.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TftTextSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(results, key = { it.augment.id }) { res ->
                val rank = results.indexOf(res) + 1
                Card(
                    colors = CardDefaults.cardColors(containerColor = TftSurface),
                    border = BorderStroke(1.dp, if (rank == 1) TftGold else TftSurfaceAlt),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "#$rank • ${res.augment.name}",
                                fontWeight = FontWeight.Bold,
                                color = if (rank == 1) TftGold else Color.White
                            )
                            Text("Avg ${res.augment.avgPlace}", color = TftTeal, style = MaterialTheme.typography.labelMedium)
                        }
                        Text(res.verdict, color = if (rank == 1) TftGold else TftTextSecondary, style = MaterialTheme.typography.labelLarge)
                        if (res.augment.whenToPick.isNotBlank()) {
                            Text("Khi nào lấy: ${res.augment.whenToPick}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (res.augment.whenToReroll.isNotBlank()) {
                            Text("Khi nào đổi: ${res.augment.whenToReroll}", style = MaterialTheme.typography.bodySmall, color = TftTextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AugmentListView(
    state: TftUiState,
    filteredAugments: List<Augment>,
    onTierSelected: (AugmentTier?) -> Unit,
    onSearchChanged: (String) -> Unit,
    onToggleRecommended: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.augmentSearchQuery,
            onValueChange = onSearchChanged,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Tìm tên lõi hoặc hiệu ứng...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = state.selectedAugmentTier == null,
                    onClick = { onTierSelected(null) },
                    label = { Text("Tất cả") }
                )
            }
            items(AugmentTier.entries) { tier ->
                FilterChip(
                    selected = state.selectedAugmentTier == tier,
                    onClick = { onTierSelected(tier) },
                    label = { Text(tier.label) }
                )
            }
            item {
                FilterChip(
                    selected = state.onlyRecommendedAugments,
                    onClick = onToggleRecommended,
                    label = { Text("Hợp bài đang build") }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filteredAugments, key = { it.id }) { aug ->
                val tierColor = augmentTierColor(aug.tier)
                Card(
                    colors = CardDefaults.cardColors(containerColor = TftSurface),
                    border = BorderStroke(1.dp, tierColor.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = aug.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = tierColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${aug.tier.label} • #${aug.avgPlace}",
                                    color = tierColor,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(aug.description, style = MaterialTheme.typography.bodyMedium)
                        if (aug.whenToPick.isNotBlank()) {
                            Text("Nên lấy: ${aug.whenToPick}", style = MaterialTheme.typography.bodySmall, color = TftTeal)
                        }
                        if (aug.whenToReroll.isNotBlank()) {
                            Text("Nên đổi: ${aug.whenToReroll}", style = MaterialTheme.typography.bodySmall, color = TftTextSecondary)
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(color = TftSurfaceAlt, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = "Vòng ${aug.roundHint}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TftGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            aug.recommendedTags.forEach { tag ->
                                Surface(color = TftSurfaceAlt, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TftTextSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun augmentTierColor(tier: AugmentTier): Color = when (tier) {
    AugmentTier.SILVER -> AugmentSilver
    AugmentTier.GOLD -> AugmentGold
    AugmentTier.PRISMATIC -> AugmentPrismatic
}
