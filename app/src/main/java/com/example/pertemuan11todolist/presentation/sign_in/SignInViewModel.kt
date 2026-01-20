package com.example.pertemuan11todolist.presentation.sign_in

import androidx.lifecycle.ViewModel
import com.example.pertemuan11todolist.data.model.SignInResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SignInViewModel : ViewModel() {

    private val _state = MutableStateFlow(SignInState())

    val state = _state.asStateFlow()


    fun onSignInResult(result: SignInResult) {
        _state.update { currentState ->
            currentState.copy(
                isSignInSuccessful = result.data != null,
                signInError = result.errorMessage
            )
        }
    }


    fun resetState() {
        _state.update { SignInState() }
    }
}