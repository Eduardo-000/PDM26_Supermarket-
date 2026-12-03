package upca.example.lidil.ui.viewmodel

import androidx.lifecycle.ViewModel

class AuthViewModel : ViewModel() {
    fun validateLogin(email: String, password: String): String? = when {
        !email.trim().contains(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) -> "Introduz um endereço de email válido."
        password.length < 6 -> "A palavra-passe deve ter pelo menos 6 caracteres."
        else -> null
    }
    fun validateRegistration(name: String, email: String, password: String, confirmation: String): String? = when {
        name.isBlank() -> "Preenche o nome completo."
        validateLogin(email, password) != null -> validateLogin(email, password)
        password != confirmation -> "As palavras-passe não coincidem."
        else -> null
    }
    fun validateRecovery(email: String): String? = if (email.trim().contains(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))) null else "Introduz um endereço de email válido."
}
