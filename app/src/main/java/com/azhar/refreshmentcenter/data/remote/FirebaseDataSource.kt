package com.azhar.refreshmentcenter.data.remote

import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch

/**
 * Thin wrapper that converts Firestore snapshot listeners into Flow.
 * Any listener error is logged and emitted as an empty result so UI never crashes.
 */
class FirebaseDataSource(private val db: FirebaseFirestore) {

    fun observeCollection(path: String, build: (Query) -> Query = { it }): Flow<List<DocumentSnapshot>> =
        callbackFlow {
            val query = build(db.collection(path))
            val reg = query.addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.e("FirebaseDataSource", "Listener error on $path: ${err.message}", err)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snap != null) trySend(snap.documents)
            }
            awaitClose { reg.remove() }
        }.catch { e ->
            Log.e("FirebaseDataSource", "Flow error on $path: ${e.message}", e)
            emit(emptyList())
        }

    fun observeDocument(path: String, id: String): Flow<DocumentSnapshot?> = callbackFlow {
        val reg = db.collection(path).document(id).addSnapshotListener { snap, err ->
            if (err != null) {
                Log.e("FirebaseDataSource", "Listener error on $path/$id: ${err.message}", err)
                trySend(null)
                return@addSnapshotListener
            }
            trySend(snap)
        }
        awaitClose { reg.remove() }
    }.catch { e ->
        Log.e("FirebaseDataSource", "Flow error on $path/$id: ${e.message}", e)
        emit(null)
    }
}
