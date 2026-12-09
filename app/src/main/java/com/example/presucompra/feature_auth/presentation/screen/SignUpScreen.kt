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
fun SignUpScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onSignUpClick: (email: String, pass: String) -> Unit = { _, _ -> },
    onGoogleSignUpClick: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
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
                title = "Crea tu cuenta",
                description = "Empieza a organizar tus compras y ahorrar."
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Error Message Banner si existe
            if (errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        color = Red600,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Social Login Button
            SocialLoginButton(
                onClick = onGoogleSignUpClick,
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

            Spacer(modifier = Modifier.height(4.dp))

            // Botón Primario: Crear cuenta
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
                        onSignUpClick(email, password)
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald600,
                    contentColor = Color.White,
                    disabledContainerColor = Emerald600.copy(alpha = 0.5f),
                    disabledContentColor = Color.White.copy(alpha = 0.5f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Crear cuenta",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Texto inferior interactivo hacia Login
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¿Ya tienes una cuenta? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600
                )
                Text(
                    text = "Inicia sesión",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Emerald700,
                    modifier = Modifier.clickable { onNavigateToLogin() }
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignUpScreenPreview() {
    PresucompraTheme {
        SignUpScreen()
    }
}
