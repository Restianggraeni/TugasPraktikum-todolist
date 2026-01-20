package com.example.pertemuan11todolist.data.model


data class SignInResult(
    val data: UserData?,
    val errorMessage: String?
)


data class UserData(
    val userId: String,
    val username: String? = "User",
    val profilePictureUrl: String? = null


)