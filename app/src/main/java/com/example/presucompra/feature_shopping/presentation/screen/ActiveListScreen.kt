package com.example.presucompra.feature_shopping.presentation.screen

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.presucompra.feature_shopping.domain.model.ShoppingItem
import com.example.presucompra.feature_shopping.presentation.model.ActiveListUiState
import com.example.presucompra.feature_shopping.presentation.model.BudgetStatus
import com.example.presucompra.feature_shopping.presentation.viewmodel.ActiveListViewModel
import com.example.presucompra.ui.components.AppBottomNavigation
import com.example.presucompra.ui.components.BottomTab
import com.example.presucompra.ui.theme.*
import java.util.Locale

@Composable
fun ActiveListScreen(
    listTitle: String = "Compra semanal",
    viewModel: ActiveListViewModel = hiltViewModel(),
    onFinishShoppingClick: (totalSpent: Double, budgetLimit: Double) -> Unit = { _, _ -> },
    onCreateFirstListClick: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToFamily: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    ActiveListContent(
        uiState = uiState,
        listTitle = if (uiState.listTitle.isNotBlank()) uiState.listTitle else listTitle,
        onQuantityChange = { itemId, newQty ->
            val item = uiState.items.firstOrNull { it.id == itemId }
            viewModel.updateQuantity(itemId, item?.stringId ?: "", newQty)
        },
        onPriceChange = { itemId, newPrice ->
            val item = uiState.items.firstOrNull { it.id == itemId }
            viewModel.updatePrice(itemId, item?.stringId ?: "", newPrice)
        },
        onItemToggle = { itemId ->
            val item = uiState.items.firstOrNull { it.id == itemId }
            viewModel.toggleItemCheck(itemId, item?.stringId ?: "")
        },
        onFinishShoppingClick = {
            viewModel.finishPurchase { totalSpent, budgetLimit ->
                onFinishShoppingClick(totalSpent, budgetLimit)
            }
        },
        onCreateFirstListClick = onCreateFirstListClick,
        onNavigateToHome = onNavigateToHome,
        onNavigateToFamily = onNavigateToFamily,
        onNavigateToSettings = onNavigateToSettings
    )
}

@Composable
fun ActiveListContent(
    uiState: ActiveListUiState,
    listTitle: String = "Compra semanal",
    onQuantityChange: (itemId: Int, newQuantity: Int) -> Unit = { _, _ -> },
    onPriceChange: (itemId: Int, newPrice: Double) -> Unit = { _, _ -> },
    onItemToggle: (itemId: Int) -> Unit = {},
    onFinishShoppingClick: () -> Unit = {},
    onCreateFirstListClick: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToFamily: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    val essentialItems = remember(uiState.items) { uiState.items.filter { it.isEssential } }
    val optionalItems = remember(uiState.items) { uiState.items.filter { !it.isEssential } }

    Scaffold(
        containerColor = AppBackground,
        bottomBar = {
            Column {
                if (uiState.items.isNotEmpty()) {
                    ActiveListBottomBar(
                        totalSpent = uiState.totalSpent,
                        isOverBudget = uiState.isOverBudget,
                        onFinishShoppingClick = onFinishShoppingClick
                    )
                }
                AppBottomNavigation(
                    currentTab = BottomTab.ActiveList,
                    onTabSelected = { tab ->
                        when (tab) {
                            BottomTab.Home -> onNavigateToHome()
                            BottomTab.ActiveList -> { /* Ya está en Mi lista */ }
                            BottomTab.Family -> onNavigateToFamily()
                            BottomTab.Settings -> onNavigateToSettings()
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // A. Encabezado Fijo (Bloque Verde Bosque Envolvente - Edge-to-Edge)
            ActiveListHeader(uiState = uiState, listTitle = listTitle)

            if (uiState.items.isEmpty()) {
                // Estado vacío cuando no existen listas creadas aún
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Aún no tienes listas creadas",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreenText,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Crea tu primera lista fijando un límite y priorizando los productos esenciales.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GrayishGreenText,
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = onCreateFirstListClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = DarkGreenText
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Text(
                                text = "Crear mi primera lista",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            } else {
                // B. Lista de Productos (LazyColumn)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Banner de Alerta Amarilla (Cerca del Límite >= 80%)
                    item {
                        AnimatedVisibility(
                            visible = uiState.budgetStatus == BudgetStatus.WARNING,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            WarningBudgetAlertBanner(
                                remainingBalance = uiState.remainingBalance,
                                budgetLimit = uiState.budgetLimit,
                                totalSpent = uiState.totalSpent,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }

                    // Banner de Alerta Roja Animado (Presupuesto Excedido > 100%)
                    item {
                        AnimatedVisibility(
                            visible = uiState.budgetStatus == BudgetStatus.EXCEEDED,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            ExceededBudgetAlertBanner(
                                overBudgetAmount = uiState.overBudgetAmount,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }

                    // Sección: Productos Necesarios
                    if (essentialItems.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Productos Necesarios",
                                count = essentialItems.size,
                                color = ForestGreen
                            )
                        }

                        items(essentialItems, key = { it.id }) { item ->
                            ShoppingItemCard(
                                item = item,
                                onQuantityChange = { newQty -> onQuantityChange(item.id, newQty) },
                                onPriceChange = { newPrice -> onPriceChange(item.id, newPrice) },
                                onItemToggle = { onItemToggle(item.id) }
                            )
                        }
                    }

                    // Sección: Productos Opcionales
                    if (optionalItems.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            SectionHeader(
                                title = "Productos Opcionales",
                                count = optionalItems.size,
                                color = DarkGreenText
                            )
                        }

                        items(optionalItems, key = { it.id }) { item ->
                            ShoppingItemCard(
                                item = item,
                                onQuantityChange = { newQty -> onQuantityChange(item.id, newQty) },
                                onPriceChange = { newPrice -> onPriceChange(item.id, newPrice) },
                                onItemToggle = { onItemToggle(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Banner de Alerta Amarilla (Warning - Cerca del Límite)
// ─────────────────────────────────────────────

@Composable
fun WarningBudgetAlertBanner(
    remainingBalance: Double,
    budgetLimit: Double,
    totalSpent: Double,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
        border = BorderStroke(1.dp, AmberGold)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AmberGold.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Advertencia de presupuesto",
                    tint = DarkGreenText,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "¡Atención! Te estás acercando a tu límite",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreenText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Llevas gastado ${formatCurrency(totalSpent)} de ${formatCurrency(budgetLimit)}. Te quedan ${formatCurrency(remainingBalance)}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkGreenText.copy(alpha = 0.85f),
                    lineHeight = 18.sp
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// Banner de Alerta Roja (Exceeded - Presupuesto Superado)
// ─────────────────────────────────────────────

@Composable
fun ExceededBudgetAlertBanner(
    overBudgetAmount: Double,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
        border = BorderStroke(1.dp, Red400)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Red400.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Alerta de presupuesto",
                    tint = Red600,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "¡Has superado tu presupuesto! Estás ${formatCurrency(overBudgetAmount)} por encima del límite. Revisa tus artículos opcionales.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = DarkGreenText,
                lineHeight = 20.sp
            )
        }
    }
}

// ─────────────────────────────────────────────
// Encabezado Fijo (Verde Bosque Envolvente Edge-to-Edge)
// ─────────────────────────────────────────────

@Composable
private fun ActiveListHeader(uiState: ActiveListUiState, listTitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ForestGreen,
        shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 32.dp, bottomEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Text(
                text = "COMPRA ACTIVA",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = AmberGold,
                letterSpacing = 1.2.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = listTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Saldo restante dinámico según BudgetStatus (SAFE / WARNING / EXCEEDED)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val labelTitle = when (uiState.budgetStatus) {
                    BudgetStatus.EXCEEDED -> "Estado"
                    BudgetStatus.WARNING -> "¡Cerca del límite!"
                    BudgetStatus.SAFE -> "Saldo restante"
                }

                val amountText = if (uiState.budgetStatus == BudgetStatus.EXCEEDED) {
                    "EXCEDIDO -${formatCurrency(uiState.overBudgetAmount)}"
                } else {
                    formatCurrency(uiState.remainingBalance)
                }

                val amountColor = when (uiState.budgetStatus) {
                    BudgetStatus.EXCEEDED -> Red400
                    BudgetStatus.WARNING -> AmberGold
                    BudgetStatus.SAFE -> AmberGold
                }

                Text(
                    text = labelTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )

                Text(
                    text = amountText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = amountColor
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Barra de progreso dinámica
            val progressColor = when (uiState.budgetStatus) {
                BudgetStatus.EXCEEDED -> Red400
                BudgetStatus.WARNING -> AmberGold
                BudgetStatus.SAFE -> LimeGreenProgress
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color.White.copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(uiState.progress)
                        .clip(RoundedCornerShape(5.dp))
                        .background(progressColor)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Gastado: ${formatCurrency(uiState.totalSpent)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )

                Text(
                    text = "Límite: ${formatCurrency(uiState.budgetLimit)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// Encabezado de Sección
// ─────────────────────────────────────────────

@Composable
fun SectionHeader(
    title: String,
    count: Int,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Text(
            text = "$title ($count)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
    }
}

// ─────────────────────────────────────────────
// Tarjeta de Producto Reutilizable (con Insignia de Colaborador)
// ─────────────────────────────────────────────

@Composable
fun ShoppingItemCard(
    item: ShoppingItem,
    onQuantityChange: (Int) -> Unit,
    onPriceChange: (Double) -> Unit,
    onItemToggle: () -> Unit,
    modifier: Modifier = Modifier,
    contributorInfo: Pair<String, String>? = null
) {
    val focusManager = LocalFocusManager.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, AppOutlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1.1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = item.isChecked,
                    onCheckedChange = { onItemToggle() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = ForestGreen,
                        uncheckedColor = GrayishGreenText
                    ),
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.width(4.dp))

                Column {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (item.isChecked) GrayishGreenText else DarkGreenText,
                        textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.isEssential) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SageGreenPastel
                            ) {
                                Text(
                                    text = "ESENCIAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ForestGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PeachPastel
                            ) {
                                Text(
                                    text = "OPCIONAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkGreenText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (contributorInfo != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(PeachPastel),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = contributorInfo.first,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp,
                                    color = DarkGreenText
                                )
                            }
                            Text(
                                text = contributorInfo.second,
                                style = MaterialTheme.typography.bodySmall,
                                color = GrayishGreenText,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .background(AppSurfaceVariant, RoundedCornerShape(12.dp))
                        .padding(horizontal = 2.dp)
                ) {
                    IconButton(
                        onClick = { onQuantityChange(item.quantity - 1) },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Text(
                            text = "−",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (item.quantity > 1) DarkGreenText else GrayishGreenText
                        )
                    }

                    Text(
                        text = "${item.quantity}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )

                    IconButton(
                        onClick = { onQuantityChange(item.quantity + 1) },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Aumentar cantidad",
                            tint = DarkGreenText
                        )
                    }
                }

                var priceText by remember(item.price) {
                    mutableStateOf(String.format(Locale.US, "%.2f", item.price))
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { newValue ->
                        priceText = newValue
                        val parsedPrice = newValue.toDoubleOrNull()
                        if (parsedPrice != null && parsedPrice >= 0) {
                            onPriceChange(parsedPrice)
                        }
                    },
                    prefix = {
                        Text(
                            text = "$",
                            fontWeight = FontWeight.Bold,
                            color = GrayishGreenText
                        )
                    },
                    modifier = Modifier
                        .width(115.dp)
                        .height(52.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = DarkGreenText,
                        unfocusedTextColor = DarkGreenText,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = AppOutlineVariant,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// Barra Inferior Fija
// ─────────────────────────────────────────────

@Composable
private fun ActiveListBottomBar(
    totalSpent: Double,
    isOverBudget: Boolean,
    onFinishShoppingClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "TOTAL ACUMULADO",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = GrayishGreenText,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatCurrency(totalSpent),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isOverBudget) Red600 else ForestGreen
                )
            }

            Button(
                onClick = onFinishShoppingClick,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberGold,
                    contentColor = DarkGreenText
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = "Finalizar compra",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreenText
                )
            }
        }
    }
}

private fun formatCurrency(amount: Double): String {
    return String.format(Locale.US, "$%.2f", amount)
}

// ─────────────────────────────────────────────
// Previsualización de Jetpack Compose
// ─────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ActiveListScreenPreview() {
    PresucompraTheme {
        ActiveListContent(
            uiState = ActiveListUiState(
                budgetLimit = 80.00,
                totalSpent = 68.50,
                remainingBalance = 11.50,
                items = listOf(
                    ShoppingItem(1, "", "Leche", 2.49, 2, isEssential = true, isChecked = true),
                    ShoppingItem(2, "", "Arroz", 4.25, 1, isEssential = true, isChecked = true),
                    ShoppingItem(3, "", "Verduras frescas", 8.50, 1, isEssential = true, isChecked = true)
                )
            )
        )
    }
}
