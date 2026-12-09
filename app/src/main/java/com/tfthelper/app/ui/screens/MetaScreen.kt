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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.tfthelper.app.model.BoardCell
import com.tfthelper.app.model.Champion
import com.tfthelper.app.model.MetaComp
import com.tfthelper.app.model.PlacedUnit
import com.tfthelper.app.model.TftItem
import com.tfthelper.app.ui.components.ChampionAvatar
import com.tfthelper.app.ui.components.HexBoardGrid
import com.tfthelper.app.ui.theme.TftBgDark
import com.tfthelper.app.ui.theme.TftBorder
import com.tfthelper.app.ui.theme.TftGold
import com.tfthelper.app.ui.theme.TftGreen
import com.tfthelper.app.ui.theme.TftRed
import com.tfthelper.app.ui.theme.TftSurface
import com.tfthelper.app.ui.theme.TftSurfaceAlt
import com.tfthelper.app.ui.theme.TftTeal
import com.tfthelper.app.ui.theme.TftTealBg
import com.tfthelper.app.ui.theme.TftTextSecondary
import com.tfthelper.app.ui.theme.TierAColor
import com.tfthelper.app.ui.theme.TierBColor
import com.tfthelper.app.ui.theme.TierSColor
import com.tfthelper.app.viewmodel.TftUiState
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MetaScreen(
    state: TftUiState,
    filteredComps: List<MetaComp>,
    onTierSelected: (String) -> Unit,
    onSearchChanged: (String) -> Unit,
    onCompClick: (MetaComp) -> Unit,
    onDismissDetail: () -> Unit,
    onOpenInBuilder: (MetaComp) -> Unit,
    onRefreshMeta: () -> Unit,
    onOpenAuthorInfo: () -> Unit
) {
    val selectedDetail = state.selectedCompDetail
    if (selectedDetail != null) {
        MetaCompDetailScreen(
            comp = selectedDetail,
            state = state,
            onBack = onDismissDetail,
            onOpenInBuilder = { onOpenInBuilder(selectedDetail) }
        )
        return
    }

    val championMap = remember(state.database.champions) { state.database.champions.associateBy { it.id } }
    val itemMap = remember(state.database.items) { state.database.items.associateBy { it.id } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TftBgDark)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Xu hướng Meta",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = state.database.patch.ifEmpty { "TFT Set 19" },
                    style = MaterialTheme.typography.labelMedium,
                    color = TftGold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onRefreshMeta, enabled = !state.isRefreshingMeta) {
                    if (state.isRefreshingMeta) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "Cập nhật Meta", tint = TftTeal)
                    }
                }
                IconButton(onClick = onOpenAuthorInfo) {
                    Surface(
                        color = TftGold.copy(alpha = 0.2f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, TftGold)
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Thông tin LêMinhTFT",
                            tint = TftGold,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = state.metaSearchQuery,
            onValueChange = onSearchChanged,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Tìm đội hình, tướng, lối chơi...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("ALL" to "Tất cả", "S" to "Tier S", "A" to "Tier A", "B" to "Tier B").forEach { (key, label) ->
                FilterChip(
                    selected = state.selectedMetaTier == key,
                    onClick = { onTierSelected(key) },
                    label = { Text(label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filteredComps, key = { it.id }) { comp ->
                OpggMetaCompCard(
                    comp = comp,
                    championMap = championMap,
                    itemMap = itemMap,
                    onClick = { onCompClick(comp) }
                )
            }
        }
    }
}

@Composable
private fun OpggMetaCompCard(
    comp: MetaComp,
    championMap: Map<String, Champion>,
    itemMap: Map<String, TftItem>,
    onClick: () -> Unit
) {
    val tierColor = tierColorFor(comp.tier)
    val prioLabels = listOf("1st", "2nd", "3rd", "4th")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = TftSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, TftBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        color = tierColor,
                        size = Size(4.dp.toPx(), size.height)
                    )
                }
                .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
        ) {
                // Dòng 1: Huy hiệu Tier + Tên đội hình + Chip lối chơi & độ khó
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TierBadge(comp.tier)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = comp.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(color = TftTealBg, shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    text = comp.playstyle,
                                    color = TftTeal,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Surface(color = Color(0xFF3F3F2E), shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    text = comp.difficulty,
                                    color = Color(0xFFFACC15),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Dòng 2: Hàng tướng ngang kèm nhãn 1st/2nd/3rd, ★★★ và ảnh đồ dưới chân
                val compChampions = comp.championIds.mapNotNull { championMap[it] }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(
                        items = compChampions,
                        key = { idx, ch -> "${comp.id}_${idx}_${ch.id}" }
                    ) { _, champ ->
                        val prioIdx = comp.priorityChampionIds.indexOf(champ.id)
                        val isStar3 = comp.star3ChampionIds.contains(champ.id)
                        val unitItems = comp.championItems[champ.id]
                            ?: if (champ.id == comp.carryChampionId) comp.carryItems else emptyList()

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(48.dp)
                        ) {
                            // Dấu sao ★★★ trên đầu giống OP.GG
                            Text(
                                text = if (isStar3) "★★★" else "",
                                fontSize = 8.sp,
                                color = TftTeal,
                                maxLines = 1,
                                modifier = Modifier.height(11.dp)
                            )

                            Box {
                                ChampionAvatar(champion = champ, size = 44.dp)
                                if (prioIdx in prioLabels.indices) {
                                    Surface(
                                        color = Color(0xFF16A34A),
                                        shape = RoundedCornerShape(3.dp),
                                        modifier = Modifier.align(Alignment.TopStart)
                                    ) {
                                        Text(
                                            text = prioLabels[prioIdx],
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp)
                                        )
                                    }
                                }
                            }

                            // 3 ô trang bị mini dưới chân tướng
                            if (unitItems.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    unitItems.take(3).mapNotNull { itemMap[it] }.forEach { item ->
                                        ItemMiniIcon(item = item, size = 13.dp)
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.height(15.dp))
                            }

                            Text(
                                text = champ.name,
                                fontSize = 10.sp,
                                color = TftTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = TftBorder)
                Spacer(modifier = Modifier.height(8.dp))

                // Dòng 3: 5 cột chỉ số thống kê kiểu OP.GG
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatColumn("Vị trí TB", String.format(Locale.US, "%.2f", comp.avgPlace), TftGreen)
                    StatColumn("Tỉ lệ chọn", "${comp.pickRate}", Color.White)
                    StatColumn("Tỉ lệ thắng", "${comp.winRate}%", TftRed)
                    StatColumn("Top 4", "${comp.top4Rate}%", TftGreen)
                    StatColumn(
                        "Trận",
                        NumberFormat.getNumberInstance(Locale.GERMANY).format(comp.gamesCount),
                        Color.White
                    )
                }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 10.sp, color = TftTextSecondary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
private fun ItemMiniIcon(item: TftItem, size: androidx.compose.ui.unit.Dp) {
    val context = LocalContext.current
    Surface(
        modifier = Modifier.size(size),
        shape = RoundedCornerShape(2.dp),
        color = TftSurfaceAlt,
        border = BorderStroke(0.5.dp, TftGold.copy(alpha = 0.6f))
    ) {
        if (item.iconUrl.isNotBlank()) {
            AsyncImage(
                model = remember(item.iconUrl) {
                    ImageRequest.Builder(context)
                        .data(item.iconUrl)
                        .size(96)
                        .build()
                },
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MetaCompDetailScreen(
    comp: MetaComp,
    state: TftUiState,
    onBack: () -> Unit,
    onOpenInBuilder: () -> Unit
) {
    val championMap = remember(state.database.champions) { state.database.champions.associateBy { it.id } }
    val itemMap = remember(state.database.items) { state.database.items.associateBy { it.id } }
    val augmentMap = state.database.augments.associateBy { it.id }

    var selectedSubTab by remember { mutableIntStateOf(0) }
    var selectedVariantIdx by remember { mutableIntStateOf(0) }

    val activeVariant = comp.variants.getOrNull(selectedVariantIdx)
    val previewBoard = rememberBoardFromMetaOrVariant(
        comp = comp,
        variantChampIds = activeVariant?.championIds,
        championMap = championMap
    )

    Scaffold(
        containerColor = TftBgDark,
        bottomBar = {
            Surface(color = TftSurface, shadowElevation = 8.dp) {
                Button(
                    onClick = onOpenInBuilder,
                    colors = ButtonDefaults.buttonColors(containerColor = TftGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .height(46.dp)
                ) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = Color(0xFF111827))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Xếp bài ngay trong Builder", color = Color(0xFF111827), fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header kiểu OP.GG
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                }
                TierBadge(comp.tier)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(comp.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${comp.playstyle} • TB ${comp.avgPlace} • Top 4 ${comp.top4Rate}% • Thắng ${comp.winRate}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = TftGreen
                    )
                }
            }

            // Thanh 4 Tab con OP.GG
            ScrollableTabRow(
                selectedTabIndex = selectedSubTab,
                containerColor = TftSurface,
                contentColor = Color.White,
                edgePadding = 12.dp
            ) {
                listOf("Tổng quát", "Lộ trình xây dựng", "Độ ưu tiên trang bị", "Mẹo & Lõi").forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedSubTab == idx,
                        onClick = { selectedSubTab = idx },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedSubTab == idx) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedSubTab == idx) Color.White else TftTextSecondary
                            )
                        }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedSubTab) {
                    0 -> {
                        // Xếp vị trí (Bàn cờ lục giác OP.GG)
                        DetailSectionCard("Xếp vị trí") {
                            HexBoardGrid(units = previewBoard, interactive = false)
                        }

                        // Biến thể đội hình cuối (chạm để đổi bàn cờ)
                        if (comp.variants.isNotEmpty()) {
                            DetailSectionCard("Biến thể đội hình cuối") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    comp.variants.forEachIndexed { idx, variant ->
                                        val isSelected = idx == selectedVariantIdx
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedVariantIdx = idx },
                                            color = if (isSelected) TftSurfaceAlt else TftBgDark,
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) TftGold else TftBorder
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = variant.name,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = if (isSelected) TftGold else Color.White
                                                    )
                                                    Text(
                                                        text = "${variant.playRate}% • TB ${variant.avgPlace}",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TftGreen
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    val varChamps = variant.championIds.mapNotNull { championMap[it] }
                                                    itemsIndexed(
                                                        items = varChamps,
                                                        key = { cIdx, ch -> "var_${idx}_${cIdx}_${ch.id}" }
                                                    ) { _, ch ->
                                                        ChampionAvatar(champion = ch, size = 34.dp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Tùy tình huống (%)
                        if (comp.flexChampions.isNotEmpty()) {
                            DetailSectionCard("Tùy tình huống") {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(comp.flexChampions, key = { it.championId }) { fx ->
                                        val ch = championMap[fx.championId]
                                        if (ch != null) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                ChampionAvatar(champion = ch, size = 40.dp)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text("${fx.rate}%", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Trang bị thành phần chủ chốt
                        if (comp.keyComponents.isNotEmpty()) {
                            DetailSectionCard("Trang bị thành phần chủ chốt") {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    comp.keyComponents.forEach { need ->
                                        Surface(
                                            color = TftSurfaceAlt,
                                            border = BorderStroke(1.dp, TftBorder),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "${need.name} ×${need.count}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Tạo tác / Đồ ưu tiên đội hình
                        DetailSectionCard("Tạo tác đội hình") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                val entries = comp.championItems.ifEmpty {
                                    mapOf(comp.carryChampionId to comp.carryItems, comp.tankChampionId to comp.tankItems)
                                }
                                entries.forEach { (champId, itemIds) ->
                                    val ch = championMap[champId]
                                    if (ch != null && itemIds.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ChampionAvatar(champion = ch, size = 38.dp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(ch.name, fontWeight = FontWeight.Bold, modifier = Modifier.width(76.dp), maxLines = 1)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                itemIds.mapNotNull { itemMap[it] }.forEach { item ->
                                                    ItemMiniIcon(item = item, size = 30.dp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        DetailSectionCard("Lộ trình xây dựng & Tướng giữ đồ") {
                            if (comp.earlyHolders.isNotEmpty()) {
                                Text("Tướng giữ đồ đầu game:", fontWeight = FontWeight.Bold, color = TftTeal)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    comp.earlyHolders.mapNotNull { championMap[it] }.forEach { ch ->
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            ChampionAvatar(champion = ch, size = 40.dp)
                                            Text(ch.name, fontSize = 10.sp, color = TftTextSecondary)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                            comp.levelingGuide.forEach { step ->
                                Text("• $step", style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }

                    2 -> {
                        DetailSectionCard("Độ ưu tiên trang bị") {
                            val entries = comp.championItems.ifEmpty {
                                mapOf(comp.carryChampionId to comp.carryItems, comp.tankChampionId to comp.tankItems)
                            }
                            entries.forEach { (champId, itemIds) ->
                                val ch = championMap[champId]
                                if (ch != null && itemIds.isNotEmpty()) {
                                    Text("${ch.name}:", fontWeight = FontWeight.Bold, color = TftGold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    itemIds.mapNotNull { itemMap[it] }.forEach { item ->
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                                            ItemMiniIcon(item = item, size = 24.dp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(item.name, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }

                    3 -> {
                        DetailSectionCard("Xoay bài (Flex) & Khắc chế") {
                            Text(comp.description, style = MaterialTheme.typography.bodyMedium)
                            if (comp.flexTips.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Mẹo xoay bài:", fontWeight = FontWeight.Bold, color = TftTeal)
                                Text(comp.flexTips, style = MaterialTheme.typography.bodySmall)
                            }
                            if (comp.counters.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Khắc chế:", fontWeight = FontWeight.Bold, color = TftRed)
                                Text(comp.counters, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (comp.recommendedAugmentIds.isNotEmpty()) {
                            DetailSectionCard("Lõi công nghệ ưu tiên") {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    comp.recommendedAugmentIds.mapNotNull { augmentMap[it] }.forEach { aug ->
                                        Surface(color = TftSurfaceAlt, shape = RoundedCornerShape(8.dp)) {
                                            Text(
                                                text = "${aug.name} (${aug.tier.label})",
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
    }
}

@Composable
private fun DetailSectionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        color = TftSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, TftBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun TierBadge(tier: String) {
    val color = tierColorFor(tier)
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = tier,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center
        )
    }
}

private fun tierColorFor(tier: String): Color = when (tier) {
    "S" -> TierSColor
    "A" -> TierAColor
    else -> TierBColor
}

private fun rememberBoardFromMetaOrVariant(
    comp: MetaComp,
    variantChampIds: List<String>?,
    championMap: Map<String, Champion>
): Map<BoardCell, PlacedUnit> {
    val result = mutableMapOf<BoardCell, PlacedUnit>()
    if (variantChampIds != null && variantChampIds.isNotEmpty()) {
        variantChampIds.forEachIndexed { idx, cid ->
            val champ = championMap[cid] ?: return@forEachIndexed
            val existingPos = comp.boardPositions.find { it.championId == cid }
            val cell = if (existingPos != null) {
                BoardCell(existingPos.row.coerceIn(0, 3), existingPos.col.coerceIn(0, 6))
            } else {
                BoardCell(if (idx < 4) 0 else 3, (idx * 2) % 7)
            }
            val items = comp.championItems[cid] ?: emptyList()
            val star = if (comp.star3ChampionIds.contains(cid)) 3 else 2
            result[cell] = PlacedUnit(cell = cell, champion = champ, itemIds = items, starLevel = star)
        }
    } else {
        comp.boardPositions.forEach { pos ->
            val champ = championMap[pos.championId] ?: return@forEach
            val cell = BoardCell(pos.row.coerceIn(0, 3), pos.col.coerceIn(0, 6))
            val items = comp.championItems[champ.id] ?: emptyList()
            val star = if (comp.star3ChampionIds.contains(champ.id)) 3 else 2
            result[cell] = PlacedUnit(cell = cell, champion = champ, itemIds = items, starLevel = star)
        }
    }
    return result
}
