package com.yourcompany.petapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yourcompany.petapp.data.models.Item
import com.yourcompany.petapp.ui.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    viewModel: ShopViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("商店") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                }
            },
            actions = {
                uiState.gameState?.let {
                    Text(
                        text = "💰 ${it.coins}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            }
        )

        if (uiState.errorMessage != null) {
            Snackbar(
                modifier = Modifier.padding(8.dp),
                action = {
                    TextButton(onClick = { viewModel.clearError() }) {
                        Text("关闭")
                    }
                }
            ) {
                Text(uiState.errorMessage!!)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 120.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.shopItems) { item ->
                ShopItemCard(
                    item = item,
                    inventory = uiState.inventory.find { it.itemId == item.id },
                    onPurchaseClick = { viewModel.purchaseItem(item.id) }
                )
            }
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    item: Item,
    inventory: com.yourcompany.petapp.data.models.InventoryEntity?,
    onPurchaseClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = item.iconRes,
                fontSize = 40.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            ItemEffectDescription(item.effect)

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "💰 ${item.price}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                inventory?.let {
                    Text(
                        text = "x${it.quantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onPurchaseClick,
                    modifier = Modifier.size(32.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "购买",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemEffectDescription(effect: com.yourcompany.petapp.data.models.ItemEffect) {
    val effects = mutableListOf<String>()

    if (effect.hungerChange != 0f) {
        effects.add("${if (effect.hungerChange > 0) "+" else ""}${effect.hungerChange.toInt()} 饥饿")
    }
    if (effect.thirstChange != 0f) {
        effects.add("${if (effect.thirstChange > 0) "+" else ""}${effect.thirstChange.toInt()} 口渴")
    }
    if (effect.cleanlinessChange != 0f) {
        effects.add("${if (effect.cleanlinessChange > 0) "+" else ""}${effect.cleanlinessChange.toInt()} 清洁")
    }
    if (effect.energyChange != 0f) {
        effects.add("${if (effect.energyChange > 0) "+" else ""}${effect.energyChange.toInt()} 精力")
    }
    if (effect.happinessChange != 0f) {
        effects.add("${if (effect.happinessChange > 0) "+" else ""}${effect.happinessChange.toInt()} 快乐")
    }
    if (effect.healthChange != 0f) {
        effects.add("${if (effect.healthChange > 0) "+" else ""}${effect.healthChange.toInt()} 健康")
    }

    Text(
        text = effects.joinToString("\n"),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}
