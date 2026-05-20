package com.bateas.almacore.utils

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("almacore_session", Context.MODE_PRIVATE)

    fun guardarSesion(
        dni: String,
        codigo: String,
        nombre: String,
        cargo: String,
        puedeDatos: Boolean
    ) {
        prefs.edit()
            .putString("dni", dni)
            .putString("codigo", codigo)
            .putString("nombre", nombre)
            .putString("cargo", cargo)
            .putBoolean("puede_datos", puedeDatos)
            .apply()
    }

    fun haySesionActiva(): Boolean {
        return !prefs.getString("dni", null).isNullOrBlank()
    }

    fun obtenerNombre(): String {
        return prefs.getString("nombre", "Usuario") ?: "Usuario"
    }

    fun obtenerDni(): String {
        return prefs.getString("dni", "") ?: ""
    }

    fun puedeDatos(): Boolean {
        return prefs.getBoolean("puede_datos", false)
    }

    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }

    fun obtenerCodigo(): String {
        return prefs.getString("codigo", "") ?: ""
    }

    fun obtenerCargo(): String {
        return prefs.getString("cargo", "") ?: ""
    }
}