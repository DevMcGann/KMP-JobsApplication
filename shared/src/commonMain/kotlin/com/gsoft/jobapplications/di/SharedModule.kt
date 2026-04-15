package com.gsoft.jobapplications.di

import com.gsoft.jobapplications.data.local.JobApplicationsDatabase
import com.gsoft.jobapplications.data.repository.JobApplicationRepositoryImpl
import com.gsoft.jobapplications.domain.repository.JobApplicationRepository
import com.gsoft.jobapplications.domain.usecase.DeleteApplicationUseCase
import com.gsoft.jobapplications.domain.usecase.GetAllApplicationsUseCase
import com.gsoft.jobapplications.domain.usecase.GetApplicationByIdUseCase
import com.gsoft.jobapplications.domain.usecase.SaveApplicationUseCase
import com.gsoft.jobapplications.presentation.viewmodel.JobFormViewModel
import com.gsoft.jobapplications.presentation.viewmodel.JobListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val sharedModule = module {
    single { JobApplicationsDatabase(get()) }
    singleOf(::JobApplicationRepositoryImpl) bind JobApplicationRepository::class

    factoryOf(::GetAllApplicationsUseCase)
    factoryOf(::GetApplicationByIdUseCase)
    factoryOf(::SaveApplicationUseCase)
    factoryOf(::DeleteApplicationUseCase)

    factory { JobListViewModel(get(), get()) }
    factory { JobFormViewModel(get(), get()) }
}
