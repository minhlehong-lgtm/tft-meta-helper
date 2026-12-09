package com.tfthelper.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tfthelper.app.model.ActiveTrait
import com.tfthelper.app.model.BoardCell
import com.tfthelper.app.model.Champion
import com.tfthelper.app.model.ChampionSuggestion
import com.tfthelper.app.model.SavedCustomComp
import com.tfthelper.app.model.TftItem
import kotlin.math.roundToInt
import com.tfthelper.app.ui.components.ChampionAvatar
import com.tfthelper.app.ui.components.HexBoardGrid
import com.tfthelper.app.ui.theme.TftGold
import com.tfthelper.app.ui.theme.TftSurface
import com.tfthelper.app.ui.theme.TftSurfaceAlt
import com.tfthelper.app.ui.theme.TftTeal
import com.tfthelper.app.ui.theme.TftTextSecondary
import com.tfthelper.app.ui.theme.costColor
import com.tfthelper.app.viewmodel.TftUiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BuilderScreen(
    state: TftUiState,
    activeTraits: List<ActiveTrait>,
    suggestedChampions: List<ChampionSuggestion>,
    estimatedPower: Int,
    onSelectCell: (BoardCell?) -> Unit,
    onPlaceChampion: (Champion) -> Unit,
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
    var showSaveDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var compNameInput by remember { mutableStateOf("") }
    var importCodeInput by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf(false) }

    val selectedUnit = state.selectedCell?.let { state.builderUnits[it] }
    val itemMap = state.database.items.associateBy { it.id }

    val density = LocalDensity.current
    val cellBounds = remember { mutableStateMapOf<BoardCell, Rect>() }
    var rootBounds by remember { mutableStateOf(Rect.Zero) }
    var draggingItem by remember { mutableStateOf<TftItem?>(null) }
    var dragWindowPos by remember { mutableStateOf(Offset.Zero) }
    var itemTrayFilter by remember { mutableStateOf("CORE") }
    val currentUnits by rememberUpdatedState(state.builderUnits)

    val hoveredDropCell = remember(draggingItem, dragWindowPos, state.builderUnits) {
        if (draggingItem == null) null
        else cellBounds.entries.firstOrNull { (cell, rect) ->
            state.builderUnits.containsKey(cell) && rect.contains(dragWindowPos)
        }?.key
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords -> rootBounds = coords.boundsInWindow() }
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Xây dựng đội hình",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tướng trên sân: ${state.builderUnits.size} • Giữ & kéo ô để đổi chỗ",
                        style = MaterialTheme.typography.bodySmall,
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

        // Bàn cờ lục giác 4x7
        item {
            HexBoardGrid(
                units = state.builderUnits,
                selectedCell = state.selectedCell,
                interactive = true,
                itemMap = itemMap,
                highlightedDropCell = hoveredDropCell,
                onCellBoundsChanged = { cell, rect -> cellBounds[cell] = rect },
                onCellClick = { cell -> onSelectCell(cell) },
                onMoveOrSwap = onMoveOrSwap
            )
        }

        // Bảng icon trang bị kéo-thả trực tiếp vào tướng (tối đa 3 món)
        item {
            Surface(
                color = TftSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, TftSurfaceAlt)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kho trang bị (kéo thả vào tướng)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = TftGold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("ALL" to "Tất cả", "CORE" to "Đồ ghép", "EMBLEM" to "Ấn").forEach { (k, lbl) ->
                                val active = itemTrayFilter == k
                                Surface(
                                    modifier = Modifier.clickable { itemTrayFilter = k },
                                    color = if (active) TftGold.copy(alpha = 0.25f) else TftSurfaceAlt,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, if (active) TftGold else Color.Transparent)
                                ) {
                                    Text(
                                        text = lbl,
                                        fontSize = 10.sp,
                                        color = if (active) TftGold else TftTextSecondary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    val trayItems = state.database.items.filter { item ->
                        when (itemTrayFilter) {
                            "CORE" -> item.components.isNotEmpty() && !item.isEmblem
                            "EMBLEM" -> item.isEmblem
                            else -> true
                        }
                    }.take(30)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        trayItems.forEach { item ->
                            var itemBoxBounds by remember { mutableStateOf(Rect.Zero) }
                            val latestBoxBounds by rememberUpdatedState(itemBoxBounds)
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TftSurfaceAlt)
                                    .border(1.dp, if (item.isEmblem) TftTeal else Color(0xFF3A3A47), RoundedCornerShape(8.dp))
                                    .onGloballyPositioned { coords -> itemBoxBounds = coords.boundsInWindow() }
                                    .clickable {
                                        if (state.selectedCell != null && state.builderUnits.containsKey(state.selectedCell)) {
                                            onEquipItemOnCell(state.selectedCell, item.id)
                                        }
                                    }
                                    .pointerInput(item.id) {
                                        detectDragGestures(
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
                                        model = item.iconUrl,
                                        contentDescription = item.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(item.name.take(2), fontSize = 10.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Chỉ số sức mạnh ước lượng
        if (state.builderUnits.isNotEmpty()) {
            item {
                Surface(
                    color = TftSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TftSurfaceAlt)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sức mạnh ước lượng", style = MaterialTheme.typography.labelLarge)
                            Text("$estimatedPower / 100", color = TftGold, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { estimatedPower / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = TftGold,
                            trackColor = TftSurfaceAlt
                        )
                    }
                }
            }
        }

        // Tộc / Hệ đang kích hoạt
        item {
            Text("Tộc / Hệ kích hoạt", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            if (activeTraits.isEmpty()) {
                Text(
                    text = "Chạm ô lục giác trống rồi chọn tướng bên dưới để xếp bài.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TftTextSecondary
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    activeTraits.forEach { active ->
                        val isActivated = active.activeBreakpoint != null
                        val bg = if (isActivated) TftGold.copy(alpha = 0.2f) else TftSurface
                        val borderColor = if (isActivated) TftGold else TftSurfaceAlt
                        Surface(
                            color = bg,
                            border = BorderStroke(1.dp, borderColor),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            val targetText = active.nextBreakpoint?.toString()
                                ?: active.activeBreakpoint?.toString()
                                ?: active.trait.breakpoints.firstOrNull()?.toString()
                                ?: "-"
                            Text(
                                text = "${active.trait.name} ${active.count}/$targetText",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isActivated) TftGold else TftTextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // Gợi ý tướng kích hệ tiếp theo
        if (suggestedChampions.isNotEmpty()) {
            item {
                Text(
                    text = "Gợi ý tướng bổ sung kích hệ",
                    style = MaterialTheme.typography.titleSmall,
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

        // Khay chọn tướng
        item {
            Text("Chọn tướng thêm vào sân", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedChampionCostFilter == null,
                        onClick = { onCostFilterChanged(null) },
                        label = { Text("Tất cả") }
                    )
                }
                items(listOf(1, 2, 3, 4, 5)) { cost ->
                    FilterChip(
                        selected = state.selectedChampionCostFilter == cost,
                        onClick = { onCostFilterChanged(cost) },
                        label = { Text("$cost vàng") }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            val champs = state.database.champions.filter {
                state.selectedChampionCostFilter == null || it.cost == state.selectedChampionCostFilter
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                champs.forEach { champ ->
                    Surface(
                        modifier = Modifier.clickable { onPlaceChampion(champ) },
                        color = costColor(champ.cost).copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, costColor(champ.cost)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ChampionAvatar(champion = champ, size = 32.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(champ.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = "${champ.cost}g • ${champ.traits.joinToString("/")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TftTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Đội hình đã lưu bền vững
        if (state.savedComps.isNotEmpty()) {
            item {
                Text("Đội hình đã lưu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.savedComps.forEach { saved ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLoadSavedComp(saved) },
                            color = TftSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TftSurfaceAlt)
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

    // Bottom Sheet cấu hình tướng khi chạm vào ô đang có tướng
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

                // Chỉnh cấp sao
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

                // Gắn trang bị & Ấn Tộc/Hệ
                Text(
                    text = "Trang bị & Ấn Tộc/Hệ (${selectedUnit.itemIds.size}/3):",
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.database.items, key = { it.id }) { item ->
                        val equipped = selectedUnit.itemIds.contains(item.id)
                        FilterChip(
                            selected = equipped,
                            onClick = { onToggleItem(item.id) },
                            label = {
                                Text(
                                    text = if (item.isEmblem) "🏅 ${item.name}" else item.name,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
                if (selectedUnit.itemIds.isNotEmpty()) {
                    Text(
                        text = "Đang mang: " + selectedUnit.itemIds.mapNotNull { itemMap[it]?.name }.joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = TftGold
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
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

    // Overlay icon trang bị đang kéo bay theo ngón tay
    draggingItem?.let { item ->
        val sizePx = with(density) { 46.dp.toPx() }
        val localX = (dragWindowPos.x - rootBounds.left - sizePx / 2f).roundToInt()
        val localY = (dragWindowPos.y - rootBounds.top - sizePx / 2f).roundToInt()
        Box(
            modifier = Modifier
                .offset { IntOffset(localX, localY) }
                .size(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(TftSurface)
                .border(2.dp, TftGold, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = item.iconUrl,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
    } // Close outer Box
}
