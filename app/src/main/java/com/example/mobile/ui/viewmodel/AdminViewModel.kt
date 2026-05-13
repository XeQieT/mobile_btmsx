package com.example.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mobile.data.model.ApplicationResponse
import com.example.mobile.data.model.ApplicationUpdate
import com.example.mobile.data.model.CourseCreate
import com.example.mobile.data.model.CourseWithEnrollment
import com.example.mobile.data.model.EnrolledUserResponse
import com.example.mobile.data.repo.CoursesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AdminTab(val title: String) {
    APPLICATIONS("Заявки"),
    ENROLLED("Записанные"),
    COURSES("Курсы"),
}

data class AdminUiState(
    val tab: AdminTab = AdminTab.APPLICATIONS,
    val isLoading: Boolean = false,
    val error: String? = null,

    val courses: List<CourseWithEnrollment> = emptyList(),

    // Applications
    val applicationStatusFilter: String = "all", // all|pending|approved|rejected
    val applicationCourseIdFilter: Int? = null,
    val applications: List<ApplicationResponse> = emptyList(),

    // Enrolled
    val enrolledCourseIdFilter: Int? = null,
    val enrolledUsers: List<EnrolledUserResponse> = emptyList(),
)

class AdminViewModel(
    private val coursesRepository: CoursesRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(AdminUiState(isLoading = true))
    val state = _state.asStateFlow()

    init {
        reloadAll()
    }

    fun setTab(tab: AdminTab) {
        _state.update { it.copy(tab = tab, error = null) }
    }

    fun setApplicationStatusFilter(status: String) {
        _state.update { it.copy(applicationStatusFilter = status) }
        reloadApplications()
    }

    fun setApplicationCourseIdFilter(courseId: Int?) {
        _state.update { it.copy(applicationCourseIdFilter = courseId) }
        reloadApplications()
    }

    fun setEnrolledCourseIdFilter(courseId: Int?) {
        _state.update { it.copy(enrolledCourseIdFilter = courseId) }
        reloadEnrolled()
    }

    fun reloadAll() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val courses = coursesRepository.getCourses(category = null)
                _state.update { it.copy(courses = courses) }
                reloadApplications()
                reloadEnrolled()
                _state.update { it.copy(isLoading = false) }
            } catch (t: Throwable) {
                _state.update { it.copy(isLoading = false, error = t.message ?: "Ошибка загрузки админки") }
            }
        }
    }

    fun reloadApplications() {
        viewModelScope.launch {
            try {
                val s = _state.value
                val status = if (s.applicationStatusFilter == "all") null else s.applicationStatusFilter
                val list = coursesRepository.getApplications(status = status, courseId = s.applicationCourseIdFilter)
                _state.update { it.copy(applications = list, error = null) }
            } catch (t: Throwable) {
                _state.update { it.copy(error = t.message ?: "Ошибка загрузки заявок") }
            }
        }
    }

    fun approve(applicationId: Int) {
        viewModelScope.launch {
            try {
                coursesRepository.processApplication(applicationId, ApplicationUpdate(status = "approved"))
            } finally {
                reloadApplications()
                reloadAllCoursesOnly()
            }
        }
    }

    fun reject(applicationId: Int, reason: String) {
        viewModelScope.launch {
            try {
                coursesRepository.processApplication(
                    applicationId,
                    ApplicationUpdate(status = "rejected", rejectionReason = reason)
                )
            } finally {
                reloadApplications()
            }
        }
    }

    fun reloadEnrolled() {
        viewModelScope.launch {
            try {
                val s = _state.value
                val list = coursesRepository.getEnrolledUsers(courseId = s.enrolledCourseIdFilter)
                _state.update { it.copy(enrolledUsers = list, error = null) }
            } catch (t: Throwable) {
                _state.update { it.copy(error = t.message ?: "Ошибка загрузки записанных") }
            }
        }
    }

    fun deleteCourse(courseId: Int) {
        viewModelScope.launch {
            try {
                coursesRepository.deleteCourse(courseId)
            } finally {
                reloadAllCoursesOnly()
            }
        }
    }

    fun createCourse(course: CourseCreate) {
        viewModelScope.launch {
            try {
                coursesRepository.createCourse(course)
            } finally {
                reloadAll()
            }
        }
    }

    fun updateCourse(courseId: Int, course: CourseCreate) {
        viewModelScope.launch {
            try {
                coursesRepository.updateCourse(courseId, course)
            } finally {
                reloadAll()
            }
        }
    }

    private fun reloadAllCoursesOnly() {
        viewModelScope.launch {
            try {
                val courses = coursesRepository.getCourses(category = null)
                _state.update { it.copy(courses = courses) }
            } catch (_: Throwable) {
                // ignore
            }
        }
    }
}

class AdminViewModelFactory(
    private val coursesRepository: CoursesRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AdminViewModel(coursesRepository) as T
    }
}

