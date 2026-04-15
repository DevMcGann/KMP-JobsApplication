package com.gsoft.jobapplications.domain.usecase

import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.repository.JobApplicationRepository
import kotlinx.coroutines.flow.Flow

class GetAllApplicationsUseCase(private val repository: JobApplicationRepository) {
    operator fun invoke(): Flow<List<JobApplication>> = repository.getAllApplications()
}
