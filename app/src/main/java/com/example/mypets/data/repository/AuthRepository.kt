package com.example.mypets.data.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

/** Abstrakcja nad logowaniem – ViewModele nie znają Firebase, łatwo podstawić atrapę w testach. */
interface AuthRepository {
    val currentUserId: String?
    val currentUserEmail: String?
    suspend fun login(email: String, password: String)
    suspend fun register(email: String, password: String)
    fun logout()
}

class FirebaseAuthRepository(private val auth: FirebaseAuth) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override val currentUserEmail: String?
        get() = auth.currentUser?.email

    override suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
    }

    override suspend fun register(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email.trim(), password).await()
    }

    override fun logout() = auth.signOut()
}
