package com.bateas.almacore.data.model.auth

data class LoginResponse(
    val success: Boolean,
    val user: UserDto?,
    val permisos: PermisosDto?,
    val message: String?
)

data class UserDto(
    val codigo: String?,
    val dni: String?,
    val nombre: String?,
    val cargo: String?,
    val permisos: Int?
)

data class PermisosDto(
    val puede_datos: Boolean?
)