package com.example.mobile.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.mobile.data.AppContainer
import com.example.mobile.data.model.ApplicationResponse
import com.example.mobile.data.model.CourseResponse
import com.example.mobile.ui.util.apiAbsoluteUrl
import com.example.mobile.ui.viewmodel.CabinetViewModel
import com.example.mobile.ui.viewmodel.CabinetViewModelFactory
import com.example.mobile.util.toMultipartImagePart

@Composable
fun CabinetScreen(
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val vm: CabinetViewModel = viewModel(factory = CabinetViewModelFactory(container.coursesRepository))
    val state by vm.state.collectAsState()

    var uploadForApplicationId by remember { mutableIntStateOf(-1) }
    val pickReceipt = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null && uploadForApplicationId > 0) {
            val part = context.toMultipartImagePart(uri)
            vm.uploadReceipt(uploadForApplicationId, part)
        }
        uploadForApplicationId = -1
    }

    val rejected = state.applications.filter { it.status == "rejected" }
    val active = state.applications.filter { it.status == "pending" || it.status == "approved" }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.isLoading) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        state.error?.let { err ->
            item {
                Text(text = err, color = MaterialTheme.colorScheme.error)
            }
        }

        item {
            Text(text = "Мои курсы", style = MaterialTheme.typography.titleMedium)
        }

        if (state.courses.isEmpty()) {
            item {
                Text(
                    text = "Вы еще не записались ни на один курс.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(state.courses, key = { it.id }) { course ->
                MyCourseCard(course = course, onUnenroll = { vm.unenroll(course.id) })
            }
        }

        item { Spacer(Modifier.height(8.dp)) }

        item {
            Text(text = "Мои заявки", style = MaterialTheme.typography.titleMedium)
        }

        if (active.isEmpty() && rejected.isEmpty()) {
            item {
                Text(text = "У вас нет заявок на курсы.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(active, key = { "a_${it.id}" }) { app ->
                ApplicationCard(
                    app = app,
                    onUploadReceipt = {
                        uploadForApplicationId = app.id
                        pickReceipt.launch("image/*")
                    },
                )
            }
            items(rejected, key = { "r_${it.id}" }) { app ->
                RejectedApplicationCard(app = app)
            }
        }
    }
}

@Composable
private fun MyCourseCard(
    course: CourseResponse,
    onUnenroll: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "${course.icon ?: "📚"}  ${course.title}", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Text(text = course.description, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onUnenroll) { Text("Отменить запись") }
    }
}

@Composable
private fun ApplicationCard(
    app: ApplicationResponse,
    onUploadReceipt: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = app.courseTitle ?: "Курс #${app.courseId}", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        val statusText = when (app.status) {
            "approved" -> "Одобрена"
            "pending" -> "На рассмотрении"
            else -> app.status
        }
        Text(text = "Статус: $statusText", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = "ФИО: ${app.fullName}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = "Группа: ${app.group}", color = MaterialTheme.colorScheme.onSurfaceVariant)

        app.receiptPhoto?.let { path ->
            Spacer(Modifier.height(8.dp))
            AsyncImage(
                model = apiAbsoluteUrl(path),
                contentDescription = "Чек",
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (app.status == "approved") {
            Spacer(Modifier.height(8.dp))
            Button(onClick = onUploadReceipt) {
                Text(if (app.receiptPhoto == null) "Загрузить чек" else "Обновить чек")
            }
        }
    }
}

@Composable
private fun RejectedApplicationCard(app: ApplicationResponse) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = app.courseTitle ?: "Курс #${app.courseId}", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Text(text = "Заявка отклонена", color = MaterialTheme.colorScheme.error)
        app.rejectionReason?.let {
            Spacer(Modifier.height(6.dp))
            Text(text = "Причина: $it", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

