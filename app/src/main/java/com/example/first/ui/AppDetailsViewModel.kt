package com.example.first.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.first.domain.model.AppDetails
import com.example.first.domain.model.Category
import com.example.first.domain.model.InstallState
import com.example.first.domain.repository.AppDetailsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    private val repository: AppDetailsRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state: StateFlow<AppDetailsState> = _state.asStateFlow()

    private var installJob: Job? = null
    private var observeJob: Job? = null
    private var currentAppId: String = ""

    fun loadApp(appName: String) {
        currentAppId = appName
        viewModelScope.launch {
            repository.saveIfAbsent(
                AppDetails(
                    id = appName,
                    name = appName,
                    developer = "VK Play",
                    category = Category.GAME,
                    ageRating = 12,
                    size = 223.7f,
                    description = "Легендарный рейд героев в Фэнтези РПГ. " +
                            "Станьте героем гильдии и сразите мастера подземелья!",
                    isInWishlist = false
                )
            )
            observeAppDetails()
        }
    }

    private fun observeAppDetails() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            repository.observeAppDetails(currentAppId)
                .catch { _state.value = AppDetailsState.Error(it.message ?: "Ошибка") }
                .collect { appDetails ->
                    // Сохраняем текущее состояние установки, если уже что-то идёт
                    val currentInstall = (_state.value as? AppDetailsState.Content)?.installState
                        ?: InstallState.NotInstalled
                    _state.value = AppDetailsState.Content(
                        app = appDetails,
                        installState = currentInstall
                    )
                }
        }
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            repository.toggleWishlist(currentAppId)
            // Flow сам прилетит и обновит state → UI перерисуется
        }
    }


    fun onInstallClick() {
        val current = _state.value
        if (current !is AppDetailsState.Content) return
        if (current.installState is InstallState.Installing) {
            installJob?.cancel()
            installJob = null
            _state.update { s ->
                if (s is AppDetailsState.Content) s.copy(installState = InstallState.NotInstalled) else s
            }
        } else {
            installJob = viewModelScope.launch { emulateInstall() }
        }
    }

    private suspend fun emulateInstall() {
        _state.update { s ->
            if (s is AppDetailsState.Content) s.copy(installState = InstallState.Installing(0)) else s
        }
        for (progress in 0..100 step 5) {
            delay(150)
            _state.update { s ->
                if (s is AppDetailsState.Content) s.copy(installState = InstallState.Installing(progress)) else s
            }
        }
        _state.update { s ->
            if (s is AppDetailsState.Content) s.copy(installState = InstallState.Installed) else s
        }
    }

    override fun onCleared() {
        super.onCleared()
        installJob?.cancel()
        observeJob?.cancel()
    }
}