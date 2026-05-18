package com.azhar.refreshmentcenter.ui.admin.menu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.MenuItemModel
import com.azhar.refreshmentcenter.data.repository.MenuRepository
import com.azhar.refreshmentcenter.utils.ResultState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminMenuViewModel @Inject constructor(
    private val menuRepo: MenuRepository
) : ViewModel() {
    private val _category = MutableStateFlow("All")
    val category = _category.asStateFlow()
    private val _search = MutableStateFlow("")
    val search = _search.asStateFlow()

    val items: StateFlow<List<MenuItemModel>> = combine(
        menuRepo.observeMenu(), _category, _search
    ) { list, c, q ->
        list.filter { c == "All" || it.category == c }
            .filter { q.isBlank() || it.name.contains(q, true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setCategory(c: String) { _category.value = c }
    fun setSearch(s: String) { _search.value = s }
    fun toggleAvailable(item: MenuItemModel) = viewModelScope.launch {
        menuRepo.setAvailability(item.id, !item.isAvailable)
    }
    fun delete(item: MenuItemModel) = viewModelScope.launch { menuRepo.delete(item.id) }
}

@HiltViewModel
class AddEditMenuViewModel @Inject constructor(
    private val menuRepo: MenuRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val itemId: String? = savedStateHandle.get<String>("itemId")?.takeIf { it.isNotBlank() }

    val item: StateFlow<MenuItemModel?> = if (itemId != null) {
        menuRepo.observeMenu().map { list -> list.find { it.id == itemId } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    } else MutableStateFlow(MenuItemModel())

    val state = MutableStateFlow<ResultState<Unit>>(ResultState.Idle)

    fun save(model: MenuItemModel) {
        if (model.name.isBlank() || model.category.isBlank() || model.price <= 0) {
            state.value = ResultState.Error("Name, category, and price > 0 are required.")
            return
        }
        state.value = ResultState.Loading
        viewModelScope.launch {
            try { menuRepo.upsert(model); state.value = ResultState.Success(Unit) }
            catch (e: Exception) { state.value = ResultState.Error(e.message ?: "Failed") }
        }
    }
}

