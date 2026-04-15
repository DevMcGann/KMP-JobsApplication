package com.gsoft.jobapplications.domain.usecase

import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.repository.JobApplicationRepository

class SaveApplicationUseCase(private val repository: JobApplicationRepository) {
    suspend operator fun invoke(application: JobApplication) {
        repository.insertApplication(application)
    }
}
