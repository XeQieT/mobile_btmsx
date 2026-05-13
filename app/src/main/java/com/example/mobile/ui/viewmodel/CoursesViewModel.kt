package com.example.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mobile.data.model.CourseWithEnrollment
import com.example.mobile.data.repo.CoursesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class CoursesUiState(
    val category: String = "all",
    val isLoading: Boolean = false,
    val error: String? = null,
    val courses: List<CourseWithEnrollment> = emptyList(),
)

class CoursesViewModel(
    private val coursesRepository: CoursesRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(CoursesUiState(isLoading = true))
    val state = _state.asStateFlow()

    init {
        reload()
    }

    fun setCategory(category: String) {
        _state.update { it.copy(category = category) }
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            val cat = _state.value.category
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val list = coursesRepository.getCourses(category = if (cat == "all") null else cat)
                _state.update { it.copy(isLoading = false, courses = list) }
            } catch (t: Throwable) {
                _state.update { it.copy(isLoading = false, error = t.message ?: "Ошибка загрузки курсов") }
            }
        }
    }

    fun apply(courseId: Int, fullName: String, group: String, receipt: MultipartBody.Part?) {
        viewModelScope.launch {
            try {
                coursesRepository.applyToCourse(courseId, fullName, group, receipt)
                reload()
            } catch (_: Throwable) {
                // Ошибку покажем в UI через snackbar позже; пока игнорируем
                reload()
            }
        }
    }

    fun cancelApplication(courseId: Int) {
        viewModelScope.launch {
            try {
                coursesRepository.cancelApplication(courseId)
            } finally {
                reload()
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
}

class CoursesViewModelFactory(
    private val coursesRepository: CoursesRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CoursesViewModel(coursesRepository) as T
    }
}

