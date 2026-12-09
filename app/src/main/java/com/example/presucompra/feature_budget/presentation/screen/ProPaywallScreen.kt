package com.example.presucompra.feature_budget.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presucompra.ui.theme.*

@Composable
fun ProPaywallScreen(
    onDismiss: () -> Unit = {},
    onStartFreeTrial: (selectedPlan: String) -> Unit = {},
    onRestorePurchases: () -> Unit = {}
) {
    var selectedPlan by remember { mutableStateOf("Anual") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // 2. Cabecera Envolvente Superior (Edge-to-Edge)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    ForestGreen,
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
        ) {
            // Círculos decorativos muy sutiles en el fondo
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .offset(x = (-40).dp, y = (-40).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.04f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                // Botón cerrar (arriba a la derecha)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Píldora dorada
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AmberGold
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = DarkGreenText,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "PRESUCOMPRA PRO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = DarkGreenText,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Título y Subtítulo
                Text(
                    text = "Tu hogar sincronizado\ny sin límites",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Respalda tus presupuestos en la nube y comparte listas en tiempo real con toda tu familia.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. Tarjeta de Beneficios Exclusivos (3 ítems, omitiendo "Liquidación automática de gastos")
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, AppOutlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                BenefitItem(
                    icon = Icons.Default.Star,
                    title = "Respaldo automático en la nube",
                    description = "Tus listas y presupuestos seguros aunque cambies de teléfono."
                )

                HorizontalDivider(
                    color = Color(0xFFF0ECE1),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                BenefitItem(
                    icon = Icons.Default.Info,
                    title = "Familia sin límites",
                    description = "Invita hasta 8 miembros, crea múltiples hogares y fija topes de gasto."
                )

                HorizontalDivider(
                    color = Color(0xFFF0ECE1),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                BenefitItem(
                    icon = Icons.Default.ShoppingCart,
                    title = "Escaneo de facturas con IA",
                    description = "Toma una foto al ticket para registrar precios automáticamente."
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Selector de Planes ("Elige tu plan")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Elige tu plan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = DarkGreenText
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tarjeta Mensual
                Card(
                    onClick = { selectedPlan = "Mensual" },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedPlan == "Mensual") Color(0xFFFAF0DC) else Color.White
                    ),
                    border = if (selectedPlan == "Mensual") {
                        BorderStroke(2.dp, ForestGreen)
                    } else {
                        BorderStroke(1.dp, AppOutlineVariant)
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Mensual",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = DarkGreenText
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "$2.99",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 26.sp,
                                color = DarkGreenText
                            )
                            Text(
                                text = "/ mes",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 13.sp,
                                color = GrayishGreenText,
                                modifier = Modifier.padding(bottom = 3.dp, start = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Cancela cuando quieras",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 12.sp,
                            color = GrayishGreenText
                        )
                    }
                }

                // Tarjeta Anual (con pill "AHORRA 30%")
                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    Card(
                        onClick = { selectedPlan = "Anual" },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedPlan == "Anual") Color(0xFFFAF0DC) else Color.White
                        ),
                        border = if (selectedPlan == "Anual") {
                            BorderStroke(2.dp, ForestGreen)
                        } else {
                            BorderStroke(1.dp, AppOutlineVariant)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Anual",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = DarkGreenText
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = "$24.99",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp,
                                    color = DarkGreenText
                                )
                                Text(
                                    text = "/ año",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 13.sp,
                                    color = GrayishGreenText,
                                    modifier = Modifier.padding(bottom = 3.dp, start = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Equivale a $2.08/mes",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 13.sp,
                                color = GrayishGreenText
                            )
                        }
                    }

                    // Píldora "AHORRA 30%" flotante superior
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AmberGold,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-2).dp)
                    ) {
                        Text(
                            text = "AHORRA 30%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            color = DarkGreenText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 5. Botón de Acción y Pie Legal
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { onStartFreeTrial(selectedPlan) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberGold,
                    contentColor = DarkGreenText
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = DarkGreenText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Probar 7 días gratis",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DarkGreenText
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (selectedPlan == "Anual") {
                    "Después $24.99/año · Cancela en cualquier momento desde Google Play"
                } else {
                    "Después $2.99/mes · Cancela en cualquier momento desde Google Play"
                },
                style = MaterialTheme.typography.bodySmall,
                fontSize = 12.sp,
                color = GrayishGreenText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onRestorePurchases
            ) {
                Text(
                    text = "Restaurar compras",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = DarkGreenText,
                    textDecoration = TextDecoration.Underline
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun BenefitItem(
    icon: ImageVector,
    title: String,
    description: String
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
                imageVector = icon,
                contentDescription = null,
                tint = ForestGreen,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = DarkGreenText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 13.sp,
                color = GrayishGreenText,
                lineHeight = 18.sp
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProPaywallScreenPreview() {
    PresucompraTheme {
        ProPaywallScreen()
    }
}
