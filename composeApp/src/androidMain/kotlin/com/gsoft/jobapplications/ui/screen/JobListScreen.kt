package com.gsoft.jobapplications.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.gsoft.jobapplications.presentation.state.JobListUiState
import com.gsoft.jobapplications.presentation.viewmodel.JobListViewModel
import com.gsoft.jobapplications.ui.component.JobApplicationCard
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobListScreen(
    navController: androidx.navigation.NavController,
    viewModel: JobListViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Job Applications") })
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("form/new") }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva aplicación")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = uiState) {
                is JobListUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is JobListUiState.Error -> {
                    Text(
                        text = state.message,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is JobListUiState.Success -> {
                    if (state.applications.isEmpty()) {
                        Text(
                            text = "No hay aplicaciones. Pulsa + para añadir.",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(
                                items = state.applications,
                                key = { it.id }
                            ) { app ->
                                JobApplicationCard(
                                    application = app,
                                    onDelete = { viewModel.deleteApplication(app.id) },
                                    onClick = {
                                        navController.navigate("form/${app.id}")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
