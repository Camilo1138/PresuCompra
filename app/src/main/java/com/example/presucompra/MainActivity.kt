package com.example.presucompra

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.presucompra.core.session.UserSessionViewModel
import com.example.presucompra.data.local.BudgetEntity
import com.example.presucompra.data.local.PresuCompraDao
import com.example.presucompra.data.local.UserProfileEntity
import com.example.presucompra.data.remote.AuthRepository
import com.example.presucompra.data.remote.FirestoreSyncRepository
import com.example.presucompra.feature_auth.presentation.screen.CompleteProfileScreen
import com.example.presucompra.feature_auth.presentation.screen.LoginScreen
import com.example.presucompra.feature_auth.presentation.screen.SignUpScreen
import com.example.presucompra.feature_budget.presentation.screen.BudgetSetupScreen
import com.example.presucompra.feature_budget.presentation.screen.DashboardScreen
import com.example.presucompra.feature_budget.presentation.screen.PaywallScreen
import com.example.presucompra.feature_budget.presentation.screen.ProPaywallScreen
import com.example.presucompra.feature_budget.presentation.screen.SettingsScreen
import com.example.presucompra.feature_family_sync.presentation.screen.CreateFamilyScreen
import com.example.presucompra.feature_family_sync.presentation.screen.FamilyMemberUi
import com.example.presucompra.feature_family_sync.presentation.screen.FamilyScreen
import com.example.presucompra.feature_family_sync.presentation.screen.InviteFamilyScreen
import com.example.presucompra.feature_family_sync.presentation.screen.JoinFamilyScreen
import com.example.presucompra.feature_family_sync.presentation.screen.SharedListScreen
import com.example.presucompra.feature_onboarding.presentation.screen.OnboardingScreen
import com.example.presucompra.feature_shopping.presentation.screen.ActiveListScreen
import com.example.presucompra.feature_shopping.presentation.screen.CreateListScreen
import com.example.presucompra.feature_shopping.presentation.screen.PurchaseSummaryScreen
import com.example.presucompra.ui.components.AppBottomNavigation
import com.example.presucompra.ui.components.BottomTab
import com.example.presucompra.ui.theme.AppBackground
import com.example.presucompra.ui.theme.ForestGreen
import com.example.presucompra.ui.theme.PresucompraTheme
import com.example.presucompra.ui.theme.SageGreenPastel
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

enum class Screen {
    Login,
    SignUp,
    CompleteProfile,
    BudgetSetup,
    Onboarding,
    Dashboard,
    CreateList,
    ActiveList,
    Family,
    SharedList,
    PurchaseSummary,
    Settings,
    Paywall,
    ProPaywall,
    JoinFamily,
    InviteFamily
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var firestoreSync: FirestoreSyncRepository

    @Inject
    lateinit var dao: PresuCompraDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Edge-to-edge con barra de estado transparente e iconos blancos
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        setContent {
            PresucompraTheme {
                val userSessionViewModel: UserSessionViewModel = hiltViewModel()
                val userProfile by userSessionViewModel.userProfileState.collectAsState()
                val isPro = userProfile?.isPro == true

                var currentScreen by remember { mutableStateOf<Screen?>(null) }
                var isLoadingSession by remember { mutableStateOf(true) }

                var activeListTitle by remember { mutableStateOf("Compra semanal") }
                var lastTotalSpent by remember { mutableDoubleStateOf(24.43) }
                var lastBudgetLimit by remember { mutableDoubleStateOf(75.00) }
                var hasFamilyGroup by remember { mutableStateOf(false) }

                // Sincronizar hasFamilyGroup con userProfile si existe
                LaunchedEffect(userProfile) {
                    if (userProfile?.familyId != null && userProfile?.familyId!!.isNotBlank()) {
                        hasFamilyGroup = true
                    }
                }

                // Estados de Ajustes
                var useLargeText by remember { mutableStateOf(false) }
                var highContrastMode by remember { mutableStateOf(false) }
                var selectedCurrency by remember { mutableStateOf("USD - Dólar estadounidense") }

                val scope = rememberCoroutineScope()

                // Verificación de sesión persistida al abrir la app
                LaunchedEffect(Unit) {
                    scope.launch(Dispatchers.IO) {
                        val firebaseUser = FirebaseAuth.getInstance().currentUser
                        Log.d("PresuCompraAuth", "Verificando sesión inicial. FirebaseUser: ${firebaseUser?.email}")
                        if (firebaseUser != null) {
                            val budget = dao.getBudget(1)
                            withContext(Dispatchers.Main) {
                                if (budget != null) {
                                    Log.d("PresuCompraAuth", "Sesión y presupuesto encontrados. Abriendo HomeScreen (Dashboard)")
                                    currentScreen = Screen.Dashboard
                                } else {
                                    Log.d("PresuCompraAuth", "Sesión activa pero sin presupuesto configurado. Abriendo BudgetSetup")
                                    currentScreen = Screen.BudgetSetup
                                }
                                isLoadingSession = false
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                Log.d("PresuCompraAuth", "No hay sesión activa. Abriendo Login")
                                currentScreen = Screen.Login
                                isLoadingSession = false
                            }
                        }
                    }
                }

                if (isLoadingSession || currentScreen == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AppBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ForestGreen)
                    }
                } else {
                    when (currentScreen) {
                        // 1. Inicio de Sesión
                        Screen.Login -> {
                            LoginScreen(
                                onLoginClick = { email, pass ->
                                    scope.launch {
                                        val result = authRepository.loginUser(email, pass)
                                        result.onSuccess {
                                            currentScreen = Screen.Dashboard
                                        }.onFailure { err ->
                                            Log.e("PresuCompraAuth", "Error al iniciar sesión", err)
                                        }
                                    }
                                },
                                onGoogleLoginClick = { currentScreen = Screen.Dashboard },
                                onNavigateToSignUp = { currentScreen = Screen.SignUp }
                            )
                        }
                        // 2. Registro de Usuario (Paso 1) en Firebase Auth
                        Screen.SignUp -> {
                            var isLoading by remember { mutableStateOf(false) }
                            var errorMessage by remember { mutableStateOf<String?>(null) }

                            SignUpScreen(
                                isLoading = isLoading,
                                errorMessage = errorMessage,
                                onSignUpClick = { email, password ->
                                    isLoading = true
                                    errorMessage = null
                                    scope.launch {
                                        val result = authRepository.registerWithEmail(email, password)
                                        isLoading = false
                                        result.onSuccess { uid ->
                                            Log.d("PresuCompraAuth", "Registro completado con UID: $uid. Navegando a CompleteProfile")
                                            currentScreen = Screen.CompleteProfile
                                        }.onFailure { err ->
                                            Log.e("PresuCompraAuth", "Fallo en registro", err)
                                            errorMessage = err.localizedMessage ?: "Error al registrar la cuenta"
                                        }
                                    }
                                },
                                onGoogleSignUpClick = { currentScreen = Screen.CompleteProfile },
                                onNavigateToLogin = { currentScreen = Screen.Login }
                            )
                        }
                        // 3. Creación de perfil en Firestore y Room (Paso 2 de 2)
                        Screen.CompleteProfile -> {
                            var isLoading by remember { mutableStateOf(false) }
                            var errorMessage by remember { mutableStateOf<String?>(null) }

                            CompleteProfileScreen(
                                isLoading = isLoading,
                                errorMessage = errorMessage,
                                onBackClick = { currentScreen = Screen.SignUp },
                                onSaveProfile = { name, avatarColorHex ->
                                    isLoading = true
                                    errorMessage = null
                                    scope.launch(Dispatchers.IO) {
                                        try {
                                            Log.d("PresuCompraAuth", "Guardando perfil en Firestore...")
                                            val firestoreResult = authRepository.createInitialProfile(name, avatarColorHex)
                                            if (firestoreResult.isFailure) {
                                                throw firestoreResult.exceptionOrNull() ?: Exception("Error desconocido en Firestore")
                                            }

                                            val profile = firestoreResult.getOrThrow()
                                            Log.d("PresuCompraAuth", "Perfil guardado en Firestore. Guardando en Room...")

                                            dao.insertUserProfile(
                                                UserProfileEntity(
                                                    id = 1,
                                                    name = profile.name,
                                                    email = profile.email,
                                                    avatarColorHex = profile.avatarColorHex,
                                                    updatedAt = System.currentTimeMillis()
                                                )
                                            )
                                            Log.d("PresuCompraAuth", "Perfil guardado exitosamente en Room.")

                                            withContext(Dispatchers.Main) {
                                                isLoading = false
                                                currentScreen = Screen.BudgetSetup
                                            }
                                        } catch (e: Exception) {
                                            Log.e("PresuCompraAuth", "Error en CompleteProfile", e)
                                            withContext(Dispatchers.Main) {
                                                isLoading = false
                                                errorMessage = e.localizedMessage ?: "Error al guardar el perfil"
                                            }
                                        }
                                    }
                                }
                            )
                        }
                        // 4. Configura tu Presupuesto en Room
                        Screen.BudgetSetup -> {
                            BudgetSetupScreen(
                                onSaveBudget = { amount, period ->
                                    scope.launch(Dispatchers.IO) {
                                        dao.insertBudget(
                                            BudgetEntity(
                                                id = 1,
                                                totalAmount = amount,
                                                period = period,
                                                spentAmount = 0.0,
                                                updatedAt = System.currentTimeMillis()
                                            )
                                        )
                                        withContext(Dispatchers.Main) {
                                            currentScreen = Screen.Dashboard
                                        }
                                    }
                                }
                            )
                        }
                        // 5. Tutorial de Bienvenida (Onboarding)
                        Screen.Onboarding -> {
                            OnboardingScreen(
                                onFinishOnboarding = { currentScreen = Screen.Dashboard }
                            )
                        }
                        // 6. Pantalla Principal (Dashboard)
                        Screen.Dashboard -> {
                            DashboardScreen(
                                onStartNewShoppingClick = { currentScreen = Screen.CreateList },
                                onViewAllListsClick = { activeListTitle = "Compra semanal"; currentScreen = Screen.ActiveList },
                                onListClick = { title ->
                                    activeListTitle = title
                                    currentScreen = Screen.ActiveList
                                },
                                onNavigateToActiveList = { activeListTitle = "Compra semanal"; currentScreen = Screen.ActiveList },
                                onNavigateToFamily = { currentScreen = Screen.Family },
                                onNavigateToSettings = { currentScreen = Screen.Settings }
                            )
                        }
                        // 7. Crear / Preparar Nueva Lista
                        Screen.CreateList -> {
                            CreateListScreen(
                                onSaveList = { name, limit, _ ->
                                    activeListTitle = name.ifBlank { "Compra semanal" }
                                    lastBudgetLimit = limit
                                    currentScreen = Screen.ActiveList
                                }
                            )
                        }
                        // 8. Lista Activa de Compra
                        Screen.ActiveList -> {
                            ActiveListScreen(
                                listTitle = activeListTitle,
                                onFinishShoppingClick = { totalSpent, budgetLimit ->
                                    lastTotalSpent = totalSpent
                                    lastBudgetLimit = budgetLimit
                                    scope.launch(Dispatchers.IO) {
                                        val familyId = userProfile?.familyId
                                        if (!familyId.isNullOrBlank() && userProfile != null) {
                                            val budget = dao.getBudget(1)
                                            val period = budget?.period ?: "Semanal"
                                            firestoreSync.addPurchaseToFamilyTotal(familyId, userProfile!!, totalSpent, period)
                                        }
                                    }
                                    currentScreen = Screen.PurchaseSummary
                                },
                                onCreateFirstListClick = { currentScreen = Screen.CreateList },
                                onNavigateToHome = { currentScreen = Screen.Dashboard },
                                onNavigateToFamily = { currentScreen = Screen.Family },
                                onNavigateToSettings = { currentScreen = Screen.Settings }
                            )
                        }
                        // 9. Pantalla de Familia
                        Screen.Family -> {
                            val familyGroupState = firestoreSync.observeFamilyGroup(userProfile?.familyId ?: "").collectAsState(initial = null)
                            val familyGroup = familyGroupState.value
                            val familyName = familyGroup?.name ?: "Mi Hogar"

                            if (!hasFamilyGroup) {
                                Scaffold(
                                    containerColor = AppBackground,
                                    bottomBar = {
                                        AppBottomNavigation(
                                            currentTab = BottomTab.Family,
                                            onTabSelected = { tab ->
                                                when (tab) {
                                                    BottomTab.Home -> currentScreen = Screen.Dashboard
                                                    BottomTab.ActiveList -> { activeListTitle = "Compra semanal"; currentScreen = Screen.ActiveList }
                                                    BottomTab.Family -> { /* Ya está en Familia */ }
                                                    BottomTab.Settings -> currentScreen = Screen.Settings
                                                }
                                            }
                                        )
                                    }
                                ) { innerPadding ->
                                    CreateFamilyScreen(
                                        modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
                                        onCreateFamily = { groupName ->
                                            scope.launch(Dispatchers.IO) {
                                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "default_uid"
                                                firestoreSync.createFamilyGroup(groupName, uid).onSuccess {
                                                    withContext(Dispatchers.Main) {
                                                        hasFamilyGroup = true
                                                    }
                                                }.onFailure { err ->
                                                    Log.e("PresuCompraAuth", "Error al crear grupo familiar", err)
                                                    withContext(Dispatchers.Main) {
                                                        hasFamilyGroup = true
                                                    }
                                                }
                                            }
                                        },
                                        onJoinWithCode = { inviteCode ->
                                            scope.launch(Dispatchers.IO) {
                                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "default_uid"
                                                firestoreSync.joinFamilyByCode(inviteCode, uid).onSuccess {
                                                    withContext(Dispatchers.Main) {
                                                        hasFamilyGroup = true
                                                    }
                                                }.onFailure { err ->
                                                    Log.e("PresuCompraAuth", "Error al unirse al grupo familiar", err)
                                                }
                                            }
                                        },
                                        onOpenJoinScreen = { currentScreen = Screen.JoinFamily }
                                    )
                                }
                            } else {
                                FamilyScreen(
                                    userName = userProfile?.name ?: "Usuario",
                                    familyName = familyName,
                                    avatarColorHex = userProfile?.avatarColorHex ?: "#D2E5B8",
                                    onInviteFamilyClick = { currentScreen = Screen.InviteFamily },
                                    onOpenSharedListClick = { currentScreen = Screen.SharedList },
                                    onNavigateToHome = { currentScreen = Screen.Dashboard },
                                    onNavigateToActiveList = { activeListTitle = "Compra semanal"; currentScreen = Screen.ActiveList },
                                    onNavigateToSettings = { currentScreen = Screen.Settings }
                                )
                            }
                        }
                        // 10. Pantalla para Unirse con Código
                        Screen.JoinFamily -> {
                            Scaffold(
                                containerColor = AppBackground,
                                bottomBar = {
                                    AppBottomNavigation(
                                        currentTab = BottomTab.Family,
                                        onTabSelected = { tab ->
                                            when (tab) {
                                                BottomTab.Home -> currentScreen = Screen.Dashboard
                                                BottomTab.ActiveList -> { activeListTitle = "Compra semanal"; currentScreen = Screen.ActiveList }
                                                BottomTab.Family -> currentScreen = Screen.Family
                                                BottomTab.Settings -> currentScreen = Screen.Settings
                                            }
                                        }
                                    )
                                }
                            ) { innerPadding ->
                                JoinFamilyScreen(
                                    modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
                                    onBackClick = { currentScreen = Screen.Family },
                                    onJoinSuccess = { _, _ ->
                                        hasFamilyGroup = true
                                        currentScreen = Screen.Family
                                    },
                                    onJoinWithCode = { inviteCode ->
                                        scope.launch(Dispatchers.IO) {
                                            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "default_uid"
                                            firestoreSync.joinFamilyByCode(inviteCode, uid).onSuccess { _ ->
                                                withContext(Dispatchers.Main) {
                                                    hasFamilyGroup = true
                                                    currentScreen = Screen.Family
                                                }
                                            }.onFailure { err ->
                                                Log.e("PresuCompraAuth", "Error al unirse mediante código", err)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                        // 11. Pantalla para Invitar Miembros (QR + Enlace)
                        Screen.InviteFamily -> {
                            val familyGroupState = firestoreSync.observeFamilyGroup(userProfile?.familyId ?: "").collectAsState(initial = null)
                            val familyGroup = familyGroupState.value
                            val familyName = familyGroup?.name ?: "Mi Hogar"
                            val inviteCode = familyGroup?.inviteCode ?: "MAR482"
                            val currentUserName = userProfile?.name ?: "Usuario"

                            Scaffold(
                                containerColor = AppBackground,
                                bottomBar = {
                                    AppBottomNavigation(
                                        currentTab = BottomTab.Family,
                                        onTabSelected = { tab ->
                                            when (tab) {
                                                BottomTab.Home -> currentScreen = Screen.Dashboard
                                                BottomTab.ActiveList -> { activeListTitle = "Compra semanal"; currentScreen = Screen.ActiveList }
                                                BottomTab.Family -> currentScreen = Screen.Family
                                                BottomTab.Settings -> currentScreen = Screen.Settings
                                            }
                                        }
                                    )
                                }
                            ) { innerPadding ->
                                InviteFamilyScreen(
                                    modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
                                    familyName = familyName,
                                    inviteCode = inviteCode,
                                    members = listOf(
                                        FamilyMemberUi(
                                            uid = FirebaseAuth.getInstance().currentUser?.uid ?: "1",
                                            name = currentUserName,
                                            initials = calculateInitials(currentUserName),
                                            avatarColorHex = userProfile?.avatarColorHex ?: "#D2E5B8",
                                            isCurrentUser = true
                                        )
                                    ),
                                    onBackClick = { currentScreen = Screen.Family }
                                )
                            }
                        }
                        // 12. Lista Compartida Familiar
                        Screen.SharedList -> {
                            SharedListScreen(
                                onBackClick = { currentScreen = Screen.Family },
                                onFinishShoppingClick = {
                                    lastTotalSpent = 24.43
                                    lastBudgetLimit = 75.00
                                    currentScreen = Screen.PurchaseSummary
                                },
                                onAddProductClick = { currentScreen = Screen.CreateList }
                            )
                        }
                        // 13. Resumen de Compra Finalizada
                        Screen.PurchaseSummary -> {
                            PurchaseSummaryScreen(
                                totalSpent = lastTotalSpent,
                                budgetLimit = lastBudgetLimit,
                                onSaveListForLater = { currentScreen = Screen.Dashboard },
                                onBackToHome = { currentScreen = Screen.Dashboard }
                            )
                        }
                        // 14. Perfil y Ajustes (Con Barra de Navegación Inferior)
                        Screen.Settings -> {
                            val familyGroupState = firestoreSync.observeFamilyGroup(userProfile?.familyId ?: "").collectAsState(initial = null)
                            val familyGroup = familyGroupState.value
                            val familyName = familyGroup?.name ?: "Mi Hogar"
                            val settingsFamilyName = if (familyName.startsWith("Familia", ignoreCase = true)) familyName else "Familia $familyName"

                            Scaffold(
                                containerColor = AppBackground,
                                bottomBar = {
                                    AppBottomNavigation(
                                        currentTab = BottomTab.Settings,
                                        onTabSelected = { tab ->
                                            when (tab) {
                                                BottomTab.Home -> currentScreen = Screen.Dashboard
                                                BottomTab.ActiveList -> { activeListTitle = "Compra semanal"; currentScreen = Screen.ActiveList }
                                                BottomTab.Family -> currentScreen = Screen.Family
                                                BottomTab.Settings -> { /* Ya está en Ajustes */ }
                                            }
                                        }
                                    )
                                }
                            ) { innerPadding ->
                                SettingsScreen(
                                    modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
                                    userName = userProfile?.name ?: "Ana Martínez",
                                    userEmail = userProfile?.email ?: "ana@correo.com",
                                    familyName = settingsFamilyName,
                                    connectedMembersCount = familyGroup?.memberIds?.size ?: 1,
                                    avatarColor = try {
                                        androidx.compose.ui.graphics.Color(
                                            android.graphics.Color.parseColor(userProfile?.avatarColorHex ?: "#D2E5B8")
                                        )
                                    } catch (e: Exception) {
                                        SageGreenPastel
                                    },
                                    isPro = isPro,
                                    useLargeText = useLargeText,
                                    onLargeTextChange = { useLargeText = it },
                                    highContrastMode = highContrastMode,
                                    onHighContrastChange = { highContrastMode = it },
                                    selectedCurrency = selectedCurrency,
                                    onCurrencyChange = { selectedCurrency = it },
                                    onEditProfileClick = { currentScreen = Screen.CompleteProfile },
                                    onChangeBudgetClick = { currentScreen = Screen.BudgetSetup },
                                    onFamilySyncClick = { currentScreen = Screen.Family },
                                    onOpenProClick = { currentScreen = Screen.ProPaywall }
                                )
                            }
                        }
                        // 15. Pantalla de Pago / Freemium vs Pro
                        Screen.Paywall -> {
                            PaywallScreen(
                                isPro = isPro,
                                onUpgradeToProClick = {
                                    userSessionViewModel.updateProStatus(true)
                                    currentScreen = Screen.Settings
                                },
                                onCloseClick = { currentScreen = Screen.Settings }
                            )
                        }
                        // 16. Pantalla Pro Paywall Completa
                        Screen.ProPaywall -> {
                            ProPaywallScreen(
                                onDismiss = { currentScreen = Screen.Settings },
                                onStartFreeTrial = { _ ->
                                    userSessionViewModel.updateProStatus(true)
                                    currentScreen = Screen.Settings
                                },
                                onRestorePurchases = {
                                    userSessionViewModel.updateProStatus(true)
                                    currentScreen = Screen.Settings
                                }
                            )
                        }
                        else -> {
                            currentScreen = Screen.Login
                        }
                    }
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
