package com.tourismup.rca.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tourismup.rca.data.local.TourismUpDatabase
import com.tourismup.rca.data.local.entity.*
import com.tourismup.rca.data.remote.TourismUpApiService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

@Singleton
class AuthRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: TourismUpDatabase,
    private val apiService: TourismUpApiService,
    // CORRECTION : NetworkMonitor est maintenant injecté par Hilt au lieu d'être
    // instancié manuellement (`NetworkMonitor(context)`) à chaque appel. L'ancienne
    // approche créait une nouvelle instance — et donc un nouveau network callback
    // jamais désinscrit — à chaque inscription/connexion, ce qui fuit de la mémoire
    // et contourne le @Singleton déclaré sur NetworkMonitor.
    private val networkMonitor: NetworkMonitor
) {
    companion object {
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_TOKEN_KEY = stringPreferencesKey("user_token")
        private val USER_PHONE_KEY = stringPreferencesKey("user_phone")
    }

    // ========== SESSION ==========
    val currentUserId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[USER_ID_KEY]
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[USER_ID_KEY] != null
    }

    // CORRECTION : la version précédente faisait
    //   context.dataStore.data.map { it[USER_ID_KEY] }.map { it }.toString()
    // ce qui appelle .toString() sur l'OBJET Flow lui-même (ex: "kotlinx.coroutines.flow.SafeFlow@..."),
    // pas sur la valeur qu'il émet. getById() recevait donc toujours une chaîne
    // invalide et retournait systématiquement null — la session n'était jamais
    // restaurée au démarrage de l'application.
    suspend fun getCurrentUser(): UserEntity? {
        val userId = context.dataStore.data.map { it[USER_ID_KEY] }.first()
        return if (!userId.isNullOrBlank()) {
            database.userDao().getById(userId)
        } else null
    }

    // ========== INSCRIPTION ==========
    suspend fun register(
        name: String,
        phone: String,
        email: String?,
        password: String
    ): Result<UserEntity> {
        return try {
            // Vérifier si téléphone déjà utilisé
            val existingUser = database.userDao().getByPhone(phone)
            if (existingUser != null) {
                return Result.failure(Exception("Ce numéro de téléphone est déjà utilisé"))
            }

            // Vérifier si email déjà utilisé
            email?.let {
                val existingEmail = database.userDao().getByEmail(it)
                if (existingEmail != null) {
                    return Result.failure(Exception("Cet email est déjà utilisé"))
                }
            }

            val user = UserEntity(
                id = UUID.randomUUID().toString(),
                name = name,
                phone = phone,
                email = email,
                passwordHash = hashPassword(password),
                walletBalanceFcfa = 0,
                isVerified = false,
                syncStatus = SyncStatus.PENDING_CREATE
            )

            database.userDao().insert(user)

            // Sync avec serveur si online
            if (networkMonitor.isOnlineValue) {
                try {
                    val response = apiService.register(
                        com.tourismup.rca.data.remote.RegisterRequest(
                            phone = phone,
                            password = password,
                            name = name,
                            email = email
                        )
                    )
                    if (response.isSuccessful) {
                        database.userDao().update(user.copy(syncStatus = SyncStatus.SYNCED))
                    }
                } catch (e: Exception) {
                    // Continue offline
                }
            }

            // Auto-login après inscription
            saveSession(user.id, "", phone)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========== CONNEXION ==========
    suspend fun login(phone: String, password: String): Result<UserEntity> {
        return try {
            val passwordHash = hashPassword(password)

            // Essayer local d'abord
            var user = database.userDao().authenticate(phone, passwordHash)

            if (user == null && networkMonitor.isOnlineValue) {
                // Essayer via API
                try {
                    val response = apiService.login(
                        com.tourismup.rca.data.remote.LoginRequest(phone, password)
                    )
                    if (response.isSuccessful) {
                        response.body()?.let { authResponse ->
                            user = UserEntity(
                                id = authResponse.user.id,
                                name = authResponse.user.name,
                                phone = authResponse.user.phone,
                                email = authResponse.user.email,
                                passwordHash = passwordHash,
                                role = UserRole.valueOf(authResponse.user.role.uppercase()),
                                syncStatus = SyncStatus.SYNCED
                            )
                            database.userDao().insert(user!!)
                            saveSession(user.id, authResponse.accessToken, phone)
                        }
                    }
                } catch (e: Exception) {
                    // Offline
                }
            }

            if (user != null) {
                database.userDao().updateLastLogin(user.id)
                saveSession(user.id, "", phone)
                Result.success(user)
            } else {
                Result.failure(Exception("Téléphone ou mot de passe incorrect"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========== DÉCONNEXION ==========
    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs.remove(USER_ID_KEY)
            prefs.remove(USER_TOKEN_KEY)
            prefs.remove(USER_PHONE_KEY)
        }
    }

    // ========== PROFIL ==========
    suspend fun updateProfile(userId: String, name: String?, email: String?, imageUrl: String?): Result<UserEntity> {
        return try {
            val user = database.userDao().getById(userId)
            if (user == null) {
                return Result.failure(Exception("Utilisateur non trouvé"))
            }

            val updated = user.copy(
                name = name ?: user.name,
                email = email ?: user.email,
                profileImageUrl = imageUrl ?: user.profileImageUrl,
                updatedAt = System.currentTimeMillis(),
                syncStatus = SyncStatus.PENDING_UPDATE
            )

            database.userDao().update(updated)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========== UTILITAIRES ==========
    private suspend fun saveSession(userId: String, token: String, phone: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_ID_KEY] = userId
            prefs[USER_TOKEN_KEY] = token
            prefs[USER_PHONE_KEY] = phone
        }
    }

    private fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
}
