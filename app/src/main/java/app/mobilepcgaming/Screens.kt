package app.mobilepcgaming

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AppRoot(vm: AppViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val labels = listOf("Biblioteca", "Diagnóstico", "Conta", "Histórico")
    val icons = listOf("🎮", "🛠", "👤", "🕘")
    Scaffold(
        bottomBar = {
            NavigationBar {
                labels.forEachIndexed { i, label ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Text(icons[i]) },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> LibraryScreen(vm)
                1 -> DiagnosticsScreen(vm)
                2 -> AccountScreen(vm)
                else -> HistoryScreen(vm)
            }
        }
    }
}

@Composable
private fun Page(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { content() }
}

@Composable
fun LibraryScreen(vm: AppViewModel) {
    Page {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(R.drawable.logo), null,
                Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Mobile PC Gaming", style = MaterialTheme.typography.titleLarge)
                Text("v0.1.0 • protótipo", style = MaterialTheme.typography.bodySmall)
            }
        }
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(COTL_NAME, style = MaterialTheme.typography.titleMedium)
                Text("Steam AppID $COTL_APP_ID", style = MaterialTheme.typography.bodySmall)
                val status = when (vm.ownership) {
                    1 -> "✅ Na sua biblioteca Steam"
                    0 -> "❌ Não encontrado na sua biblioteca"
                    else -> "Posse não verificada"
                }
                Text(status)
                if (vm.steamId == null) Text("Conecte sua conta na aba Conta para verificar a posse.")
                Button(
                    onClick = { vm.checkOwnership() },
                    enabled = vm.steamId != null && vm.apiKey.isNotBlank() && !vm.busy,
                ) { Text(if (vm.busy) "Verificando…" else "Verificar posse na Steam") }

                HorizontalDivider()
                Text("Perfil automático: ${vm.profile.name}")
                Text("Escala de resolução: ${vm.scale}%")
                Slider(
                    value = vm.scale.toFloat(),
                    onValueChange = { vm.scale = it.roundToInt() },
                    valueRange = 40f..100f,
                )
                Text("Meta de FPS")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(35, 40, 60).forEach { f ->
                        FilterChip(
                            selected = vm.fpsTarget == f,
                            onClick = { vm.fpsTarget = f },
                            label = { Text("$f") },
                        )
                    }
                }
                OutlinedButton(onClick = { vm.saveGameSettings() }) { Text("Salvar configurações") }

                HorizontalDivider()
                Button(onClick = {}, enabled = false) { Text("Jogar") }
                Text(
                    "Indisponível: o motor Wine/Box64/DXVK ainda não está incluído nesta versão.",
                    style = MaterialTheme.typography.bodySmall,
                )
                vm.message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            }
        }
    }
}

@Composable
fun DiagnosticsScreen(vm: AppViewModel) {
    val d = vm.device
    Page {
        Text("Diagnóstico do aparelho", style = MaterialTheme.typography.titleLarge)
        Text("SoC: ${d.soc}")
        Text("Android (API): ${d.android}")
        Text("Tela: ${d.screen}")
        Text("Perfil gráfico sugerido: ${vm.profile.name} (${vm.profile.scale}%)")
        HorizontalDivider()
        Text("Relatório de compatibilidade — $COTL_NAME", style = MaterialTheme.typography.titleMedium)
        vm.checks.forEach { c ->
            val mark = when (c.level) { Level.OK -> "✅"; Level.WARN -> "⚠️"; Level.FAIL -> "❌" }
            Text("$mark ${c.title}: ${c.detail}")
        }
        Text(
            "Limiares são heurísticas iniciais, ainda não calibradas em aparelhos reais.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
fun AccountScreen(vm: AppViewModel) {
    val ctx = LocalContext.current
    var manual by rememberSaveable { mutableStateOf("") }
    var key by rememberSaveable { mutableStateOf(vm.apiKey) }
    Page {
        Text("Conta Steam", style = MaterialTheme.typography.titleLarge)
        if (vm.steamId != null) {
            Text("Conectado • SteamID64 ${vm.steamId}")
            OutlinedButton(onClick = { vm.logout(); key = "" }) { Text("Desconectar") }
        } else {
            Text("O login acontece no site oficial da Steam, no navegador. O app nunca vê sua senha.")
            Button(onClick = { vm.startLogin(ctx) }, enabled = !vm.busy) { Text("Entrar com a Steam") }
            Text("Se o navegador não voltar ao app, informe seu SteamID64 (17 dígitos):")
            OutlinedTextField(
                value = manual, onValueChange = { manual = it },
                label = { Text("SteamID64") }, singleLine = true,
            )
            OutlinedButton(onClick = { vm.setManualSteamId(manual) }) { Text("Usar este ID") }
        }
        HorizontalDivider()
        Text("Chave da Web API (opcional)", style = MaterialTheme.typography.titleMedium)
        Text(
            "Necessária para verificar a posse do jogo. Gere a sua em steamcommunity.com/dev/apikey " +
                "e deixe a lista de jogos do perfil pública. Fica salva só neste aparelho.",
            style = MaterialTheme.typography.bodySmall,
        )
        OutlinedTextField(
            value = key, onValueChange = { key = it },
            label = { Text("Chave de API") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
        )
        Button(onClick = { vm.saveApiKey(key) }) { Text("Salvar chave") }
        vm.message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
    }
}

@Composable
fun HistoryScreen(vm: AppViewModel) {
    val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
    Page {
        Text("Histórico", style = MaterialTheme.typography.titleLarge)
        if (vm.history.isEmpty()) Text("Nada ainda.")
        vm.history.forEach { (t, text) ->
            Text("${fmt.format(Date(t))} — $text", color = Color.Unspecified)
        }
    }
}
