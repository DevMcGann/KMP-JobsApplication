package com.gsoft.jobapplications.util

import com.gsoft.jobapplications.presentation.viewmodel.JobFormViewModel
import com.gsoft.jobapplications.presentation.viewmodel.JobListViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

class ViewModelHelper : KoinComponent {
    fun getJobListViewModel(): JobListViewModel = get()
    fun getJobFormViewModel(): JobFormViewModel = get()
}
