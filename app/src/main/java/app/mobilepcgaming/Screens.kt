package app.mobilepcgaming

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val NAV: List<Pair<ImageVector, String>> = listOf(
    Icons.Filled.Home to "Início",
    Icons.Filled.Apps to "Biblioteca",
    Icons.Filled.Build to "Diagnóstico",
    Icons.Filled.Settings to "Ajustes",
)

@Composable
fun AppRoot(vm: AppViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Surface(color = Color.Transparent, contentColor = C.Text) {
        BoxWithConstraints(
            Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(C.Bg2, C.Bg))),
        ) {
            val wide = maxWidth >= 600.dp
            if (wide) {
                Row(Modifier.fillMaxSize()) {
                    Sidebar(tab) { tab = it }
                    Box(Modifier.weight(1f).fillMaxHeight()) { Content(tab, vm, true) { tab = it } }
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f).fillMaxWidth()) { Content(tab, vm, false) { tab = it } }
                    BottomBar(tab) { tab = it }
                }
            }
            if (vm.loginOpen) SteamLoginScreen { vm.onLoginResult(it) }
        }
    }
}

@Composable
private fun Content(tab: Int, vm: AppViewModel, wide: Boolean, go: (Int) -> Unit) {
    when (tab) {
        0 -> HomeScreen(vm, wide, go)
        1 -> LibraryScreen(vm, wide)
        2 -> DiagnosticsScreen(vm, wide)
        else -> SettingsScreen(vm, wide)
    }
}

@Composable
private fun BottomBar(tab: Int, onTab: (Int) -> Unit) {
    NavigationBar(containerColor = C.Bar) {
        NAV.forEachIndexed { i, (icon, label) ->
            NavigationBarItem(
                selected = tab == i,
                onClick = { onTab(i) },
                icon = { Icon(icon, null) },
                label = { Text(label, fontSize = 11.sp, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White, selectedTextColor = Color.White,
                    indicatorColor = C.Purple,
                    unselectedIconColor = C.Muted, unselectedTextColor = C.Muted,
                ),
            )
        }
    }
}

@Composable
private fun Sidebar(tab: Int, onTab: (Int) -> Unit) {
    Column(
        Modifier.width(210.dp).fillMaxHeight().background(C.Bar)
            .verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(44)
            Spacer(Modifier.width(10.dp))
            Wordmark(24.sp)
        }
        Spacer(Modifier.height(14.dp))
        NAV.forEachIndexed { i, (icon, label) ->
            val sel = tab == i
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(if (sel) C.Purple else Color.Transparent)
                    .clickable { onTab(i) }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, null, tint = if (sel) Color.White else C.Muted, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text(label, color = if (sel) Color.White else C.Muted, fontWeight = FontWeight.Medium)
            }
        }
        Spacer(Modifier.height(20.dp))
        Icon(Icons.Filled.Pets, null, tint = C.Purple.copy(alpha = 0.5f), modifier = Modifier.size(56.dp))
    }
}

@Composable
private fun StatusChip(vm: AppViewModel, onClick: () -> Unit) {
    val on = vm.steamId != null
    val shape = RoundedCornerShape(50)
    Row(
        Modifier.clip(shape).background(Color(0x33FFFFFF)).border(1.dp, C.Purple.copy(alpha = 0.6f), shape)
            .clickable { onClick() }.padding(start = 4.dp, top = 4.dp, bottom = 4.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(30)
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(9.dp).clip(CircleShape).background(if (on) C.Green else C.Muted))
        Spacer(Modifier.width(6.dp))
        Text(if (on) "Steam conectada" else "Steam desconectada", fontSize = 12.sp, color = C.Text, maxLines = 1)
    }
}

@Composable
private fun HeroCard(
    badge: String,
    title: String,
    accent: String?,
    desc: String?,
    button: String,
    modifier: Modifier = Modifier,
    buttonEnabled: Boolean = true,
    onClick: () -> Unit,
    art: @Composable () -> Unit,
) {
    GlowCard(modifier) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1.35f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(badge)
                Text(
                    buildAnnotatedString {
                        append(title)
                        if (accent != null) {
                            append(" ")
                            withStyle(SpanStyle(color = C.Lilac)) { append(accent) }
                        }
                    },
                    fontSize = 21.sp, lineHeight = 25.sp, fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic, color = C.Text,
                )
                if (desc != null) Text(desc, color = C.Muted, fontSize = 14.sp, lineHeight = 18.sp)
                ActionButton(button, Icons.Filled.PlayArrow, buttonEnabled, onClick = onClick)
            }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { art() }
        }
    }
}

@Composable
private fun HomeScreen(vm: AppViewModel, wide: Boolean, go: (Int) -> Unit) {
    var info by remember { mutableStateOf<InfoText?>(null) }
    info?.let { InfoDialog(it) { info = null } }
    val on = vm.steamId != null

    val idInfo = InfoText(
        "Como encontrar seu Steam ID?",
        "Abra seu perfil na Steam. Se o endereço terminar em /profiles/ seguido de 17 números, " +
            "esse número é o seu SteamID64. Se terminar em /id/seunome, cole o endereço em steamid.io " +
            "para ver o número.\n\nO jeito mais simples é tocar em “Entrar com a Steam”: o app descobre o ID sozinho.",
    )
    val verifyInfo = InfoText(
        "Como funciona a verificação",
        "O app só libera um jogo depois de confirmar que ele está na sua biblioteca Steam. " +
            "A confirmação usa a Web API oficial da Steam, com a sua chave de API e a lista de jogos do perfil pública.",
    )

    Page(wide) {
        if (!wide) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Avatar(44)
                Spacer(Modifier.width(8.dp))
                Wordmark(26.sp)
                Spacer(Modifier.weight(1f))
                StatusChip(vm) { go(3) }
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                StatusChip(vm) { go(3) }
            }
        }
        Column {
            Text("Bem-vindo de volta,", fontSize = if (wide) 24.sp else 26.sp, fontWeight = FontWeight.Bold, color = C.Text)
            Text("Jogador!", fontSize = if (wide) 36.sp else 44.sp, fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic, color = C.Lilac)
        }
        MessageBar(vm)

        val connect: @Composable (Modifier) -> Unit = { m ->
            HeroCard(
                badge = "Guia rápido",
                title = if (on) "Sua conta Steam está" else "Como conectar sua conta Steam",
                accent = if (on) "conectada!" else "ao app?",
                desc = if (on) "SteamID ${vm.steamId}" else "Faça isso direto no app, em poucos toques!",
                button = if (on) "Ver conta" else "Entrar com a Steam",
                modifier = m,
                onClick = { if (on) go(3) else vm.startLogin() },
            ) {
                Image(
                    painterResource(R.drawable.logo), null,
                    Modifier.size(if (wide) 130.dp else 110.dp).clip(RoundedCornerShape(26.dp))
                        .border(2.dp, C.Lilac, RoundedCornerShape(26.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        val step2: @Composable (Modifier) -> Unit = { m ->
            HeroCard(
                badge = "2 · Tutorial", title = "Como encontrar seu Steam ID?",
                accent = null, desc = "Descubra de forma simples e rápida.",
                button = "Ver instruções", modifier = m, onClick = { info = idInfo },
            ) {
                Column(
                    Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0x663B1D7A)).padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Filled.Link, null, tint = C.Lilac, modifier = Modifier.size(28.dp))
                    Text("Steam ID", fontSize = 12.sp, color = C.Muted)
                    Text(vm.steamId?.let { it.take(6) + "…" } ?: "7656119…", fontSize = 13.sp,
                        fontWeight = FontWeight.Bold, color = C.Text)
                }
            }
        }
        val step3: @Composable (Modifier) -> Unit = { m ->
            HeroCard(
                badge = "3 · Importante", title = "Entenda como funciona a verificação de jogos",
                accent = null, desc = "O app só libera jogos que estão na sua conta Steam.",
                button = "Saiba mais", modifier = m, onClick = { info = verifyInfo },
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Icon(Icons.Filled.VerifiedUser, null, tint = C.Lilac, modifier = Modifier.size(84.dp))
                    Icon(Icons.Filled.CheckCircle, null, tint = C.Green,
                        modifier = Modifier.size(32.dp).background(C.Bg, CircleShape))
                }
            }
        }

        if (wide) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    connect(Modifier.fillMaxWidth())
                    Row(
                        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        step2(Modifier.weight(1f).fillMaxHeight())
                        step3(Modifier.weight(1f).fillMaxHeight())
                    }
                }
                StatusPanel(vm, Modifier.width(250.dp))
            }
        } else {
            connect(Modifier.fillMaxWidth())
            step2(Modifier.fillMaxWidth())
            step3(Modifier.fillMaxWidth())
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Info, null, tint = C.Lilac, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text("Mais ajuda", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = C.Text)
        }
        val faq = InfoText(
            "Perguntas frequentes",
            "Preciso de chave de API?\nSó para verificar a posse dos jogos. Gere a sua em steamcommunity.com/dev/apikey.\n\n" +
                "Meu login Steam fica salvo no app?\nA senha é digitada na página oficial da Steam e o app não a guarda. " +
                "Só o seu SteamID fica salvo neste aparelho.\n\nPor que o botão Jogar está desativado?\n" +
                "O motor Wine/Box64/DXVK ainda não foi incluído nesta versão.",
        )
        val support = InfoText(
            "Suporte",
            "Encontrou um problema? Abra uma issue em github.com/skymawn22-lgtm/PGM-Project ou descreva o que aconteceu no chat.",
        )
        val tips = InfoText(
            "Dicas e truques",
            "• Deixe a lista de jogos do seu perfil Steam como pública para a verificação funcionar.\n" +
                "• Se o aparelho esquentar, reduza a escala de resolução na Biblioteca.\n" +
                "• Veja a aba Diagnóstico para saber se o seu aparelho atende aos requisitos.",
        )
        val helps = listOf(
            Triple(Icons.Filled.MenuBook, "Perguntas frequentes", faq),
            Triple(Icons.Filled.Headset, "Suporte", support),
            Triple(Icons.Filled.Lightbulb, "Dicas e truques", tips),
        )
        if (wide) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                helps.forEach { (ic, t, d) -> HelpTile(ic, t, Modifier.weight(1f)) { info = d } }
            }
        } else {
            helps.forEach { (ic, t, d) -> HelpTile(ic, t, Modifier.fillMaxWidth()) { info = d } }
        }
        Disclaimer()
    }
}

@Composable
private fun HelpTile(icon: ImageVector, text: String, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier.clip(shape).background(Color(0x442B1357)).border(1.dp, C.Purple.copy(alpha = 0.7f), shape)
            .clickable { onClick() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = C.Lilac, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, fontWeight = FontWeight.SemiBold, color = C.Text)
    }
}

@Composable
private fun Disclaimer() {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).border(1.dp, C.Purple.copy(alpha = 0.6f), shape).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Info, null, tint = C.Lilac, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            "Lembre-se: o app não vende, distribui ou fornece jogos. Ele apenas identifica os jogos associados à sua conta Steam.",
            fontSize = 12.sp, color = C.Muted, lineHeight = 16.sp,
        )
    }
}

@Composable
private fun StatusRow(icon: ImageVector, tint: Color, title: String, sub: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, color = C.Text, fontSize = 15.sp)
            Text(sub, color = C.Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun StatusPanel(vm: AppViewModel, modifier: Modifier) {
    GlowCard(modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Status da biblioteca", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = C.Text)
            HorizontalDivider(color = C.Purple.copy(alpha = 0.4f))
            if (vm.steamId != null)
                StatusRow(Icons.Filled.CheckCircle, C.Green, "Conta Steam vinculada", "SteamID ${vm.steamId}")
            else
                StatusRow(Icons.Filled.Warning, C.Amber, "Conta Steam", "Não conectada")
            HorizontalDivider(color = C.Purple.copy(alpha = 0.4f))
            StatusRow(
                Icons.Filled.SportsEsports, C.Lilac, "Jogos verificados",
                if (vm.ownership == 1) "1 jogo" else "0 jogos",
            )
            HorizontalDivider(color = C.Purple.copy(alpha = 0.4f))
            StatusRow(Icons.Filled.Refresh, C.Lilac, "Perfil sugerido", "${vm.profile.name} (${vm.profile.scale}%)")
        }
    }
}

@Composable
private fun LibraryScreen(vm: AppViewModel, wide: Boolean) {
    Page(wide) {
        SectionTitle("Seus jogos", Icons.Filled.SportsEsports)
        MessageBar(vm)
        val game: @Composable (Modifier) -> Unit = { m -> GameCard(vm, m) }
        val perf: @Composable (Modifier) -> Unit = { m -> PerformanceCard(vm, m) }
        if (wide) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                game(Modifier.weight(1f)); perf(Modifier.weight(1f))
            }
        } else {
            game(Modifier.fillMaxWidth()); perf(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun GameCard(vm: AppViewModel, modifier: Modifier) {
    GlowCard(modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(84.dp).clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF7A1B1B), Color(0xFF3B1D7A)))),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Filled.SportsEsports, null, tint = Color.White, modifier = Modifier.size(44.dp)) }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(COTL_NAME, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = C.Text)
                    Text("Steam AppID $COTL_APP_ID", fontSize = 12.sp, color = C.Muted)
                }
            }
            val (txt, col, ic) = when (vm.ownership) {
                1 -> Triple("Propriedade verificada", C.Green, Icons.Filled.CheckCircle)
                0 -> Triple("Não encontrado na sua biblioteca", C.Red, Icons.Filled.Warning)
                else -> Triple("Posse ainda não verificada", C.Muted, Icons.Filled.Info)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(ic, null, tint = col, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(txt, color = col, fontWeight = FontWeight.SemiBold)
            }
            if (vm.steamId == null) Text("Conecte sua conta na aba Ajustes para verificar.", color = C.Muted, fontSize = 13.sp)
            else if (vm.apiKey.isBlank()) Text("Informe sua chave de API na aba Ajustes.", color = C.Muted, fontSize = 13.sp)
            ActionButton(
                if (vm.busy) "Verificando…" else "Verificar posse na Steam", Icons.Filled.Refresh,
                enabled = vm.steamId != null && vm.apiKey.isNotBlank() && !vm.busy,
                modifier = Modifier.fillMaxWidth(),
            ) { vm.checkOwnership() }
            ActionButton("Jogar", Icons.Filled.PlayArrow, enabled = false, modifier = Modifier.fillMaxWidth()) {}
            Text(
                "Indisponível: o motor Wine/Box64/DXVK ainda não está incluído nesta versão.",
                fontSize = 12.sp, color = C.Muted,
            )
        }
    }
}

@Composable
private fun PerformanceCard(vm: AppViewModel, modifier: Modifier) {
    GlowCard(modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Ajustes de desempenho", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = C.Text)
            Text("Perfil automático: ${vm.profile.name}", color = C.Muted, fontSize = 13.sp)
            Text("Escala de resolução: ${vm.scale}%", color = C.Text)
            Slider(
                value = vm.scale.toFloat(),
                onValueChange = { vm.scale = it.roundToInt() },
                valueRange = 40f..100f,
                colors = SliderDefaults.colors(thumbColor = C.Lilac, activeTrackColor = C.Purple),
            )
            Text("Meta de FPS", color = C.Text)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(35, 40, 60).forEach { f ->
                    FilterChip(
                        selected = vm.fpsTarget == f,
                        onClick = { vm.fpsTarget = f },
                        label = { Text("$f") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = C.Purple, selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
            ActionButton("Salvar configurações", modifier = Modifier.fillMaxWidth()) { vm.saveGameSettings() }
        }
    }
}

@Composable
private fun DiagnosticsScreen(vm: AppViewModel, wide: Boolean) {
    val d = vm.device
    Page(wide) {
        SectionTitle("Diagnóstico do aparelho", Icons.Filled.Build)
        val device: @Composable (Modifier) -> Unit = { m ->
            GlowCard(m) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Seu aparelho", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = C.Text)
                    Text("SoC: ${d.soc}", color = C.Text)
                    Text("Android (API): ${d.android}", color = C.Text)
                    Text("Tela: ${d.screen}", color = C.Text)
                    Text("Perfil sugerido: ${vm.profile.name} (${vm.profile.scale}%)", color = C.Text)
                }
            }
        }
        val report: @Composable (Modifier) -> Unit = { m ->
            GlowCard(m) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Compatibilidade — $COTL_NAME", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = C.Text)
                    vm.checks.forEach { c ->
                        val (ic, col) = when (c.level) {
                            Level.OK -> Icons.Filled.CheckCircle to C.Green
                            Level.WARN -> Icons.Filled.Warning to C.Amber
                            Level.FAIL -> Icons.Filled.Close to C.Red
                        }
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(ic, null, tint = col, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(c.title, fontWeight = FontWeight.SemiBold, color = C.Text, fontSize = 14.sp)
                                Text(c.detail, color = C.Muted, fontSize = 12.sp)
                            }
                        }
                    }
                    Text(
                        "Limiares são heurísticas iniciais, ainda não calibradas em aparelhos reais.",
                        fontSize = 11.sp, color = C.Muted,
                    )
                }
            }
        }
        if (wide) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                device(Modifier.weight(1f)); report(Modifier.weight(1.4f))
            }
        } else {
            device(Modifier.fillMaxWidth()); report(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SettingsScreen(vm: AppViewModel, wide: Boolean) {
    var manual by rememberSaveable { mutableStateOf("") }
    var key by rememberSaveable { mutableStateOf(vm.apiKey) }
    val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

    Page(wide) {
        SectionTitle("Ajustes", Icons.Filled.Settings)
        MessageBar(vm)

        val account: @Composable (Modifier) -> Unit = { m ->
            GlowCard(m) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Conta Steam", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = C.Text)
                    if (vm.steamId != null) {
                        StatusRow(Icons.Filled.CheckCircle, C.Green, "Conectada", "SteamID64 ${vm.steamId}")
                        OutlinedButton(onClick = { vm.logout(); key = "" }) { Text("Desconectar", color = C.Text) }
                    } else {
                        Text(
                            "O login abre a página oficial da Steam aqui dentro do app. " +
                                "O endereço (steamcommunity.com) aparece no topo.",
                            color = C.Muted, fontSize = 13.sp,
                        )
                        ActionButton(
                            "Entrar com a Steam", Icons.Filled.Link, enabled = !vm.busy,
                            modifier = Modifier.fillMaxWidth(),
                        ) { vm.startLogin() }
                        HorizontalDivider(color = C.Purple.copy(alpha = 0.4f))
                        Text("Ou informe seu SteamID64 (17 dígitos):", color = C.Muted, fontSize = 13.sp)
                        OutlinedTextField(
                            value = manual, onValueChange = { manual = it },
                            label = { Text("SteamID64") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedButton(onClick = { vm.setManualSteamId(manual) }) { Text("Usar este ID", color = C.Text) }
                    }
                }
            }
        }
        val apiKey: @Composable (Modifier) -> Unit = { m ->
            GlowCard(m) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Chave da Web API (opcional)", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = C.Text)
                    Text(
                        "Necessária para verificar a posse do jogo. Gere a sua em steamcommunity.com/dev/apikey " +
                            "e deixe a lista de jogos do perfil pública. Fica salva só neste aparelho.",
                        color = C.Muted, fontSize = 13.sp,
                    )
                    OutlinedTextField(
                        value = key, onValueChange = { key = it },
                        label = { Text("Chave de API") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ActionButton("Salvar chave", modifier = Modifier.fillMaxWidth()) { vm.saveApiKey(key) }
                }
            }
        }
        if (wide) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                account(Modifier.weight(1f)); apiKey(Modifier.weight(1f))
            }
        } else {
            account(Modifier.fillMaxWidth()); apiKey(Modifier.fillMaxWidth())
        }

        GlowCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Histórico", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = C.Text)
                if (vm.history.isEmpty()) Text("Nada ainda.", color = C.Muted)
                vm.history.take(15).forEach { (t, text) ->
                    Text("${fmt.format(Date(t))} — $text", color = C.Muted, fontSize = 13.sp)
                }
            }
        }
    }
}
