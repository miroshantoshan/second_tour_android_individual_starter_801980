package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState

class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val mutableState = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = mutableState
    private var started = false
    private var loading = false

    fun start() {
        if (started || loading) return
        started = true
        loadInitial()
    }

    fun refresh() {
        if (loading) return
        val content = mutableState.value as? PassScreenState.Content ?: return
        loading = true
        mutableState.value = content.copy(isRefreshing = true)
        scope.launch {
            try {
                val result = repository.load()
                mutableState.value = result.fold(
                    onSuccess = { PassScreenState.Content(it, isRefreshing = false, isOffline = false) },
                    onFailure = { content.copy(isRefreshing = false, isOffline = true) },
                )
            } finally {
                loading = false
            }
        }
    }

    fun retry() {
        if (loading || mutableState.value !is PassScreenState.InitialError) return
        loadInitial()
    }

    private fun loadInitial() {
        loading = true
        mutableState.value = PassScreenState.InitialLoading
        scope.launch {
            try {
                val result = repository.load()
                mutableState.value = result.fold(
                    onSuccess = { PassScreenState.Content(it, isRefreshing = false, isOffline = false) },
                    onFailure = { PassScreenState.InitialError(it.message ?: "Не удалось загрузить пропуск") },
                )
            } finally {
                loading = false
            }
        }
    }
}
