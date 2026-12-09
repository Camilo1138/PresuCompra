package com.example.presucompra.feature_budget.presentation.screen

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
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

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    userName: String = "Ana Martínez",
    userEmail: String = "ana@correo.com",
    avatarColor: Color = SageGreenPastel,
    isPro: Boolean = false,
    useLargeText: Boolean = false,
    onLargeTextChange: (Boolean) -> Unit = {},
    highContrastMode: Boolean = false,
    onHighContrastChange: (Boolean) -> Unit = {},
    selectedCurrency: String = "USD - Dólar estadounidense",
    onCurrencyChange: (String) -> Unit = {},
    familyName: String = "Familia Martínez",
    connectedMembersCount: Int = 3,
    onEditProfileClick: () -> Unit = {},
    onChangeBudgetClick: () -> Unit = {},
    onFamilySyncClick: () -> Unit = {},
    onOpenProClick: () -> Unit = {}
) {
    val initials = remember(userName) { calculateInitials(userName) }
    var isCurrencyDropdownExpanded by remember { mutableStateOf(false) }

    val currencyOptions = listOf(
        "USD - Dólar estadounidense",
        "EUR - Euro",
        "MXN - Peso mexicano",
        "COP - Peso colombiano"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // 2. Cabecera
        HeaderSection()

        Spacer(modifier = Modifier.height(18.dp))

        // 3. Tarjeta Principal de Perfil
        ProfileMainCard(
            userName = userName,
            userEmail = userEmail,
            avatarColor = avatarColor,
            initials = initials,
            onEditProfileClick = onEditProfileClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 4. Tarjeta Banner de "PresuCompra Pro"
        ProBannerCard(
            onOpenProClick = onOpenProClick
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 5. Sección "PRESUPUESTO"
        BudgetSection(
            onChangeBudgetClick = onChangeBudgetClick
        )

        Spacer(modifier = Modifier.height(22.dp))

        // 6. Sección "ACCESIBILIDAD"
        AccessibilitySection(
            useLargeText = useLargeText,
            onLargeTextChange = onLargeTextChange,
            highContrastMode = highContrastMode,
            onHighContrastChange = onHighContrastChange
        )

        Spacer(modifier = Modifier.height(22.dp))

        // 7. Sección "PREFERENCIAS"
        PreferencesSection(
            selectedCurrency = selectedCurrency,
            currencyOptions = currencyOptions,
            isDropdownExpanded = isCurrencyDropdownExpanded,
            onDropdownExpandedChange = { isCurrencyDropdownExpanded = it },
            onCurrencyChange = onCurrencyChange
        )

        Spacer(modifier = Modifier.height(22.dp))

        // 8. Sección "SINCRONIZACIÓN FAMILIAR"
        FamilySyncSection(
            familyName = familyName,
            connectedMembersCount = connectedMembersCount,
            onFamilySyncClick = onFamilySyncClick
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ─────────────────────────────────────────────
// Componentes Visuales
// ─────────────────────────────────────────────

@Composable
private fun HeaderSection() {
    Column {
        Text(
            text = "TU CUENTA",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = ForestGreen,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Perfil y ajustes",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = DarkGreenText
        )
    }
}

@Composable
private fun ProfileMainCard(
    userName: String,
    userEmail: String,
    avatarColor: Color,
    initials: String,
    onEditProfileClick: () -> Unit
) {
    Card(
        onClick = onEditProfileClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ForestGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar izquierdo
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(avatarColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = ForestGreen
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Datos del usuario
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = userName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = userEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 13.sp
                )
            }

            // Botón de acción derecho
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Editar perfil",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ProBannerCard(
    onOpenProClick: () -> Unit
) {
    Card(
        onClick = onOpenProClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ForestGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AmberGold),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Pro",
                    tint = DarkGreenText,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "PresuCompra Pro",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Sincroniza y comparte sin límites",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Abrir Pro",
                tint = AmberGold,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun BudgetSection(
    onChangeBudgetClick: () -> Unit
) {
    Column {
        Text(
            text = "PRESUPUESTO",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = GrayishGreenText,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            onClick = onChangeBudgetClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, AppOutlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ActiveNavPill),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Cambiar presupuesto",
                        tint = ForestGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Cambiar presupuesto",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = DarkGreenText
                    )
                    Text(
                        text = "Ajusta tu límite semanal o mensual",
                        style = MaterialTheme.typography.bodySmall,
                        color = GrayishGreenText,
                        fontSize = 13.sp
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Modificar presupuesto",
                    tint = DarkGreenText,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun AccessibilitySection(
    useLargeText: Boolean,
    onLargeTextChange: (Boolean) -> Unit,
    highContrastMode: Boolean,
    onHighContrastChange: (Boolean) -> Unit
) {
    Column {
        Text(
            text = "ACCESIBILIDAD",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = GrayishGreenText,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, AppOutlineVariant)
        ) {
            Column {
                // Fila 1: Usar texto grande
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ActiveNavPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aa",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = ForestGreen,
                            fontSize = 16.sp
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = "Usar texto grande",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DarkGreenText
                        )
                        Text(
                            text = "Amplía el contenido principal",
                            style = MaterialTheme.typography.bodySmall,
                            color = GrayishGreenText,
                            fontSize = 13.sp
                        )
                    }

                    Switch(
                        checked = useLargeText,
                        onCheckedChange = onLargeTextChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ForestGreen,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFCBD5E1),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }

                HorizontalDivider(
                    color = Color(0xFFF0ECE1),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                // Fila 2: Modo de alto contraste
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ActiveNavPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Alto contraste",
                            tint = ForestGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = "Modo de alto contraste",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DarkGreenText
                        )
                        Text(
                            text = "Aumenta la diferencia de color",
                            style = MaterialTheme.typography.bodySmall,
                            color = GrayishGreenText,
                            fontSize = 13.sp
                        )
                    }

                    Switch(
                        checked = highContrastMode,
                        onCheckedChange = onHighContrastChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ForestGreen,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFCBD5E1),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferencesSection(
    selectedCurrency: String,
    currencyOptions: List<String>,
    isDropdownExpanded: Boolean,
    onDropdownExpandedChange: (Boolean) -> Unit,
    onCurrencyChange: (String) -> Unit
) {
    Column {
        Text(
            text = "PREFERENCIAS",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = GrayishGreenText,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, AppOutlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Fila superior: Icono + Título de Moneda
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ActiveNavPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Moneda",
                            tint = ForestGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Moneda",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DarkGreenText
                        )
                        Text(
                            text = "Para presupuestos y precios",
                            style = MaterialTheme.typography.bodySmall,
                            color = GrayishGreenText,
                            fontSize = 13.sp
                        )
                    }
                }

Spacer(modifier = Modifier.height(14.dp))

                // Selector Desplegable de Moneda
                Box {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppSurfaceVariant)
                            .clickable { onDropdownExpandedChange(!isDropdownExpanded) }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedCurrency,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = DarkGreenText
                            )

                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Desplegar opciones",
                                tint = DarkGreenText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { onDropdownExpandedChange(false) },
                        modifier = Modifier
                            .background(Color.White)
                            .border(1.dp, AppOutlineVariant, RoundedCornerShape(12.dp))
                    ) {
                        currencyOptions.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (option == selectedCurrency) FontWeight.Bold else FontWeight.Normal,
                                        color = if (option == selectedCurrency) ForestGreen else DarkGreenText
                                    )
                                },
                                onClick = {
                                    onCurrencyChange(option)
                                    onDropdownExpandedChange(false)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FamilySyncSection(
    familyName: String,
    connectedMembersCount: Int,
    onFamilySyncClick: () -> Unit
) {
    Column {
        Text(
            text = "SINCRONIZACIÓN FAMILIAR",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = GrayishGreenText,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            onClick = onFamilySyncClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ActiveNavPill),
            border = BorderStroke(1.dp, Color(0xFFB4D196))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Familia",
                        tint = ForestGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = familyName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = DarkGreenText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$connectedMembersCount miembros conectados",
                        style = MaterialTheme.typography.bodySmall,
                        color = GrayishGreenText,
                        fontSize = 13.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = ForestGreen
                ) {
                    Text(
                        text = "Conectado",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

private fun calculateInitials(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isBlank()) return "AM"
    val parts = trimmed.split("\\s+".toRegex()).filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        parts[0].length >= 2 -> parts[0].take(2).uppercase()
        else -> parts[0].uppercase()
    }
}

// ─────────────────────────────────────────────
// Previsualización de Jetpack Compose
// ─────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SettingsScreenPreview() {
    PresucompraTheme {
        SettingsScreen()
    }
}
