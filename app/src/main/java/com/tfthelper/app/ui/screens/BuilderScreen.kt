package com.tfthelper.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tfthelper.app.model.ActiveTrait
import com.tfthelper.app.model.BoardCell
import com.tfthelper.app.model.Champion
import com.tfthelper.app.model.ChampionSuggestion
import com.tfthelper.app.model.SavedCustomComp
import com.tfthelper.app.model.TftItem
import com.tfthelper.app.ui.components.ChampionAvatar
import com.tfthelper.app.ui.components.HexBoardGrid
import com.tfthelper.app.ui.components.HexagonShape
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuilderScreen(
    state: TftUiState,
    activeTraits: List<ActiveTrait>,
    suggestedChampions: List<ChampionSuggestion>,
    estimatedPower: Int,
    onSelectCell: (BoardCell?) -> Unit,
    onPlaceChampion: (Champion) -> Unit,
    onPlaceChampionAtCell: (BoardCell, Champion) -> Unit,
    onMoveOrSwap: (BoardCell, BoardCell) -> Unit,
    onSetStarLevel: (BoardCell, Int) -> Unit,
    onRemoveUnit: (BoardCell) -> Unit,
    onToggleItem: (String) -> Unit,
    onEquipItemOnCell: (BoardCell, String) -> Boolean = { _, _ -> false },
    onCostFilterChanged: (Int?) -> Unit,
    onClearBoard: () -> Unit,
    onSaveComp: (String) -> Unit,
    onDeleteSavedComp: (String) -> Unit,
    onLoadSavedComp: (SavedCustomComp) -> Unit,
    onExportCode: () -> String,
    onImportCode: (String) -> Boolean
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    var showSaveDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var compNameInput by remember { mutableStateOf("") }
    var importCodeInput by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf(false) }

    // 0: Khay Tướng (kéo vào sân, chạm xem thông tin), 1: Khay Trang bị
    var trayTab by remember { mutableIntStateOf(0) }
    var champSearchQuery by remember { mutableStateOf("") }
    var itemTrayFilter by remember { mutableStateOf("CORE") }
    var inspectedChampion by remember { mutableStateOf<Champion?>(null) }
    var inspectedItem by remember { mutableStateOf<TftItem?>(null) }

    val itemMap = remember(state.database.items) { state.database.items.associateBy { it.id } }
    val itemByName = remember(state.database.items) { state.database.items.associateBy { it.name } }
    val selectedUnit = state.selectedCell?.let { state.builderUnits[it] }

    val filteredChamps = remember(state.database.champions, state.selectedChampionCostFilter, champSearchQuery) {
        state.database.champions.filter { champ ->
            val matchCost = state.selectedChampionCostFilter == null || champ.cost == state.selectedChampionCostFilter
            val matchQuery = champSearchQuery.isBlank() ||
                champ.name.contains(champSearchQuery, ignoreCase = true) ||
                champ.traits.any { it.contains(champSearchQuery, ignoreCase = true) }
            matchCost && matchQuery
        }
    }
    val champRows = remember(filteredChamps) { filteredChamps.chunked(6) }

    val trayItems = remember(state.database.items, itemTrayFilter) {
        state.database.items.filter { item ->
            when (itemTrayFilter) {
                "ALL" -> true
                else -> item.category == itemTrayFilter
            }
        }
    }
    val itemRows = remember(trayItems) { trayItems.chunked(7) }

    val traitRows = remember(activeTraits) { activeTraits.chunked(2) }

    // Theo dõi kéo-thả Tướng hoặc Trang bị lên bàn cờ
    val cellBounds = remember { mutableStateMapOf<BoardCell, Rect>() }
    var rootBounds by remember { mutableStateOf(Rect.Zero) }
    var draggingChampion by remember { mutableStateOf<Champion?>(null) }
    var draggingItem by remember { mutableStateOf<TftItem?>(null) }
    var dragWindowPos by remember { mutableStateOf(Offset.Zero) }
    val currentUnits by rememberUpdatedState(state.builderUnits)

    val hoveredDropCell = remember(draggingChampion, draggingItem, dragWindowPos, state.builderUnits) {
        when {
            draggingChampion != null -> cellBounds.entries.firstOrNull { (_, rect) ->
                rect.contains(dragWindowPos)
            }?.key
            draggingItem != null -> cellBounds.entries.firstOrNull { (cell, rect) ->
                state.builderUnits.containsKey(cell) && rect.contains(dragWindowPos)
            }?.key
            else -> null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TftBgDark)
            .onGloballyPositioned { coords -> rootBounds = coords.boundsInWindow() }
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Header
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Xếp bài",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Giữ & kéo tướng/đồ vào sân • Chạm tướng trên sân để sửa",
                            style = MaterialTheme.typography.labelSmall,
                            color = TftTextSecondary
                        )
                    }
                    Row {
                        IconButton(onClick = { showImportDialog = true }) {
                            Icon(Icons.Default.Download, contentDescription = "Nhập mã", tint = TftTeal)
                        }
                        IconButton(
                            onClick = {
                                val code = onExportCode()
                                if (code.isNotBlank()) {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Mã đội hình TFT Meta Helper:\n$code")
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ đội hình"))
                                }
                            },
                            enabled = state.builderUnits.isNotEmpty()
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Chia sẻ", tint = TftTeal)
                        }
                        IconButton(onClick = { showSaveDialog = true }, enabled = state.builderUnits.isNotEmpty()) {
                            Icon(Icons.Default.Save, contentDescription = "Lưu", tint = TftGold)
                        }
                        IconButton(onClick = onClearBoard, enabled = state.builderUnits.isNotEmpty()) {
                            Icon(Icons.Default.Delete, contentDescription = "Xóa bàn cờ", tint = Color(0xFFEF4444))
                        }
                    }
                }
            }

            // Bàn cờ lục giác lớn tràn mặt tướng
            item(key = "board") {
                HexBoardGrid(
                    units = state.builderUnits,
                    selectedCell = state.selectedCell,
                    interactive = true,
                    itemMap = itemMap,
                    highlightedDropCell = hoveredDropCell,
                    onCellBoundsChanged = { cell, rect -> cellBounds[cell] = rect },
                    onCellClick = { cell ->
                        // Chỉ mở menu chỉnh tướng nếu ô đó đang có tướng; ô trống thì bỏ chọn
                        if (state.builderUnits.containsKey(cell)) {
                            onSelectCell(cell)
                        } else {
                            onSelectCell(null)
                        }
                    },
                    onMoveOrSwap = onMoveOrSwap
                )
            }

            // Thanh Tướng trên sân & Sức mạnh ước lượng gọn
            if (state.builderUnits.isNotEmpty()) {
                item(key = "power") {
                    Surface(
                        color = TftSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, TftBorder)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Sân: ${state.builderUnits.size} tướng", style = MaterialTheme.typography.labelMedium)
                                Text("Sức mạnh: $estimatedPower / 100", color = TftGold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            LinearProgressIndicator(
                                progress = { estimatedPower / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = TftGold,
                                trackColor = TftSurfaceAlt
                            )
                        }
                    }
                }
            }

            // Bảng Tộc/Hệ hiện tại giống Ảnh 2
            item(key = "traits_panel") {
                Surface(
                    color = TftSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TftBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Tộc/Hệ",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (activeTraits.isEmpty()) {
                            Text(
                                text = "Chạm giữ và kéo tướng lên sân để kích hoạt Tộc/Hệ.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TftTextSecondary
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                traitRows.forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { active ->
                                            val isActivated = active.activeBreakpoint != null
                                            val hexBg = if (isActivated) Color(0xFFB45309) else Color(0xFF262A34)
                                            val hexBorder = if (isActivated) TftGold else Color(0xFF4B5563)
                                            val targetText = active.nextBreakpoint?.toString()
                                                ?: active.activeBreakpoint?.toString()
                                                ?: active.trait.breakpoints.firstOrNull()?.toString()
                                                ?: "1"

                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(HexagonShape)
                                                        .background(hexBg)
                                                        .border(1.5.dp, hexBorder, HexagonShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (active.trait.iconUrl.isNotBlank()) {
                                                        AsyncImage(
                                                            model = remember(active.trait.iconUrl) {
                                                                ImageRequest.Builder(context)
                                                                    .data(active.trait.iconUrl)
                                                                    .size(64)
                                                                    .build()
                                                            },
                                                            contentDescription = active.trait.name,
                                                            colorFilter = ColorFilter.tint(
                                                                if (isActivated) Color.White else Color(0xFF9CA3AF)
                                                            ),
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    } else {
                                                        Text(
                                                            text = active.trait.name.take(2),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        text = active.trait.name,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (isActivated) Color.White else TftTextSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${active.count}/$targetText",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isActivated) TftGold else TftTextSecondary
                                                    )
                                                }
                                            }
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Gợi ý tướng bổ sung kích hệ
            if (suggestedChampions.isNotEmpty()) {
                item(key = "suggestions") {
                    Text(
                        text = "Gợi ý bổ sung kích hệ (chạm hoặc kéo)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = TftTeal
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(suggestedChampions, key = { it.champion.id }) { suggestion ->
                            Surface(
                                modifier = Modifier.clickable { onPlaceChampion(suggestion.champion) },
                                color = TftSurface,
                                border = BorderStroke(1.dp, TftTeal.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ChampionAvatar(champion = suggestion.champion, size = 34.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(suggestion.champion.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                        Text(
                                            text = "+ " + suggestion.unlockedTraits.joinToString("/"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TftTeal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Thanh chuyển 2 Tab: Tướng | Trang bị
            item(key = "tray_tabs") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("Tướng (kéo vào sân)", "Trang bị (${trayItems.size})").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = trayTab == idx,
                            onClick = { trayTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2)
                        ) {
                            Text(label, maxLines = 1, fontSize = 12.sp)
                        }
                    }
                }
            }

            if (trayTab == 0) {
                // Thanh tìm kiếm & lọc giá tướng
                item(key = "champ_filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = champSearchQuery,
                            onValueChange = { champSearchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Tìm tướng hoặc tộc/hệ (chạm xem chi tiết, giữ kéo vào sân)...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = state.selectedChampionCostFilter == null,
                                    onClick = { onCostFilterChanged(null) },
                                    label = { Text("Tất cả") }
                                )
                            }
                            items(listOf(1, 2, 3, 4, 5, 7)) { cost ->
                                FilterChip(
                                    selected = state.selectedChampionCostFilter == cost,
                                    onClick = {
                                        onCostFilterChanged(if (state.selectedChampionCostFilter == cost) null else cost)
                                    },
                                    label = { Text("🪙 $cost") }
                                )
                            }
                        }
                    }
                }

                // Lưới Tướng 6 cột giống Ảnh 1 (recycle mượt 120Hz trong LazyColumn)
                itemsIndexed(
                    items = champRows,
                    key = { rowIdx, row -> "crow_${rowIdx}_${row.first().id}" }
                ) { _, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { champ ->
                            var boxBounds by remember { mutableStateOf(Rect.Zero) }
                            val latestBounds by rememberUpdatedState(boxBounds)
                            val borderColor = costColor(champ.cost)

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .onGloballyPositioned { coords -> boxBounds = coords.boundsInWindow() }
                                    .clickable { inspectedChampion = champ }
                                    .pointerInput(champ.id) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { startOffset ->
                                                draggingChampion = champ
                                                dragWindowPos = Offset(
                                                    latestBounds.left + startOffset.x,
                                                    latestBounds.top + startOffset.y
                                                )
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragWindowPos += dragAmount
                                            },
                                            onDragEnd = {
                                                val target = cellBounds.entries.firstOrNull { (_, rect) ->
                                                    rect.contains(dragWindowPos)
                                                }?.key
                                                if (target != null) {
                                                    onPlaceChampionAtCell(target, champ)
                                                }
                                                draggingChampion = null
                                            },
                                            onDragCancel = { draggingChampion = null }
                                        )
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(TftSurfaceAlt)
                                        .border(1.5.dp, borderColor, RoundedCornerShape(6.dp))
                                ) {
                                    if (champ.iconUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = remember(champ.iconUrl) {
                                                ImageRequest.Builder(context)
                                                    .data(champ.iconUrl)
                                                    .size(128)
                                                    .build()
                                            },
                                            contentDescription = champ.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    // Huy hiệu ổ khóa ở góc trên trái nếu là tướng mở khóa
                                    if (champ.unlockCondition.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .padding(2.dp)
                                                .size(15.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xDD1E3A8A))
                                                .border(1.dp, Color(0xFF93C5FD), CircleShape)
                                                .align(Alignment.TopStart),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Lock,
                                                contentDescription = "Cần mở khóa",
                                                tint = Color.White,
                                                modifier = Modifier.size(9.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = champ.name,
                                    fontSize = 10.sp,
                                    color = Color(0xFFE5E7EB),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        repeat(6 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                // Bộ lọc danh mục Trang bị đầy đủ (Đồ ghép, Ánh Sáng, Tạo Tác, Ấn, Tộc/Hệ)
                item(key = "item_filters") {
                    val cats = listOf(
                        "CORE" to "Đồ ghép",
                        "RADIANT" to "Ánh Sáng",
                        "ARTIFACT" to "Tạo Tác",
                        "EMBLEM" to "Ấn Tộc/Hệ",
                        "TRAIT_SPECIAL" to "Đồ Tộc/Hệ",
                        "ALL" to "Tất cả"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(cats, key = { it.first }) { (key, label) ->
                            FilterChip(
                                selected = itemTrayFilter == key,
                                onClick = { itemTrayFilter = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                // Lưới Trang bị 7 cột (chạm xem chi tiết, giữ kéo thả vào tướng trên sân)
                itemsIndexed(
                    items = itemRows,
                    key = { rowIdx, row -> "irow_${rowIdx}_${row.first().id}" }
                ) { _, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { item ->
                            var itemBoxBounds by remember { mutableStateOf(Rect.Zero) }
                            val latestBoxBounds by rememberUpdatedState(itemBoxBounds)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TftSurfaceAlt)
                                    .border(
                                        1.dp,
                                        when (item.category) {
                                            "RADIANT" -> Color(0xFFFACC15)
                                            "ARTIFACT" -> Color(0xFFF97316)
                                            "EMBLEM" -> TftTeal
                                            else -> TftBorder
                                        },
                                        RoundedCornerShape(8.dp)
                                    )
                                    .onGloballyPositioned { coords -> itemBoxBounds = coords.boundsInWindow() }
                                    .clickable { inspectedItem = item }
                                    .pointerInput(item.id) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { startOffset ->
                                                draggingItem = item
                                                dragWindowPos = Offset(
                                                    latestBoxBounds.left + startOffset.x,
                                                    latestBoxBounds.top + startOffset.y
                                                )
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragWindowPos += dragAmount
                                            },
                                            onDragEnd = {
                                                val target = cellBounds.entries.firstOrNull { (cell, rect) ->
                                                    currentUnits.containsKey(cell) && rect.contains(dragWindowPos)
                                                }?.key
                                                if (target != null) {
                                                    onEquipItemOnCell(target, item.id)
                                                }
                                                draggingItem = null
                                            },
                                            onDragCancel = { draggingItem = null }
                                        )
                                    },
                                contentAlignment = Alignment.Center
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
                                } else {
                                    Text(item.name.take(2), fontSize = 10.sp, color = Color.White)
                                }
                            }
                        }
                        repeat(7 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Đội hình đã lưu bền vững
            if (state.savedComps.isNotEmpty()) {
                item(key = "saved_comps") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Đội hình đã lưu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        state.savedComps.forEach { saved ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onLoadSavedComp(saved) },
                                color = TftSurface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, TftBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(saved.name, fontWeight = FontWeight.SemiBold)
                                        Text("${saved.units.size} tướng", color = TftGold, style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(onClick = { onDeleteSavedComp(saved.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = TftTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Sheet CHỈ hiện khi chạm vào tướng đang đứng trên bàn cờ
        if (selectedUnit != null) {
            ModalBottomSheet(
                onDismissRequest = { onSelectCell(null) },
                containerColor = TftSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ChampionAvatar(champion = selectedUnit.champion, size = 48.dp, starLevel = selectedUnit.starLevel)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${selectedUnit.champion.name} (${selectedUnit.champion.cost} vàng)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = selectedUnit.champion.traits.joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TftTeal
                                )
                            }
                        }
                        OutlinedButton(onClick = { onRemoveUnit(selectedUnit.cell) }) {
                            Text("Bỏ tướng", color = Color(0xFFEF4444))
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Cấp sao:", style = MaterialTheme.typography.labelLarge)
                        listOf(1, 2, 3).forEach { star ->
                            FilterChip(
                                selected = selectedUnit.starLevel == star,
                                onClick = { onSetStarLevel(selectedUnit.cell, star) },
                                label = { Text("${"★".repeat(star)} ($star sao)") }
                            )
                        }
                    }

                    Text(
                        text = "Trang bị đang mang (${selectedUnit.itemIds.size}/3) — chạm để gỡ:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    if (selectedUnit.itemIds.isEmpty()) {
                        Text(
                            text = "Chuyển sang tab Trang bị rồi giữ & kéo món đồ thả thẳng vào tướng trên sân.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TftTextSecondary
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(selectedUnit.itemIds, key = { i, id -> "${i}_$id" }) { _, iid ->
                                val item = itemMap[iid]
                                if (item != null) {
                                    FilterChip(
                                        selected = true,
                                        onClick = { onToggleItem(item.id) },
                                        label = { Text("${item.name} ✕", maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        // Dialog "Thông tin tướng" khi bấm vào tướng trong khay (không tự thêm vào sân)
        inspectedChampion?.let { champ ->
            AlertDialog(
                onDismissRequest = { inspectedChampion = null },
                containerColor = TftSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChampionAvatar(champion = champ, size = 44.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(champ.name, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                text = "🪙 ${champ.cost} vàng • ${champ.traits.joinToString(" • ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TftGold
                            )
                        }
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (champ.splashUrl.isNotBlank()) {
                            AsyncImage(
                                model = champ.splashUrl,
                                contentDescription = champ.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = champ.skillName.ifBlank { "Kỹ năng ${champ.name}" },
                                fontWeight = FontWeight.Bold,
                                color = TftTeal,
                                modifier = Modifier.weight(1f)
                            )
                            if (champ.mana.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
                                    Text(" ${champ.mana}", color = Color(0xFF38BDF8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            text = champ.skillDesc.ifBlank { "Vai trò: ${champ.role}" },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE5E7EB)
                        )
                        if (champ.unlockCondition.isNotBlank()) {
                            HorizontalDivider(color = TftBorder)
                            Text("Điều kiện mở khóa:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TftGold)
                            Text(champ.unlockCondition, style = MaterialTheme.typography.bodySmall, color = TftTextSecondary)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onPlaceChampion(champ)
                            inspectedChampion = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TftGold)
                    ) {
                        Text("Thêm vào sân", color = Color(0xFF111827))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { inspectedChampion = null }) { Text("Đóng") }
                }
            )
        }

        // Dialog xem nhanh thông tin Trang bị khi chạm nhẹ vào khay Trang bị
        inspectedItem?.let { item ->
            AlertDialog(
                onDismissRequest = { inspectedItem = null },
                containerColor = TftSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = item.iconUrl,
                            contentDescription = item.name,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(item.name, fontWeight = FontWeight.Bold, color = TftGold)
                            if (item.statSummary.isNotBlank()) {
                                Text(item.statSummary, style = MaterialTheme.typography.labelSmall, color = TftTeal)
                            }
                        }
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (item.components.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Công thức:", style = MaterialTheme.typography.labelSmall, color = TftTextSecondary)
                                item.components.forEachIndexed { idx, part ->
                                    if (idx > 0) Text("+", color = TftGold)
                                    val partIcon = itemByName[part]?.iconUrl.orEmpty()
                                    if (partIcon.isNotBlank()) {
                                        AsyncImage(
                                            model = partIcon,
                                            contentDescription = part,
                                            modifier = Modifier.size(20.dp).clip(RoundedCornerShape(4.dp))
                                        )
                                    }
                                    Text(part, fontSize = 11.sp, color = Color.White)
                                }
                            }
                        }
                        Text(item.effect.ifBlank { "Trang bị ĐTCL Mùa 19" }, style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { inspectedItem = null }) { Text("Đóng") }
                }
            )
        }

        if (showSaveDialog) {
            AlertDialog(
                onDismissRequest = { showSaveDialog = false },
                containerColor = TftSurface,
                title = { Text("Lưu bài tủ") },
                text = {
                    OutlinedTextField(
                        value = compNameInput,
                        onValueChange = { compNameInput = it },
                        placeholder = { Text("Ví dụ: Bài tủ Fast 8...") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onSaveComp(compNameInput)
                            compNameInput = ""
                            showSaveDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TftGold)
                    ) {
                        Text("Lưu", color = Color(0xFF111827))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSaveDialog = false }) { Text("Hủy") }
                }
            )
        }

        if (showImportDialog) {
            AlertDialog(
                onDismissRequest = { showImportDialog = false },
                containerColor = TftSurface,
                title = { Text("Nhập mã đội hình") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = importCodeInput,
                            onValueChange = {
                                importCodeInput = it
                                importError = false
                            },
                            placeholder = { Text("Dán mã đội hình được chia sẻ...") },
                            maxLines = 4
                        )
                        if (importError) {
                            Text("Mã đội hình không hợp lệ hoặc không có tướng khớp.", color = Color(0xFFEF4444), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (onImportCode(importCodeInput)) {
                                importCodeInput = ""
                                showImportDialog = false
                            } else {
                                importError = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TftGold)
                    ) {
                        Text("Nhập", color = Color(0xFF111827))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showImportDialog = false }) { Text("Hủy") }
                }
            )
        }

        // Overlay ảnh Tướng hoặc Trang bị đang kéo bay theo ngón tay
        val activeDragUrl = draggingChampion?.iconUrl ?: draggingItem?.iconUrl
        if (activeDragUrl != null) {
            val sizePx = with(density) { 48.dp.toPx() }
            val localX = (dragWindowPos.x - rootBounds.left - sizePx / 2f).roundToInt()
            val localY = (dragWindowPos.y - rootBounds.top - sizePx / 2f).roundToInt()
            Box(
                modifier = Modifier
                    .offset { IntOffset(localX, localY) }
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TftSurface)
                    .border(2.dp, TftGold, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = activeDragUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
