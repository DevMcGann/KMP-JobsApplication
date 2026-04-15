package com.gsoft.jobapplications.domain.usecase

import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.repository.JobApplicationRepository
import kotlinx.coroutines.flow.Flow

class GetApplicationByIdUseCase(private val repository: JobApplicationRepository) {
    operator fun invoke(id: String): Flow<JobApplication?> = repository.getApplicationById(id)
}
