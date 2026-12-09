package com.example.presucompra.feature_budget.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presucompra.ui.theme.*

@Composable
fun BudgetSetupScreen(
    onSaveBudget: (amount: Double, period: String) -> Unit // period: "Semanal" o "Mensual"
) {
    var selectedPeriod by remember { mutableStateOf("Semanal") } // "Semanal" o "Mensual"
    var amountText by remember { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val numericAmount = remember(amountText) { amountText.toDoubleOrNull() ?: 0.0 }
    val isFormValid = numericAmount > 0.0

    Scaffold(
        containerColor = AppBackground,
        bottomBar = {
            // 6. Botón de Acción en el bottomBar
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
                            if (isFormValid) {
                                onSaveBudget(numericAmount, selectedPeriod)
                            }
                        },
                        enabled = isFormValid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberGold,
                            contentColor = DarkGreenText,
                            disabledContainerColor = Color(0xFFCBD5E1),
                            disabledContentColor = Color(0xFF475569)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Guardar y continuar",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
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
            // 2. Cabecera de Marca y Títulos
            HeaderSection()

            Spacer(modifier = Modifier.height(28.dp))

            // 3. Selector de Período (Semanal / Mensual)
            PeriodSelector(
                selectedPeriod = selectedPeriod,
                onPeriodSelected = { selectedPeriod = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Tarjeta Principal de Ingreso Numérico
            BudgetInputCard(
                amountText = amountText,
                onAmountChange = { input ->
                    val sanitized = input.replace(',', '.')
                    if (sanitized.isEmpty() || sanitized.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) {
                        amountText = sanitized
                    }
                },
                selectedPeriod = selectedPeriod,
                isFocused = isFocused,
                onFocusChanged = { isFocused = it },
                focusRequester = focusRequester
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 5. Tarjeta Informativa Inferior ("Puedes cambiarlo después")
            SmartTipCard()
        }
    }
}

// ─────────────────────────────────────────────
// Componentes de la Pantalla
// ─────────────────────────────────────────────

@Composable
private fun HeaderSection() {
    Column {
        // Barra superior de marca
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ForestGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "PresuCompra Logo",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "PresuCompra",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = DarkGreenText
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Bloque de título
        Text(
            text = "UN ÚLTIMO PASO",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = ForestGreen,
            fontSize = 12.sp,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Definamos tu límite",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = DarkGreenText
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "¿Cuánto planeas gastar en alimentos?",
            style = MaterialTheme.typography.bodyMedium,
            color = GrayishGreenText,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun PeriodSelector(
    selectedPeriod: String,
    onPeriodSelected: (String) -> Unit
) {
    Column {
        Text(
            text = "PERÍODO DEL PRESUPUESTO",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = GrayishGreenText,
            fontSize = 12.sp,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFEAE4D7))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Botón Semanal
            val isSemanal = selectedPeriod == "Semanal"
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSemanal) ForestGreen else Color.Transparent)
                    .clickable { onPeriodSelected("Semanal") },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Semanal",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSemanal) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 15.sp,
                    color = if (isSemanal) Color.White else GrayishGreenText
                )
            }

            // Botón Mensual
            val isMensual = selectedPeriod == "Mensual"
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isMensual) ForestGreen else Color.Transparent)
                    .clickable { onPeriodSelected("Mensual") },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Mensual",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isMensual) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 15.sp,
                    color = if (isMensual) Color.White else GrayishGreenText
                )
            }
        }
    }
}

@Composable
private fun BudgetInputCard(
    amountText: String,
    onAmountChange: (String) -> Unit,
    selectedPeriod: String,
    isFocused: Boolean,
    onFocusChanged: (Boolean) -> Unit,
    focusRequester: FocusRequester
) {
    val cardShape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isFocused) {
                    Modifier
                        .border(3.dp, SageGreenPastel, cardShape)
                        .padding(1.5.dp)
                        .border(1.5.dp, ForestGreen, RoundedCornerShape(18.5.dp))
                } else {
                    Modifier.border(1.dp, AppOutlineVariant, cardShape)
                }
            )
            .clip(cardShape)
            .background(Color.White)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                focusRequester.requestFocus()
            }
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Texto dinámico según el período seleccionado
            Text(
                text = if (selectedPeriod == "Semanal") "Tu límite semanal" else "Tu límite mensual",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = GrayishGreenText,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Fila de ingreso numérico ($ + BasicTextField)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$",
                    style = TextStyle(
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                BasicTextField(
                    value = amountText,
                    onValueChange = onAmountChange,
                    modifier = Modifier
                        .focusRequester(focusRequester)
                        .onFocusChanged { onFocusChanged(it.isFocused) },
                    textStyle = TextStyle(
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenText,
                        textAlign = TextAlign.Start
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(ForestGreen),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (amountText.isEmpty()) {
                                Text(
                                    text = "0.00",
                                    style = TextStyle(
                                        fontSize = 40.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFCBD5E1)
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
}

@Composable
private fun SmartTipCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFAF0DC))
            .border(1.dp, Color(0xFFF0DCB8), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Información",
                tint = Color(0xFF8C6218),
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = "Puedes cambiarlo después",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DarkGreenText,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "No te preocupes, siempre podrás ajustar esta cantidad desde tus ajustes.",
                style = MaterialTheme.typography.bodySmall,
                color = GrayishGreenText,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
    }
}

// ─────────────────────────────────────────────
// Previsualización de Jetpack Compose
// ─────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun BudgetSetupScreenPreview() {
    PresucompraTheme {
        BudgetSetupScreen(
            onSaveBudget = { _, _ -> }
        )
    }
}
