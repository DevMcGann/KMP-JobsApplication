package com.gsoft.jobapplications.presentation.viewmodel

import com.gsoft.jobapplications.MainDispatcherRule
import com.gsoft.jobapplications.domain.model.JobApplication
import com.gsoft.jobapplications.domain.usecase.GetApplicationByIdUseCase
import com.gsoft.jobapplications.domain.usecase.SaveApplicationUseCase
import com.gsoft.jobapplications.test.FakeJobApplicationRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.uuid.ExperimentalUuidApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalUuidApi::class)
class JobFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sample = JobApplication(
        id = "f1",
        company = "Umbrella",
        isStaffAugmentation = true,
        payment = "120",
        contractType = "B2B",
        duration = "1y",
        recruiter = "Ada",
        wasScreeningDone = false,
        wasTechnicalDone = true,
        wasFitDone = true,
        isOfferMade = false,
        lastContactDate = "2026-02-02",
        initialContactDate = "2026-01-15",
        pto = "25",
        holidays = "14",
        isPriority = false,
        isActive = true
    )

    @Test
    fun loadApplication_new_createsEmptyFormWithGeneratedId() {
        val fake = FakeJobApplicationRepository()
        val vm = JobFormViewModel(GetApplicationByIdUseCase(fake), SaveApplicationUseCase(fake))

        vm.loadApplication(null)

        val s = vm.uiState.value
        assertTrue(s.id.isNotBlank())
        assertFalse(s.isEditing)
        assertFalse(s.isLoading)
        assertEquals("", s.company)
    }

    @Test
    fun loadApplication_new_treatsNewKeywordAsCreate() {
        val fake = FakeJobApplicationRepository()
        val vm = JobFormViewModel(GetApplicationByIdUseCase(fake), SaveApplicationUseCase(fake))

        vm.loadApplication("new")

        assertTrue(vm.uiState.value.id.isNotBlank())
        assertFalse(vm.uiState.value.isEditing)
    }

    @Test
    fun loadApplication_existing_hydratesState() {
        val fake = FakeJobApplicationRepository().apply { seed(listOf(sample)) }
        val vm = JobFormViewModel(GetApplicationByIdUseCase(fake), SaveApplicationUseCase(fake))

        vm.loadApplication("f1")

        val s = vm.uiState.value
        assertEquals("Umbrella", s.company)
        assertTrue(s.isEditing)
        assertFalse(s.isLoading)
        assertNull(s.errorMessage)
    }

    @Test
    fun loadApplication_missing_setsError() {
        val fake = FakeJobApplicationRepository()
        val vm = JobFormViewModel(GetApplicationByIdUseCase(fake), SaveApplicationUseCase(fake))

        vm.loadApplication("ghost")

        assertEquals("Aplicación no encontrada", vm.uiState.value.errorMessage)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun saveApplication_requiresCompany() {
        val fake = FakeJobApplicationRepository()
        val vm = JobFormViewModel(GetApplicationByIdUseCase(fake), SaveApplicationUseCase(fake))
        vm.loadApplication(null)

        vm.saveApplication()

        assertEquals("La empresa es obligatoria", vm.uiState.value.errorMessage)
        assertFalse(vm.uiState.value.isSaved)
    }

    @Test
    fun saveApplication_trimsCompanyAndSetsSaved() {
        val fake = FakeJobApplicationRepository()
        val vm = JobFormViewModel(GetApplicationByIdUseCase(fake), SaveApplicationUseCase(fake))
        vm.loadApplication(null)
        vm.updateField { it.copy(company = "  TrimMe  ") }

        vm.saveApplication()

        assertTrue(vm.uiState.value.isSaved)
        assertNull(vm.uiState.value.errorMessage)
        val stored = runBlocking { fake.getAllApplications().first() }
        assertEquals(1, stored.size)
        assertEquals("TrimMe", stored.single().company)
    }
}
