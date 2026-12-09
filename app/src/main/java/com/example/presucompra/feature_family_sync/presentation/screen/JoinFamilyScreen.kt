package com.example.presucompra.feature_family_sync.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presucompra.ui.theme.*
import java.util.Locale

@Composable
fun JoinFamilyScreen(
    onBackClick: () -> Unit,
    onJoinSuccess: (familyId: String, familyName: String) -> Unit,
    onScanQrClick: () -> Unit = {},
    onJoinWithCode: (inviteCode: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var rawCode by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val clipboardManager = LocalClipboardManager.current

    // Formatear código visualmente (ej. ABC-123)
    val cleanText = rawCode.replace(Regex("[^A-Za-z0-9]"), "").uppercase(Locale.US).take(6)
    val formattedCode = buildString {
        for (i in cleanText.indices) {
            if (i == 3 && cleanText.length > 3) {
                append("-")
            }
            append(cleanText[i])
        }
    }

    val isCodeComplete = cleanText.length == 6

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Botón superior izquierdo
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

        Spacer(modifier = Modifier.height(18.dp))

        // Cabecera alineada a la izquierda
        Text(
            text = "UNIRSE A UN HOGAR",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = ForestGreen,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Ingresa tu código familiar",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = DarkGreenText
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Escribe el código de 6 caracteres que te compartió el administrador del grupo.",
            style = MaterialTheme.typography.bodyMedium,
            color = GrayishGreenText,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Emblema central
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(SageGreenPastel),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.GroupAdd,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Tarjeta blanca central
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, AppOutlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CÓDIGO DE INVITACIÓN",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = GrayishGreenText,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Campo de texto grande centrado
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ActiveNavPill)
                        .border(1.5.dp, Color(0xFFB4D196), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = formattedCode,
                        onValueChange = { input ->
                            rawCode = input.replace(Regex("[^A-Za-z0-9]"), "").take(6)
                            if (errorMessage != null) errorMessage = null
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen,
                            textAlign = TextAlign.Center,
                            letterSpacing = 3.sp
                        ),
                        decorationBox = { innerTextField ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (formattedCode.isEmpty()) {
                                    Text(
                                        text = "ABC-123",
                                        style = TextStyle(
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GrayishGreenText.copy(alpha = 0.4f),
                                            textAlign = TextAlign.Center,
                                            letterSpacing = 3.sp
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Fila con 2 píldoras interactivas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            clipboardManager.getText()?.text?.let { clipboardText ->
                                rawCode = clipboardText.replace(Regex("[^A-Za-z0-9]"), "").take(6)
                                if (errorMessage != null) errorMessage = null
                            }
                        },
                        shape = RoundedCornerShape(50),
                        color = AppSurfaceVariant,
                        border = BorderStroke(1.dp, AppOutlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = "Pegar código",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreenText,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Surface(
                        onClick = onScanQrClick,
                        shape = RoundedCornerShape(50),
                        color = AppSurfaceVariant,
                        border = BorderStroke(1.dp, AppOutlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = "Escanear QR",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreenText,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Mensaje de error si existe
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC62828),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Botón inferior principal
        Button(
            onClick = {
                if (isCodeComplete && !isLoading) {
                    isLoading = true
                    errorMessage = null
                    onJoinWithCode(formattedCode)
                }
            },
            enabled = isCodeComplete && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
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
                    text = "Unirme a la familia",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DarkGreenText
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun JoinFamilyScreenPreview() {
    PresucompraTheme {
        JoinFamilyScreen(
            onBackClick = {},
            onJoinSuccess = { _, _ -> }
        )
    }
}
