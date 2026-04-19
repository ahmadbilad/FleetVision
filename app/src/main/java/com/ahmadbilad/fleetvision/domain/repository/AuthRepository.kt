package com.ahmadbilad.fleetvision.domain.repository
import com.ahmadbilad.fleetvision.domain.util.AuthResult

interface AuthRepository {
    // Notice the <String> return types here!
    suspend fun login(email: String, password: String): AuthResult<String>
    suspend fun googleLogin(idToken: String): AuthResult<String>

    suspend fun register(fullName: String, email: String, password: String, role: String): AuthResult<Unit>
    suspend fun googleSignUp(idToken: String, role: String): AuthResult<Unit>
    suspend fun sendPasswordResetEmail(email: String): AuthResult<Unit>
    fun logout()
}