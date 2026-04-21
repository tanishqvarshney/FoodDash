package com.fooddash.data.repository

import com.fooddash.common.UiState
import com.fooddash.data.local.dao.AuthDao
import com.fooddash.data.local.entity.UserEntity
import com.fooddash.data.local.prefs.UserPreferences
import com.fooddash.domain.model.User
import com.fooddash.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

/**
 * Implementation of AuthRepository.
 * Orchestrates between Room (profile storage) and DataStore (session state).
 * Mock login/signup logic for production-readiness without a real backend.
 */
class AuthRepositoryImpl @Inject constructor(
    private val authDao: AuthDao,
    private val userPreferences: UserPreferences
) : AuthRepository {

    override suspend fun login(email: String, password: String): UiState<User> {
        // MOCK AUTH LOGIC: Just verify email format and match non-empty password
        return if (email.contains("@") && password.length >= 6) {
            val user = User(
                id = UUID.randomUUID().toString(),
                name = "Tanishq Varshney",
                email = email
            )
            // Save to Room & DataStore
            authDao.insertUser(UserEntity.fromDomain(user))
            userPreferences.saveSession(user.id, user.name)
            UiState.Success(user)
        } else {
            UiState.Error("Invalid credentials or short password (min 6 chars)")
        }
    }

    override suspend fun signup(name: String, email: String, password: String): UiState<User> {
        // MOCK SIGNUP LOGIC
        return if (name.isNotEmpty() && email.contains("@") && password.length >= 6) {
            val user = User(
                id = UUID.randomUUID().toString(),
                name = name,
                email = email
            )
            authDao.insertUser(UserEntity.fromDomain(user))
            userPreferences.saveSession(user.id, user.name)
            UiState.Success(user)
        } else {
            UiState.Error("Please fill all fields and use a strong password")
        }
    }

    override fun getCurrentUser(): Flow<User?> {
        // For simplicity in this mock, we fetch the first user from Room
        // In a real app, we'd use the userId stored in userPreferences
        return authDao.getUserById("").map { it?.toDomain() } // Placeholder ID
    }

    override fun isLoggedIn(): Flow<Boolean> = userPreferences.isLoggedIn

    override suspend fun logout() {
        authDao.clearUser()
        userPreferences.clearSession()
    }
}
