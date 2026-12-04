package com.sid.spendani.data

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/**
 * All data lives under users/{uid}/transactions, so every query and write is scoped to the
 * signed-in user. Firestore security rules enforce the same boundary on the server.
 *
 * Writes are not awaited: with offline persistence a write is applied to the local cache
 * immediately and synced later, so the returned task would not complete while offline.
 */
class TransactionRepository(
    private val db: FirebaseFirestore,
    private val auth: AuthRepository,
) {
    private fun collection(uid: String): CollectionReference =
        db.collection("users").document(uid).collection("transactions")

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observe(): Flow<List<Transaction>> = auth.uidFlow.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            callbackFlow {
                val registration = collection(uid)
                    .orderBy("date", Query.Direction.DESCENDING)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            close(error)
                        } else if (snapshot != null) {
                            trySend(snapshot.documents.mapNotNull { it.toTransaction() })
                        }
                    }
                awaitClose { registration.remove() }
            }
        }
    }

    fun save(tx: Transaction, onFailure: (Throwable) -> Unit) {
        val uid = auth.currentUid ?: return
        val col = collection(uid)
        val doc = if (tx.id.isBlank()) col.document() else col.document(tx.id)
        val data = mapOf(
            "type" to tx.type.key,
            "amount" to tx.amount,
            "categoryId" to tx.categoryId,
            "note" to tx.note,
            "date" to tx.dateMillis,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        doc.set(data).addOnFailureListener(onFailure)
    }

    fun delete(id: String, onFailure: (Throwable) -> Unit) {
        val uid = auth.currentUid ?: return
        collection(uid).document(id).delete().addOnFailureListener(onFailure)
    }

    private fun DocumentSnapshot.toTransaction(): Transaction? {
        val amount = getDouble("amount") ?: return null
        val date = getLong("date") ?: return null
        return Transaction(
            id = id,
            type = TransactionType.fromKey(getString("type")),
            amount = amount,
            categoryId = getString("categoryId") ?: "other_expense",
            note = getString("note").orEmpty(),
            dateMillis = date,
        )
    }
}
