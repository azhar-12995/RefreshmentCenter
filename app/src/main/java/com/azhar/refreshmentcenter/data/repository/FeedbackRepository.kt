package com.azhar.refreshmentcenter.data.repository

import com.azhar.refreshmentcenter.data.model.FeedbackModel
import com.azhar.refreshmentcenter.data.remote.FirebaseDataSource
import com.azhar.refreshmentcenter.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedbackRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val source = FirebaseDataSource(firestore)
    private val col get() = firestore.collection(Constants.FEEDBACK)

    /** All feedback, newest first (admin view). */
    fun observeAll(): Flow<List<FeedbackModel>> =
        source.observeCollection(Constants.FEEDBACK)
            .map { docs ->
                docs.mapNotNull { it.toObject(FeedbackModel::class.java) }
                    .sortedByDescending { it.createdAt }
            }

    /** Just one customer's feedback, newest first. */
    fun observeForUser(userId: String): Flow<List<FeedbackModel>> =
        source.observeCollection(Constants.FEEDBACK) { it.whereEqualTo("userId", userId) }
            .map { docs ->
                docs.mapNotNull { it.toObject(FeedbackModel::class.java) }
                    .sortedByDescending { it.createdAt }
            }

    suspend fun submit(feedback: FeedbackModel) {
        val id = col.document().id
        col.document(id).set(
            feedback.copy(id = id, createdAt = System.currentTimeMillis())
        ).await()
    }

    /** Admin reply to a feedback entry. */
    suspend fun respond(feedbackId: String, response: String) {
        col.document(feedbackId).update(
            mapOf(
                "adminResponse" to response,
                "respondedAt" to System.currentTimeMillis()
            )
        ).await()
    }
}
