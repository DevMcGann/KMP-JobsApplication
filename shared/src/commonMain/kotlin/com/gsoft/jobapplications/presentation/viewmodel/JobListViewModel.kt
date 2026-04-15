package com.gsoft.jobapplications.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gsoft.jobapplications.domain.usecase.DeleteApplicationUseCase
import com.gsoft.jobapplications.domain.usecase.GetAllApplicationsUseCase
import com.gsoft.jobapplications.presentation.state.JobListUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JobListViewModel(
    private val getAllApplications: GetAllApplicationsUseCase,
    private val deleteApplicationUseCase: DeleteApplicationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<JobListUiState>(JobListUiState.Loading)
    val uiState: StateFlow<JobListUiState> = _uiState.asStateFlow()

    init {
        loadApplications()
    }

    private fun loadApplications() {
        viewModelScope.launch {
            try {
                _uiState.value = JobListUiState.Loading
                getAllApplications().collect { applications ->
                    _uiState.value = JobListUiState.Success(applications)
                }
            } catch (e: Exception) {
                _uiState.value = JobListUiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun deleteApplication(id: String) {
        viewModelScope.launch {
            try {
                deleteApplicationUseCase(id)
            } catch (e: Exception) {
                _uiState.value = JobListUiState.Error(e.message ?: "Error al eliminar")
            }
        }
    }
}
