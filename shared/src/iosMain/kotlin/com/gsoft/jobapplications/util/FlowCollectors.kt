package com.gsoft.jobapplications.util

import com.gsoft.jobapplications.presentation.state.JobFormUiState
import com.gsoft.jobapplications.presentation.state.JobListUiState
import com.gsoft.jobapplications.presentation.viewmodel.JobFormViewModel
import com.gsoft.jobapplications.presentation.viewmodel.JobListViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

interface Cancellable {
    fun cancel()
}

class JobListUiStateCollector internal constructor(
    private val flow: Flow<JobListUiState>
) {
    fun collect(
        onEach: (JobListUiState) -> Unit,
        onComplete: () -> Unit,
        onError: (Throwable) -> Unit
    ): Cancellable {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        scope.launch {
            try {
                flow.collect { onEach(it) }
                onComplete()
            } catch (e: Throwable) {
                onError(e)
            }
        }
        return object : Cancellable {
            override fun cancel() {
                scope.cancel()
            }
        }
    }
}

class JobFormUiStateCollector internal constructor(
    private val flow: Flow<JobFormUiState>
) {
    fun collect(
        onEach: (JobFormUiState) -> Unit,
        onComplete: () -> Unit,
        onError: (Throwable) -> Unit
    ): Cancellable {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        scope.launch {
            try {
                flow.collect { onEach(it) }
                onComplete()
            } catch (e: Throwable) {
                onError(e)
            }
        }
        return object : Cancellable {
            override fun cancel() {
                scope.cancel()
            }
        }
    }
}

fun JobListViewModel.observeUiStateForApple(): JobListUiStateCollector =
    JobListUiStateCollector(uiState)

fun JobFormViewModel.observeUiStateForApple(): JobFormUiStateCollector =
    JobFormUiStateCollector(uiState)
