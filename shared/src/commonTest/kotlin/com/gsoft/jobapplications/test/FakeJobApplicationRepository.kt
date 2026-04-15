package com.gsoft.jobapplications.test

import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.repository.JobApplicationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeJobApplicationRepository : JobApplicationRepository {

    private val stored = MutableStateFlow<List<JobApplication>>(emptyList())
    var insertThrows: Throwable? = null
    var deleteThrows: Throwable? = null

    fun seed(applications: List<JobApplication>) {
        stored.value = applications
    }

    override fun getAllApplications(): Flow<List<JobApplication>> = stored

    override fun getApplicationById(id: String): Flow<JobApplication?> =
        stored.map { list -> list.find { it.id == id } }

    override suspend fun insertApplication(application: JobApplication) {
        insertThrows?.let { throw it }
        val without = stored.value.filterNot { it.id == application.id }
        stored.value = without + application
    }

    override suspend fun updateApplication(application: JobApplication) {
        insertApplication(application)
    }

    override suspend fun deleteApplication(id: String) {
        deleteThrows?.let { throw it }
        stored.value = stored.value.filterNot { it.id == id }
    }
}
