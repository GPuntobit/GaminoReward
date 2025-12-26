package com.rewardgaming.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TransparencyScreen() {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Trasparenza e Privacy", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Text("- Ricompense Fase 1: solo XP, badge, temi.\n- Nessun incentivo a installare app di terzi.\n- Premium: +10% XP con cap +100 XP/giorno, temi, priorità slot.\n- Dati raccolti: email per auth, interessi gaming, metriche anonime.\n- Puoi gestire abbonamento e consensi in ogni momento.")
    }
}
