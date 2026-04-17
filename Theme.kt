package com.lti.shiftsync.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.lti.shiftsync.data.model.ShiftRequest
import com.lti.shiftsync.data.model.User

class EmployeeRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    // Get current user UID
    fun getCurrentUid(): String? {
        return auth.currentUser?.uid
    }

    // Fetch user profile — calls back with User
    fun getUser(
        onSuccess: (User) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val uid = getCurrentUid() ?: run {
            onFailure("Not logged in")
            return
        }

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                val user = doc.toObject(User::class.java)
                    ?.copy(uid = uid)
                if (user != null) onSuccess(user)
                else onFailure("User not found")
            }
            .addOnFailureListener { e ->
                onFailure(e.message ?: "Failed to load user")
            }
    }

    // Real-time listener for employee's requests
    fun listenToMyRequests(
        onUpdate: (List<ShiftRequest>) -> Unit
    ) {
        val uid = getCurrentUid() ?: return

        db.collection("requests")
            .whereEqualTo("employeeId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null)
                    return@addSnapshotListener

                val list = snapshot.documents
                    .mapNotNull { doc ->
                        doc.toObject(ShiftRequest::class.java)
                            ?.copy(requestId = doc.id)
                    }
                    .sortedByDescending { it.date }

                onUpdate(list)
            }
    }

    fun logout() {
        auth.signOut()
    }
}