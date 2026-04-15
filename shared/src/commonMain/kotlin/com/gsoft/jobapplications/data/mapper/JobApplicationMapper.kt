package com.gsoft.jobapplications.data.mapper

import com.gsoft.jobapplications.data.local.JobApplicationEntity
import com.gsoft.jobapplications.domain.model.JobApplication

private fun Long.asBool(): Boolean = this != 0L

fun JobApplicationEntity.toDomain(): JobApplication = JobApplication(
    id = id,
    company = company,
    isStaffAugmentation = is_staff_augmentation.asBool(),
    payment = payment,
    contractType = contract_type,
    duration = duration,
    recruiter = recruiter,
    wasScreeningDone = was_screening_done.asBool(),
    wasTechnicalDone = was_technical_done.asBool(),
    wasFitDone = was_fit_done.asBool(),
    isOfferMade = is_offer_made.asBool(),
    lastContactDate = last_contact_date,
    initialContactDate = initial_contact_date,
    pto = pto,
    holidays = holidays,
    isPriority = is_priority.asBool(),
    isActive = is_active.asBool()
)
