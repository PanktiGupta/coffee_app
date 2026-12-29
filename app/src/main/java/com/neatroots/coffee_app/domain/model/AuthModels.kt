package com.neatroots.coffee_app.domain.model

data class AuthUser(
    val userId: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String = "",
    val role: String = "CUSTOMER",
)

sealed class AuthResult {
    data class Success(val user: AuthUser) : AuthResult()
    data class Message(val text: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}
