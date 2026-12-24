package com.arupakaman.rutodesu.uiModules.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.arupakaman.rutodesu.root.AndroidRootProbe
import com.arupakaman.rutodesu.root.RootChecker
import com.arupakaman.rutodesu.root.RootReport
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class HomeUiState(val isChecking: Boolean = false, val report: RootReport? = null)

class HomeViewModel(
    private val runCheck: () -> RootReport,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun check() {
        if (_uiState.value.isChecking) return
        _uiState.update { it.copy(isChecking = true) }
        viewModelScope.launch {
            val report = withContext(dispatcher) { runCheck() }
            _uiState.value = HomeUiState(isChecking = false, report = report)
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return viewModelFactory {
                initializer { HomeViewModel(RootChecker(AndroidRootProbe(appContext))::check) }
            }
        }
    }
}
