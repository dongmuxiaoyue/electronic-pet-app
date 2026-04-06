package com.yourcompany.petapp.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourcompany.petapp.data.models.GameStateEntity
import com.yourcompany.petapp.data.models.InventoryEntity
import com.yourcompany.petapp.data.models.Pet
import com.yourcompany.petapp.data.models.PetType
import com.yourcompany.petapp.data.repository.PetRepository
import com.yourcompany.petapp.data.repository.ShopRepository
import com.yourcompany.petapp.domain.PetAction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdoptionUiState(
    val selectedPetType: PetType? = null,
    val petName: String = "",
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String = ""
)

sealed class NavigationEvent {
    data class GoToHome(val petId: String) : NavigationEvent()
}

@HiltViewModel
class AdoptionViewModel @Inject constructor(
    private val petRepository: PetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdoptionUiState())
    val uiState: StateFlow<AdoptionUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableStateFlow<NavigationEvent?>(null)
    val navigationEvent = _navigationEvent.asSharedFlow()

    fun selectPetType(petType: PetType) {
        _uiState.update { it.copy(selectedPetType = petType) }
    }

    fun updatePetName(name: String) {
        _uiState.update { it.copy(petName = name) }
    }

    fun adoptPet() {
        viewModelScope.launch {
            val state = _uiState.value

            if (state.petName.isBlank()) {
                _uiState.update { it.copy(isError = true, errorMessage = "请给宠物起个名字") }
                return@launch
            }

            if (state.selectedPetType == null) {
                _uiState.update { it.copy(isError = true, errorMessage = "请选择一个宠物") }
                return@launch
            }

            _uiState.update { it.copy(isLoading = true, isError = false) }

            petRepository.adoptPet(state.petName, state.selectedPetType)
                .onSuccess { pet ->
                    _uiState.update { it.copy(isLoading = false) }
                    _navigationEvent.value = NavigationEvent.GoToHome(pet.id)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isError = true,
                            errorMessage = error.message ?: "领养失败"
                        )
                    }
                }
        }
    }

    fun clearNavigationEvent() {
        _navigationEvent.value = null
    }
}
