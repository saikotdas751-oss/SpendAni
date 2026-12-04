package com.sid.spendani

import android.app.Application
import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.sid.spendani.data.AuthRepository
import com.sid.spendani.data.BudgetRepository
import com.sid.spendani.data.TransactionRepository

class SpendAniApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Repositories that need Firebase. */
class FirebaseServices(
    val auth: AuthRepository,
    val transactions: TransactionRepository,
    val budgets: BudgetRepository,
)

/**
 * Manual dependency container. [services] is null when google-services.json is missing,
 * in which case the UI shows a "Firebase is not configured" screen instead of crashing.
 * Firestore's offline persistence is on by default on Android, so reads and writes
 * keep working without a connection and sync when it returns.
 */
class AppContainer(context: Context) {
    val services: FirebaseServices? =
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            val authRepo = AuthRepository(FirebaseAuth.getInstance())
            val db = FirebaseFirestore.getInstance()
            FirebaseServices(authRepo, TransactionRepository(db, authRepo), BudgetRepository(db, authRepo))
        } else {
            null
        }
}
