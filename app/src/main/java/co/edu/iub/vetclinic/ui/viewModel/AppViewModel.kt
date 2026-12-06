package co.edu.iub.vetclinic.ui.viewModel
import co.edu.iub.vetclinic.ui.state.SessionState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.vetclinic.domain.model.Session
import co.edu.iub.vetclinic.domain.usecase.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject



@HiltViewModel
class AppViewModel @Inject constructor(
    observeSession: ObserveSessionUseCase
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = observeSession()
        .map { session -> if (session == null) SessionState.LoggedOut else SessionState.LoggedIn(session) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = SessionState.Loading
        )
}
