package com.lti.shiftsync.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.lti.shiftsync.data.model.ShiftRequest
import com.lti.shiftsync.data.model.User

class ManagerRepository {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // ✅ First fetch manager's own team
    // Then listen only to requests from that team
    fun listenToTeamRequests(
        onUpdate: (List<ShiftRequest>) -> Unit
    ) {
        val uid = auth.currentUser?.uid ?: return

        // Step 1 — Get manager's team
        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                val managerTeam = doc.getString("team")
                    ?: return@addOnSuccessListener

                // Step 2 — Listen only to requests
                // where team == manager's team
                db.collection("requests")
                    .whereEqualTo("team", managerTeam)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null ||
                            snapshot == null
                        ) return@addSnapshotListener

                        val list = snapshot.documents
                            .mapNotNull { doc ->
                                doc.toObject(
                                    ShiftRequest::class.java
                                )?.copy(requestId = doc.id)
                            }
                            .sortedByDescending { it.date }

                        onUpdate(list)
                    }
            }
    }

    // ✅ Approve — updates both collections
    fun approveRequest(
        requestId: String,
        employeeId: String,
        desiredShift: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        db.collection("requests")
            .document(requestId)
            .update("status", "Approved")
            .addOnSuccessListener {
                db.collection("users")
                    .document(employeeId)
                    .update("shift", desiredShift)
                    .addOnSuccessListener {
                        onSuccess()
                    }
                    .addOnFailureListener { e ->
                        onFailure(
                            e.message
                                ?: "Failed to update shift"
                        )
                    }
            }
            .addOnFailureListener { e ->
                onFailure(e.message ?: "Failed to approve")
            }
    }

    // Reject — only updates status
    fun rejectRequest(
        requestId: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        db.collection("requests")
            .document(requestId)
            .update("status", "Rejected")
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                onFailure(e.message ?: "Failed to reject")
            }
    }

    fun logout() {
        auth.signOut()
    }
}