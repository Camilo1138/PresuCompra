package com.example.presucompra.feature_family_sync.presentation.screen

import android.content.Intent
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presucompra.core.util.rememberQrBitmap
import com.example.presucompra.ui.theme.*
import kotlinx.coroutines.delay

data class FamilyMemberUi(
    val uid: String,
    val name: String,
    val initials: String,
    val avatarColorHex: String = "#D2E5B8",
    val isCurrentUser: Boolean = false
)

@Composable
fun InviteFamilyScreen(
    familyName: String,
    inviteCode: String, // Ej. "MAR482"
    members: List<FamilyMemberUi>,
    maxMembers: Int = 8,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    var copiedState by remember { mutableStateOf(false) }

    val formattedCode = remember(inviteCode) {
        val clean = inviteCode.replace("-", "").trim()
        if (clean.length >= 6) {
            "${clean.take(3)} - ${clean.takeLast(3)}"
        } else {
            clean
        }
    }

    val shareLink = "https://presucompra.app/unirse?codigo=$inviteCode"
    val shareMessage = "¡Únete a nuestro grupo '$familyName' en PresuCompra para compartir listas y presupuestos del hogar!\n\nCódigo: $formattedCode\nEnlace: $shareLink"

    LaunchedEffect(copiedState) {
        if (copiedState) {
            delay(2000)
            copiedState = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Botón superior izquierdo
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(1.dp, AppOutlineVariant, CircleShape)
                .clickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Regresar",
                tint = ForestGreen,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Cabecera alineada a la izquierda
        Text(
            text = "INVITAR MIEMBROS",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = ForestGreen,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Invita a tu familia",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = DarkGreenText
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Comparte el código o el enlace para que se unan a $familyName.",
            style = MaterialTheme.typography.bodyMedium,
            color = GrayishGreenText,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Tarjeta Principal de Código y QR
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, AppOutlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CÓDIGO DE INVITACIÓN",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = GrayishGreenText,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Caja de Código
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ActiveNavPill)
                        .border(1.dp, Color(0xFFB4D196), RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formattedCode,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = ForestGreen,
                        letterSpacing = 1.5.sp
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ForestGreen)
                            .clickable {
                                clipboardManager.setText(AnnotatedString(formattedCode))
                                copiedState = true
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (copiedState) Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (copiedState) "Copiado" else "Copiar",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                HorizontalDivider(thickness = 1.dp, color = Color(0xFFE6E1D6))

                Spacer(modifier = Modifier.height(18.dp))

                // Marco del QR
                Box(
                    modifier = Modifier
                        .size(156.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.5.dp, Color(0xFFD8D2C5), RoundedCornerShape(16.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val qrBitmap = rememberQrBitmap(shareLink)
                    if (qrBitmap != null) {
                        androidx.compose.foundation.Image(
                            bitmap = qrBitmap,
                            contentDescription = "Código QR de invitación",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CircularProgressIndicator(color = ForestGreen, modifier = Modifier.size(32.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "O escanea este código QR si están juntos",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrayishGreenText,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Botón Principal para Compartir Enlace
        Button(
            onClick = {
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, shareMessage)
                    type = "text/plain"
                }
                val shareIntent = Intent.createChooser(sendIntent, "Invitar a familia")
                context.startActivity(shareIntent)
            },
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = DarkGreenText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Compartir enlace de invitación",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DarkGreenText
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Vista Previa de Miembros en el Grupo
        Text(
            text = "MIEMBROS EN EL GRUPO (${members.size} DE $maxMembers)",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = GrayishGreenText,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            members.take(4).forEach { member ->
                val avatarColor = try {
                    Color(android.graphics.Color.parseColor(member.avatarColorHex))
                } catch (e: Exception) {
                    SageGreenPastel
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = member.initials,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = ForestGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (member.isCurrentUser) "Tú" else member.name,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = DarkGreenText
                    )
                }
            }

            // Slots vacíos hasta completar al menos 4 en fila
            val emptySlotsCount = (4 - members.size).coerceAtLeast(0)
            for (i in 0 until emptySlotsCount) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, Color(0xFF7A857E).copy(alpha = 0.5f), CircleShape)
                            .clickable {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, shareMessage)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Invitar a familia")
                                context.startActivity(shareIntent)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Invitar",
                            tint = Color(0xFF7A857E),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Invitar",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 12.sp,
                        color = GrayishGreenText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun InviteFamilyScreenPreview() {
    PresucompraTheme {
        InviteFamilyScreen(
            familyName = "Familia Martínez",
            inviteCode = "MAR482",
            members = listOf(
                FamilyMemberUi(uid = "1", name = "Ana", initials = "AM", avatarColorHex = "#D2E5B8", isCurrentUser = true)
            ),
            onBackClick = {}
        )
    }
}
