package com.yourcompany.petapp.data.repository

import android.util.Log
import com.yourcompany.petapp.data.database.*
import com.yourcompany.petapp.data.models.*
import com.yourcompany.petapp.domain.PetAction
import com.yourcompany.petapp.domain.PetBehaviorSystem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.maxOf

class PetRepository @javax.inject.Inject constructor(
    private val petDao: PetDao,
    private val gameStateDao: GameStateDao,
    private val inventoryDao: InventoryDao,
    private val behaviorSystem: PetBehaviorSystem
) {
    private val gameScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var updateJob: Job? = null

    fun getCurrentPet(): Flow<Pet?> {
        return gameStateDao.getGameState().flatMapLatest { gameState ->
            if (gameState.currentPetId != null) {
                petDao.observePet().flatMapLatest { entity ->
                    if (entity != null) {
                        flowOf(entity.toPet())
                    } else {
                        flowOf(null)
                    }
                }
            } else {
                flowOf(null)
            }
        }
    }

    suspend fun adoptPet(name: String, type: PetType): Result<Pet> {
        return try {
            val newPet = Pet(
                id = UUID.randomUUID().toString(),
                name = name,
                type = type,
                birthTime = System.currentTimeMillis(),
                lastUpdateTime = System.currentTimeMillis(),
                stats = PetStats(),
                position = Position(RoomType.LIVING_ROOM, 0.5f, 0.5f),
                mood = Mood.NORMAL,
                healthStatus = HealthStatus.HEALTHY
            )

            petDao.insertPet(newPet.toEntity())
            val gameState = gameStateDao.getGameState()
            gameStateDao.updateGameState(gameState.copy(currentPetId = newPet.id))
            startGameLoop(newPet.id)
            Result.success(newPet)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun performPetAction(action: PetAction): Result<Pet> {
        return try {
            val currentPet = getCurrentPet().firstOrNull()
                ?: return Result.failure(IllegalStateException("没有领养的宠物"))

            val updatedPet = behaviorSystem.handlePetAction(currentPet, action)
            petDao.updatePet(updatedPet.toEntity())

            when (action) {
                is PetAction.Feed -> consumeItem(action.item.id)
                is PetAction.GiveWater -> consumeItem(action.item.id)
                is PetAction.GiveMedicine -> consumeItem(action.medicine.id)
                is PetAction.Play -> consumeItem(action.toy.id)
                else -> {}
            }

            Result.success(updatedPet)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGameState(): GameStateEntity {
        return gameStateDao.getGameState()
    }

    suspend fun updateCoins(amount: Int): Result<GameStateEntity> {
        return try {
            val gameState = gameStateDao.getGameState()
            val updatedState = gameState.copy(coins = gameState.coins + amount)
            gameStateDao.updateGameState(updatedState)
            Result.success(updatedState)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getInventory(): List<InventoryEntity> {
        return inventoryDao.getAllItems()
    }

    suspend fun addItemToInventory(itemId: String, quantity: Int = 1): Result<Unit> {
        return try {
            val existingItem = inventoryDao.getAllItems().find { it.itemId == itemId }
            if (existingItem != null) {
                inventoryDao.updateItem(existingItem.copy(quantity = existingItem.quantity + quantity))
            } else {
                inventoryDao.addItem(InventoryEntity(itemId, quantity))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun consumeItem(itemId: String) {
        val item = inventoryDao.getAllItems().find { it.itemId == itemId }
        if (item != null) {
            if (item.quantity > 1) {
                inventoryDao.updateItem(item.copy(quantity = item.quantity - 1))
            } else {
                inventoryDao.removeItem(itemId)
            }
        }
    }

    private fun startGameLoop(petId: String) {
        updateJob?.cancel()
        updateJob = gameScope.launch {
            while (isActive) {
                try {
                    val petEntity = petDao.getPet(petId)
                    if (petEntity != null) {
                        val currentTime = System.currentTimeMillis()
                        val deltaTime = currentTime - petEntity.lastUpdateTime

                        if (deltaTime >= 60000) {
                            val pet = petEntity.toPet()
                            val updatedPet = behaviorSystem.updatePetStats(pet, deltaTime)
                            petDao.updatePet(updatedPet.toEntity())
                        }
                    }
                    delay(5000)
                } catch (e: Exception) {
                    Log.e("PetRepository", "Game loop error", e)
                    delay(10000)
                }
            }
        }
    }

    fun stopGameLoop() {
        updateJob?.cancel()
    }

    fun cleanup() {
        stopGameLoop()
        gameScope.cancel()
    }
}

class ShopRepository @javax.inject.Inject constructor(
    private val inventoryDao: InventoryDao,
    private val gameStateDao: GameStateDao
) {
    fun getAllShopItems(): List<Item> {
        return listOf(
            Item("food_basic", "普通食物", ItemType.FOOD, ItemEffect(hungerChange = 30f, happinessChange = 5f), 10, "🍖"),
            Item("food_premium", "高级食物", ItemType.FOOD, ItemEffect(hungerChange = 50f, happinessChange = 15f), 25, "🥩"),
            Item("food_deluxe", "豪华食物", ItemType.FOOD, ItemEffect(hungerChange = 70f, happinessChange = 25f), 50, "🍽️"),
            Item("water_basic", "清水", ItemType.DRINK, ItemEffect(thirstChange = 40f, happinessChange = 5f), 5, "💧"),
            Item("juice", "果汁", ItemType.DRINK, ItemEffect(thirstChange = 60f, happinessChange = 15f), 15, "🥤"),
            Item("medicine_basic", "普通药", ItemType.MEDICINE, ItemEffect(healthChange = 20f, happinessChange = 10f), 30, "💊"),
            Item("medicine_premium", "高级药", ItemType.MEDICINE, ItemEffect(healthChange = 50f, happinessChange = 20f), 80, "💉"),
            Item("toy_ball", "球", ItemType.TOY, ItemEffect(happinessChange = 30f, energyChange = -10f), 20, "⚽"),
            Item("toy_mouse", "玩具老鼠", ItemType.TOY, ItemEffect(happinessChange = 40f, energyChange = -15f), 35, "🐭"),
            Item("soap", "香皂", ItemType.CLEANING, ItemEffect(cleanlinessChange = 50f, happinessChange = 20f), 15, "🧼"),
            Item("shampoo", "洗发水", ItemType.CLEANING, ItemEffect(cleanlinessChange = 80f, happinessChange = 30f), 40, "🧴")
        )
    }

    suspend fun purchaseItem(itemId: String): Result<Unit> {
        return try {
            val shopItem = getAllShopItems().find { it.id == itemId }
                ?: return Result.failure(IllegalArgumentException("物品不存在"))

            val gameState = gameStateDao.getGameState()
            if (gameState.coins < shopItem.price) {
                return Result.failure(IllegalStateException("金币不足"))
            }

            gameStateDao.updateGameState(gameState.copy(coins = gameState.coins - shopItem.price))

            val existingItem = inventoryDao.getAllItems().find { it.itemId == itemId }
            if (existingItem != null) {
                inventoryDao.updateItem(existingItem.copy(quantity = existingItem.quantity + 1))
            } else {
                inventoryDao.addItem(InventoryEntity(itemId, 1))
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// Extension functions to convert between Entity and Domain models
fun PetEntity.toPet(): Pet {
    return Pet(
        id = id,
        name = name,
        type = PetType.valueOf(type),
        birthTime = birthTime,
        lastUpdateTime = lastUpdateTime,
        stats = PetStats(
            hunger = hunger,
            thirst = thirst,
            cleanliness = cleanliness,
            energy = energy,
            happiness = happiness,
            health = health,
            experience = experience,
            level = level
        ),
        position = Position(
            room = RoomType.valueOf(currentRoom),
            x = positionX,
            y = positionY
        ),
        mood = Mood.valueOf(mood),
        healthStatus = HealthStatus.valueOf(healthStatus)
    )
}

fun Pet.toEntity(): PetEntity {
    return PetEntity(
        id = id,
        name = name,
        type = type.name,
        birthTime = birthTime,
        lastUpdateTime = lastUpdateTime,
        hunger = stats.hunger,
        thirst = stats.thirst,
        cleanliness = stats.cleanliness,
        energy = stats.energy,
        happiness = stats.happiness,
        health = stats.health,
        experience = stats.experience,
        level = stats.level,
        currentRoom = position.room.name,
        positionX = position.x,
        positionY = position.y,
        mood = mood.name,
        healthStatus = healthStatus.name
    )
}
