package com.example.cocinacapital.ui.pages.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cocinacapital.ui.components.*
import com.example.cocinacapital.ui.pages.user.UserUiState

@Composable
fun LoginScreen(
    uiStateUser: UserUiState,
    onIniciarSesion: (String, String) -> Unit,
    onRegistroClick: () -> Unit,
    onLoginSuccess: () -> Unit
) {

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf("") }

    // Observar el resultado del inicio de sesión
    LaunchedEffect(uiStateUser.user) {
        if (uiStateUser.user != null) {
            onLoginSuccess()
        }
    }

    // Observar errores del ViewModel
    LaunchedEffect(uiStateUser.error) {
        if (uiStateUser.error != null) {
            errorMessage = uiStateUser.error
        }
    }

    AuthLayout(
        title = "Vuelve a tu cocina",
        subtitle = "Tu próximo gran plato empieza aquí."
    ) {

        AuthField(
            label = "Correo electrónico",
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
            },
            placeholder = "tu@correo.com",
            icon = Icons.Filled.Email,
            keyboardType = KeyboardType.Email
        )

        Spacer(Modifier.height(20.dp))

        AuthField(
            label = "Contraseña",
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            placeholder = "Escribe tu contraseña",
            icon = Icons.Filled.Lock,
            password = true
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))

            Text(
                text = errorMessage,
                color = AuthColors.Error,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }

        Spacer(Modifier.height(28.dp))

        AuthPrimaryButton(
            text = "Iniciar sesión",
            enabled = email.isNotBlank() &&
                    password.isNotBlank() &&
                    !uiStateUser.isLoading,
            onClick = {
                errorMessage = ""
                onIniciarSesion(email.trim(), password)
            }
        )

        Spacer(Modifier.height(22.dp))

        AuthFooter(
            question = "¿No tienes una cuenta?",
            action = "Registrarse",
            onClick = onRegistroClick
        )
    }
}
