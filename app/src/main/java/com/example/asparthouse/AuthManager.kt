
package com.example.asparthouse

import android.content.Context
import androidx.preference.PreferenceManager

class AuthManager(context: Context) {

    private val prefs =
        PreferenceManager.getDefaultSharedPreferences(context)

    fun register(
        name: String,
        surname: String,
        email: String,
        password: String
    ): String? {

        val normalizedEmail = email.trim().lowercase()

        if (name.isBlank() || surname.isBlank()) {
            return "Введите имя и фамилию"
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(normalizedEmail).matches()) {
            return "Введите корректную почту"
        }

        if (password.length < 6) {
            return "Пароль должен содержать минимум 6 символов"
        }

        if (prefs.contains("user_$normalizedEmail")) {
            return "Этот аккаунт уже зарегистрирован"
        }

        prefs.edit()
            .putString(
                "user_$normalizedEmail",
                password
            )
            .putString("name_$normalizedEmail", name.trim())
            .putString("surname_$normalizedEmail", surname.trim())
            .putString("current_user", normalizedEmail)
            .apply()

        return null
    }

    fun login(email: String, password: String): String? {

        val normalizedEmail = email.trim().lowercase()

        val savedPassword = prefs.getString(
            "user_$normalizedEmail",
            null
        )

        if (savedPassword == null) {
            return "Аккаунт не найден"
        }

        if (savedPassword != password) {
            return "Неверный пароль"
        }

        prefs.edit()
            .putString("current_user", normalizedEmail)
            .apply()

        return null
    }

    fun getCurrentUser(): String? {
        return prefs.getString("current_user", null)
    }

    fun logout() {
        prefs.edit()
            .remove("current_user")
            .apply()
    }
}


