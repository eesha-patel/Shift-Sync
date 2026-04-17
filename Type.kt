package com.lti.shiftsync.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.lti.shiftsync.data.model.ShiftRequest
import com.lti.shiftsync.data.model.User

class RequestRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    fun getCurrentUser(
        onSuccess: (User) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val uid = auth.currentUser?.uid ?: run {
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

    // ✅ Check if employee already
    // submitted a request today
    fun checkTodayRequest(
        onResult: (Boolean) -> Unit
    ) {
        val uid = auth.currentUser?.uid ?: return

        // Get today's date in DD/MM/YYYY format
        val calendar = java.util.Calendar.getInstance()
        val day = String.format(
            "%02d",
            calendar.get(java.util.Calendar.DAY_OF_MONTH)
        )
        val month = String.format(
            "%02d",
            calendar.get(java.util.Calendar.MONTH) + 1
        )
        val year = calendar.get(java.util.Calendar.YEAR)
        val today = "$day/$month/$year"

        db.collection("requests")
            .whereEqualTo("employeeId", uid)
            .whereEqualTo("date", today)
            .get()
            .addOnSuccessListener { snapshot ->
                // true = already has request today
                onResult(!snapshot.isEmpty)
            }
            .addOnFailureListener {
                // On error allow submission
                onResult(false)
            }
    }

    fun submitRequest(
        request: ShiftRequest,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        db.collection("requests")
            .add(request)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                onFailure(e.message ?: "Failed to submit")
            }
    }
}
