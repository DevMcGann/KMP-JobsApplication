package com.gsoft.jobapplications.domain.usecase

import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.test.FakeJobApplicationRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UseCasesTest {

    private val sample = JobApplication(
        id = "a1",
        company = "Globex",
        isStaffAugmentation = true,
        payment = "50",
        contractType = "Contractor",
        duration = "6m",
        recruiter = "Bob",
        wasScreeningDone = true,
        wasTechnicalDone = false,
        wasFitDone = false,
        isOfferMade = false,
        lastContactDate = "",
        initialContactDate = "",
        pto = "",
        holidays = "",
        isPriority = false,
        isActive = true
    )

    @Test
    fun getAllApplications_delegatesToRepository() = runTest {
        val fake = FakeJobApplicationRepository().apply { seed(listOf(sample)) }
        val useCase = GetAllApplicationsUseCase(fake)
        assertEquals(listOf(sample), useCase().first())
    }

    @Test
    fun getApplicationById_returnsMatchingFlow() = runTest {
        val fake = FakeJobApplicationRepository().apply {
            seed(listOf(sample, sample.copy(id = "b2", company = "Other")))
        }
        val useCase = GetApplicationByIdUseCase(fake)
        assertEquals(sample, useCase("a1").first())
        assertNull(useCase("missing").first())
    }

    @Test
    fun saveApplicationUseCase_insertsViaRepository() = runTest {
        val fake = FakeJobApplicationRepository()
        val useCase = SaveApplicationUseCase(fake)
        useCase(sample)
        assertEquals(listOf(sample), fake.getAllApplications().first())
    }

    @Test
    fun saveApplicationUseCase_propagatesErrors() = runTest {
        val fake = FakeJobApplicationRepository().apply { insertThrows = IllegalStateException("db") }
        val useCase = SaveApplicationUseCase(fake)
        val err = assertFailsWith<IllegalStateException> { useCase(sample) }
        assertEquals("db", err.message)
    }

    @Test
    fun deleteApplicationUseCase_removesRow() = runTest {
        val fake = FakeJobApplicationRepository().apply { seed(listOf(sample)) }
        DeleteApplicationUseCase(fake)("a1")
        assertTrue(fake.getAllApplications().first().isEmpty())
    }

    @Test
    fun deleteApplicationUseCase_propagatesErrors() = runTest {
        val fake = FakeJobApplicationRepository().apply {
            seed(listOf(sample))
            deleteThrows = RuntimeException("nope")
        }
        assertFailsWith<RuntimeException> { DeleteApplicationUseCase(fake)("a1") }
    }
}
