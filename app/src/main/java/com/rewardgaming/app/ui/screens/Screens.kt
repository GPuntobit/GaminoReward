package com.rewardgaming.app.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rewardgaming.app.core.BillingManager
import com.rewardgaming.app.core.AuthManager
import com.rewardgaming.app.core.ConsentManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(nav: NavController, consentManager: ConsentManager) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Check if Firebase is available
    val auth = remember {
        try { AuthManager() } catch (e: Exception) { null }
    }
    
    // Early return with error UI if Firebase is not initialized
    if (auth == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Errore Inizializzazione", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text("Firebase non è configurato correttamente.", color = MaterialTheme.colorScheme.error)
                Text("Verifica google-services.json", style = MaterialTheme.typography.bodySmall)
            }
        }
        return
    }

    var ageConfirmed by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    val snackbar = remember { SnackbarHostState() }
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Onboarding") }) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Conferma 18+, scegli interessi e accedi.")
            Spacer(Modifier.height(12.dp))
            var br by remember { mutableStateOf(false) }
            var moba by remember { mutableStateOf(false) }
            var gacha by remember { mutableStateOf(false) }
            var casual by remember { mutableStateOf(false) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = br, onClick = { br = !br }, label = { Text("Battle Royale") }, leadingIcon = { if (br) Icon(Icons.Filled.Check, contentDescription = null) })
                FilterChip(selected = moba, onClick = { moba = !moba }, label = { Text("MOBA") }, leadingIcon = { if (moba) Icon(Icons.Filled.Check, contentDescription = null) })
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = gacha, onClick = { gacha = !gacha }, label = { Text("Gacha") }, leadingIcon = { if (gacha) Icon(Icons.Filled.Check, contentDescription = null) })
                FilterChip(selected = casual, onClick = { casual = !casual }, label = { Text("Casual") }, leadingIcon = { if (casual) Icon(Icons.Filled.Check, contentDescription = null) })
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = ageConfirmed, onCheckedChange = { ageConfirmed = it })
                Text("Confermo di avere almeno 18 anni")
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") })
            error?.let { LaunchedEffect(it) { snackbar.showSnackbar(it ?: "Errore") } }
            if (loading) { Spacer(Modifier.height(8.dp)); LinearProgressIndicator() }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val repo = remember { try { com.rewardgaming.app.data.UserRepository() } catch (e: Exception) { null } }
                Button(enabled = ageConfirmed && !loading, onClick = {
                    loading = true
                    consentManager.requestConsent(ctx as android.app.Activity, onReady = {
                        auth.signInEmail(email, password) { e ->
                            if (e != null) { error = e.message; loading = false } else {
                                val interests = buildList {
                                    if (br) add("Battle Royale"); if (moba) add("MOBA"); if (gacha) add("Gacha"); if (casual) add("Casual")
                                }
                                scope.launch {
                                    try { repo?.ensureProfile(email, interests) } catch (_: Throwable) {}
                                    loading = false
                                    nav.navigate("home")
                                }
                            }
                        }
                    }, onError = { error = it.message; loading = false })
                }) { Text("Accedi") }
                OutlinedButton(enabled = ageConfirmed && !loading, onClick = {
                    loading = true
                    consentManager.requestConsent(ctx as android.app.Activity, onReady = {
                        auth.signUpEmail(email, password) { e ->
                            if (e != null) { error = e.message; loading = false } else {
                                val interests = buildList {
                                    if (br) add("Battle Royale"); if (moba) add("MOBA"); if (gacha) add("Gacha"); if (casual) add("Casual")
                                }
                                scope.launch {
                                    try { repo?.ensureProfile(email, interests) } catch (_: Throwable) {}
                                    loading = false
                                    nav.navigate("home")
                                }
                            }
                        }
                    }, onError = { error = it.message; loading = false })
                }) { Text("Registrati") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavController) {
    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("RewardGaming") }, actions = {
        TextButton(onClick = { nav.navigate("transparency") }) { Text("Trasparenza") }
    }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
            Text("Task Gaming")
            Spacer(Modifier.height(16.dp))
            Button(onClick = { nav.navigate("premium") }) { Text("Premium") }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { nav.navigate("wallet") }) { Text("Wallet XP") }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { nav.navigate("leaderboard") }) { Text("Classifica") }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { nav.navigate("support") }) { Text("Supporto") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(nav: NavController) {
    val ctx = LocalContext.current
    val repo = remember { try { com.rewardgaming.app.data.UserRepository() } catch (e: Exception) { null } }
    
    if (repo == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Errore Repository: Firebase init failed") }
        return
    }

    var profile by remember { mutableStateOf<com.rewardgaming.app.data.UserProfile?>(null) }
    LaunchedEffect(Unit) {
        // Collect once for simplicity
        try { repo.profileFlow().collect { profile = it } } catch (_: Exception) {}
    }
    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("Wallet") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
            Text("Saldo XP (mese): ${profile?.xpMonth ?: 0}")
            Spacer(Modifier.height(8.dp))
            val premium = profile?.premiumActive == true
            val exp = profile?.premiumExpireAt
            Text("Premium: ${if (premium) "ATTIVO" else "non attivo"}")
            if (premium && exp != null) {
                Spacer(Modifier.height(4.dp))
                Text("Scade: ${java.text.SimpleDateFormat("yyyy-MM-dd").format(java.util.Date(exp))}")
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = { nav.navigate("premium") }) { Text("Gestisci Premium") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(nav: NavController, billingManager: BillingManager) {
    val ctx = LocalContext.current
    val activity = ctx as? android.app.Activity
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val repo = remember { try { com.rewardgaming.app.data.UserRepository() } catch (e: Exception) { null } }
    var profile by remember { mutableStateOf<com.rewardgaming.app.data.UserProfile?>(null) }
    LaunchedEffect(Unit) {
        billingManager.startConnection(onReady = { loading = false }, onError = { e -> error = e.message; loading = false })
        try { repo?.profileFlow()?.collect { profile = it } } catch (_: Exception) {}
    }
    val snackbar = remember { SnackbarHostState() }
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Premium") }) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Premium: +10% XP con cap +100 XP/giorno, temi esclusivi, priorità slot.")
            if (loading) LinearProgressIndicator()
            error?.let { LaunchedEffect(it) { snackbar.showSnackbar(it ?: "Errore Billing") } }
            val premium = profile?.premiumActive == true
            val exp = profile?.premiumExpireAt
            Divider()
            Text("Stato: ${if (premium) "ATTIVO" else "non attivo"}")
            if (premium && exp != null) {
                Text("Scadenza: ${java.text.SimpleDateFormat("yyyy-MM-dd").format(java.util.Date(exp))}")
            }
            Button(enabled = !loading, onClick = {
                val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
                activity?.let { billingManager.launchPremiumPurchase(it, uid) }
            }) { Text("Iscriviti (Play Billing)") }
            OutlinedButton(onClick = { activity?.let { billingManager.openManageSubscription(it) } }) { Text("Annulla / Gestisci abbonamento") }
            Text("Puoi annullare in ogni momento dalla pagina di Gestione abbonamenti di Google.")
        }
    }
}

@Composable
fun LeaderboardScreen(nav: NavController) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Leaderboard mensile XP (stub)")
    }
}

@Composable
fun SupportScreen(nav: NavController) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Chat/Supporto (stub)")
    }
}
