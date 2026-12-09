package com.example.presucompra.feature_shopping.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.presucompra.feature_shopping.presentation.viewmodel.CreateListViewModel
import com.example.presucompra.ui.theme.*
import java.util.Locale

data class DraftGroceryItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val unitPrice: Double = 0.0,
    val quantity: Int = 1,
    val isEssential: Boolean = true
)

@Composable
fun CreateListScreen(
    viewModel: CreateListViewModel = hiltViewModel(),
    onSaveList: (listName: String, budgetLimit: Double, items: List<DraftGroceryItem>) -> Unit
) {
    var listName by remember { mutableStateOf("Compra semanal") }
    var budgetLimitText by remember { mutableStateOf("100.00") }
    var searchText by remember { mutableStateOf("") }

    var showAddProductSheet by remember { mutableStateOf(false) }
    var initialProductNameForSheet by remember { mutableStateOf("") }

    var items by remember {
        mutableStateOf(
            listOf(
                DraftGroceryItem(name = "Leche", unitPrice = 2.49, quantity = 1, isEssential = true),
                DraftGroceryItem(name = "Arroz integral", unitPrice = 2.25, quantity = 1, isEssential = true)
            )
        )
    }

    val parsedBudgetLimit = remember(budgetLimitText) {
        budgetLimitText.toDoubleOrNull() ?: 0.0
    }

    fun openAddSheet() {
        initialProductNameForSheet = searchText.trim()
        searchText = ""
        showAddProductSheet = true
    }

    Scaffold(
        containerColor = AppBackground,
        bottomBar = {
            // Botón Principal en el bottomBar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.saveList(
                                listName.ifBlank { "Compra semanal" },
                                parsedBudgetLimit,
                                items
                            ) { _ ->
                                onSaveList(
                                    listName.ifBlank { "Compra semanal" },
                                    parsedBudgetLimit,
                                    items
                                )
                            }
                        },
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
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = DarkGreenText,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Guardar lista",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = DarkGreenText
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Cabecera
            HeaderSection()

            Spacer(modifier = Modifier.height(20.dp))

            // Configuración de Lista y Límite
            ListConfigCard(
                listName = listName,
                onListNameChange = { listName = it },
                budgetLimitText = budgetLimitText,
                onBudgetLimitChange = { input ->
                    val sanitized = input.replace(',', '.')
                    if (sanitized.isEmpty() || sanitized.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) {
                        budgetLimitText = sanitized
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Barra de Búsqueda y Agregado Rápido (Abre Modal Bottom Sheet)
            QuickAddSearchBar(
                searchText = searchText,
                onSearchTextChange = { searchText = it },
                onOpenAddSheet = { openAddSheet() }
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Sección "Artículos agregados"
            AddedItemsSection(
                items = items,
                onToggleEssential = { id, isEssential ->
                    items = items.map {
                        if (it.id == id) it.copy(isEssential = isEssential) else it
                    }
                },
                onDeleteItem = { id ->
                    items = items.filter { it.id != id }
                }
            )
        }

        // Modal Bottom Sheet para Agregar Producto
        if (showAddProductSheet) {
            AddProductBottomSheet(
                initialName = initialProductNameForSheet,
                onDismissRequest = { showAddProductSheet = false },
                onAddProduct = { name, unitPrice, quantity, isEssential ->
                    val newItem = DraftGroceryItem(
                        name = name,
                        unitPrice = unitPrice,
                        quantity = quantity,
                        isEssential = isEssential
                    )
                    items = listOf(newItem) + items
                    showAddProductSheet = false
                }
            )
        }
    }
}

// ─────────────────────────────────────────────
// Componentes de la Pantalla
// ─────────────────────────────────────────────

@Composable
private fun HeaderSection() {
    Column {
        Text(
            text = "NUEVA LISTA",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = ForestGreen,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Prepara tu compra",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = DarkGreenText
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Fija un límite y elige tus prioridades.",
            style = MaterialTheme.typography.bodyMedium,
            color = GrayishGreenText,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun ListConfigCard(
    listName: String,
    onListNameChange: (String) -> Unit,
    budgetLimitText: String,
    onBudgetLimitChange: (String) -> Unit
) {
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
                text = "Nombre de la lista",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DarkGreenText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = listName,
                onValueChange = onListNameChange,
                singleLine = true,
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

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Límite de presupuesto",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DarkGreenText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ActiveNavPill)
                    .border(1.5.dp, Color(0xFFB4D196), RoundedCornerShape(16.dp))
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$",
                        style = TextStyle(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreenText
                        )
                    )

                    BasicTextField(
                        value = budgetLimitText,
                        onValueChange = onBudgetLimitChange,
                        modifier = Modifier.weight(1f),
                        textStyle = TextStyle(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreenText,
                            textAlign = TextAlign.End
                        ),
                        singleLine = true,
                        cursorBrush = SolidColor(ForestGreen),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAddSearchBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onOpenAddSheet: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, AppOutlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Buscar",
                tint = Color(0xFF8E9691),
                modifier = Modifier.size(20.dp)
            )

            BasicTextField(
                value = searchText,
                onValueChange = onSearchTextChange,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    color = DarkGreenText
                ),
                singleLine = true,
                cursorBrush = SolidColor(ForestGreen),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onOpenAddSheet() }
                ),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (searchText.isEmpty()) {
                            Text(
                                text = "Buscar y agregar productos",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    color = Color(0xFF8E9691)
                                )
                            )
                        }
                        innerTextField()
                    }
                }
            )

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AmberGold)
                    .clickable { onOpenAddSheet() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar producto",
                    tint = DarkGreenText,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun AddedItemsSection(
    items: List<DraftGroceryItem>,
    onToggleEssential: (id: String, isEssential: Boolean) -> Unit,
    onDeleteItem: (id: String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Artículos agregados",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = DarkGreenText
            )

            Text(
                text = "${items.size}",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 15.sp,
                color = GrayishGreenText
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (items.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, AppOutlineVariant)
            ) {
                Column {
                    items.forEachIndexed { index, item ->
                        DraftItemRow(
                            item = item,
                            onToggleEssential = { isEssential ->
                                onToggleEssential(item.id, isEssential)
                            },
                            onDeleteItem = {
                                onDeleteItem(item.id)
                            }
                        )

                        if (index < items.size - 1) {
                            HorizontalDivider(
                                color = Color(0xFFF0ECE1),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DraftItemRow(
    item: DraftGroceryItem,
    onToggleEssential: (isEssential: Boolean) -> Unit,
    onDeleteItem: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SageGreenPastel),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = ForestGreen,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DarkGreenText,
                    modifier = Modifier.weight(1f, fill = false)
                )

                if (item.unitPrice > 0) {
                    val totalPrice = item.unitPrice * item.quantity
                    Text(
                        text = if (item.quantity > 1) {
                            String.format(Locale.US, "$%.2f (x%d)", totalPrice, item.quantity)
                        } else {
                            String.format(Locale.US, "$%.2f", totalPrice)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = ForestGreen,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Selector tipo píldora (Esencial / Opcional)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF1F3F5))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Opción Esencial
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (item.isEssential) ForestGreen else Color.Transparent)
                        .clickable { onToggleEssential(true) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Esencial",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (item.isEssential) Color.White else GrayishGreenText
                    )
                }

                // Opción Opcional
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!item.isEssential) AmberGold else Color.Transparent)
                        .clickable { onToggleEssential(false) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Opcional",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (!item.isEssential) DarkGreenText else GrayishGreenText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Icono de papelera a la derecha
        IconButton(
            onClick = onDeleteItem,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Eliminar producto",
                tint = GrayishGreenText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────
// Modal Bottom Sheet: Agregar Producto
// ─────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductBottomSheet(
    initialName: String = "",
    onDismissRequest: () -> Unit,
    onAddProduct: (name: String, unitPrice: Double, quantity: Int, isEssential: Boolean) -> Unit
) {
    var productName by remember { mutableStateOf(initialName) }
    var unitPriceText by remember { mutableStateOf("") }
    var quantity by remember { mutableIntStateOf(1) }
    var isEssential by remember { mutableStateOf(true) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = Color(0xFFE6E1D6))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            // Cabecera del Modal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "NUEVO ARTÍCULO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = ForestGreen,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Agregar producto",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = DarkGreenText
                    )
                }

                Surface(
                    onClick = onDismissRequest,
                    shape = CircleShape,
                    color = AppSurfaceVariant,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = GrayishGreenText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Campo 1: Nombre del producto
            Text(
                text = "Nombre del producto",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DarkGreenText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                placeholder = {
                    Text(
                        text = "Ej. Pechuga de pollo, Huevos...",
                        color = Color(0xFF8E9691),
                        fontSize = 14.sp
                    )
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkGreenText
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = DarkGreenText,
                    unfocusedTextColor = DarkGreenText,
                    focusedBorderColor = Color(0xFF9BC184),
                    unfocusedBorderColor = AppOutlineVariant,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Fila: Precio Unitario y Cantidad
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Columna Izquierda: Precio unitario
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Precio unitario",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ActiveNavPill)
                            .border(1.dp, Color(0xFFB4D196), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )
                            )

                            BasicTextField(
                                value = unitPriceText,
                                onValueChange = { input ->
                                    val sanitized = input.replace(',', '.')
                                    if (sanitized.isEmpty() || sanitized.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) {
                                        unitPriceText = sanitized
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                textStyle = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreenText,
                                    textAlign = TextAlign.End
                                ),
                                singleLine = true,
                                cursorBrush = SolidColor(ForestGreen),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                decorationBox = { innerTextField ->
                                    Box(
                                        contentAlignment = Alignment.CenterEnd,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (unitPriceText.isEmpty()) {
                                            Text(
                                                text = "0.00",
                                                style = TextStyle(
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GrayishGreenText,
                                                    textAlign = TextAlign.End
                                                )
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }
                }

                // Columna Derecha: Cantidad Stepper
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Cantidad",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppSurfaceVariant)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { if (quantity > 1) quantity-- },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Text(
                                    text = "−",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GrayishGreenText
                                )
                            }

                            Text(
                                text = "$quantity",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = DarkGreenText
                            )

                            IconButton(
                                onClick = { quantity++ },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Sumar",
                                    tint = ForestGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Selector de Prioridad en el Presupuesto
            Text(
                text = "Prioridad en el presupuesto",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DarkGreenText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF1F3F5))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Pestaña Esencial
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isEssential) ForestGreen else Color.Transparent)
                        .clickable { isEssential = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Esencial",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isEssential) Color.White else GrayishGreenText
                    )
                }

                // Pestaña Opcional
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (!isEssential) AmberGold else Color.Transparent)
                        .clickable { isEssential = false },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Opcional",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (!isEssential) DarkGreenText else GrayishGreenText
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botón Principal de Confirmación
            Button(
                onClick = {
                    val parsedPrice = unitPriceText.toDoubleOrNull() ?: 0.0
                    onAddProduct(
                        productName.trim(),
                        parsedPrice,
                        quantity,
                        isEssential
                    )
                },
                enabled = productName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberGold,
                    contentColor = DarkGreenText,
                    disabledContainerColor = AmberGold.copy(alpha = 0.5f),
                    disabledContentColor = DarkGreenText.copy(alpha = 0.5f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = DarkGreenText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Agregar a la lista",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = DarkGreenText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ─────────────────────────────────────────────
// Previsualización de Jetpack Compose
// ─────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CreateListScreenPreview() {
    PresucompraTheme {
        CreateListScreen(
            onSaveList = { _, _, _ -> }
        )
    }
}
