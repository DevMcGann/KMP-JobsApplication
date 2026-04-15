package com.gsoft.jobapplications.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.gsoft.jobapplications.data.local.JobApplicationsDatabase
import com.gsoft.jobapplications.data.mapper.toDomain
import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.repository.JobApplicationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class JobApplicationRepositoryImpl(
    database: JobApplicationsDatabase
) : JobApplicationRepository {

    private val queries = database.jobApplicationQueries

    override fun getAllApplications(): Flow<List<JobApplication>> {
        return queries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getApplicationById(id: String): Flow<JobApplication?> {
        return queries.selectById(id)
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
            .map { it?.toDomain() }
    }

    override suspend fun insertApplication(application: JobApplication) {
        queries.insertApplication(
            id = application.id,
            company = application.company,
            is_staff_augmentation = application.isStaffAugmentation.asLong(),
            payment = application.payment,
            contract_type = application.contractType,
            duration = application.duration,
            recruiter = application.recruiter,
            was_screening_done = application.wasScreeningDone.asLong(),
            was_technical_done = application.wasTechnicalDone.asLong(),
            was_fit_done = application.wasFitDone.asLong(),
            is_offer_made = application.isOfferMade.asLong(),
            last_contact_date = application.lastContactDate,
            initial_contact_date = application.initialContactDate,
            pto = application.pto,
            holidays = application.holidays,
            is_priority = application.isPriority.asLong(),
            is_active = application.isActive.asLong()
        )
    }

    override suspend fun updateApplication(application: JobApplication) {
        insertApplication(application)
    }

    override suspend fun deleteApplication(id: String) {
        queries.deleteById(id)
    }
}

private fun Boolean.asLong(): Long = if (this) 1L else 0L
