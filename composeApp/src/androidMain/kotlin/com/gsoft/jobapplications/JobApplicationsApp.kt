package com.gsoft.jobapplications

import android.app.Application
import com.gsoft.jobapplications.di.androidModule
import com.gsoft.jobapplications.di.sharedModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class JobApplicationsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@JobApplicationsApp)
            modules(sharedModule, androidModule)
        }
    }
}
