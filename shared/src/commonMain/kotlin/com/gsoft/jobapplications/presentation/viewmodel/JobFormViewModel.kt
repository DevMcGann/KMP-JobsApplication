package com.gsoft.jobapplications.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.usecase.GetApplicationByIdUseCase
import com.gsoft.jobapplications.domain.usecase.SaveApplicationUseCase
import com.gsoft.jobapplications.presentation.state.JobFormUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class JobFormViewModel(
    private val getApplicationById: GetApplicationByIdUseCase,
    private val saveApplicationUseCase: SaveApplicationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(JobFormUiState())
    val uiState: StateFlow<JobFormUiState> = _uiState.asStateFlow()

    fun loadApplication(applicationId: String?) {
        viewModelScope.launch {
            val id = applicationId?.takeUnless { it == "new" || it.isBlank() }
            if (id == null) {
                _uiState.value = JobFormUiState(
                    id = newApplicationId(),
                    isEditing = false,
                    isLoading = false
                )
            } else {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                try {
                    val application = getApplicationById(id).first()
                    if (application != null) {
                        _uiState.value = application.toFormState(isEditing = true)
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Aplicación no encontrada"
                            )
                        }
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Error al cargar"
                        )
                    }
                }
            }
        }
    }

    fun updateField(updater: (JobFormUiState) -> JobFormUiState) {
        _uiState.update(updater)
    }

    fun saveApplication() {
        val state = _uiState.value
        if (state.company.isBlank()) {
            _uiState.update { it.copy(errorMessage = "La empresa es obligatoria") }
            return
        }
        viewModelScope.launch {
            try {
                saveApplicationUseCase(state.toDomain())
                _uiState.update { it.copy(isSaved = true, errorMessage = null) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.message ?: "Error al guardar")
                }
            }
        }
    }

    private fun newApplicationId(): String = Uuid.random().toString()
}

private fun JobApplication.toFormState(isEditing: Boolean): JobFormUiState = JobFormUiState(
    id = id,
    company = company,
    isStaffAugmentation = isStaffAugmentation,
    payment = payment,
    contractType = contractType,
    duration = duration,
    recruiter = recruiter,
    wasScreeningDone = wasScreeningDone,
    wasTechnicalDone = wasTechnicalDone,
    wasFitDone = wasFitDone,
    isOfferMade = isOfferMade,
    lastContactDate = lastContactDate,
    initialContactDate = initialContactDate,
    pto = pto,
    holidays = holidays,
    isPriority = isPriority,
    isActive = isActive,
    isEditing = isEditing,
    isLoading = false
)

private fun JobFormUiState.toDomain(): JobApplication = JobApplication(
    id = id,
    company = company.trim(),
    isStaffAugmentation = isStaffAugmentation,
    payment = payment,
    contractType = contractType,
    duration = duration,
    recruiter = recruiter,
    wasScreeningDone = wasScreeningDone,
    wasTechnicalDone = wasTechnicalDone,
    wasFitDone = wasFitDone,
    isOfferMade = isOfferMade,
    lastContactDate = lastContactDate,
    initialContactDate = initialContactDate,
    pto = pto,
    holidays = holidays,
    isPriority = isPriority,
    isActive = isActive
)
