package com.gsoft.jobapplications.di

import com.gsoft.jobapplications.data.local.DatabaseDriverFactory
import org.koin.core.context.startKoin
import org.koin.dsl.module

fun initKoinIOS() {
    startKoin {
        modules(
            sharedModule,
            module {
                single { DatabaseDriverFactory().createDriver() }
            }
        )
    }
}
