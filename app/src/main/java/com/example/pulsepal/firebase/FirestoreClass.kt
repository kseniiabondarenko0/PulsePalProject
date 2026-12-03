package com.example.pulsepal.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await



class FirestoreClass {

    private val db = FirebaseFirestore.getInstance()


    suspend fun registerOrUpdateUser(user: UserProfile) {

        try {
            db.collection("users").document(user.uid).set(user, SetOptions.merge()).await()
        } catch(e: Exception){
            throw Exception("Error saving user data: ${e.message}")
        }

    }

    suspend fun loadUserData(userId: String): Map<String, Any>? {
        try {
            // Fetch the user document with the specified user ID
            val documentSnapshot = db.collection("users")
                .document(userId)
                .get()
                .await() // Suspends until the document is retrieved
            return documentSnapshot.data // Returns the document data as a map, or null if the document does not exist
        } catch (e: Exception) {
            // Throw an exception with a descriptive message if an error occurs
            throw Exception("Error loading user data: ${e.message}")
        }

    }
    suspend fun updateUserData(userId: String, updatedData: Map<String, Any>) {
        try {
            db.collection("users")
                .document(userId)
                .update(updatedData)
                .await()
        } catch (e: Exception) {

            throw Exception("Error updating user data: ${e.message}")
        }

}
}
