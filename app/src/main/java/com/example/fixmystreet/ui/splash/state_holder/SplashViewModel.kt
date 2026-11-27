package com.example.fixmystreet.ui.splash.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.domain.use_cases.authentication.ObserveCurrentUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class SplashViewModel @Inject constructor(
    observeCurrentUser: ObserveCurrentUserUseCase
) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean?> = observeCurrentUser()
        .map { user -> user != null }
        .stateIn<Boolean?>(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )
}
