package com.azhar.refreshmentcenter.data.repository

import com.azhar.refreshmentcenter.data.model.UserModel
import com.azhar.refreshmentcenter.data.remote.FirebaseDataSource
import com.azhar.refreshmentcenter.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val source = FirebaseDataSource(firestore)
    private val col get() = firestore.collection(Constants.USERS)

    fun observeUser(uid: String): Flow<UserModel?> =
        source.observeDocument(Constants.USERS, uid).map { it?.toObject(UserModel::class.java) }

    fun observeCustomers(): Flow<List<UserModel>> =
        source.observeCollection(Constants.USERS) { it.whereEqualTo("role", Constants.ROLE_CUSTOMER) }
            .map { docs -> docs.mapNotNull { it.toObject(UserModel::class.java) } }

    suspend fun update(user: UserModel) {
        col.document(user.uid).set(user).await()
    }
}

