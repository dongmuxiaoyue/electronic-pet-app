package com.yourcompany.petapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourcompany.petapp.data.models.GameStateEntity
import com.yourcompany.petapp.data.models.InventoryEntity
import com.yourcompany.petapp.data.models.Pet
import com.yourcompany.petapp.data.models.RoomType
import com.yourcompany.petapp.data.repository.PetRepository
import com.yourcompany.petapp.data.repository.ShopRepository
import com.yourcompany.petapp.domain.PetAction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val pet: Pet? = null,
    val gameState: GameStateEntity? = null,
    val inventory: List<InventoryEntity> = emptyList(),
    val currentRoom: RoomType = RoomType.LIVING_ROOM
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val petRepository: PetRepository,
    private val shopRepository: ShopRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadPetData()
        loadGameState()
        loadInventory()
    }

    private fun loadPetData() {
        viewModelScope.launch {
            petRepository.getCurrentPet().collectLatest { pet ->
                _uiState.update { it.copy(pet = pet) }
            }
        }
    }

    private fun loadGameState() {
        viewModelScope.launch {
            try {
                val gameState = petRepository.getGameState()
                _uiState.update { it.copy(gameState = gameState) }
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Failed to load game state", e)
            }
        }
    }

    private fun loadInventory() {
        viewModelScope.launch {
            try {
                val inventory = petRepository.getInventory()
                _uiState.update { it.copy(inventory = inventory) }
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Failed to load inventory", e)
            }
        }
    }

    fun feedPet(foodId: String) {
        viewModelScope.launch {
            val food = shopRepository.getAllShopItems().find { it.id == foodId }
            if (food != null) {
                petRepository.performPetAction(PetAction.Feed(food))
                    .onSuccess { loadInventory() }
                    .onFailure { error -> Log.e("HomeViewModel", "Failed to feed pet", error) }
            }
        }
    }

    fun giveWaterToPet(waterId: String) {
        viewModelScope.launch {
            val water = shopRepository.getAllShopItems().find { it.id == waterId }
            if (water != null) {
                petRepository.performPetAction(PetAction.GiveWater(water))
                    .onSuccess { loadInventory() }
                    .onFailure { error -> Log.e("HomeViewModel", "Failed to give water", error) }
            }
        }
    }

    fun cleanPet() {
        viewModelScope.launch {
            petRepository.performPetAction(PetAction.Clean)
                .onFailure { error -> Log.e("HomeViewModel", "Failed to clean pet", error) }
        }
    }

    fun playWithPet(toyId: String) {
        viewModelScope.launch {
            val toy = shopRepository.getAllShopItems().find { it.id == toyId }
            if (toy != null) {
                petRepository.performPetAction(PetAction.Play(toy))
                    .onSuccess { loadInventory() }
                    .onFailure { error -> Log.e("HomeViewModel", "Failed to play with pet", error) }
            }
        }
    }

    fun letPetSleep() {
        viewModelScope.launch {
            petRepository.performPetAction(PetAction.Sleep)
                .onFailure { error -> Log.e("HomeViewModel", "Failed to let pet sleep", error) }
        }
    }

    fun giveMedicine(medicineId: String) {
        viewModelScope.launch {
            val medicine = shopRepository.getAllShopItems().find { it.id == medicineId }
            if (medicine != null) {
                petRepository.performPetAction(PetAction.GiveMedicine(medicine))
                    .onSuccess { loadInventory() }
                    .onFailure { error -> Log.e("HomeViewModel", "Failed to give medicine", error) }
            }
        }
    }

    fun movePetToRoom(roomType: RoomType) {
        _uiState.update { it.copy(currentRoom = roomType) }
    }

    override fun onCleared() {
        super.onCleared()
        petRepository.cleanup()
    }
}
