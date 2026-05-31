package com.primaryschool.nbgps.data.model

/**
 * Teacher directory entry.
 */
data class Teacher(
    val id: String,
    val name: String,
    val designation: String,
    val subject: String,
    val phone: String?,
    val email: String?,
    val photoUrl: String?
)
