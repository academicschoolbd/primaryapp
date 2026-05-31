package com.primaryschool.nbgps.data.model

/**
 * Student profile used by the digital ID card screen.
 */
data class Student(
    val id: String,
    val name: String,
    val rollNumber: String,
    val className: String,
    val section: String,
    val fatherName: String,
    val motherName: String,
    val dateOfBirth: String,
    val bloodGroup: String?,
    val photoUrl: String?,
    val address: String?
)
