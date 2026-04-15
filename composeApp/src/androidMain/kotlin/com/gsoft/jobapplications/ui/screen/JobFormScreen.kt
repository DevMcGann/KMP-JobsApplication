package com.gsoft.jobapplications.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gsoft.jobapplications.presentation.viewmodel.JobFormViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobFormScreen(
    navController: androidx.navigation.NavController,
    applicationId: String?,
    viewModel: JobFormViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(applicationId) {
        viewModel.loadApplication(applicationId)
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            navController.popBackStack()
        }
    }

    val title = if (uiState.isEditing) "Editar Aplicación" else "Nueva Aplicación"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.saveApplication() },
                        enabled = !uiState.isLoading
                    ) {
                        Text("Guardar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            uiState.errorMessage?.let { msg ->
                Text(text = msg, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = uiState.company,
                onValueChange = { viewModel.updateField { s -> s.copy(company = it) } },
                label = { Text("Empresa") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.payment,
                onValueChange = { viewModel.updateField { s -> s.copy(payment = it) } },
                label = { Text("Pago") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.contractType,
                onValueChange = { viewModel.updateField { s -> s.copy(contractType = it) } },
                label = { Text("Tipo de contrato") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.duration,
                onValueChange = { viewModel.updateField { s -> s.copy(duration = it) } },
                label = { Text("Duración") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.recruiter,
                onValueChange = { viewModel.updateField { s -> s.copy(recruiter = it) } },
                label = { Text("Reclutador") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.pto,
                onValueChange = { viewModel.updateField { s -> s.copy(pto = it) } },
                label = { Text("PTO") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.holidays,
                onValueChange = { viewModel.updateField { s -> s.copy(holidays = it) } },
                label = { Text("Vacaciones") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.lastContactDate,
                onValueChange = { viewModel.updateField { s -> s.copy(lastContactDate = it) } },
                label = { Text("Último contacto (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.initialContactDate,
                onValueChange = { viewModel.updateField { s -> s.copy(initialContactDate = it) } },
                label = { Text("Contacto inicial (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            CheckboxRow(
                label = "Staff augmentation",
                checked = uiState.isStaffAugmentation,
                onCheckedChange = { v -> viewModel.updateField { s -> s.copy(isStaffAugmentation = v) } }
            )
            CheckboxRow(
                label = "Screening hecho",
                checked = uiState.wasScreeningDone,
                onCheckedChange = { v -> viewModel.updateField { s -> s.copy(wasScreeningDone = v) } }
            )
            CheckboxRow(
                label = "Entrevista técnica hecha",
                checked = uiState.wasTechnicalDone,
                onCheckedChange = { v -> viewModel.updateField { s -> s.copy(wasTechnicalDone = v) } }
            )
            CheckboxRow(
                label = "Fit hecho",
                checked = uiState.wasFitDone,
                onCheckedChange = { v -> viewModel.updateField { s -> s.copy(wasFitDone = v) } }
            )
            CheckboxRow(
                label = "Oferta realizada",
                checked = uiState.isOfferMade,
                onCheckedChange = { v -> viewModel.updateField { s -> s.copy(isOfferMade = v) } }
            )
            CheckboxRow(
                label = "Prioridad",
                checked = uiState.isPriority,
                onCheckedChange = { v -> viewModel.updateField { s -> s.copy(isPriority = v) } }
            )
            CheckboxRow(
                label = "Activa",
                checked = uiState.isActive,
                onCheckedChange = { v -> viewModel.updateField { s -> s.copy(isActive = v) } }
            )
        }
    }
}

@Composable
private fun CheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text = label)
    }
}
