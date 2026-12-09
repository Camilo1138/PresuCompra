package com.example.presucompra.feature_shopping.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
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
import com.example.presucompra.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PurchaseSummaryScreen(
    totalSpent: Double,
    budgetLimit: Double,
    onSaveListForLater: () -> Unit,
    onBackToHome: () -> Unit
) {
    // Cálculos automáticos dentro del Composable
    val isWithinBudget = totalSpent <= budgetLimit
    val savedAmount = (budgetLimit - totalSpent).coerceAtLeast(0.0)
    val savedPercentage = if (budgetLimit > 0.0 && isWithinBudget) {
        ((savedAmount / budgetLimit) * 100).roundToInt()
    } else 0

    val formattedTotalSpent = String.format(Locale.US, "$%.2f", totalSpent)
    val formattedSavedAmount = String.format(Locale.US, "$%.2f", savedAmount)
    val formattedBudgetLimit = String.format(Locale.US, "$%.2f", budgetLimit)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 2. Ilustración Superior de Éxito
        TopSuccessIllustration(isWithinBudget = isWithinBudget)

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Textos de Cabecera (Centrados)
        Text(
            text = "COMPRA FINALIZADA",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = ForestGreen,
            fontSize = 12.sp,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isWithinBudget) {
                "¡Excelente trabajo!\nRespetaste tu\npresupuesto."
            } else {
                "Compra registrada.\nSuperaste tu presupuesto."
            },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            textAlign = TextAlign.Center,
            color = DarkGreenText
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isWithinBudget) {
                "Cada pequeña decisión suma para alcanzar tus metas."
            } else {
                "Revisa tus compras para la próxima vez y ajusta tu límite."
            },
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = GrayishGreenText,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // 4. Tarjetas de Métricas (Fila de 2 columnas)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tarjeta Izquierda: Total gastado
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, AppOutlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Total gastado",
                        style = MaterialTheme.typography.bodySmall,
                        color = GrayishGreenText,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formattedTotalSpent,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkGreenText,
                        fontSize = 24.sp
                    )
                }
            }

            // Tarjeta Derecha: Dinero ahorrado
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, AppOutlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Dinero ahorrado",
                        style = MaterialTheme.typography.bodySmall,
                        color = GrayishGreenText,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formattedSavedAmount,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkGreenText,
                        fontSize = 24.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 5. Banner Destacado de Porcentaje de Ahorro
        SavingsHighlightBanner(
            isWithinBudget = isWithinBudget,
            savedPercentage = savedPercentage,
            budgetLimitFormatted = formattedBudgetLimit,
            overBudgetAmountFormatted = String.format(Locale.US, "$%.2f", totalSpent - budgetLimit)
        )

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(24.dp))

        // 6. Botones de Acción Inferiores
        // Botón Secundario (Arriba)
        OutlinedButton(
            onClick = onSaveListForLater,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, ForestGreen),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = ForestGreen
            )
        ) {
            Text(
                text = "Guardar esta lista para la próxima vez",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = ForestGreen
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Botón Primario (Abajo)
        Button(
            onClick = onBackToHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberGold,
                contentColor = DarkGreenText
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
        ) {
            Text(
                text = "Volver al inicio",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = DarkGreenText
            )
        }
    }
}

// ─────────────────────────────────────────────
// Componentes Visuales
// ─────────────────────────────────────────────

@Composable
private fun TopSuccessIllustration(isWithinBudget: Boolean) {
    Box(
        modifier = Modifier.size(116.dp),
        contentAlignment = Alignment.Center
    ) {
        // Círculo exterior sólido (116.dp)
        Box(
            modifier = Modifier
                .size(116.dp)
                .clip(CircleShape)
                .background(if (isWithinBudget) Color(0xFFD5E6BC) else Color(0xFFFEE2E2))
        )

        // Círculo interior (74.dp) con sombra suave
        Surface(
            shape = CircleShape,
            color = if (isWithinBudget) ForestGreen else Red600,
            shadowElevation = 8.dp,
            modifier = Modifier.size(74.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = if (isWithinBudget) Icons.Default.Check else Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

@Composable
private fun SavingsHighlightBanner(
    isWithinBudget: Boolean,
    savedPercentage: Int,
    budgetLimitFormatted: String,
    overBudgetAmountFormatted: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isWithinBudget) SageGreenPastel else Color(0xFFFEE2E2)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isWithinBudget) Icons.Default.Star else Icons.Default.Warning,
                contentDescription = null,
                tint = if (isWithinBudget) ForestGreen else Red600,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                if (isWithinBudget) {
                    Text(
                        text = "Ahorraste un $savedPercentage%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "comparado con tu límite de $budgetLimitFormatted",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF2C4236),
                        fontSize = 13.sp
                    )
                } else {
                    Text(
                        text = "Excediste tu límite por $overBudgetAmountFormatted",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Red900,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Intenta ajustar tus compras en la próxima sesión.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Red900.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Previsualizaciones de Jetpack Compose
// ─────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PurchaseSummaryScreenWithinBudgetPreview() {
    PresucompraTheme {
        PurchaseSummaryScreen(
            totalSpent = 24.43,
            budgetLimit = 75.00,
            onSaveListForLater = {},
            onBackToHome = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PurchaseSummaryScreenOverBudgetPreview() {
    PresucompraTheme {
        PurchaseSummaryScreen(
            totalSpent = 92.50,
            budgetLimit = 80.00,
            onSaveListForLater = {},
            onBackToHome = {}
        )
    }
}
