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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presucompra.ui.components.AppBottomNavigation
import com.example.presucompra.ui.components.BottomTab
import com.example.presucompra.ui.theme.*
import java.util.Locale

data class ActivityItemModel(
    val id: Int,
    val initials: String,
    val avatarBgColor: Color,
    val avatarTextColor: Color,
    val actionText: String,
    val timeText: String
)

data class MemberExpense(
    val id: Int,
    val initials: String,
    val name: String,
    val purchaseCount: Int,
    val amountSpent: Double,
    val progress: Float,
    val avatarBgColor: Color,
    val avatarTextColor: Color
)

@Composable
fun FamilyScreen(
    userName: String = "Usuario",
    familyName: String = "Mi Hogar",
    avatarColorHex: String = "#D2E5B8",
    activityList: List<ActivityItemModel> = emptyList(),
    memberExpenses: List<MemberExpense> = emptyList(),
    onInviteFamilyClick: () -> Unit = {},
    onOpenSharedListClick: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToActiveList: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    val userAvatarColor = try {
        Color(android.graphics.Color.parseColor(avatarColorHex))
    } catch (e: Exception) {
        SageGreenPastel
    }
    val initials = calculateInitials(userName)

    val displayExpenses = if (memberExpenses.isNotEmpty()) {
        memberExpenses
    } else {
        listOf(
            MemberExpense(
                id = 1,
                initials = initials,
                name = "Tú ($userName)",
                purchaseCount = 0,
                amountSpent = 0.0,
                progress = 0.0f,
                avatarBgColor = userAvatarColor,
                avatarTextColor = ForestGreen
            )
        )
    }

    Scaffold(
        containerColor = AppBackground,
        bottomBar = {
            AppBottomNavigation(
                currentTab = BottomTab.Family,
                onTabSelected = { tab ->
                    when (tab) {
                        BottomTab.Home -> onNavigateToHome()
                        BottomTab.ActiveList -> onNavigateToActiveList()
                        BottomTab.Family -> { /* Ya está en Familia */ }
                        BottomTab.Settings -> onNavigateToSettings()
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Cabecera de la Pantalla (con nombre de la familia dinámico)
            HeaderSection(familyName = familyName)

            // Tarjeta Principal (Comprando juntos)
            MainFamilyCard(
                initials = initials,
                userAvatarColor = userAvatarColor,
                onInviteFamilyClick = onInviteFamilyClick
            )

            // SECCIÓN: Gasto por Familiar
            MemberExpenseSection(expenses = displayExpenses)

            // Sección de Actividad Reciente
            RecentActivitySection(activityList = activityList)

            // Tarjeta Inferior Flotante (Acceso directo a lista)
            SharedListShortcutCard(onClick = onOpenSharedListClick)
        }
    }
}

// ─────────────────────────────────────────────
// Cabecera de la Pantalla
// ─────────────────────────────────────────────

@Composable
private fun HeaderSection(familyName: String) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "HOGAR COMPARTIDO",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = ForestGreen,
            letterSpacing = 1.2.sp
        )

        Text(
            text = familyName.ifBlank { "Mi Hogar" },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = DarkGreenText
        )

        Spacer(modifier = Modifier.height(2.dp))

        Surface(
            shape = RoundedCornerShape(50),
            color = ActiveNavPill
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(ForestGreen)
                )

                Text(
                    text = "Sincronizando con la familia",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// Tarjeta Principal (Comprando juntos)
// ─────────────────────────────────────────────

@Composable
private fun MainFamilyCard(
    initials: String,
    userAvatarColor: Color,
    onInviteFamilyClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, AppOutlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Fila de avatares reales
            OverlappingAvatarsRow(
                initials = initials,
                userAvatarColor = userAvatarColor
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Comprando juntos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreenText
                )

                Text(
                    text = "Todos ven los cambios al instante, para que la lista siempre esté actualizada.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrayishGreenText,
                    lineHeight = 20.sp
                )
            }

            Button(
                onClick = onInviteFamilyClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = "Invitar a un familiar",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun OverlappingAvatarsRow(
    initials: String,
    userAvatarColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            // Avatar del usuario actual
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(userAvatarColor)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
            }

            // Círculo gris con ícono de "+" para invitar
            Box(
                modifier = Modifier
                    .padding(start = 28.dp)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(AppSurfaceVariant)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar familiar",
                    tint = GrayishGreenText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// SECCIÓN: Gasto por Familiar
// ─────────────────────────────────────────────

@Composable
private fun MemberExpenseSection(expenses: List<MemberExpense>) {
    val totalAmount = expenses.sumOf { it.amountSpent }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Gasto por familiar",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )

            Text(
                text = String.format(Locale.US, "Total: $%.2f", totalAmount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = ForestGreen
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, AppOutlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                expenses.forEachIndexed { index, member ->
                    MemberExpenseRow(member = member)

                    if (index < expenses.size - 1) {
                        HorizontalDivider(
                            color = AppOutlineVariant.copy(alpha = 0.6f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberExpenseRow(member: MemberExpense) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(member.avatarBgColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = member.initials,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = member.avatarTextColor
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = member.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = DarkGreenText
            )

            Text(
                text = "${member.purchaseCount} compras realizadas",
                style = MaterialTheme.typography.bodySmall,
                color = GrayishGreenText
            )

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = { member.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = ForestGreen,
                trackColor = AppSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = String.format(Locale.US, "$%.2f", member.amountSpent),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = DarkGreenText
        )
    }
}

// ─────────────────────────────────────────────
// Sección de Actividad Reciente
// ─────────────────────────────────────────────

@Composable
private fun RecentActivitySection(activityList: List<ActivityItemModel>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Actividad reciente",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = ActiveNavPill
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(ForestGreen)
                    )
                    Text(
                        text = "En vivo",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }
            }
        }

        if (activityList.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, AppOutlineVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sin actividad reciente. Invita a tu familia para comprar juntos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrayishGreenText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                activityList.forEach { item ->
                    ActivityItemCard(item = item)
                }
            }
        }
    }
}

@Composable
private fun ActivityItemCard(item: ActivityItemModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, AppOutlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(item.avatarBgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.initials,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = item.avatarTextColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.actionText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreenText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.timeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = GrayishGreenText
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// Tarjeta Inferior Flotante (Acceso directo a lista)
// ─────────────────────────────────────────────

@Composable
private fun SharedListShortcutCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ForestGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LISTA COMPARTIDA",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = AmberGold,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Esenciales semanales",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "5 artículos • 1 completado",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir lista",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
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
fun FamilyScreenPreview() {
    PresucompraTheme {
        FamilyScreen()
    }
}
