package com.azhar.refreshmentcenter.ui.customer.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.model.MenuItemModel
import com.azhar.refreshmentcenter.data.repository.MenuRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val menuRepo: MenuRepository
) : ViewModel() {

    private val _category = MutableStateFlow("All")
    val category = _category.asStateFlow()

    private val _search = MutableStateFlow("")
    val search = _search.asStateFlow()

    val items: StateFlow<List<MenuItemModel>> = combine(
        menuRepo.observeMenu(), _category, _search
    ) { items, cat, q ->
        items.filter { it.isAvailable }
            .filter { cat == "All" || it.category == cat || (cat == "Winter Specials" && it.isWinterSpecial) }
            .filter { q.isBlank() || it.name.contains(q, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setCategory(c: String) { _category.value = c }
    fun setSearch(s: String) { _search.value = s }
}

