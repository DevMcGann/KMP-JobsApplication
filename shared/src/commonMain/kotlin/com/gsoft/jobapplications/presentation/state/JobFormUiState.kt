package com.gsoft.jobapplications.presentation.state

data class JobFormUiState(
    val id: String = "",
    val company: String = "",
    val isStaffAugmentation: Boolean = false,
    val payment: String = "",
    val contractType: String = "",
    val duration: String = "",
    val recruiter: String = "",
    val wasScreeningDone: Boolean = false,
    val wasTechnicalDone: Boolean = false,
    val wasFitDone: Boolean = false,
    val isOfferMade: Boolean = false,
    val lastContactDate: String = "",
    val initialContactDate: String = "",
    val pto: String = "",
    val holidays: String = "",
    val isPriority: Boolean = false,
    val isActive: Boolean = true,
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)
