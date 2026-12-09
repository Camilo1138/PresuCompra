package com.example.presucompra.feature_auth.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.presucompra.feature_auth.presentation.components.AuthHeader
import com.example.presucompra.feature_auth.presentation.components.AuthTextFields
import com.example.presucompra.feature_auth.presentation.components.DividerWithText
import com.example.presucompra.feature_auth.presentation.components.SocialLoginButton
import com.example.presucompra.ui.theme.*

@Composable
fun LoginScreen(
    onLoginClick: (email: String, pass: String) -> Unit = { _, _ -> },
    onGoogleLoginClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},
    onNavigateToSignUp: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = AppBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            AuthHeader(
                subtitle = "COMPRA CON TRANQUILIDAD",
                title = "Bienvenido de nuevo",
                description = "Tu presupuesto y tus listas te esperan."
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Social Login Button
            SocialLoginButton(
                onClick = onGoogleLoginClick,
                text = "Continuar con Google"
            )

            // Divider
            DividerWithText(text = "o continúa con correo")

            // TextFields (Email & Contraseña)
            AuthTextFields(
                email = email,
                onEmailChange = {
                    email = it
                    if (emailError != null) emailError = null
                },
                password = password,
                onPasswordChange = {
                    password = it
                    if (passwordError != null) passwordError = null
                },
                emailError = emailError,
                passwordError = passwordError
            )

            // Link "¿Olvidaste tu contraseña?"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onForgotPasswordClick,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "¿Olvidaste tu contraseña?",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Emerald700
                    )
                }
            }

            // Botón Primario: Iniciar sesión
            Button(
                onClick = {
                    var isValid = true
                    if (email.isBlank()) {
                        emailError = "El correo electrónico es obligatorio"
                        isValid = false
                    }
                    if (password.isBlank()) {
                        passwordError = "La contraseña es obligatoria"
                        isValid = false
                    }
                    if (isValid) {
                        onLoginClick(email, password)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald600,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = "Iniciar sesión",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Texto inferior interactivo hacia Registro
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¿Aún no tienes una cuenta? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600
                )
                Text(
                    text = "Regístrate",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Emerald700,
                    modifier = Modifier.clickable { onNavigateToSignUp() }
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    PresucompraTheme {
        LoginScreen()
    }
}
