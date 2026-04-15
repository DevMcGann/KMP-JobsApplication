package com.gsoft.jobapplications.domain.usecase

import com.gsoft.jobapplications.domain.repository.JobApplicationRepository

class DeleteApplicationUseCase(private val repository: JobApplicationRepository) {
    suspend operator fun invoke(id: String) = repository.deleteApplication(id)
}
