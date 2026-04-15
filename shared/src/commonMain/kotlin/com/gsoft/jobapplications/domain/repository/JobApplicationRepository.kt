package com.gsoft.jobapplications.domain.repository

import com.gsoft.jobapplications.domain.model.JobApplication
import kotlinx.coroutines.flow.Flow

interface JobApplicationRepository {
    fun getAllApplications(): Flow<List<JobApplication>>
    fun getApplicationById(id: String): Flow<JobApplication?>
    suspend fun insertApplication(application: JobApplication)
    suspend fun updateApplication(application: JobApplication)
    suspend fun deleteApplication(id: String)
}
