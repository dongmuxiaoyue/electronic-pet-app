package com.yourcompany.petapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yourcompany.petapp.data.models.PetType
import com.yourcompany.petapp.ui.viewmodel.AdoptionViewModel

@Composable
fun AdoptionScreen(
    viewModel: AdoptionViewModel = hiltViewModel(),
    onNavigateToHome: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val navEvent by viewModel.navigationEvent.collectAsState(initial = null)

    LaunchedEffect(navEvent) {
        navEvent?.let { event ->
            if (event is com.yourcompany.petapp.ui.viewmodel.NavigationEvent.GoToHome) {
                onNavigateToHome(event.petId)
                viewModel.clearNavigationEvent()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "选择你的宠物",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        PetTypeSelector(
            selectedPetType = uiState.selectedPetType,
            onPetTypeSelected = viewModel::selectPetType
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = uiState.petName,
            onValueChange = viewModel::updatePetName,
            label = { Text("宠物名字") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (uiState.isError) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = uiState.errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.adoptPet() },
            enabled = !uiState.isLoading && uiState.petName.isNotBlank() && uiState.selectedPetType != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("领养")
            }
        }
    }
}

@Composable
private fun PetTypeSelector(
    selectedPetType: PetType?,
    onPetTypeSelected: (PetType) -> Unit
) {
    Column {
        Text(
            text = "选择宠物类型",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(200.dp)
        ) {
            items(PetType.values()) { petType ->
                PetTypeItem(
                    petType = petType,
                    isSelected = selectedPetType == petType,
                    onClick = { onPetTypeSelected(petType) }
                )
            }
        }
    }
}

@Composable
private fun PetTypeItem(
    petType: PetType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.aspectRatio(1f),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (isSelected) {
            androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = petType.emoji,
                fontSize = 48.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = petType.displayName,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}
