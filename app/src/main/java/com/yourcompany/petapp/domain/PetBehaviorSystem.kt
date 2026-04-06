package com.yourcompany.petapp.domain

import com.yourcompany.petapp.data.models.*
import kotlin.math.maxOf
import kotlin.math.minOf

class PetBehaviorSystem {

    fun updatePetStats(pet: Pet, deltaTime: Long): Pet {
        val updatedStats = pet.stats.copy()
        val baseDecayRate = deltaTime / 3600000f

        updatedStats.hunger = maxOf(0f, updatedStats.hunger - HUNGER_DECAY * baseDecayRate)
        updatedStats.thirst = maxOf(0f, updatedStats.thirst - THIRST_DECAY * baseDecayRate)
        updatedStats.cleanliness = maxOf(0f, updatedStats.cleanliness - CLEANLINESS_DECAY * baseDecayRate)
        updatedStats.energy = if (pet.mood == Mood.SLEEPY) {
            minOf(100f, updatedStats.energy + ENERGY_RECOVERY * baseDecayRate)
        } else {
            maxOf(0f, updatedStats.energy - ENERGY_DECAY * baseDecayRate)
        }

        updateMoodAndHealth(updatedStats, pet.mood)

        return pet.copy(
            stats = updatedStats,
            mood = determineMood(updatedStats),
            healthStatus = determineHealthStatus(updatedStats),
            lastUpdateTime = System.currentTimeMillis()
        )
    }

    private fun updateMoodAndHealth(stats: PetStats, currentMood: Mood) {
        val healthFactors = listOf(stats.hunger, stats.thirst, stats.cleanliness, stats.energy)
        val avgBasicNeeds = healthFactors.average().toFloat()

        if (avgBasicNeeds < 20f) {
            stats.health = maxOf(0f, stats.health - 5f)
        } else if (avgBasicNeeds > 80f) {
            stats.health = minOf(100f, stats.health + 2f)
        }

        stats.happiness = when {
            stats.hunger < 20f || stats.thirst < 20f -> maxOf(0f, stats.happiness - 10f)
            stats.cleanliness < 30f -> maxOf(0f, stats.happiness - 5f)
            avgBasicNeeds > 70f -> minOf(100f, stats.happiness + 3f)
            else -> stats.happiness
        }
    }

    private fun determineMood(stats: PetStats): Mood {
        return when {
            stats.health < 30f -> Mood.SICK
            stats.hunger < 20f -> Mood.HUNGRY
            stats.thirst < 20f -> Mood.THIRSTY
            stats.energy < 20f -> Mood.SLEEPY
            stats.happiness > 80f && stats.energy > 60f -> Mood.EXCITED
            stats.happiness > 60f -> Mood.HAPPY
            stats.happiness < 40f -> Mood.SAD
            else -> Mood.NORMAL
        }
    }

    private fun determineHealthStatus(stats: PetStats): HealthStatus {
        return when {
            stats.health >= 80f -> HealthStatus.HEALTHY
            stats.health >= 60f -> HealthStatus.SLIGHTLY_SICK
            stats.health >= 40f -> HealthStatus.SICK
            stats.health >= 20f -> HealthStatus.VERY_SICK
            else -> HealthStatus.CRITICAL
        }
    }

    fun handlePetAction(pet: Pet, action: PetAction): Pet {
        return when (action) {
            is PetAction.Feed -> applyFoodEffect(pet, action.item)
            is PetAction.GiveWater -> applyWaterEffect(pet, action.item)
            PetAction.Clean -> applyCleanEffect(pet)
            is PetAction.Play -> applyPlayEffect(pet, action.toy)
            PetAction.Sleep -> applySleepEffect(pet)
            is PetAction.GiveMedicine -> applyMedicineEffect(pet, action.medicine)
        }
    }

    private fun applyFoodEffect(pet: Pet, item: Item): Pet {
        val updatedStats = pet.stats.copy(
            hunger = minOf(100f, pet.stats.hunger + item.effect.hungerChange),
            happiness = minOf(100f, pet.stats.happiness + item.effect.happinessChange),
            experience = pet.stats.experience + 10
        )
        checkLevelUp(updatedStats)
        return pet.copy(stats = updatedStats, mood = determineMood(updatedStats))
    }

    private fun applyWaterEffect(pet: Pet, item: Item): Pet {
        val updatedStats = pet.stats.copy(
            thirst = minOf(100f, pet.stats.thirst + item.effect.thirstChange),
            happiness = minOf(100f, pet.stats.happiness + item.effect.happinessChange)
        )
        return pet.copy(stats = updatedStats, mood = determineMood(updatedStats))
    }

    private fun applyCleanEffect(pet: Pet): Pet {
        val updatedStats = pet.stats.copy(
            cleanliness = 100f,
            happiness = minOf(100f, pet.stats.happiness + 10f),
            health = minOf(100f, pet.stats.health + 5f)
        )
        return pet.copy(stats = updatedStats, mood = Mood.HAPPY)
    }

    private fun applyPlayEffect(pet: Pet, toy: Item): Pet {
        val updatedStats = pet.stats.copy(
            happiness = minOf(100f, pet.stats.happiness + toy.effect.happinessChange),
            energy = maxOf(0f, pet.stats.energy - 20f),
            experience = pet.stats.experience + 20
        )
        checkLevelUp(updatedStats)
        return pet.copy(stats = updatedStats, mood = Mood.EXCITED)
    }

    private fun applySleepEffect(pet: Pet): Pet {
        val updatedStats = pet.stats.copy(
            energy = minOf(100f, pet.stats.energy + 40f),
            health = minOf(100f, pet.stats.health + 10f),
            mood = Mood.SLEEPY
        )
        return pet.copy(stats = updatedStats)
    }

    private fun applyMedicineEffect(pet: Pet, medicine: Item): Pet {
        val updatedStats = pet.stats.copy(
            health = minOf(100f, pet.stats.health + medicine.effect.healthChange),
            happiness = minOf(100f, pet.stats.happiness + 5f)
        )
        return pet.copy(stats = updatedStats, healthStatus = determineHealthStatus(updatedStats))
    }

    private fun checkLevelUp(stats: PetStats) {
        val expNeeded = stats.level * 100
        if (stats.experience >= expNeeded) {
            stats.level += 1
            stats.experience = stats.experience - expNeeded
            stats.health = minOf(100f, stats.health + 10f)
        }
    }

    companion object {
        private const val HUNGER_DECAY = 15f
        private const val THIRST_DECAY = 20f
        private const val CLEANLINESS_DECAY = 10f
        private const val ENERGY_DECAY = 12f
        private const val ENERGY_RECOVERY = 30f
    }
}

sealed class PetAction {
    data class Feed(val item: Item) : PetAction()
    data class GiveWater(val item: Item) : PetAction()
    object Clean : PetAction()
    data class Play(val toy: Item) : PetAction()
    object Sleep : PetAction()
    data class GiveMedicine(val medicine: Item) : PetAction()
}
