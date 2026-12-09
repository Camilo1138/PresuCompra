package com.example.presucompra.feature_auth.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presucompra.ui.theme.*

data class AvatarColorOption(
    val hex: String,
    val color: Color
)

val avatarColorOptions = listOf(
    AvatarColorOption("#D2E5B8", SageGreenPastel), // Verde salvia pastel (predeterminado)
    AvatarColorOption("#F3D8AC", PeachPastel),     // Durazno / amarillo cálido
    AvatarColorOption("#DFD7F5", Color(0xFFDFD7F5)) // Lila suave
)

@Composable
fun CompleteProfileScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit,
    onSaveProfile: (name: String, avatarColorHex: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedColorOption by remember { mutableStateOf(avatarColorOptions[0]) }

    val initials = remember(name) { calculateInitials(name) }
    val isFormValid = name.isNotBlank()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        // Círculo decorativo orgánico superior derecho
        Box(
            modifier = Modifier
                .size(220.dp)
                .offset(x = 60.dp, y = (-40).dp)
                .clip(CircleShape)
                .background(SageGreenPastel.copy(alpha = 0.65f))
                .align(Alignment.TopEnd)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            // Botón de Regreso Circular (Top Left)
            Surface(
                onClick = onBackClick,
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, AppOutlineVariant),
                modifier = Modifier.size(42.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Regresar",
                        tint = ForestGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Cabecera: Etiqueta, Título y Subtítulo
            Text(
                text = "PASO 2 DE 2",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = ForestGreen,
                letterSpacing = 1.2.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "¿Cómo te llamas?",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = DarkGreenText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Así te verán en tu pantalla de inicio y en las listas compartidas con tu familia.",
                style = MaterialTheme.typography.bodyMedium,
                color = GrayishGreenText,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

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
                Spacer(modifier = Modifier.height(14.dp))
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Avatar Dinámico Grande
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(selectedColorOption.color),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ForestGreen,
                        fontSize = 26.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Elige tu color de perfil",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = GrayishGreenText,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Selector de Color Pastel (Row con 3 opciones circulares)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    avatarColorOptions.forEach { option ->
                        val isSelected = option == selectedColorOption

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier
                                            .border(2.dp, ForestGreen, CircleShape)
                                            .padding(3.dp)
                                            .border(2.dp, Color.White, CircleShape)
                                    } else {
                                        Modifier.border(1.dp, Color.White, CircleShape)
                                    }
                                )
                                .clip(CircleShape)
                                .background(option.color)
                                .clickable { selectedColorOption = option }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Campo de Texto ("Nombre o apodo")
            Text(
                text = "Nombre o apodo",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DarkGreenText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = {
                    Text(
                        text = "Ej. Camilo, Mamá, Elena...",
                        color = GrayishGreenText.copy(alpha = 0.7f)
                    )
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = DarkGreenText,
                    fontWeight = FontWeight.Medium
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = DarkGreenText,
                    unfocusedTextColor = DarkGreenText,
                    focusedBorderColor = ForestGreen,
                    unfocusedBorderColor = AppOutlineVariant,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedLabelColor = ForestGreen,
                    unfocusedLabelColor = GrayishGreenText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Botón de Acción Principal ("Guardar y continuar")
            Button(
                onClick = {
                    if (isFormValid && !isLoading) {
                        onSaveProfile(name.trim(), selectedColorOption.hex)
                    }
                },
                enabled = isFormValid && !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberGold,
                    contentColor = DarkGreenText,
                    disabledContainerColor = AmberGold.copy(alpha = 0.45f),
                    disabledContentColor = DarkGreenText.copy(alpha = 0.5f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = DarkGreenText,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Guardar y continuar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

private fun calculateInitials(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isBlank()) return "CA"
    val parts = trimmed.split("\\s+".toRegex()).filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        parts[0].length >= 2 -> parts[0].take(2).uppercase()
        else -> parts[0].uppercase()
    }
}

// ─────────────────────────────────────────────
// Previsualizaciones de Jetpack Compose
// ─────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CompleteProfileScreenPreview() {
    PresucompraTheme {
        CompleteProfileScreen(
            onBackClick = {},
            onSaveProfile = { _, _ -> }
        )
    }
}
