package com.example.mobile.data.api

import com.example.mobile.data.model.ApplicationResponse
import com.example.mobile.data.model.ApplicationUpdate
import com.example.mobile.data.model.ApplyResponse
import com.example.mobile.data.model.CourseCreate
import com.example.mobile.data.model.CourseResponse
import com.example.mobile.data.model.CourseWithEnrollment
import com.example.mobile.data.model.EnrolledUserResponse
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.PUT

interface CoursesApi {
    @GET("api/courses/")
    suspend fun getCourses(@Query("category") category: String? = null): List<CourseWithEnrollment>

    @GET("api/courses/my")
    suspend fun getMyCourses(): List<CourseResponse>

    @GET("api/courses/my/applications")
    suspend fun getMyApplications(): List<ApplicationResponse>

    @Multipart
    @POST("api/courses/{courseId}/apply")
    suspend fun applyToCourse(
        @Path("courseId") courseId: Int,
        @Part("full_name") fullName: String,
        @Part("group") group: String,
        @Part receiptPhoto: MultipartBody.Part? = null,
    ): ApplyResponse

    @DELETE("api/courses/{courseId}/apply")
    suspend fun cancelApplication(@Path("courseId") courseId: Int): Map<String, Any?>

    @Multipart
    @PATCH("api/courses/applications/{applicationId}/receipt")
    suspend fun uploadReceipt(
        @Path("applicationId") applicationId: Int,
        @Part receiptPhoto: MultipartBody.Part,
    ): ApplicationResponse

    @DELETE("api/courses/{courseId}/enroll")
    suspend fun unenroll(@Path("courseId") courseId: Int): Map<String, Any?>

    // Admin
    @POST("api/courses/")
    suspend fun createCourse(@Body course: CourseCreate): CourseResponse

    @PUT("api/courses/{courseId}")
    suspend fun updateCourse(@Path("courseId") courseId: Int, @Body course: CourseCreate): CourseResponse

    @DELETE("api/courses/{courseId}")
    suspend fun deleteCourse(@Path("courseId") courseId: Int): Map<String, Any?>

    @GET("api/courses/applications")
    suspend fun getApplications(
        @Query("status") status: String? = null,
        @Query("course_id") courseId: Int? = null,
    ): List<ApplicationResponse>

    @PATCH("api/courses/applications/{applicationId}")
    suspend fun processApplication(
        @Path("applicationId") applicationId: Int,
        @Body update: ApplicationUpdate,
    ): ApplicationResponse

    @GET("api/courses/enrolled")
    suspend fun getEnrolledUsers(@Query("course_id") courseId: Int? = null): List<EnrolledUserResponse>
}

