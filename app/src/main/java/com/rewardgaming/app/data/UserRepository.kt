package com.rewardgaming.app.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private fun users() = db.collection("users")

    suspend fun ensureProfile(email: String, interests: List<String>) {
        val uid = auth.currentUser?.uid ?: return
        val doc = users().document(uid).get().await()
        if (!doc.exists()) {
            val profile = UserProfile(email = email, interests = interests)
            users().document(uid).set(profile).await()
        } else if (interests.isNotEmpty()) {
            users().document(uid).update("interests", interests).await()
        }
    }

    fun profileFlow(): Flow<UserProfile?> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val reg = users().document(uid).addSnapshotListener { snap, _ ->
            trySend(snap?.toUserProfile())
        }
        awaitClose { reg.remove() }
    }

    private fun DocumentSnapshot.toUserProfile(): UserProfile? =
        if (exists()) this.toObject(UserProfile::class.java) else null

    suspend fun setLocalPremiumActive(expireAt: Long) {
        // NOTE: In produzione deve essere fatto lato server dopo verifica Play Billing
        val uid = auth.currentUser?.uid ?: return
        users().document(uid).update(mapOf(
            "premiumActive" to true,
            "premiumExpireAt" to expireAt
        )).await()
    }
}
