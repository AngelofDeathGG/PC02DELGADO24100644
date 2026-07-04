package com.example.pc02delgado24100644.data.repository

import com.example.pc02delgado24100644.data.model.Conversion
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

object FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun saveRates(rates: Map<String, Double>) {
        db.collection("rates").document("latest")
            .set(mapOf("rates" to rates, "updatedAt" to Timestamp.now()))
            .await()
    }

    suspend fun saveConversion(conversion: Conversion) {
        db.collection("conversion")
            .add(conversion)
            .await()
    }

    fun getConversions(uid: String): Flow<List<Conversion>> = callbackFlow {
        val subscription = db.collection("conversion")
            .whereEqualTo("uid", uid)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }
                val conversions = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Conversion::class.java)
                }?.sortedByDescending { it.timestamp.seconds }?.take(20) ?: emptyList()
                trySend(conversions)
            }
        awaitClose { subscription.remove() }
    }
}
