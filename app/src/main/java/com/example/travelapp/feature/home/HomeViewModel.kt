package com.example.travelapp.feature.home

import androidx.lifecycle.ViewModel
import com.example.travelapp.core.common.UiState
import com.example.travelapp.feature.home.data.HomeAction
import com.example.travelapp.feature.home.data.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HomeRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow<UiState<List<HomeAction>>>(UiState.Loading)
    val state = mutableState.asStateFlow()

    init {
        loadActions()
    }

    fun loadActions() {
        val actions = repository.actions()
        mutableState.value = if (actions.isEmpty()) UiState.Empty else UiState.Success(actions)
    }
}
