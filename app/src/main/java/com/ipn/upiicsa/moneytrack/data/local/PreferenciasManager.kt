package com.ipn.upiicsa.moneytrack.data.local

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "moneytrack_prefs")

class PreferenciasManager(private val context: Context) {

    companion object {
        val PRESUPUESTO_MENSUAL_KEY = doublePreferencesKey("presupuesto_mensual")
    }

    val presupuestoMensual: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[PRESUPUESTO_MENSUAL_KEY] ?: 5000.0
    }

    suspend fun guardarPresupuesto(monto: Double) {
        context.dataStore.edit { prefs ->
            prefs[PRESUPUESTO_MENSUAL_KEY] = monto
        }
    }
}
