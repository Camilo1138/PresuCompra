package com.example.presucompra.feature_budget.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.presucompra.feature_budget.presentation.model.DashboardUiState
import com.example.presucompra.feature_budget.presentation.model.SavedListUiModel
import com.example.presucompra.feature_budget.presentation.viewmodel.DashboardViewModel
import com.example.presucompra.ui.components.AppBottomNavigation
import com.example.presucompra.ui.components.BottomTab
import com.example.presucompra.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onStartNewShoppingClick: () -> Unit = {},
    onViewAllListsClick: () -> Unit = {},
    onListClick: (String) -> Unit = {},
    onNavigateToActiveList: () -> Unit = {},
    onNavigateToFamily: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    DashboardContent(
        uiState = uiState,
        onStartNewShoppingClick = onStartNewShoppingClick,
        onViewAllListsClick = onViewAllListsClick,
        onListClick = onListClick,
        onNavigateToActiveList = onNavigateToActiveList,
        onNavigateToFamily = onNavigateToFamily,
        onNavigateToSettings = onNavigateToSettings
    )
}

@Composable
fun DashboardContent(
    uiState: DashboardUiState,
    onStartNewShoppingClick: () -> Unit = {},
    onViewAllListsClick: () -> Unit = {},
    onListClick: (String) -> Unit = {},
    onNavigateToActiveList: () -> Unit = {},
    onNavigateToFamily: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    Scaffold(
        containerColor = AppBackground,
        bottomBar = {
            AppBottomNavigation(
                currentTab = BottomTab.Home,
                onTabSelected = { tab ->
                    when (tab) {
                        BottomTab.Home -> { /* Ya está en inicio */ }
                        BottomTab.ActiveList -> onNavigateToActiveList()
                        BottomTab.Family -> onNavigateToFamily()
                        BottomTab.Settings -> onNavigateToSettings()
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // Bloque Superior Envolvente (Verde Bosque Profundo - Edge-to-Edge)
            TopHeaderSection(
                uiState = uiState,
                onAvatarClick = onNavigateToSettings
            )

            // Contenido en Scroll
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Banner CTA Principal (Dorado Ámbar)
                MainCtaCard(onClick = onStartNewShoppingClick)

                // Sección: Listas Guardadas (Estado vacío real o cuadrícula)
                SavedListsGridSection(
                    savedLists = uiState.savedLists,
                    onViewAllClick = onViewAllListsClick,
                    onListClick = onListClick
                )

                // Tarjeta Inferior "Consejo Inteligente"
                SmartTipCard()
            }
        }
    }
}

// ─────────────────────────────────────────────
// Componentes de la Pantalla
// ─────────────────────────────────────────────

@Composable
private fun TopHeaderSection(
    uiState: DashboardUiState,
    onAvatarClick: () -> Unit = {}
) {
    val avatarBgColor = try {
        Color(android.graphics.Color.parseColor(uiState.avatarColorHex))
    } catch (e: Exception) {
        SageGreenPastel
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ForestGreen,
        shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 32.dp, bottomEnd = 32.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Formas circulares decorativas muy sutiles en el fondo
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .offset(x = (-40).dp, y = (-40).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.04f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                // Saludo dinámico y Avatar Clickeable
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "¡Hola, ${uiState.welcomeFirstName}!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = AmberGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Compremos de forma inteligente",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(avatarBgColor)
                            .clickable { onAvatarClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.userNameInitials,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkGreenText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Tarjeta Interna de Presupuesto (Translúcida Nítida)
                BudgetTranslucentCard(uiState = uiState)
            }
        }
    }
}

@Composable
private fun BudgetTranslucentCard(uiState: DashboardUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Fila superior
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PRESUPUESTO DE ${uiState.currentMonthFormatted}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = AmberGold
                ) {
                    Text(
                        text = uiState.period,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Centro: Saldo Restante y Gasto Diario Sugerido
            Text(
                text = "Saldo restante",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = uiState.remainingBalance,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (uiState.isOverBudget) Red400 else Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = uiState.dailyBudgetSuggestion,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = AmberGold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Barra de progreso sólida (verde bosque sobre pista suave)
            SingleSolidProgressBar(progress = uiState.spentProgress)

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            Spacer(modifier = Modifier.height(14.dp))

            // Fila inferior: Presupuesto total y Cantidad gastada
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Presupuesto total",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = uiState.totalBudget,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Cantidad gastada",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = uiState.totalSpent,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SingleSolidProgressBar(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFFE6E1D6))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .clip(RoundedCornerShape(4.dp))
                .background(ForestGreen)
        )
    }
}

@Composable
private fun MainCtaCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AmberGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DarkGreenText),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Iniciar nueva compra",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreenText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Crea tu lista y respeta el presupuesto",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkGreenText.copy(alpha = 0.85f)
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = DarkGreenText,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun SavedListsGridSection(
    savedLists: List<SavedListUiModel>,
    onViewAllClick: () -> Unit,
    onListClick: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ACCESO RÁPIDO",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = GrayishGreenText,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Listas guardadas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
            }

            if (savedLists.isNotEmpty()) {
                TextButton(
                    onClick = onViewAllClick,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Ver todas",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }
            }
        }

        if (savedLists.isEmpty()) {
            // Estado vacío real (sin datos hardcodeados)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, AppOutlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "No hay listas guardadas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Crea tu primera lista para empezar a organizar tus compras",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrayishGreenText,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            // Renderiza listas guardadas reales desde Room
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                savedLists.take(2).forEachIndexed { index, listModel ->
                    val isEven = index % 2 == 0
                    SavedGridCard(
                        title = listModel.title,
                        subtitle = listModel.subtitle,
                        headerColor = if (isEven) SageGreenPastel else PeachPastel,
                        onClick = { onListClick(listModel.title) },
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isEven) {
                            CustomShoppingBasketIcon(
                                tint = ForestGreen,
                                modifier = Modifier.size(32.dp)
                            )
                        } else {
                            CustomReceiptClipboardIcon(
                                tint = Color(0xFF6B3A19),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedGridCard(
    title: String,
    subtitle: String,
    headerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, AppOutlineVariant)
    ) {
        Column {
            // Mitad superior pastel con icono centrado
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(headerColor),
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }

            // Mitad inferior blanca con título, subtítulo y flecha
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = GrayishGreenText
                )
            }
        }
    }
}

@Composable
private fun CustomShoppingBasketIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val handleStrokeWidth = w * 0.11f

        drawLine(
            color = tint,
            start = Offset(w * 0.38f, h * 0.38f),
            end = Offset(w * 0.28f, h * 0.16f),
            strokeWidth = handleStrokeWidth,
            cap = StrokeCap.Round
        )

        drawLine(
            color = tint,
            start = Offset(w * 0.62f, h * 0.38f),
            end = Offset(w * 0.72f, h * 0.16f),
            strokeWidth = handleStrokeWidth,
            cap = StrokeCap.Round
        )

        drawLine(
            color = tint,
            start = Offset(w * 0.12f, h * 0.38f),
            end = Offset(w * 0.88f, h * 0.38f),
            strokeWidth = w * 0.12f,
            cap = StrokeCap.Round
        )

        val basketPath = Path().apply {
            moveTo(w * 0.20f, h * 0.44f)
            lineTo(w * 0.80f, h * 0.44f)
            lineTo(w * 0.74f, h * 0.82f)
            lineTo(w * 0.26f, h * 0.82f)
            close()
        }
        drawPath(
            path = basketPath,
            color = tint,
            style = Stroke(width = w * 0.10f, pathEffect = PathEffect.cornerPathEffect(w * 0.08f))
        )

        val slotWidth = w * 0.09f
        val slotHeight = h * 0.22f
        val slotY = h * 0.52f
        val slotRadius = CornerRadius(slotWidth / 2, slotWidth / 2)

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.36f - slotWidth / 2, slotY),
            size = Size(slotWidth, slotHeight),
            cornerRadius = slotRadius
        )

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.50f - slotWidth / 2, slotY),
            size = Size(slotWidth, slotHeight),
            cornerRadius = slotRadius
        )

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.64f - slotWidth / 2, slotY),
            size = Size(slotWidth, slotHeight),
            cornerRadius = slotRadius
        )
    }
}

@Composable
private fun CustomReceiptClipboardIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val strokeWidth = w * 0.12f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.12f),
            size = Size(w * 0.60f, h * 0.76f),
            cornerRadius = CornerRadius(w * 0.12f, h * 0.12f),
            style = Stroke(width = strokeWidth)
        )

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.35f, h * 0.22f),
            size = Size(w * 0.30f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f, h * 0.04f)
        )

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.10f, h * 0.34f),
            size = Size(w * 0.80f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f, h * 0.04f)
        )

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.30f, h * 0.50f),
            size = Size(w * 0.40f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f, h * 0.04f)
        )

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.30f, h * 0.64f),
            size = Size(w * 0.28f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f, h * 0.04f)
        )
    }
}

@Composable
private fun SmartTipCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurfaceVariant),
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
                    .clip(CircleShape)
                    .background(PeachPastel),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Consejo",
                    tint = ForestGreen,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "Comprar con la lista hecha reduce el gasto impulsivo en un 23%.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = ForestGreen,
                lineHeight = 20.sp
            )
        }
    }
}

// ─────────────────────────────────────────────
// Previsualización de Jetpack Compose
// ─────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardScreenPreview() {
    PresucompraTheme {
        DashboardContent(
            uiState = DashboardUiState(
                userNameInitials = "AM",
                welcomeFirstName = "Ana",
                avatarColorHex = "#D2E5B8",
                currentMonthFormatted = "NOVIEMBRE",
                period = "Semanal",
                remainingBalance = "$184.50",
                totalBudget = "$500.00",
                totalSpent = "$315.50",
                spentProgress = 0.63f,
                savedLists = listOf(
                    SavedListUiModel(
                        id = "1",
                        title = "Esenciales semanales",
                        itemsCountText = "12 artículos",
                        lastUpdatedText = "Actualizada hoy"
                    ),
                    SavedListUiModel(
                        id = "2",
                        title = "Despensa mensual",
                        itemsCountText = "18 artículos",
                        lastUpdatedText = "Usada 3 veces"
                    )
                )
            )
        )
    }
}
