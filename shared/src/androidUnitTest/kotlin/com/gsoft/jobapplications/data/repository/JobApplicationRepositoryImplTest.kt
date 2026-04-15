package com.gsoft.jobapplications.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.cash.sqldelight.db.SqlDriver
import com.gsoft.jobapplications.data.local.JobApplicationsDatabase
import com.gsoft.jobapplications.domain.model.JobApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE)
class JobApplicationRepositoryImplTest {

    private lateinit var context: Context
    private lateinit var driver: SqlDriver
    private lateinit var database: JobApplicationsDatabase
    private lateinit var repository: JobApplicationRepositoryImpl

    private val sample = JobApplication(
        id = "id-1",
        company = "Initech",
        isStaffAugmentation = false,
        payment = "80",
        contractType = "Permanent",
        duration = "Indefinite",
        recruiter = "Peter",
        wasScreeningDone = true,
        wasTechnicalDone = true,
        wasFitDone = false,
        isOfferMade = false,
        lastContactDate = "2026-04-01",
        initialContactDate = "2026-03-01",
        pto = "15",
        holidays = "12",
        isPriority = true,
        isActive = true
    )

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        val dbName = "jobapplications_${UUID.randomUUID()}.db"
        driver = AndroidSqliteDriver(
            schema = JobApplicationsDatabase.Schema,
            context = context,
            name = dbName,
        )
        database = JobApplicationsDatabase(driver)
        repository = JobApplicationRepositoryImpl(database)
    }

    @After
    fun tearDown() {
        driver.close()
    }

    @Test
    fun insertAndGetAll_persistsAndMapsDomain() = runTest {
        repository.insertApplication(sample)

        val all = repository.getAllApplications().first()
        assertEquals(1, all.size)
        assertEquals(sample, all.single())
    }

    @Test
    fun getApplicationById_returnsRowOrNull() = runTest {
        repository.insertApplication(sample)

        assertEquals(sample, repository.getApplicationById("id-1").first())
        assertNull(repository.getApplicationById("missing").first())
    }

    @Test
    fun updateApplication_replacesById() = runTest {
        repository.insertApplication(sample)
        val updated = sample.copy(company = "UpdatedCo", payment = "90")
        repository.updateApplication(updated)

        val row = repository.getApplicationById("id-1").first()
        assertEquals("UpdatedCo", row?.company)
        assertEquals("90", row?.payment)
    }

    @Test
    fun deleteApplication_removesRow() = runTest {
        repository.insertApplication(sample)
        repository.deleteApplication("id-1")

        assertEquals(emptyList<JobApplication>(), repository.getAllApplications().first())
    }
}
