package com.example.presucompra.feature_family_sync.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presucompra.feature_shopping.domain.model.ShoppingItem
import com.example.presucompra.feature_shopping.presentation.screen.SectionHeader
import com.example.presucompra.feature_shopping.presentation.screen.ShoppingItemCard
import com.example.presucompra.ui.theme.*
import java.util.Locale

data class SharedListItemModel(
    val item: ShoppingItem,
    val contributorInitials: String,
    val contributorText: String
)

val defaultSharedItems = listOf(
    SharedListItemModel(
        item = ShoppingItem(id = 1, stringId = "1", name = "Leche", price = 2.49, quantity = 2, isEssential = true, isChecked = true),
        contributorInitials = "JR",
        contributorText = "Agregado por Mamá"
    ),
    SharedListItemModel(
        item = ShoppingItem(id = 2, stringId = "2", name = "Arroz", price = 4.25, quantity = 1, isEssential = true, isChecked = false),
        contributorInitials = "LS",
        contributorText = "Comprado por Leo"
    ),
    SharedListItemModel(
        item = ShoppingItem(id = 3, stringId = "3", name = "Verduras frescas", price = 8.50, quantity = 1, isEssential = true, isChecked = false),
        contributorInitials = "AM",
        contributorText = "Agregado por Juan"
    ),
    SharedListItemModel(
        item = ShoppingItem(id = 4, stringId = "4", name = "Galletas de chocolate", price = 3.20, quantity = 1, isEssential = false, isChecked = false),
        contributorInitials = "LS",
        contributorText = "Agregado por Leo"
    )
)

@Composable
fun SharedListScreen(
    onBackClick: () -> Unit = {},
    onFinishShoppingClick: () -> Unit = {},
    onAddProductClick: () -> Unit = {}
) {
    var itemsList by remember { mutableStateOf(defaultSharedItems) }

    val budgetLimit = 75.00
    val totalSpent = remember(itemsList) {
        itemsList.sumOf { it.item.price * it.item.quantity }
    }
    val remainingBalance = budgetLimit - totalSpent
    val progress = (totalSpent / budgetLimit).coerceIn(0.0, 1.0).toFloat()

    val essentialItems = remember(itemsList) { itemsList.filter { it.item.isEssential } }
    val optionalItems = remember(itemsList) { itemsList.filter { !it.item.isEssential } }

    Scaffold(
        containerColor = AppBackground,
        bottomBar = {
            SharedListBottomBar(
                totalSpent = totalSpent,
                onFinishShoppingClick = onFinishShoppingClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // A. Top Bar & Tarjeta de Presupuesto Compartido (Edge-to-Edge)
            SharedListHeader(
                remainingBalance = remainingBalance,
                totalSpent = totalSpent,
                budgetLimit = budgetLimit,
                progress = progress,
                onBackClick = onBackClick
            )

            // B. Cuerpo de la Lista (LazyColumn)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sección: Esencial / Necesario
                if (essentialItems.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Esencial / Necesario",
                            count = essentialItems.size,
                            color = ForestGreen
                        )
                    }

                    items(essentialItems, key = { it.item.id }) { sharedItem ->
                        ShoppingItemCard(
                            item = sharedItem.item,
                            onQuantityChange = { newQty ->
                                itemsList = itemsList.map {
                                    if (it.item.id == sharedItem.item.id) {
                                        it.copy(item = it.item.copy(quantity = newQty.coerceAtLeast(1)))
                                    } else it
                                }
                            },
                            onPriceChange = { newPrice ->
                                itemsList = itemsList.map {
                                    if (it.item.id == sharedItem.item.id) {
                                        it.copy(item = it.item.copy(price = newPrice.coerceAtLeast(0.0)))
                                    } else it
                                }
                            },
                            onItemToggle = {
                                itemsList = itemsList.map {
                                    if (it.item.id == sharedItem.item.id) {
                                        it.copy(item = it.item.copy(isChecked = !it.item.isChecked))
                                    } else it
                                }
                            },
                            contributorInfo = sharedItem.contributorInitials to sharedItem.contributorText
                        )
                    }
                }

                // Sección: Opcional
                if (optionalItems.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionHeader(
                            title = "Opcional",
                            count = optionalItems.size,
                            color = DarkGreenText
                        )
                    }

                    items(optionalItems, key = { it.item.id }) { sharedItem ->
                        ShoppingItemCard(
                            item = sharedItem.item,
                            onQuantityChange = { newQty ->
                                itemsList = itemsList.map {
                                    if (it.item.id == sharedItem.item.id) {
                                        it.copy(item = it.item.copy(quantity = newQty.coerceAtLeast(1)))
                                    } else it
                                }
                            },
                            onPriceChange = { newPrice ->
                                itemsList = itemsList.map {
                                    if (it.item.id == sharedItem.item.id) {
                                        it.copy(item = it.item.copy(price = newPrice.coerceAtLeast(0.0)))
                                    } else it
                                }
                            },
                            onItemToggle = {
                                itemsList = itemsList.map {
                                    if (it.item.id == sharedItem.item.id) {
                                        it.copy(item = it.item.copy(isChecked = !it.item.isChecked))
                                    } else it
                                }
                            },
                            contributorInfo = sharedItem.contributorInitials to sharedItem.contributorText
                        )
                    }
                }

                // Botón al final con borde punteado verde "+ Agregar producto a la lista"
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    AddProductDashedButton(onClick = onAddProductClick)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Encabezado Edge-to-Edge con Presupuesto Compartido
// ─────────────────────────────────────────────

@Composable
private fun SharedListHeader(
    remainingBalance: Double,
    totalSpent: Double,
    budgetLimit: Double,
    progress: Float,
    onBackClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ForestGreen,
        shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 32.dp, bottomEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            // Fila Superior: Botón de Regreso y Píldora "LISTA COMPARTIDA · EN VIVO"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBackClick,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.15f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = ActiveNavPill
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(ForestGreen)
                        )
                        Text(
                            text = "LISTA COMPARTIDA · EN VIVO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = ForestGreen,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Título Principal y Avatares Superpuestos de la Familia
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Esenciales semanales",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )

                OverlappingAvatarsMini()
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta Translucida de Presupuesto Compartido
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RESTANTE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White.copy(alpha = 0.8f),
                            letterSpacing = 1.sp
                        )

                        Text(
                            text = String.format(Locale.US, "$%.2f", remainingBalance),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberGold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Barra de progreso
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .clip(RoundedCornerShape(4.dp))
                                .background(LimeGreenProgress)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${String.format(Locale.US, "$%.2f", totalSpent)} de ${String.format(Locale.US, "$%.2f", budgetLimit)} de presupuesto compartido",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun OverlappingAvatarsMini() {
    val avatars = listOf(
        Pair("AM", SageGreenPastel to ForestGreen),
        Pair("JR", PeachPastel to DarkGreenText),
        Pair("LS", Color(0xFFDFD7F5) to DarkGreenText)
    )

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.height(36.dp)
        ) {
            avatars.forEachIndexed { index, (initials, colors) ->
                val (bgColor, textColor) = colors
                Box(
                    modifier = Modifier
                        .padding(start = (index * 22).dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(bgColor)
                        .border(1.5.dp, ForestGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = textColor,
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .padding(start = (avatars.size * 22).dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .border(1.5.dp, ForestGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// Botón Ancho con Borde Punteado Verde (Dashed Border)
// ─────────────────────────────────────────────

@Composable
private fun AddProductDashedButton(onClick: () -> Unit) {
    val stroke = Stroke(
        width = 3f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .drawWithContent {
                drawContent()
                drawRoundRect(
                    color = ForestGreen,
                    style = stroke,
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                )
            }
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = ForestGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Agregar producto a la lista",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
        }
    }
}

// ─────────────────────────────────────────────
// Barra Inferior Fija
// ─────────────────────────────────────────────

@Composable
private fun SharedListBottomBar(
    totalSpent: Double,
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
                    text = String.format(Locale.US, "$%.2f", totalSpent),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = ForestGreen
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

// ─────────────────────────────────────────────
// Previsualización de Jetpack Compose
// ─────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SharedListScreenPreview() {
    PresucompraTheme {
        SharedListScreen()
    }
}
