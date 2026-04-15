package com.gsoft.jobapplications.presentation.state

import com.gsoft.jobapplications.domain.model.JobApplication

sealed class JobListUiState {
    data object Loading : JobListUiState()
    data class Success(val applications: List<JobApplication>) : JobListUiState()
    data class Error(val message: String) : JobListUiState()
}
