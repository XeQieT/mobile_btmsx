package com.example.mobile.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.mobile.data.AppContainer
import com.example.mobile.ui.screens.AdminScreen
import com.example.mobile.ui.screens.CabinetScreen
import com.example.mobile.ui.screens.CoursesScreen

private enum class MainTab(val title: String) {
    COURSES("Курсы"),
    CABINET("Кабинет"),
    ADMIN("Админ"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    container: AppContainer,
) {
    val user by container.sessionManager.currentUser.collectAsState()
    val isAdmin = user?.isAdmin == true

    var tab by rememberSaveable { mutableStateOf(MainTab.COURSES) }
    if (!isAdmin && tab == MainTab.ADMIN) tab = MainTab.COURSES

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (tab) {
                            MainTab.COURSES -> "Наши курсы"
                            MainTab.CABINET -> "Личный кабинет"
                            MainTab.ADMIN -> "Панель администратора"
                        }
                    )
                },
                actions = {
                    user?.let {
                        Text(text = it.name)
                        TextButton(onClick = { container.authRepository.logout() }) {
                            Text("Выход")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == MainTab.COURSES,
                    onClick = { tab = MainTab.COURSES },
                    label = { Text("Курсы") },
                    icon = { Text("📚") },
                )
                NavigationBarItem(
                    selected = tab == MainTab.CABINET,
                    onClick = { tab = MainTab.CABINET },
                    label = { Text("Кабинет") },
                    icon = { Text("👤") },
                )
                if (isAdmin) {
                    NavigationBarItem(
                        selected = tab == MainTab.ADMIN,
                        onClick = { tab = MainTab.ADMIN },
                        label = { Text("Админ") },
                        icon = { Text("🛠") },
                    )
                }
            }
        }
    ) { padding ->
        when (tab) {
            MainTab.COURSES ->
                CoursesScreen(container = container, modifier = Modifier.padding(padding))
            MainTab.CABINET ->
                CabinetScreen(container = container, modifier = Modifier.padding(padding))
            MainTab.ADMIN ->
                AdminScreen(container = container, modifier = Modifier.padding(padding))
        }
    }
}

