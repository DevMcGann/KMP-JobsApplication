package com.gsoft.jobapplications.presentation.viewmodel

import com.gsoft.jobapplications.MainDispatcherRule
import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.usecase.DeleteApplicationUseCase
import com.gsoft.jobapplications.domain.usecase.GetAllApplicationsUseCase
import com.gsoft.jobapplications.presentation.state.JobListUiState
import com.gsoft.jobapplications.test.FakeJobApplicationRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class JobListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sample = JobApplication(
        id = "l1",
        company = "Soylent",
        isStaffAugmentation = false,
        payment = "",
        contractType = "",
        duration = "",
        recruiter = "",
        wasScreeningDone = false,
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
    fun initialLoad_emitsSuccessWithRepositoryData() {
        val fake = FakeJobApplicationRepository().apply { seed(listOf(sample)) }
        val vm = JobListViewModel(GetAllApplicationsUseCase(fake), DeleteApplicationUseCase(fake))

        val state = vm.uiState.value
        assertTrue(state is JobListUiState.Success)
        assertEquals(listOf(sample), (state as JobListUiState.Success).applications)
    }

    @Test
    fun deleteApplication_invokesUseCase() {
        val fake = FakeJobApplicationRepository().apply { seed(listOf(sample)) }
        val vm = JobListViewModel(GetAllApplicationsUseCase(fake), DeleteApplicationUseCase(fake))

        vm.deleteApplication("l1")

        val after = vm.uiState.value
        assertTrue(after is JobListUiState.Success)
        assertTrue((after as JobListUiState.Success).applications.isEmpty())
    }

    @Test
    fun deleteApplication_onFailure_setsError() {
        val fake = FakeJobApplicationRepository().apply {
            seed(listOf(sample))
            deleteThrows = IllegalStateException("db down")
        }
        val vm = JobListViewModel(GetAllApplicationsUseCase(fake), DeleteApplicationUseCase(fake))

        vm.deleteApplication("l1")

        val state = vm.uiState.value
        assertTrue(state is JobListUiState.Error)
        assertEquals("db down", (state as JobListUiState.Error).message)
    }
}
