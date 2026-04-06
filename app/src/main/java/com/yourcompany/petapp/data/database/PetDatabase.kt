package com.yourcompany.petapp.data.database

import androidx.room.*
import com.yourcompany.petapp.data.models.*
import kotlinx.coroutines.flow.Flow

@Database(
    entities = [
        PetEntity::class,
        GameStateEntity::class,
        InventoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PetDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao
    abstract fun gameStateDao(): GameStateDao
    abstract fun inventoryDao(): InventoryDao

    companion object {
        @Volatile
        private var INSTANCE: PetDatabase? = null

        fun getDatabase(context: android.content.Context): PetDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PetDatabase::class.java,
                    "pet_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

@Dao
interface PetDao {
    @Query("SELECT * FROM pet WHERE id = :petId")
    suspend fun getPet(petId: String): PetEntity?

    @Query("SELECT * FROM pet")
    fun observePet(): Flow<PetEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: PetEntity)

    @Update
    suspend fun updatePet(pet: PetEntity)

    @Query("DELETE FROM pet WHERE id = :petId")
    suspend fun deletePet(petId: String)
}

@Dao
interface GameStateDao {
    @Query("SELECT * FROM game_state WHERE id = :id")
    suspend fun getGameState(id: String = "current"): GameStateEntity

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateGameState(gameState: GameStateEntity)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory")
    suspend fun getAllItems(): List<InventoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addItem(item: InventoryEntity)

    @Update
    suspend fun updateItem(item: InventoryEntity)

    @Query("DELETE FROM inventory WHERE itemId = :itemId")
    suspend fun removeItem(itemId: String)
}
