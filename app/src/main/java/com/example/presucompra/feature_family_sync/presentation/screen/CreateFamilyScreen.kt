package com.example.presucompra.feature_family_sync.presentation.screen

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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presucompra.ui.theme.*
import java.util.Locale

@Composable
fun CreateFamilyScreen(
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    onCreateFamily: (familyName: String) -> Unit,
    onJoinWithCode: (inviteCode: String) -> Unit = {},
    onOpenJoinScreen: () -> Unit = {}
) {
    var familyName by remember { mutableStateOf("") }
    val suggestionChips = listOf("Mi Hogar", "Familia", "Roomies")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // 2. Botón de Regreso (si aplica) y Cabecera
        if (onBackClick != null) {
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
        }

        // Títulos de Cabecera
        Text(
            text = "HOGAR COMPARTIDO",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = ForestGreen,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Crea tu grupo familiar",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = DarkGreenText
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Comparte listas en vivo y lleva el control de los gastos del hogar en un solo lugar.",
            style = MaterialTheme.typography.bodyMedium,
            color = GrayishGreenText,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        // 3. Emblema Central
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
                    .background(SageGreenPastel),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(52.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 4. Tarjeta de Configuración del Grupo
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, AppOutlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "Nombre del grupo familiar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreenText,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = familyName,
                    onValueChange = { familyName = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Ej. Familia Martínez, Casa Abuelos, Depto 4B...",
                            color = GrayishGreenText.copy(alpha = 0.7f),
                            fontSize = 14.sp
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkGreenText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = DarkGreenText,
                        unfocusedTextColor = DarkGreenText,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = AppOutlineVariant,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Píldoras de sugerencia rápida
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestionChips.forEach { chip ->
                        Surface(
                            onClick = { familyName = chip },
                            shape = RoundedCornerShape(50),
                            color = AppSurfaceVariant,
                            border = BorderStroke(1.dp, AppOutlineVariant)
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = DarkGreenText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(color = Color(0xFFF0ECE1))

                Spacer(modifier = Modifier.height(16.dp))

                // Nota informativa inferior
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Tu presupuesto y listas compartidas se sincronizarán automáticamente en la nube.",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 12.sp,
                        color = GrayishGreenText,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 5. Botones de Acción Inferiores
        Button(
            onClick = {
                if (familyName.isNotBlank()) {
                    onCreateFamily(familyName.trim())
                }
            },
            enabled = familyName.isNotBlank(),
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
            Text(
                text = "Crear grupo familiar",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = DarkGreenText
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onOpenJoinScreen,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, ForestGreen),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = ForestGreen
            )
        ) {
            Text(
                text = "Ya tengo un código de invitación",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = ForestGreen
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CreateFamilyScreenPreview() {
    PresucompraTheme {
        CreateFamilyScreen(
            onCreateFamily = {}
        )
    }
}
