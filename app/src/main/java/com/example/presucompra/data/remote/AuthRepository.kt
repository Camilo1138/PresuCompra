package com.example.presucompra.data.remote

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    fun observeCurrentUserProfile(): Flow<UserProfile?> = callbackFlow {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }

        val listenerRegistration = firestore.collection("users")
            .document(currentUser.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("PresuCompraAuth", "Error observando perfil de usuario", error)
                    trySend(null)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val profile = snapshot.toObject(UserProfile::class.java)
                    trySend(profile)
                } else {
                    val fallback = UserProfile(
                        uid = currentUser.uid,
                        name = currentUser.displayName ?: "Usuario",
                        email = currentUser.email ?: "",
                        isPro = false
                    )
                    trySend(fallback)
                }
            }

        awaitClose { listenerRegistration.remove() }
    }

    suspend fun registerWithEmail(email: String, pass: String): Result<String> {
        return try {
            Log.d("PresuCompraAuth", "Iniciando registro en Firebase Auth para: $email")
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, pass).await()
            val uid = authResult.user?.uid ?: throw Exception("UID nulo al registrarse")
            Log.d("PresuCompraAuth", "Registro exitoso en Firebase Auth. UID: $uid")
            Result.success(uid)
        } catch (e: Exception) {
            Log.e("PresuCompraAuth", "Fallo en registro de Firebase Auth", e)
            Result.failure(e)
        }
    }

    suspend fun registerUser(
        name: String,
        email: String,
        pass: String,
        avatarColorHex: String = "#D2E5B8"
    ): Result<UserProfile> {
        return try {
            val uidResult = registerWithEmail(email, pass)
            if (uidResult.isFailure) {
                return Result.failure(uidResult.exceptionOrNull() ?: Exception("Error al registrar"))
            }
            val uid = uidResult.getOrThrow()
            val profile = UserProfile(
                uid = uid,
                name = name,
                email = email,
                avatarColorHex = avatarColorHex,
                isPro = false
            )
            firestore.collection("users").document(uid).set(profile).await()
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createInitialProfile(name: String, avatarColorHex: String): Result<UserProfile> {
        return try {
            val currentUser = firebaseAuth.currentUser ?: throw Exception("No hay usuario autenticado en Firebase Auth")
            val uid = currentUser.uid
            val email = currentUser.email ?: ""
            Log.d("PresuCompraAuth", "Creando perfil inicial en Firestore para UID: $uid, nombre: $name")

            val profile = UserProfile(
                uid = uid,
                name = name,
                email = email,
                avatarColorHex = avatarColorHex,
                isPro = false
            )
            firestore.collection("users").document(uid).set(profile).await()
            Log.d("PresuCompraAuth", "Perfil inicial creado exitosamente en Firestore")
            Result.success(profile)
        } catch (e: Exception) {
            Log.e("PresuCompraAuth", "Fallo al crear perfil inicial en Firestore", e)
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, pass: String): Result<Unit> {
        return try {
            Log.d("PresuCompraAuth", "Iniciando sesión en Firebase Auth para: $email")
            firebaseAuth.signInWithEmailAndPassword(email, pass).await()
            Log.d("PresuCompraAuth", "Inicio de sesión exitoso en Firebase Auth")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("PresuCompraAuth", "Fallo en inicio de sesión", e)
            Result.failure(e)
        }
    }

    suspend fun updateProStatus(isPro: Boolean): Result<Unit> {
        val uid = firebaseAuth.currentUser?.uid ?: return Result.failure(Exception("No autenticado"))
        return try {
            firestore.collection("users").document(uid).update("isPro", isPro).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        firebaseAuth.signOut()
    }
}
