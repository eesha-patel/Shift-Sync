package com.lti.shiftsync.data.model

data class ShiftRequest(
    val requestId: String = "",
    val employeeId: String = "",
    val employeeName: String = "",
    val team: String = "",
    val currentShift: String = "",
    val desiredShift: String = "",
    val date: String = "",
    val reason: String = "",
    val status: String = "Pending" // "Pending", "Approved", "Rejected"
)