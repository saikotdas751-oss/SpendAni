package com.sid.spendani.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/** One document per month at users/{uid}/budgets/{yyyy-MM}. */
class BudgetRepository(
    private val db: FirebaseFirestore,
    private val auth: AuthRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observe(monthKey: String): Flow<Budget> = auth.uidFlow.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(Budget())
        } else {
            callbackFlow {
                val registration = db.collection("users").document(uid)
                    .collection("budgets").document(monthKey)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) close(error) else trySend(snapshot.toBudget())
                    }
                awaitClose { registration.remove() }
            }
        }
    }

    fun save(monthKey: String, budget: Budget, onFailure: (Throwable) -> Unit) {
        val uid = auth.currentUid ?: return
        val data = mapOf(
            "total" to budget.total,
            "categoryLimits" to budget.categoryLimits,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        db.collection("users").document(uid).collection("budgets").document(monthKey)
            .set(data).addOnFailureListener(onFailure)
    }

    private fun DocumentSnapshot?.toBudget(): Budget {
        if (this == null || !exists()) return Budget()
        val limits = (get("categoryLimits") as? Map<*, *>).orEmpty()
            .mapNotNull { (k, v) ->
                val key = k as? String
                val value = (v as? Number)?.toDouble()
                if (key != null && value != null) key to value else null
            }.toMap()
        return Budget(total = getDouble("total") ?: 0.0, categoryLimits = limits)
    }
}
