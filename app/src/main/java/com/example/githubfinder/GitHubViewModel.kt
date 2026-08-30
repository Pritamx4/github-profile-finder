package com.example.githubfinder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(val user: GitHubUser, val repos: List<GitHubRepo>) : UiState()
    data class Error(val message: String) : UiState()
}

class GitHubViewModel : ViewModel() {

    var uiState by mutableStateOf<UiState>(UiState.Idle)
        private set

    var query by mutableStateOf("")
        private set

    fun onQueryChange(newQuery: String) {
        query = newQuery
    }

    fun search() {
        val username = query.trim()
        if (username.isEmpty()) return

        viewModelScope.launch {
            uiState = UiState.Loading
            try {
                val user = RetrofitInstance.api.getUser(username)
                val repos = try {
                    RetrofitInstance.api.getRepos(username)
                } catch (e: Exception) {
                    emptyList()
                }
                uiState = UiState.Success(user, repos)
            } catch (e: HttpException) {
                uiState = if (e.code() == 404) {
                    UiState.Error("No GitHub user found for \"$username\"")
                } else {
                    UiState.Error("Something went wrong (HTTP ${e.code()}). Please try again.")
                }
            } catch (e: Exception) {
                uiState = UiState.Error("Couldn't reach GitHub. Check your connection and try again.")
            }
        }
    }
}
