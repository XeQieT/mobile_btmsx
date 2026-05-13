package com.example.mobile.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile.data.AppContainer
import com.example.mobile.ui.viewmodel.AuthViewModel
import com.example.mobile.ui.viewmodel.AuthViewModelFactory

@Composable
fun AuthScreen(
    container: AppContainer,
) {
    val vm: AuthViewModel = viewModel(factory = AuthViewModelFactory(container.authRepository))
    val state by vm.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = if (state.isLogin) "Вход" else "Регистрация",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        if (!state.isLogin) {
            OutlinedTextField(
                value = state.name,
                onValueChange = vm::updateName,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Имя") },
                singleLine = true,
            )
            Spacer(Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = state.email,
            onValueChange = vm::updateEmail,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email") },
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.password,
            onValueChange = vm::updatePassword,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Пароль") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
        )

        if (!state.isLogin) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.passwordConfirm,
                onValueChange = vm::updatePasswordConfirm,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Подтверждение пароля") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
            )
        }

        Spacer(Modifier.height(16.dp))

        state.error?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }
        state.info?.let {
            Text(text = it, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = vm::submit,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading,
        ) {
            Text(if (state.isLogin) "Войти" else "Зарегистрироваться")
        }

        Spacer(Modifier.height(8.dp))

        TextButton(
            onClick = { vm.toggleMode(!state.isLogin) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading,
        ) {
            Text(if (state.isLogin) "Нет аккаунта? Регистрация" else "Уже есть аккаунт? Вход")
        }
    }
}

