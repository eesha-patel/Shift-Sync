package com.lti.shiftsync.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",    // "employee" or "manager"
    val shift: String = "",   // "Morning", "Afternoon", "Night"
    val team: String = ""
)