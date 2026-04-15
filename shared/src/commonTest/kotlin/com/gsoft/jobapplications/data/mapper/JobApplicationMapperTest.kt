package com.gsoft.jobapplications.data.mapper

import com.gsoft.jobapplications.data.local.JobApplicationEntity
import com.gsoft.jobapplications.domain.model.JobApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class JobApplicationMapperTest {

    @Test
    fun toDomain_mapsAllFieldsAndBooleansFromLongFlags() {
        val entity = JobApplicationEntity(
            id = "1",
            company = "Acme",
            is_staff_augmentation = 1L,
            payment = "100",
            contract_type = "Full-time",
            duration = "12m",
            recruiter = "Jane",
            was_screening_done = 1L,
            was_technical_done = 0L,
            was_fit_done = 1L,
            is_offer_made = 0L,
            last_contact_date = "2026-01-01",
            initial_contact_date = "2025-12-01",
            pto = "20",
            holidays = "10",
            is_priority = 1L,
            is_active = 0L
        )

        val domain = entity.toDomain()

        assertEquals(
            JobApplication(
                id = "1",
                company = "Acme",
                isStaffAugmentation = true,
                payment = "100",
                contractType = "Full-time",
                duration = "12m",
                recruiter = "Jane",
                wasScreeningDone = true,
                wasTechnicalDone = false,
                wasFitDone = true,
                isOfferMade = false,
                lastContactDate = "2026-01-01",
                initialContactDate = "2025-12-01",
                pto = "20",
                holidays = "10",
                isPriority = true,
                isActive = false
            ),
            domain
        )
    }

    @Test
    fun toDomain_treatsZeroAsFalseNonZeroAsTrue() {
        val entity = JobApplicationEntity(
            id = "x",
            company = "Co",
            is_staff_augmentation = 0L,
            payment = "",
            contract_type = "",
            duration = "",
            recruiter = "",
            was_screening_done = 0L,
            was_technical_done = 2L,
            was_fit_done = -1L,
            is_offer_made = 0L,
            last_contact_date = "",
            initial_contact_date = "",
            pto = "",
            holidays = "",
            is_priority = 0L,
            is_active = 1L
        )
        val d = entity.toDomain()
        assertFalse(d.isStaffAugmentation)
        assertTrue(d.wasTechnicalDone)
        assertTrue(d.wasFitDone)
        assertTrue(d.isActive)
    }
}
