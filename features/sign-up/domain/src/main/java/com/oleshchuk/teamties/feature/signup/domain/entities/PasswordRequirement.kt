package com.oleshchuk.teamties.feature.signup.domain.entities

enum class PasswordRequirement(
    val isSatisfiedBy: (String) -> Boolean,
) {
    Lowercase({ password -> password.any(Char::isLowerCase) }),
    Uppercase({ password -> password.any(Char::isUpperCase) }),
    Digit({ password -> password.any(Char::isDigit) }),
    SpecialChar({ password -> password.any { !it.isLetterOrDigit() && !it.isWhitespace() } }),
    ;

    companion object {
        fun missingIn(password: String): Set<PasswordRequirement> {
            return entries.filterNot { it.isSatisfiedBy(password) }.toSet()
        }
    }
}
