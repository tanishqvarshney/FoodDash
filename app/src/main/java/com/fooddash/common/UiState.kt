package com.fooddash.common

/**
 * Sealed class representing the state of any UI data operation.
 *
 * Usage in ViewModel:
 *   _state.value = UiState.Loading
 *   _state.value = UiState.Success(data)
 *   _state.value = UiState.Error("Something went wrong")
 *
 * Usage in Fragment:
 *   when (state) {
 *       is UiState.Loading  -> showShimmer()
 *       is UiState.Success  -> showData(state.data)
 *       is UiState.Error    -> showError(state.message)
 *   }
 */
sealed class UiState<out T> {

    /** Request is in-flight, show a loading/shimmer indicator */
    object Loading : UiState<Nothing>()

    /** Request succeeded, T holds the result data */
    data class Success<T>(val data: T) : UiState<T>()

    /** Request failed, an error message is available */
    data class Error(val message: String) : UiState<Nothing>()

    /** Helper: is this state currently loading? */
    val isLoading get() = this is Loading

    /** Helper: extract data safely or null */
    fun getDataOrNull(): T? = if (this is Success) data else null
}
