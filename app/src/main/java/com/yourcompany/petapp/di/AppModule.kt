package com.yourcompany.petapp.di

import android.content.Context
import com.yourcompany.petapp.data.database.PetDatabase
import com.yourcompany.petapp.data.repository.PetRepository
import com.yourcompany.petapp.data.repository.ShopRepository
import com.yourcompany.petapp.domain.PetBehaviorSystem
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PetDatabase {
        return PetDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun providePetDao(database: PetDatabase) = database.petDao()

    @Provides
    @Singleton
    fun provideGameStateDao(database: PetDatabase) = database.gameStateDao()

    @Provides
    @Singleton
    fun provideInventoryDao(database: PetDatabase) = database.inventoryDao()

    @Provides
    @Singleton
    fun providePetBehaviorSystem() = PetBehaviorSystem()

    @Provides
    @Singleton
    fun providePetRepository(
        petDao: com.yourcompany.petapp.data.database.PetDao,
        gameStateDao: com.yourcompany.petapp.data.database.GameStateDao,
        inventoryDao: com.yourcompany.petapp.data.database.InventoryDao,
        behaviorSystem: PetBehaviorSystem
    ) = PetRepository(petDao, gameStateDao, inventoryDao, behaviorSystem)

    @Provides
    @Singleton
    fun provideShopRepository(
        inventoryDao: com.yourcompany.petapp.data.database.InventoryDao,
        gameStateDao: com.yourcompany.petapp.data.database.GameStateDao
    ) = ShopRepository(inventoryDao, gameStateDao)
}
