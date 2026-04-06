package com.yourcompany.petapp.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.yourcompany.petapp.data.database.Converters

data class Pet(
    val id: String,
    val name: String,
    val type: PetType,
    val birthTime: Long,
    val lastUpdateTime: Long,
    val stats: PetStats,
    val position: Position,
    val mood: Mood,
    val healthStatus: HealthStatus
)

data class PetStats(
    var hunger: Float = 50f,        // 饥饿度 (0-100)
    var thirst: Float = 50f,        // 口渴度 (0-100)
    var cleanliness: Float = 80f,   // 清洁度 (0-100)
    var energy: Float = 80f,        // 精力值 (0-100)
    var happiness: Float = 70f,     // 快乐度 (0-100)
    var health: Float = 90f,        // 健康度 (0-100)
    var experience: Int = 0,        // 经验值
    var level: Int = 1              // 等级
)

data class Position(
    val room: RoomType,
    val x: Float,
    val y: Float
)

enum class PetType(val displayName: String, val emoji: String) {
    CAT("猫咪", "🐱"),
    DOG("小狗", "🐕"),
    RABBIT("兔子", "🐰"),
    HAMSTER("仓鼠", "🐹"),
    BIRD("小鸟", "🐦")
}

enum class Mood(val displayName: String) {
    HAPPY("开心"),
    NORMAL("正常"),
    SAD("难过"),
    EXCITED("兴奋"),
    SLEEPY("困倦"),
    SICK("生病"),
    HUNGRY("饥饿"),
    THIRSTY("口渴")
}

enum class HealthStatus {
    HEALTHY,
    SLIGHTLY_SICK,
    SICK,
    VERY_SICK,
    CRITICAL
}

enum class RoomType(val displayName: String) {
    LIVING_ROOM("客厅"),
    BEDROOM("卧室"),
    KITCHEN("厨房"),
    BATHROOM("浴室"),
    STUDY("书房"),
    PLAYROOM("游乐室")
}

data class Item(
    val id: String,
    val name: String,
    val type: ItemType,
    val effect: ItemEffect,
    val price: Int,
    val iconRes: String
)

enum class ItemType {
    FOOD,
    DRINK,
    MEDICINE,
    TOY,
    CLEANING
}

data class ItemEffect(
    val hungerChange: Float = 0f,
    val thirstChange: Float = 0f,
    val cleanlinessChange: Float = 0f,
    val energyChange: Float = 0f,
    val happinessChange: Float = 0f,
    val healthChange: Float = 0f
)

@Entity(tableName = "pet")
@TypeConverters(Converters::class)
data class PetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val birthTime: Long,
    val lastUpdateTime: Long,
    val hunger: Float,
    val thirst: Float,
    val cleanliness: Float,
    val energy: Float,
    val happiness: Float,
    val health: Float,
    val experience: Int,
    val level: Int,
    val currentRoom: String,
    val positionX: Float,
    val positionY: Float,
    val mood: String,
    val healthStatus: String
)

@Entity(tableName = "game_state")
data class GameStateEntity(
    @PrimaryKey val id: String = "current",
    val currentPetId: String? = null,
    val coins: Int = 1000,
    val lastPlayTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey val itemId: String,
    val quantity: Int = 1,
    val lastUsedTime: Long = 0L
)
