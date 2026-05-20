package com.bateas.almacore.utils

import org.json.JSONObject
import retrofit2.Response

object ApiErrorUtils {

    fun obtenerMensaje(response: Response<*>): String {
        return try {
            val errorBody = response.errorBody()?.string()

            if (errorBody.isNullOrBlank()) {
                return "Error del servidor: ${response.code()}"
            }

            val json = JSONObject(errorBody)

            json.optString(
                "message",
                json.optString(
                    "detail",
                    "Error del servidor: ${response.code()}"
                )
            )
        } catch (e: Exception) {
            "Error del servidor: ${response.code()}"
        }
    }
}