package com.huertohogar.core.utils.validators

class PasswordValidationRule : ValidationRule<String> {
    override fun validate(password: String): ValidationResult {
        return when {
            password.length < 6 -> {
                ValidationResult.Error("La contraseña debe tener al menos 6 caracteres")
            }
            !password.any { it.isDigit() } -> {
                ValidationResult.Error("La contraseña debe contener al menos un número")
            }
            !password.any { it.isLetter() } -> {
                ValidationResult.Error("La contraseña debe contener al menos una letra")
            }
            else -> {
                ValidationResult.Success(password)
            }
        }
    }
}