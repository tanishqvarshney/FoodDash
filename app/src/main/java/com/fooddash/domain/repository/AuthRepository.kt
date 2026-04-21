package com.fooddash.domain.repository

import com.fooddash.common.UiState
import com.fooddash.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for authentication.
 */
interface AuthRepository {

    /** Logs in a user with email/password */
    suspend fun login(email: String, password: String): UiState<User>

    /** Registers a new user */
    suspend fun signup(name: String, email: String, password: String): UiState<User>

    /** Fetches the currently logged-in user profile */
    fun getCurrentUser(): Flow<User?>

    /** Checks if a user is currently logged in */
    fun isLoggedIn(): Flow<Boolean>

    /** Logs out the current user and clears session */
    suspend fun logout()
}
