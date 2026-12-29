package com.neatroots.coffee_app.data.repository

import android.content.Context
import com.neatroots.coffee_app.data.local.db.UserDao
import com.neatroots.coffee_app.data.local.db.UserEntity
import com.neatroots.coffee_app.domain.model.AuthResult
import com.neatroots.coffee_app.domain.model.AuthUser
import com.neatroots.coffee_app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64
import java.util.UUID

/**
 * LOCAL DEVELOPMENT implementation of [AuthRepository].
 *
 * IMPORTANT: This is NOT production authentication. It stores accounts locally on the device
 * using per-user salted SHA-256 password hashes so plaintext passwords are never saved.
 * Replace this class with Firebase Auth or a FastAPI/PostgreSQL JWT backend before production use.
 */
class LocalAuthRepository(
    context: Context,
    private val userDao: UserDao,
) : AuthRepository {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _currentUser = MutableStateFlow(readSessionUser())

    override fun observeCurrentUser(): Flow<AuthUser?> = _currentUser.asStateFlow()

    override suspend fun login(email: String, password: String): AuthResult {
        val normalizedEmail = email.trim().lowercase()
        if (!isValidEmail(normalizedEmail)) {
            return AuthResult.Error("Please enter a valid email address.")
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return AuthResult.Error("Password must be at least $MIN_PASSWORD_LENGTH characters.")
        }

        val accounts = readAccounts()
        val record = accounts.optJSONObject(normalizedEmail)
            ?: return AuthResult.Error("No local account found for this email. Please create an account.")

        val salt = record.optString("salt")
        val storedHash = record.optString("passwordHash")
        if (hashPassword(password, salt) != storedHash) {
            return AuthResult.Error("Incorrect password. Please try again.")
        }

        val user = AuthUser(
            userId = record.optString("userId"),
            fullName = record.optString("fullName"),
            email = normalizedEmail,
            phoneNumber = record.optString("phone"),
            role = record.optString("role", "CUSTOMER"),
        )
        persistSession(user)
        syncUserToRoom(user)
        return AuthResult.Success(user)
    }

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
    ): AuthResult {
        val cleanName = fullName.trim()
        val normalizedEmail = email.trim().lowercase()
        val cleanPhone = phone.trim()

        if (cleanName.length < 2) {
            return AuthResult.Error("Please enter your full name.")
        }
        if (!isValidEmail(normalizedEmail)) {
            return AuthResult.Error("Please enter a valid email address.")
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return AuthResult.Error("Password must be at least $MIN_PASSWORD_LENGTH characters.")
        }

        val accounts = readAccounts()
        if (accounts.has(normalizedEmail)) {
            return AuthResult.Error("An account with this email already exists.")
        }

        val salt = generateSalt()
        val userId = "usr_${UUID.randomUUID().toString().take(12)}"
        val record = JSONObject().apply {
            put("userId", userId)
            put("fullName", cleanName)
            put("email", normalizedEmail)
            put("phone", cleanPhone)
            put("role", "CUSTOMER")
            put("salt", salt)
            put("passwordHash", hashPassword(password, salt))
        }
        accounts.put(normalizedEmail, record)
        prefs.edit().putString(KEY_ACCOUNTS, accounts.toString()).apply()

        val user = AuthUser(
            userId = userId,
            fullName = cleanName,
            email = normalizedEmail,
            phoneNumber = cleanPhone,
            role = "CUSTOMER",
        )
        persistSession(user)
        syncUserToRoom(user)
        return AuthResult.Success(user)
    }

    override suspend fun sendPasswordReset(email: String): AuthResult {
        val normalizedEmail = email.trim().lowercase()
        if (!isValidEmail(normalizedEmail)) {
            return AuthResult.Error("Please enter a valid email address.")
        }
        val accounts = readAccounts()
        if (!accounts.has(normalizedEmail)) {
            return AuthResult.Error("No local account exists for this email.")
        }
        return AuthResult.Message(
            "Local dev mode: password reset emails require a real backend or Firebase Auth.",
        )
    }

    override suspend fun updateProfile(fullName: String, phone: String): AuthResult {
        val current = _currentUser.value ?: return AuthResult.Error("You are not signed in.")
        val cleanName = fullName.trim()
        if (cleanName.length < 2) {
            return AuthResult.Error("Name must be at least 2 characters.")
        }
        val updated = current.copy(fullName = cleanName, phoneNumber = phone.trim())

        val accounts = readAccounts()
        accounts.optJSONObject(current.email)?.let { record ->
            record.put("fullName", updated.fullName)
            record.put("phone", updated.phoneNumber)
            accounts.put(current.email, record)
            prefs.edit().putString(KEY_ACCOUNTS, accounts.toString()).apply()
        }
        persistSession(updated)
        syncUserToRoom(updated)
        return AuthResult.Success(updated)
    }

    override suspend fun logout() {
        prefs.edit().remove(KEY_SESSION_EMAIL).apply()
        _currentUser.value = null
    }

    private fun readAccounts(): JSONObject {
        val raw = prefs.getString(KEY_ACCOUNTS, "{}") ?: "{}"
        return runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
    }

    private fun readSessionUser(): AuthUser? {
        val email = prefs.getString(KEY_SESSION_EMAIL, null) ?: return null
        val record = readAccounts().optJSONObject(email) ?: return null
        return AuthUser(
            userId = record.optString("userId"),
            fullName = record.optString("fullName"),
            email = email,
            phoneNumber = record.optString("phone"),
            role = record.optString("role", "CUSTOMER"),
        )
    }

    private fun persistSession(user: AuthUser) {
        prefs.edit().putString(KEY_SESSION_EMAIL, user.email).apply()
        _currentUser.value = user
    }

    private suspend fun syncUserToRoom(user: AuthUser) {
        userDao.upsert(
            UserEntity(
                userId = user.userId,
                fullName = user.fullName,
                email = user.email,
                phoneNumber = user.phoneNumber,
                role = user.role,
                createdAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashed = digest.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hashed, Base64.NO_WRAP)
    }

    private fun isValidEmail(email: String): Boolean =
        EMAIL_REGEX.matches(email)

    companion object {
        private const val PREFS_NAME = "neatroot_local_auth"
        private const val KEY_ACCOUNTS = "accounts_json"
        private const val KEY_SESSION_EMAIL = "session_email"
        const val MIN_PASSWORD_LENGTH = 6
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
