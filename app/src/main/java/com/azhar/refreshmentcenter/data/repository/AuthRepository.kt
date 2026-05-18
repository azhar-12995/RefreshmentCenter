package com.azhar.refreshmentcenter.data.repository

import com.azhar.refreshmentcenter.data.model.UserModel
import com.azhar.refreshmentcenter.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles email/password auth + user profile creation in Firestore.
 * Role is auto-derived from email (ADMIN_EMAIL → admin, otherwise customer).
 */
@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    val currentUid: String? get() = auth.currentUser?.uid
    val currentEmail: String? get() = auth.currentUser?.email

    suspend fun signUp(
        name: String,
        email: String,
        password: String,
        phone: String,
        address: String
    ): UserModel {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: error("Sign-up failed")
        val role = Constants.roleFor(email)
        val user = UserModel(
            uid = uid,
            name = name,
            email = email,
            phone = phone,
            address = address,
            role = role,
            createdAt = System.currentTimeMillis()
        )
        firestore.collection(Constants.USERS).document(uid).set(user).await()
        return user
    }

    suspend fun signIn(email: String, password: String): UserModel {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: error("Sign-in failed")
        val expectedRole = Constants.roleFor(email)
        val existing = getUser(uid)
        return if (existing == null) {
            // Profile missing — create a minimal one so login can proceed.
            val u = UserModel(
                uid = uid, email = email, role = expectedRole,
                createdAt = System.currentTimeMillis()
            )
            firestore.collection(Constants.USERS).document(uid).set(u).await()
            u
        } else if (existing.role != expectedRole) {
            // Heal role drift (e.g. older accounts that registered as customer but use admin email).
            val healed = existing.copy(role = expectedRole)
            firestore.collection(Constants.USERS).document(uid).set(healed).await()
            healed
        } else existing
    }

    suspend fun getUser(uid: String): UserModel? {
        val snap = firestore.collection(Constants.USERS).document(uid).get().await()
        return snap.toObject(UserModel::class.java)
    }

    fun signOut() { auth.signOut() }
}
