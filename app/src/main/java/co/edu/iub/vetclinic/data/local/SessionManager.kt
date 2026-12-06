package co.edu.iub.vetclinic.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import co.edu.iub.vetclinic.domain.model.Session
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "vetclinic_session")

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val ID_USUARIO = intPreferencesKey("id_usuario")
        val NOMBRE = stringPreferencesKey("nombre_usuario")
        val CORREO = stringPreferencesKey("correo")
        val ROLES = stringSetPreferencesKey("roles")
        val MODULOS = stringSetPreferencesKey("modulos")
    }

    @Volatile
    var cachedToken: String? = null
        private set

    val session: Flow<Session?> = context.sessionDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences ->
            preferences.toSession().also { cachedToken = it?.token }
        }

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            cachedToken = context.sessionDataStore.data.first()[Keys.TOKEN]
        }
    }

    suspend fun save(session: Session) {
        context.sessionDataStore.edit { preferences ->
            preferences[Keys.TOKEN] = session.token
            preferences[Keys.ID_USUARIO] = session.idUsuario
            preferences[Keys.NOMBRE] = session.nombreUsuario
            preferences[Keys.CORREO] = session.correo
            preferences[Keys.ROLES] = session.roles.toSet()
            preferences[Keys.MODULOS] = session.modulos.toSet()
        }
        cachedToken = session.token
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
        cachedToken = null
    }

    private fun Preferences.toSession(): Session? {
        val token = this[Keys.TOKEN]
        if (token.isNullOrBlank()) return null
        return Session(
            token = token,
            idUsuario = this[Keys.ID_USUARIO] ?: 0,
            nombreUsuario = this[Keys.NOMBRE].orEmpty(),
            correo = this[Keys.CORREO].orEmpty(),
            roles = this[Keys.ROLES]?.toList().orEmpty(),
            modulos = this[Keys.MODULOS]?.toList().orEmpty()
        )
    }
}
