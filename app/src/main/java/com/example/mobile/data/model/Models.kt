package com.example.mobile.data.model

import com.squareup.moshi.Json

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class TokenResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "token_type") val tokenType: String,
)

data class UserResponse(
    val id: Int,
    val name: String,
    val email: String,
    @Json(name = "is_active") val isActive: Boolean,
    @Json(name = "is_admin") val isAdmin: Boolean = false,
    @Json(name = "created_at") val createdAt: String? = null,
)

data class CourseResponse(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val duration: String,
    val level: String,
    val icon: String? = null,
    val price: Double = 0.0,
    @Json(name = "registration_deadline") val registrationDeadline: String? = null,
    @Json(name = "course_end_date") val courseEndDate: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
)

data class CourseWithEnrollment(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val duration: String,
    val level: String,
    val icon: String? = null,
    val price: Double = 0.0,
    @Json(name = "registration_deadline") val registrationDeadline: String? = null,
    @Json(name = "course_end_date") val courseEndDate: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "is_enrolled") val isEnrolled: Boolean = false,
    @Json(name = "application_status") val applicationStatus: String? = null,
)

data class CourseCreate(
    val title: String,
    val description: String,
    val category: String,
    val duration: String,
    val level: String,
    val icon: String? = null,
    val price: Double = 0.0,
    @Json(name = "registration_deadline") val registrationDeadline: String? = null,
    @Json(name = "course_end_date") val courseEndDate: String? = null,
)

data class ApplyResponse(
    val message: String,
    @Json(name = "application_id") val applicationId: Int,
)

data class ApplicationResponse(
    val id: Int,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "course_id") val courseId: Int,
    val status: String,
    @Json(name = "full_name") val fullName: String,
    val group: String,
    @Json(name = "receipt_photo") val receiptPhoto: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "processed_at") val processedAt: String? = null,
    @Json(name = "processed_by") val processedBy: Int? = null,
    @Json(name = "rejection_reason") val rejectionReason: String? = null,
    @Json(name = "user_name") val userName: String? = null,
    @Json(name = "user_email") val userEmail: String? = null,
    @Json(name = "course_title") val courseTitle: String? = null,
)

data class ApplicationUpdate(
    val status: String, // approved или rejected
    @Json(name = "rejection_reason") val rejectionReason: String? = null,
)

data class EnrolledUserResponse(
    @Json(name = "user_id") val userId: Int,
    @Json(name = "user_name") val userName: String,
    @Json(name = "user_email") val userEmail: String,
    @Json(name = "course_id") val courseId: Int,
    @Json(name = "course_title") val courseTitle: String,
    @Json(name = "enrolled_at") val enrolledAt: String? = null,
    @Json(name = "full_name") val fullName: String? = null,
    val group: String? = null,
)

