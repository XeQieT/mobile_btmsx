package com.example.mobile.data.repo

import com.example.mobile.data.api.CoursesApi
import com.example.mobile.data.model.ApplicationResponse
import com.example.mobile.data.model.ApplicationUpdate
import com.example.mobile.data.model.ApplyResponse
import com.example.mobile.data.model.CourseCreate
import com.example.mobile.data.model.CourseResponse
import com.example.mobile.data.model.CourseWithEnrollment
import com.example.mobile.data.model.EnrolledUserResponse
import okhttp3.MultipartBody

class CoursesRepository(
    private val coursesApi: CoursesApi,
) {
    suspend fun getCourses(category: String?): List<CourseWithEnrollment> {
        return coursesApi.getCourses(category = category)
    }

    suspend fun getMyCourses(): List<CourseResponse> {
        return coursesApi.getMyCourses()
    }

    suspend fun getMyApplications(): List<ApplicationResponse> {
        return coursesApi.getMyApplications()
    }

    suspend fun applyToCourse(
        courseId: Int,
        fullName: String,
        group: String,
        receiptPhoto: MultipartBody.Part?,
    ): ApplyResponse {
        return coursesApi.applyToCourse(
            courseId = courseId,
            fullName = fullName,
            group = group,
            receiptPhoto = receiptPhoto,
        )
    }

    suspend fun cancelApplication(courseId: Int) {
        coursesApi.cancelApplication(courseId)
    }

    suspend fun unenroll(courseId: Int) {
        coursesApi.unenroll(courseId)
    }

    suspend fun uploadReceipt(applicationId: Int, receipt: MultipartBody.Part): ApplicationResponse {
        return coursesApi.uploadReceipt(applicationId = applicationId, receiptPhoto = receipt)
    }

    // Admin
    suspend fun getApplications(status: String?, courseId: Int?): List<ApplicationResponse> {
        return coursesApi.getApplications(status = status, courseId = courseId)
    }

    suspend fun processApplication(applicationId: Int, update: ApplicationUpdate): ApplicationResponse {
        return coursesApi.processApplication(applicationId = applicationId, update = update)
    }

    suspend fun getEnrolledUsers(courseId: Int?): List<EnrolledUserResponse> {
        return coursesApi.getEnrolledUsers(courseId = courseId)
    }

    suspend fun createCourse(course: CourseCreate): CourseResponse {
        return coursesApi.createCourse(course)
    }

    suspend fun updateCourse(courseId: Int, course: CourseCreate): CourseResponse {
        return coursesApi.updateCourse(courseId, course)
    }

    suspend fun deleteCourse(courseId: Int) {
        coursesApi.deleteCourse(courseId)
    }
}

