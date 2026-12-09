package com.tfthelper.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tfthelper.app.model.Champion
import com.tfthelper.app.model.MetaComp
import com.tfthelper.app.model.TftItem
import com.tfthelper.app.ui.theme.TftBgDark
import com.tfthelper.app.ui.theme.TftBorder
import com.tfthelper.app.ui.theme.TftGold
import com.tfthelper.app.ui.theme.TftSurface
import com.tfthelper.app.ui.theme.TftSurfaceAlt
import com.tfthelper.app.ui.theme.TftTeal
import com.tfthelper.app.ui.theme.TftTextSecondary
import com.tfthelper.app.ui.theme.costColor
import com.tfthelper.app.viewmodel.TftUiState
import kotlin.math.roundToInt

@Composable
fun ToolsScreen(
    state: TftUiState,
    filteredItems: List<TftItem>,
    onItemSearchChanged: (String) -> Unit,
    onToggleComponent: (String) -> Unit,
    onClearComponents: () -> Unit,
    onOpenCompFromChampion: (MetaComp) -> Unit = {}
) {
    var subTab by remember { mutableIntStateOf(0) } // 0: Trang bị, 1: Tướng & Hệ, 2: Roll & Bể

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TftBgDark)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = "Tra cứu nhanh",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf("Trang bị", "Tướng & Hệ", "Roll & Bể").forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3)
                ) {
                    Text(label, maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (subTab) {
            0 -> ItemsGridSubTab(
                state = state,
                filteredItems = filteredItems,
                onSearchChanged = onItemSearchChanged,
                onToggleComponent = onToggleComponent,
                onClearComponents = onClearComponents
            )
            1 -> ChampionsDetailSubTab(
                state = state,
                onOpenCompFromChampion = onOpenCompFromChampion
            )
            2 -> RollOddsAndPoolSubTab()
        }
    }
}

@Composable
private fun ItemsGridSubTab(
    state: TftUiState,
    filteredItems: List<TftItem>,
    onSearchChanged: (String) -> Unit,
    onToggleComponent: (String) -> Unit,
    onClearComponents: () -> Unit
) {
    val context = LocalContext.current
    val components = state.database.baseComponents.ifEmpty {
        listOf("Kiếm B.F.", "Cung Gỗ", "Gậy Quá Khổ", "Nước Mắt Nữ Thần", "Giáp Lưới", "Áo Choàng Bạc", "Đai Khổng Lồ", "Găng Đấu Tập", "Xẻng Vàng")
    }
    var categoryFilter by remember { mutableStateOf("ALL") }
    val categoryItems = remember(filteredItems, categoryFilter) {
        if (categoryFilter == "ALL") filteredItems
        else filteredItems.filter { it.category == categoryFilter }
    }
    var selectedItem by remember(categoryItems) {
        mutableStateOf(categoryItems.firstOrNull { it.components.isNotEmpty() } ?: categoryItems.firstOrNull())
    }
    val itemByName = remember(state.database.items) { state.database.items.associateBy { it.name } }
    val itemRows = remember(categoryItems) { categoryItems.chunked(6) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item(key = "item_search") {
            OutlinedTextField(
                value = state.itemSearchQuery,
                onValueChange = onSearchChanged,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Tìm tên trang bị...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )
        }

        // Lọc theo danh mục: Tất cả | Đồ ghép | Ánh Sáng | Tạo Tác | Ấn | Đồ Tộc/Hệ
        item(key = "item_categories") {
            val cats = listOf(
                "ALL" to "Tất cả",
                "CORE" to "Đồ ghép",
                "RADIANT" to "Ánh Sáng",
                "ARTIFACT" to "Tạo Tác",
                "EMBLEM" to "Ấn Tộc/Hệ",
                "TRAIT_SPECIAL" to "Đồ Tộc/Hệ"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(cats, key = { it.first }) { (key, label) ->
                    FilterChip(
                        selected = categoryFilter == key,
                        onClick = { categoryFilter = key },
                        label = { Text(label) }
                    )
                }
            }
        }

        // Khay lọc mảnh cơ bản
        item(key = "item_components") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Lọc theo mảnh cơ bản:", style = MaterialTheme.typography.labelLarge, color = TftTextSecondary)
                if (state.selectedComponentFilters.isNotEmpty()) {
                    TextButton(onClick = onClearComponents) {
                        Text("Bỏ chọn", color = TftTeal)
                    }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(components, key = { it }) { comp ->
                    FilterChip(
                        selected = state.selectedComponentFilters.contains(comp),
                        onClick = { onToggleComponent(comp) },
                        label = { Text(comp, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }

        // Thẻ thông tin nổi của trang bị đang chọn
        selectedItem?.let { item ->
            item(key = "selected_item_detail") {
                Surface(
                    color = Color(0xFF1F222C),
                    border = BorderStroke(1.5.dp, TftGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(48.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = TftSurfaceAlt,
                                border = BorderStroke(1.dp, TftGold)
                            ) {
                                AsyncImage(
                                    model = item.iconUrl,
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                if (item.statSummary.isNotBlank()) {
                                    Text(
                                        text = item.statSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TftGold
                                    )
                                }
                            }
                            IconButton(onClick = { selectedItem = null }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Đóng", tint = TftTextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }

                        if (item.components.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Ghép từ:", style = MaterialTheme.typography.labelSmall, color = TftTextSecondary)
                                item.components.forEachIndexed { idx, partName ->
                                    if (idx > 0) Text("+", color = TftGold, fontWeight = FontWeight.Bold)
                                    val partItem = itemByName[partName]
                                    Surface(
                                        color = TftSurfaceAlt,
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, TftBorder)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            if (partItem != null && partItem.iconUrl.isNotBlank()) {
                                                AsyncImage(
                                                    model = partItem.iconUrl,
                                                    contentDescription = partName,
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                            }
                                            Text(partName, fontSize = 11.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = TftBorder)
                        Text(
                            text = item.effect.ifBlank { "Trang bị ĐTCL Mùa 19" },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE5E7EB)
                        )
                    }
                }
            }
        }

        item(key = "items_grid_header") {
            Text(
                text = "Bảng trang bị (${categoryItems.size} món — chạm để xem chi tiết)",
                style = MaterialTheme.typography.labelMedium,
                color = TftTextSecondary
            )
        }

        // Lưới icon trang bị 6 cột trong LazyColumn (recycle mượt 120Hz)
        itemsIndexed(
            items = itemRows,
            key = { rIdx, row -> "ti_${rIdx}_${row.first().id}" }
        ) { _, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { item ->
                    val isSelected = selectedItem?.id == item.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(TftSurface)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) TftGold else TftBorder,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedItem = item },
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.iconUrl.isNotBlank()) {
                            AsyncImage(
                                model = remember(item.iconUrl) {
                                    ImageRequest.Builder(context)
                                        .data(item.iconUrl)
                                        .size(128)
                                        .build()
                                },
                                contentDescription = item.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = item.name.take(2),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                repeat(6 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChampionsDetailSubTab(
    state: TftUiState,
    onOpenCompFromChampion: (MetaComp) -> Unit
) {
    var costFilter by remember { mutableStateOf<Int?>(null) }
    var onlyUnlockable by remember { mutableStateOf(false) }
    var selectedTraitFilter by remember { mutableStateOf<String?>(null) }
    var showTraitPicker by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSkills by remember { mutableStateOf(true) }

    val availableTraits = remember(state.database.champions) {
        state.database.champions
            .flatMap { it.traits }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
    }

    val filteredChampions = state.database.champions.filter { champ ->
        val matchCost = costFilter == null || champ.cost == costFilter
        val matchUnlock = !onlyUnlockable || champ.unlockCondition.isNotBlank()
        val matchTrait = selectedTraitFilter == null || champ.traits.contains(selectedTraitFilter)
        val matchQuery = searchQuery.isBlank() ||
            champ.name.contains(searchQuery, ignoreCase = true) ||
            champ.traits.any { it.contains(searchQuery, ignoreCase = true) }
        matchCost && matchUnlock && matchTrait && matchQuery
    }.sortedWith(compareByDescending<Champion> { it.skillName.isNotBlank() }.thenBy { it.cost }.thenBy { it.name })

    Column(modifier = Modifier.fillMaxSize()) {
        // Thanh lọc giá tiền: Tất cả | Mở khóa | 1 | 2 | 3 | 4 | 5 | 7
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = costFilter == null && !onlyUnlockable,
                    onClick = {
                        costFilter = null
                        onlyUnlockable = false
                    },
                    label = { Text("Tất cả") }
                )
            }
            item {
                FilterChip(
                    selected = onlyUnlockable,
                    onClick = { onlyUnlockable = !onlyUnlockable },
                    label = { Text("🔓 Mở khóa") }
                )
            }
            items(listOf(1, 2, 3, 4, 5, 7)) { cost ->
                FilterChip(
                    selected = costFilter == cost,
                    onClick = { costFilter = if (costFilter == cost) null else cost },
                    label = { Text("🪙 $cost") }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Nút Lọc Tộc/Hệ + Ô tìm kiếm + Công tắc "Hiện kỹ năng"
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTraitFilter != null,
                onClick = { showTraitPicker = true },
                leadingIcon = {
                    Icon(
                        Icons.Default.FilterList,
                        contentDescription = "Lọc Tộc/Hệ",
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = selectedTraitFilter ?: "Tộc/Hệ",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                trailingIcon = if (selectedTraitFilter != null) {
                    {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Bỏ lọc",
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { selectedTraitFilter = null }
                        )
                    }
                } else null
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Tìm tên tướng...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Kỹ năng", fontSize = 10.sp, color = TftTextSecondary)
                Switch(
                    checked = showSkills,
                    onCheckedChange = { showSkills = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            itemsIndexed(filteredChampions, key = { idx, champ -> "${idx}_${champ.id}" }) { _, champ ->
                val matchingComp = state.database.metaComps.firstOrNull {
                    it.championIds.contains(champ.id)
                }
                ChampionDetailCard(
                    champion = champ,
                    showSkill = showSkills,
                    matchingComp = matchingComp,
                    onOpenComp = { matchingComp?.let(onOpenCompFromChampion) }
                )
            }
        }
    }

    if (showTraitPicker) {
        AlertDialog(
            onDismissRequest = { showTraitPicker = false },
            containerColor = TftSurface,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Chọn Tộc / Hệ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (selectedTraitFilter != null) {
                        TextButton(onClick = {
                            selectedTraitFilter = null
                            showTraitPicker = false
                        }) {
                            Text("Hiện tất cả", color = TftTeal)
                        }
                    }
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(availableTraits, key = { it.key }) { (traitName, count) ->
                        val isSelected = selectedTraitFilter == traitName
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedTraitFilter = traitName
                                    showTraitPicker = false
                                },
                            color = if (isSelected) TftGold.copy(alpha = 0.2f) else TftSurfaceAlt,
                            border = BorderStroke(1.dp, if (isSelected) TftGold else TftBorder),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = traitName,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) TftGold else Color.White
                                )
                                Text(
                                    text = "$count tướng",
                                    fontSize = 12.sp,
                                    color = TftTeal
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTraitPicker = false }) { Text("Đóng") }
            }
        )
    }
}

@Composable
private fun ChampionDetailCard(
    champion: Champion,
    showSkill: Boolean,
    matchingComp: MetaComp?,
    onOpenComp: () -> Unit
) {
    val tierColor = costColor(champion.cost)
    Card(
        colors = CardDefaults.cardColors(containerColor = TftSurface),
        border = BorderStroke(1.dp, tierColor.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Banner ảnh tướng + Tên + Giá vàng góc phải + Tộc/Hệ góc dưới trái
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            ) {
                AsyncImage(
                    model = champion.splashUrl.ifBlank { champion.iconUrl },
                    contentDescription = champion.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Lớp phủ gradient tối để chữ trắng rõ nét
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x99000000), Color(0x22000000), Color(0xDD141418))
                            )
                        )
                )

                // Tên tướng góc trên trái
                Text(
                    text = champion.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )

                // Giá tiền góc trên phải
                Surface(
                    color = tierColor,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "🪙 ${champion.cost}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                // Tộc / Hệ góc dưới trái
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    champion.traits.forEach { tr ->
                        Text(
                            text = "• $tr",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            if (showSkill) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Tên kỹ năng & Mana
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = champion.skillName.ifBlank { "Kỹ năng ${champion.name}" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TftGold,
                            modifier = Modifier.weight(1f)
                        )
                        if (champion.mana.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = champion.mana,
                                    fontSize = 12.sp,
                                    color = Color(0xFF38BDF8),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = champion.skillDesc.ifBlank {
                            "Vai trò: ${champion.role}. Tộc/Hệ: ${champion.traits.joinToString(", ")}."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE5E7EB)
                    )

                    if (champion.unlockCondition.isNotBlank()) {
                        HorizontalDivider(color = TftBorder)
                        Text(
                            text = "Điều kiện mở khóa",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TftTeal
                        )
                        Text(
                            text = champion.unlockCondition,
                            style = MaterialTheme.typography.bodySmall,
                            color = TftTextSecondary
                        )
                    }

                    if (matchingComp != null) {
                        OutlinedButton(
                            onClick = onOpenComp,
                            border = BorderStroke(1.dp, TftBorder),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Xem đội hình (${matchingComp.name})",
                                fontSize = 12.sp,
                                color = Color(0xFF60A5FA)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RollOddsAndPoolSubTab() {
    var level by remember { mutableIntStateOf(8) }
    val oddsByLevel = mapOf(
        3 to listOf(75, 25, 0, 0, 0),
        4 to listOf(55, 30, 15, 0, 0),
        5 to listOf(45, 33, 20, 2, 0),
        6 to listOf(30, 40, 25, 5, 0),
        7 to listOf(19, 30, 40, 10, 1),
        8 to listOf(18, 27, 32, 20, 3),
        9 to listOf(15, 20, 25, 30, 10),
        10 to listOf(5, 10, 20, 40, 25)
    )
    val bagSize = listOf(
        "1 vàng" to "30 bản sao",
        "2 vàng" to "25 bản sao",
        "3 vàng" to "18 bản sao",
        "4 vàng" to "10 bản sao",
        "5 vàng" to "9 bản sao"
    )
    val currentOdds = oddsByLevel[level] ?: listOf(18, 27, 32, 20, 3)

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Surface(
                color = TftSurface,
                border = BorderStroke(1.dp, TftBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Tỉ lệ Roll ở Cấp $level",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TftGold
                    )
                    Slider(
                        value = level.toFloat(),
                        onValueChange = { level = it.roundToInt().coerceIn(3, 10) },
                        valueRange = 3f..10f,
                        steps = 6
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    currentOdds.forEachIndexed { idx, pct ->
                        val cost = idx + 1
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$cost vàng",
                                modifier = Modifier.width(64.dp),
                                color = costColor(cost),
                                fontWeight = FontWeight.Bold
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(12.dp)
                                    .background(TftSurfaceAlt, RoundedCornerShape(6.dp))
                            ) {
                                if (pct > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(pct / 100f)
                                            .height(12.dp)
                                            .background(costColor(cost), RoundedCornerShape(6.dp))
                                    )
                                }
                            }
                            Text(
                                text = "$pct%",
                                modifier = Modifier.width(46.dp),
                                textAlign = TextAlign.End,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = TftSurface,
                border = BorderStroke(1.dp, TftBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Số lượng tướng trong Bể (Bag Size)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TftTeal
                    )
                    bagSize.forEach { (tier, count) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tier, fontWeight = FontWeight.SemiBold)
                            Text(count, color = TftGold)
                        }
                    }
                }
            }
        }
    }
}
