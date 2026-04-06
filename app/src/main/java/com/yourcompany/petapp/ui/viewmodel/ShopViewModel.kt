package com.yourcompany.petapp.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourcompany.petapp.data.models.GameStateEntity
import com.yourcompany.petapp.data.models.InventoryEntity
import com.yourcompany.petapp.data.repository.PetRepository
import com.yourcompany.petapp.data.repository.ShopRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ShopUiState(
    val shopItems: List<com.yourcompany.petapp.data.models.Item> = emptyList(),
    val inventory: List<InventoryEntity> = emptyList(),
    val gameState: GameStateEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val shopRepository: ShopRepository,
    private val petRepository: PetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    init {
        loadShopItems()
        loadGameState()
        loadInventory()
    }

    private fun loadShopItems() {
        val items = shopRepository.getAllShopItems()
        _uiState.update { it.copy(shopItems = items) }
    }

    private fun loadGameState() {
        viewModelScope.launch {
            try {
                val gameState = petRepository.getGameState()
                _uiState.update { it.copy(gameState = gameState) }
            } catch (e: Exception) {
                Log.e("ShopViewModel", "Failed to load game state", e)
            }
        }
    }

    private fun loadInventory() {
        viewModelScope.launch {
            try {
                val inventory = petRepository.getInventory()
                _uiState.update { it.copy(inventory = inventory) }
            } catch (e: Exception) {
                Log.e("ShopViewModel", "Failed to load inventory", e)
            }
        }
    }

    fun purchaseItem(itemId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            shopRepository.purchaseItem(itemId)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                    loadGameState()
                    loadInventory()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "购买失败"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
