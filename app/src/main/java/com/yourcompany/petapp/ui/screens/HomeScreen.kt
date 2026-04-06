package com.yourcompany.petapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yourcompany.petapp.data.models.Mood
import com.yourcompany.petapp.data.models.Pet
import com.yourcompany.petapp.data.models.RoomType
import com.yourcompany.petapp.domain.PetAction
import com.yourcompany.petapp.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToShop: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        PetStatusBar(pet = uiState.pet, gameState = uiState.gameState)

        RoomContent(
            pet = uiState.pet,
            currentRoom = uiState.currentRoom,
            onRoomSelected = { viewModel.movePetToRoom(it) },
            onPetAction = { action ->
                when (action) {
                    is PetAction.Feed -> viewModel.feedPet(action.item.id)
                    is PetAction.GiveWater -> viewModel.giveWaterToPet(action.item.id)
                    PetAction.Clean -> viewModel.cleanPet()
                    is PetAction.Play -> viewModel.playWithPet(action.toy.id)
                    PetAction.Sleep -> viewModel.letPetSleep()
                    is PetAction.GiveMedicine -> viewModel.giveMedicine(action.medicine.id)
                }
            }
        )

        BottomActionBar(
            onNavigateToShop = onNavigateToShop,
            inventory = uiState.inventory,
            pet = uiState.pet,
            onPetAction = { action ->
                when (action) {
                    is PetAction.Feed -> viewModel.feedPet(action.item.id)
                    is PetAction.GiveWater -> viewModel.giveWaterToPet(action.item.id)
                    PetAction.Clean -> viewModel.cleanPet()
                    is PetAction.Play -> viewModel.playWithPet(action.toy.id)
                    PetAction.Sleep -> viewModel.letPetSleep()
                    is PetAction.GiveMedicine -> viewModel.giveMedicine(action.medicine.id)
                }
            }
        )
    }
}

@Composable
private fun PetStatusBar(pet: Pet?, gameState: com.yourcompany.petapp.data.models.GameStateEntity?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                pet?.let {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = it.type.emoji,
                            fontSize = 32.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Column {
                            Text(
                                text = it.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Lv.${it.stats.level} ${it.mood.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                gameState?.let {
                    Text(
                        text = "💰 ${it.coins}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            pet?.let { PetStatsGrid(stats = it.stats) }
        }
    }
}

@Composable
private fun PetStatsGrid(stats: com.yourcompany.petapp.data.models.PetStats) {
    Column {
        StatBar("饥饿", stats.hunger, Color(0xFFFF9800))
        StatBar("口渴", stats.thirst, Color(0xFF2196F3))
        StatBar("清洁", stats.cleanliness, Color(0xFF00BCD4))
        StatBar("精力", stats.energy, Color(0xFF4CAF50))
        StatBar("快乐", stats.happiness, Color(0xFFE91E63))
        StatBar("健康", stats.health, Color(0xFFF44336))
    }
}

@Composable
private fun StatBar(label: String, value: Float, color: Color) {
    Row(
        modifier = Modifier.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.width(60.dp),
            style = MaterialTheme.typography.bodySmall
        )
        LinearProgressIndicator(
            progress = value / 100f,
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .padding(horizontal = 8.dp),
            color = color
        )
        Text(
            text = "${value.toInt()}%",
            modifier = Modifier.width(40.dp),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun RoomContent(
    pet: Pet?,
    currentRoom: RoomType,
    onRoomSelected: (RoomType) -> Unit,
    onPetAction: (PetAction) -> Unit
) {
    Column(modifier = Modifier.weight(1f)) {
        ScrollableTabRow(
            selectedTabIndex = RoomType.values().indexOf(currentRoom),
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            RoomType.values().forEach { roomType ->
                Tab(
                    selected = currentRoom == roomType,
                    onClick = { onRoomSelected(roomType) },
                    text = { Text(roomType.displayName) }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            RoomView(roomType = currentRoom, pet = pet, onPetAction = onPetAction)
        }
    }
}

@Composable
private fun RoomView(roomType: RoomType, pet: Pet?, onPetAction: (PetAction) -> Unit) {
    Card(
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            FurnitureLayout(roomType)

            pet?.let {
                if (it.position.room == roomType) {
                    PetView(
                        pet = it,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(100.dp)
                            .clickable { onPetAction(PetAction.Play(com.yourcompany.petapp.data.models.Item("toy", "玩具", com.yourcompany.petapp.data.models.ItemType.TOY, com.yourcompany.petapp.data.models.ItemEffect(happinessChange = 10f), 0, "⚽"))) },
                        onPetAction = onPetAction
                    )
                }
            }
        }
    }
}

@Composable
private fun FurnitureLayout(roomType: RoomType) {
    when (roomType) {
        RoomType.LIVING_ROOM -> {
            Icon(
                imageVector = Icons.Default.Tv,
                contentDescription = "电视",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .size(60.dp)
            )
            Icon(
                imageVector = Icons.Default.Weekend,
                contentDescription = "沙发",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .size(80.dp)
            )
        }
        RoomType.KITCHEN -> {
            Icon(
                imageVector = Icons.Default.Restaurant,
                contentDescription = "食盆",
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .size(50.dp)
            )
            Icon(
                imageVector = Icons.Default.LocalDrink,
                contentDescription = "水盆",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .size(50.dp)
            )
        }
        RoomType.BATHROOM -> {
            Icon(
                imageVector = Icons.Default.Bathtub,
                contentDescription = "浴缸",
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(100.dp)
            )
        }
        RoomType.BEDROOM -> {
            Icon(
                imageVector = Icons.Default.KingBed,
                contentDescription = "床",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .size(100.dp)
            )
        }
        RoomType.STUDY -> {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = "书架",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(60.dp)
            )
        }
        RoomType.PLAYROOM -> {
            Icon(
                imageVector = Icons.Default.Toys,
                contentDescription = "玩具箱",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .size(70.dp)
            )
        }
    }
}

@Composable
private fun PetView(pet: Pet, modifier: Modifier = Modifier, onPetAction: (PetAction) -> Unit) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = pet.type.emoji,
            fontSize = 72.sp
        )
        Text(
            text = when (pet.mood) {
                Mood.HAPPY -> "😊"
                Mood.SAD -> "😢"
                Mood.SLEEPY -> "😴"
                Mood.EXCITED -> "🤩"
                Mood.SICK -> "🤒"
                Mood.HUNGRY -> "🍖"
                Mood.THIRSTY -> "💧"
                else -> "😐"
            },
            fontSize = 24.sp,
            modifier = Modifier.offset(y = (-12).dp)
        )
    }
}

@Composable
private fun BottomActionBar(
    onNavigateToShop: () -> Unit,
    inventory: List<com.yourcompany.petapp.data.models.InventoryEntity>,
    pet: Pet?,
    onPetAction: (PetAction) -> Unit
) {
    Surface(shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ActionButton(
                icon = { Icon(Icons.Default.Restaurant, contentDescription = "喂食") },
                text = "喂食",
                onClick = {
                    val hasFood = inventory.any { it.itemId.startsWith("food") }
                    if (hasFood) {
                        onPetAction(PetAction.Feed(com.yourcompany.petapp.data.models.Item("food_basic", "食物", com.yourcompany.petapp.data.models.ItemType.FOOD, com.yourcompany.petapp.data.models.ItemEffect(hungerChange = 30f), 0, "🍖")))
                    }
                }
            )

            ActionButton(
                icon = { Icon(Icons.Default.LocalDrink, contentDescription = "喂水") },
                text = "喂水",
                onClick = {
                    val hasWater = inventory.any { it.itemId.startsWith("water") || it.itemId == "juice" }
                    if (hasWater) {
                        onPetAction(PetAction.GiveWater(com.yourcompany.petapp.data.models.Item("water_basic", "水", com.yourcompany.petapp.data.models.ItemType.DRINK, com.yourcompany.petapp.data.models.ItemEffect(thirstChange = 40f), 0, "💧")))
                    }
                }
            )

            ActionButton(
                icon = { Icon(Icons.Default.CleaningServices, contentDescription = "清洁") },
                text = "清洁",
                onClick = { onPetAction(PetAction.Clean) }
            )

            ActionButton(
                icon = { Icon(Icons.Default.Pets, contentDescription = "玩耍") },
                text = "玩耍",
                onClick = {
                    val hasToy = inventory.any { it.itemId.startsWith("toy") }
                    if (hasToy) {
                        onPetAction(PetAction.Play(com.yourcompany.petapp.data.models.Item("toy_ball", "球", com.yourcompany.petapp.data.models.ItemType.TOY, com.yourcompany.petapp.data.models.ItemEffect(happinessChange = 30f), 0, "⚽")))
                    }
                }
            )

            ActionButton(
                icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "商店") },
                text = "商店",
                onClick = onNavigateToShop
            )
        }
    }
}

@Composable
private fun ActionButton(icon: @Composable () -> Unit, text: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
