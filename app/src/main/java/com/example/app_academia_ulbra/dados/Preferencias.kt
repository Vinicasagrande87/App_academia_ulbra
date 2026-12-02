package com.example.app_academia_ulbra.dados

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

// escolhas do usuário guardadas com o DataStore (continuam salvas ao fechar o app)
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preferencias")

private val EMAIL_LEMBRADO = stringPreferencesKey("email_lembrado")

object Preferencias {

    // e-mail salvo quando a pessoa marcou "Lembrar meu e-mail" (null se não marcou)
    suspend fun emailLembrado(context: Context): String? =
        context.dataStore.data.first()[EMAIL_LEMBRADO]

    suspend fun lembrarEmail(context: Context, email: String?) {
        context.dataStore.edit { prefs ->
            if (email.isNullOrBlank()) prefs.remove(EMAIL_LEMBRADO) else prefs[EMAIL_LEMBRADO] = email
        }
    }
}
