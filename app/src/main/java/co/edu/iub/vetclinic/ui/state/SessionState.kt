package co.edu.iub.vetclinic.ui.state

import co.edu.iub.vetclinic.domain.model.Session

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val session: Session) : SessionState
}
