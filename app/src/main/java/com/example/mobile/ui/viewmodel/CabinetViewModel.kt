package com.example.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mobile.data.model.ApplicationResponse
import com.example.mobile.data.model.CourseResponse
import com.example.mobile.data.repo.CoursesRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class CabinetUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val courses: List<CourseResponse> = emptyList(),
    val applications: List<ApplicationResponse> = emptyList(),
)

class CabinetViewModel(
    private val coursesRepository: CoursesRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(CabinetUiState(isLoading = true))
    val state = _state.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val courses = async { coursesRepository.getMyCourses() }
                val apps = async { coursesRepository.getMyApplications() }
                _state.update {
                    it.copy(
                        isLoading = false,
                        courses = courses.await(),
                        applications = apps.await(),
                    )
                }
            } catch (t: Throwable) {
                _state.update { it.copy(isLoading = false, error = t.message ?: "Ошибка загрузки кабинета") }
            }
        }
    }

    fun unenroll(courseId: Int) {
        viewModelScope.launch {
            try {
                coursesRepository.unenroll(courseId)
            } finally {
                reload()
            }
        }
    }

    fun uploadReceipt(applicationId: Int, receipt: MultipartBody.Part) {
        viewModelScope.launch {
            try {
                coursesRepository.uploadReceipt(applicationId, receipt)
            } finally {
                reload()
            }
        }
    }
}

class CabinetViewModelFactory(
    private val coursesRepository: CoursesRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CabinetViewModel(coursesRepository) as T
    }
}

