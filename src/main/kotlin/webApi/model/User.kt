package pt.isel.ls.webApi.model

import MissingParameterException
import kotlinx.serialization.Serializable
import java.util.regex.Pattern

@Serializable
data class User(internal val uid: Int, internal val token: String, val name: String, val email: String, val password: String) {
    private fun validateEmail(email: String?): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        return Pattern.compile(emailRegex).matcher(email).matches()
    }

    init {
        if (name.isBlank() || email.isBlank()) throw MissingParameterException("Missing parameter")
        if (!validateEmail(email)) throw MissingParameterException("Invalid email")
    }
}
