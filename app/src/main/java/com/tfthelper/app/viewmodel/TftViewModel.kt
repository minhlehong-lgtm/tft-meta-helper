package com.tfthelper.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tfthelper.app.data.TftRepository
import com.tfthelper.app.logic.TftLogic
import com.tfthelper.app.model.ActiveTrait
import com.tfthelper.app.model.Augment
import com.tfthelper.app.model.AugmentComparisonResult
import com.tfthelper.app.model.AugmentTier
import com.tfthelper.app.model.BoardCell
import com.tfthelper.app.model.Champion
import com.tfthelper.app.model.ChampionSuggestion
import com.tfthelper.app.model.MetaComp
import com.tfthelper.app.model.PlacedUnit
import com.tfthelper.app.model.SavedCustomComp
import com.tfthelper.app.model.TftDatabase
import com.tfthelper.app.model.TftItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TftUiState(
    val isLoading: Boolean = true,
    val isRefreshingMeta: Boolean = false,
    val statusBanner: String? = null,
    val errorMessage: String? = null,
    val database: TftDatabase = TftDatabase(),
    val selectedMetaTier: String = "ALL",
    val metaSearchQuery: String = "",
    val selectedCompDetail: MetaComp? = null,
    val selectedAugmentTier: AugmentTier? = null,
    val augmentSearchQuery: String = "",
    val onlyRecommendedAugments: Boolean = false,
    val augmentComparisonIds: List<String> = emptyList(),
    val selectedAugmentRound: String = "2-1",
    val itemSearchQuery: String = "",
    val selectedComponentFilters: List<String> = emptyList(),
    val builderUnits: Map<BoardCell, PlacedUnit> = emptyMap(),
    val selectedCell: BoardCell? = null,
    val selectedChampionCostFilter: Int? = null,
    val savedComps: List<SavedCustomComp> = emptyList(),
    val showAuthorDialog: Boolean = false
)

class TftViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TftRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(TftUiState())
    val uiState: StateFlow<TftUiState> = _uiState.asStateFlow()

    val activeTraits: StateFlow<List<ActiveTrait>> = _uiState
        .map { state -> TftLogic.computeActiveTraits(state.builderUnits.values.toList(), state.database) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val suggestedChampions: StateFlow<List<ChampionSuggestion>> = _uiState
        .map { state -> TftLogic.suggestChampionsForTraits(state.builderUnits.values.toList(), state.database) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val estimatedPower: StateFlow<Int> = _uiState
        .map { state ->
            val units = state.builderUnits.values.toList()
            val traits = TftLogic.computeActiveTraits(units, state.database)
            TftLogic.estimatePowerScore(units, traits)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            runCatching {
                val db = repository.loadDatabase()
                val saved = repository.loadSavedComps()
                db to saved
            }.onSuccess { (db, saved) ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    database = db,
                    savedComps = saved
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Không thể tải dữ liệu TFT"
                )
            }
        }
    }

    fun refreshMetaFromCloud() {
        if (_uiState.value.isRefreshingMeta) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshingMeta = true, statusBanner = null)
            repository.refreshFromRemote()
                .onSuccess { freshDb ->
                    _uiState.value = _uiState.value.copy(
                        isRefreshingMeta = false,
                        database = freshDb,
                        statusBanner = "Đã cập nhật Meta mới nhất (${freshDb.patch})"
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isRefreshingMeta = false,
                        statusBanner = "Không thể kết nối GitHub, đang dùng dữ liệu offline."
                    )
                }
        }
    }

    fun clearStatusBanner() {
        _uiState.value = _uiState.value.copy(statusBanner = null)
    }

    fun setShowAuthorDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showAuthorDialog = show)
    }

    // --- Meta Comps ---
    fun setMetaTierFilter(tier: String) {
        _uiState.value = _uiState.value.copy(selectedMetaTier = tier)
    }

    fun setMetaSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(metaSearchQuery = query)
    }

    fun openCompDetail(comp: MetaComp?) {
        _uiState.value = _uiState.value.copy(selectedCompDetail = comp)
    }

    fun filteredMetaComps(): List<MetaComp> {
        val state = _uiState.value
        return state.database.metaComps.filter { comp ->
            val matchTier = state.selectedMetaTier == "ALL" || comp.tier == state.selectedMetaTier
            val matchQuery = state.metaSearchQuery.isBlank() ||
                comp.name.contains(state.metaSearchQuery, ignoreCase = true) ||
                comp.playstyle.contains(state.metaSearchQuery, ignoreCase = true)
            matchTier && matchQuery
        }
    }

    // --- Team Builder ---
    fun selectBoardCell(cell: BoardCell?) {
        _uiState.value = _uiState.value.copy(selectedCell = cell)
    }

    fun setChampionCostFilter(cost: Int?) {
        _uiState.value = _uiState.value.copy(selectedChampionCostFilter = cost)
    }

    fun placeChampionAtSelectedCell(champion: Champion) {
        val targetCell = _uiState.value.selectedCell ?: findFirstEmptyCell() ?: return
        val updated = _uiState.value.builderUnits.toMutableMap()
        val existing = updated[targetCell]
        updated[targetCell] = PlacedUnit(
            cell = targetCell,
            champion = champion,
            itemIds = existing?.itemIds ?: emptyList(),
            starLevel = existing?.starLevel ?: 2
        )
        _uiState.value = _uiState.value.copy(
            builderUnits = updated,
            selectedCell = targetCell
        )
    }

    fun placeChampionAtCell(cell: BoardCell, champion: Champion) {
        val updated = _uiState.value.builderUnits.toMutableMap()
        val existing = updated[cell]
        updated[cell] = PlacedUnit(
            cell = cell,
            champion = champion,
            itemIds = existing?.itemIds ?: emptyList(),
            starLevel = existing?.starLevel ?: 2
        )
        _uiState.value = _uiState.value.copy(
            builderUnits = updated,
            selectedCell = null
        )
    }

    fun moveOrSwapUnit(from: BoardCell, to: BoardCell) {
        if (from == to) return
        val updated = _uiState.value.builderUnits.toMutableMap()
        val sourceUnit = updated[from] ?: return
        val destUnit = updated[to]
        if (destUnit != null) {
            updated[from] = destUnit.copy(cell = from)
        } else {
            updated.remove(from)
        }
        updated[to] = sourceUnit.copy(cell = to)
        _uiState.value = _uiState.value.copy(
            builderUnits = updated,
            selectedCell = null
        )
    }

    fun setUnitStarLevel(cell: BoardCell, starLevel: Int) {
        val updated = _uiState.value.builderUnits.toMutableMap()
        val unit = updated[cell] ?: return
        updated[cell] = unit.copy(starLevel = starLevel.coerceIn(1, 3))
        _uiState.value = _uiState.value.copy(builderUnits = updated)
    }

    fun removeUnitAt(cell: BoardCell) {
        val updated = _uiState.value.builderUnits.toMutableMap()
        updated.remove(cell)
        _uiState.value = _uiState.value.copy(
            builderUnits = updated,
            selectedCell = if (_uiState.value.selectedCell == cell) null else _uiState.value.selectedCell
        )
    }

    fun toggleItemOnSelectedUnit(itemId: String) {
        val cell = _uiState.value.selectedCell ?: return
        val unit = _uiState.value.builderUnits[cell] ?: return
        val currentItems = unit.itemIds.toMutableList()
        if (currentItems.contains(itemId)) {
            currentItems.remove(itemId)
        } else if (currentItems.size < 3) {
            currentItems.add(itemId)
        }
        val updated = _uiState.value.builderUnits.toMutableMap()
        updated[cell] = unit.copy(itemIds = currentItems)
        _uiState.value = _uiState.value.copy(builderUnits = updated)
    }

    fun equipItemOnCell(cell: BoardCell, itemId: String): Boolean {
        val unit = _uiState.value.builderUnits[cell] ?: return false
        val currentItems = unit.itemIds.toMutableList()
        if (currentItems.size >= 3) {
            _uiState.value = _uiState.value.copy(statusBanner = "${unit.champion.name} đã đủ tối đa 3 trang bị!")
            return false
        }
        currentItems.add(itemId)
        val updated = _uiState.value.builderUnits.toMutableMap()
        updated[cell] = unit.copy(itemIds = currentItems)
        _uiState.value = _uiState.value.copy(builderUnits = updated)
        return true
    }

    fun clearBoard() {
        _uiState.value = _uiState.value.copy(builderUnits = emptyMap(), selectedCell = null)
    }

    fun loadMetaCompIntoBuilder(comp: MetaComp) {
        val championMap = _uiState.value.database.champions.associateBy { it.id }
        val newBoard = mutableMapOf<BoardCell, PlacedUnit>()
        if (comp.boardPositions.isNotEmpty()) {
            comp.boardPositions.forEach { pos ->
                val champ = championMap[pos.championId] ?: return@forEach
                val cell = BoardCell(pos.row.coerceIn(0, 3), pos.col.coerceIn(0, 6))
                val items = when (champ.id) {
                    comp.carryChampionId -> comp.carryItems.take(3)
                    comp.tankChampionId -> comp.tankItems.take(3)
                    else -> emptyList()
                }
                newBoard[cell] = PlacedUnit(cell = cell, champion = champ, itemIds = items, starLevel = 2)
            }
        } else {
            comp.championIds.forEachIndexed { index, id ->
                val champ = championMap[id] ?: return@forEachIndexed
                val cell = BoardCell(index / 7, index % 7)
                val items = if (champ.id == comp.carryChampionId) comp.carryItems.take(3) else emptyList()
                newBoard[cell] = PlacedUnit(cell = cell, champion = champ, itemIds = items, starLevel = 2)
            }
        }
        _uiState.value = _uiState.value.copy(
            builderUnits = newBoard,
            selectedCell = null,
            selectedCompDetail = null
        )
    }

    fun saveCurrentComp(name: String) {
        val units = _uiState.value.builderUnits.values.toList()
        if (units.isEmpty()) return
        val cleanName = name.trim().ifEmpty { "Bài tủ #${_uiState.value.savedComps.size + 1}" }
        val newSaved = SavedCustomComp(
            id = "custom_${System.currentTimeMillis()}",
            name = cleanName,
            units = units
        )
        val newList = listOf(newSaved) + _uiState.value.savedComps
        _uiState.value = _uiState.value.copy(savedComps = newList)
        viewModelScope.launch { repository.persistSavedComps(newList) }
    }

    fun deleteSavedComp(id: String) {
        val newList = _uiState.value.savedComps.filterNot { it.id == id }
        _uiState.value = _uiState.value.copy(savedComps = newList)
        viewModelScope.launch { repository.persistSavedComps(newList) }
    }

    fun loadSavedComp(saved: SavedCustomComp) {
        val newBoard = saved.units.associateBy { it.cell }
        _uiState.value = _uiState.value.copy(
            builderUnits = newBoard,
            selectedCell = null
        )
    }

    fun exportCurrentTeamCode(): String {
        return TftLogic.encodeTeamCode(_uiState.value.builderUnits.values.toList())
    }

    fun importTeamCode(code: String): Boolean {
        val units = TftLogic.decodeTeamCode(code, _uiState.value.database)
        if (units.isEmpty()) return false
        _uiState.value = _uiState.value.copy(
            builderUnits = units.associateBy { it.cell },
            selectedCell = null,
            statusBanner = "Đã nhập đội hình (${units.size} tướng)"
        )
        return true
    }

    // --- Augments & Picker ---
    fun setAugmentTierFilter(tier: AugmentTier?) {
        _uiState.value = _uiState.value.copy(selectedAugmentTier = tier)
    }

    fun setAugmentSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(augmentSearchQuery = query)
    }

    fun toggleOnlyRecommendedAugments() {
        _uiState.value = _uiState.value.copy(
            onlyRecommendedAugments = !_uiState.value.onlyRecommendedAugments
        )
    }

    fun setAugmentRound(round: String) {
        _uiState.value = _uiState.value.copy(selectedAugmentRound = round)
    }

    fun setComparisonAugmentAt(slotIndex: Int, augmentId: String) {
        val current = _uiState.value.augmentComparisonIds.toMutableList()
        while (current.size <= slotIndex) current.add("")
        current[slotIndex] = augmentId
        _uiState.value = _uiState.value.copy(augmentComparisonIds = current.take(3))
    }

    fun clearComparisonAugments() {
        _uiState.value = _uiState.value.copy(augmentComparisonIds = emptyList())
    }

    fun compareSelectedAugments(): List<AugmentComparisonResult> {
        val augMap = _uiState.value.database.augments.associateBy { it.id }
        val selected = _uiState.value.augmentComparisonIds.mapNotNull { augMap[it] }
        if (selected.isEmpty()) return emptyList()
        return TftLogic.rankAugmentsForComparison(
            selectedAugments = selected,
            activeTraits = activeTraits.value,
            selectedRound = _uiState.value.selectedAugmentRound
        )
    }

    fun filteredAugments(): List<Augment> {
        val state = _uiState.value
        val activeTraitNames = activeTraits.value
            .filter { it.activeBreakpoint != null }
            .map { it.trait.name }
            .toSet()

        return state.database.augments.filter { aug ->
            val matchTier = state.selectedAugmentTier == null || aug.tier == state.selectedAugmentTier
            val matchQuery = state.augmentSearchQuery.isBlank() ||
                aug.name.contains(state.augmentSearchQuery, ignoreCase = true) ||
                aug.description.contains(state.augmentSearchQuery, ignoreCase = true)
            val matchRecommended = !state.onlyRecommendedAugments ||
                activeTraitNames.isEmpty() ||
                aug.recommendedTags.any { tag -> activeTraitNames.contains(tag) }
            matchTier && matchQuery && matchRecommended
        }
    }

    // --- Items & Tools ---
    fun setItemSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(itemSearchQuery = query)
    }

    fun toggleComponentFilter(componentName: String) {
        val current = _uiState.value.selectedComponentFilters.toMutableList()
        if (current.contains(componentName)) {
            current.remove(componentName)
        } else if (current.size < 2) {
            current.add(componentName)
        } else {
            current[1] = componentName
        }
        _uiState.value = _uiState.value.copy(selectedComponentFilters = current)
    }

    fun clearComponentFilters() {
        _uiState.value = _uiState.value.copy(selectedComponentFilters = emptyList())
    }

    fun filteredItems(): List<TftItem> {
        val state = _uiState.value
        val selectedComps = state.selectedComponentFilters
        return state.database.items.filter { item ->
            val matchQuery = state.itemSearchQuery.isBlank() ||
                item.name.contains(state.itemSearchQuery, ignoreCase = true) ||
                item.components.any { it.contains(state.itemSearchQuery, ignoreCase = true) }

            val matchComponents = when (selectedComps.size) {
                0 -> true
                1 -> item.components.contains(selectedComps[0])
                else -> {
                    val a = selectedComps[0]
                    val b = selectedComps[1]
                    (item.components == listOf(a, b)) || (item.components == listOf(b, a))
                }
            }
            matchQuery && matchComponents
        }
    }

    private fun findFirstEmptyCell(): BoardCell? {
        val occupied = _uiState.value.builderUnits.keys
        for (row in 0 until 4) {
            for (col in 0 until 7) {
                val cell = BoardCell(row, col)
                if (!occupied.contains(cell)) return cell
            }
        }
        return null
    }
}
