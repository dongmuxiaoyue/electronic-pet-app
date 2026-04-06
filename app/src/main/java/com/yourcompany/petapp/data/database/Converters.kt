package com.yourcompany.petapp.data.database

import androidx.room.TypeConverter
import com.yourcompany.petapp.data.models.*

class Converters {
    @TypeConverter
    fun fromPetType(type: PetType): String = type.name

    @TypeConverter
    fun toPetType(type: String): PetType = PetType.valueOf(type)

    @TypeConverter
    fun fromRoomType(type: RoomType): String = type.name

    @TypeConverter
    fun toRoomType(type: String): RoomType = RoomType.valueOf(type)

    @TypeConverter
    fun fromMood(mood: Mood): String = mood.name

    @TypeConverter
    fun toMood(mood: String): Mood = Mood.valueOf(mood)

    @TypeConverter
    fun fromHealthStatus(status: HealthStatus): String = status.name

    @TypeConverter
    fun toHealthStatus(status: String): HealthStatus = HealthStatus.valueOf(status)

    @TypeConverter
    fun fromItemType(type: ItemType): String = type.name

    @TypeConverter
    fun toItemType(type: String): ItemType = ItemType.valueOf(type)
}
