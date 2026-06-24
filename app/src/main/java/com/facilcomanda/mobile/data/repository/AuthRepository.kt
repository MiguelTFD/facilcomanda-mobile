package com.facilcomanda.mobile.data.repository

import com.facilcomanda.mobile.data.remote.ApiService
import com.facilcomanda.mobile.data.remote.dto.LoginRequestDto
import com.facilcomanda.mobile.data.remote.dto.UserAuthDto
import com.facilcomanda.mobile.data.session.JwtSessionManager
import javax.inject.Inject

interface AuthRepository {
    fun hasValidMeseroSession(): Boolean
    fun displayName(): String?
    suspend fun login(email: String, password: String): AppResult<UserAuthDto>
    fun logout()
}

class AuthRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val sessionManager: JwtSessionManager
) : AuthRepository {
    override fun hasValidMeseroSession(): Boolean = sessionManager.isMeseroSession()

    override fun displayName(): String? = sessionManager.displayName

    override suspend fun login(email: String, password: String): AppResult<UserAuthDto> = safeCall {
        val response = api.login(LoginRequestDto(email, password))
        val user = response.user
        if (user.roleName != "MESERO") {
            sessionManager.clear()
            error("Solo usuarios MESERO pueden acceder a esta aplicación.")
        }
        sessionManager.save(
            token = response.token,
            userId = user.id,
            roleName = user.roleName,
            displayName = "${user.firstName} ${user.lastName}"
        )
        user
    }

    override fun logout() = sessionManager.clear()
}
