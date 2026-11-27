package app.gamenative.foxhub

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gamenative.R

private val Purple = Color(0xFF7C3AED)
private val Lilac = Color(0xFFB66DFF)
private val TextC = Color(0xFFF6EEFF)
private val Muted = Color(0xFFB9A6D6)

private data class Guide(val icon: ImageVector, val badge: String, val title: String, val body: String)

private val GUIDES = listOf(
    Guide(
        Icons.Filled.Link, "Passo 1 · Conta", "Entre com sua conta Steam",
        "Abra a aba Steam e toque em Entrar. Prefira o QR code: você aprova no app Steam do celular e não digita senha aqui.",
    ),
    Guide(
        Icons.Filled.Download, "Passo 2 · Jogar", "Baixe e jogue",
        "Escolha um jogo, toque em Instalar e aguarde o download. No primeiro jogo o app baixa o motor (Proton), " +
            "que tem centenas de MB: use Wi‑Fi. Depois é só tocar em Jogar.",
    ),
    Guide(
        Icons.Filled.VerifiedUser, "Importante", "Só jogos da sua conta",
        "O FoxHUB só baixa jogos que estão na sua biblioteca Steam. Ele não vende, não distribui e não fornece jogos.",
    ),
)

private val HELP = listOf(
    Triple(
        Icons.Filled.MenuBook, "Perguntas frequentes",
        "Preciso de chave de API?\nNão. Só da sua conta Steam.\n\nMinha senha fica salva?\nNo login por QR code você não digita senha no app.\n\n" +
            "O jogo não abre ou fica lento?\nO desempenho depende do aparelho. Chips Snapdragon (GPU Adreno) costumam ir melhor.",
    ),
    Triple(
        Icons.Filled.Headset, "Suporte",
        "Encontrou um problema? Descreva o que aconteceu (qual tela e qual mensagem apareceu) no chat onde você me pediu o app, " +
            "ou abra uma issue em github.com/skymawn22-lgtm/PGM-Project.",
    ),
    Triple(
        Icons.Filled.Lightbulb, "Dicas e truques",
        "• Se o download parar: confira o Wi‑Fi e o espaço livre (3 GB ou mais), feche e abra o app e toque em Jogar de novo. " +
            "O download continua de onde parou.\n• Deixe a lista de jogos do seu perfil Steam como pública.\n" +
            "• Se o aparelho esquentar, reduza a resolução nas configurações do jogo.",
    ),
)

@Composable
fun FoxHubBanners(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("foxhub", Context.MODE_PRIVATE) }
    var hidden by remember { mutableStateOf(prefs.getBoolean("hide_banners", false)) }
    var info by remember { mutableStateOf<Pair<String, String>?>(null) }
    val wide = LocalConfiguration.current.screenWidthDp >= 700

    info?.let { (t, b) ->
        AlertDialog(
            onDismissRequest = { info = null },
            confirmButton = { TextButton(onClick = { info = null }) { Text("Entendi", color = Lilac) } },
            title = { Text(t, fontWeight = FontWeight.Bold) },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) { Text(b) } },
            containerColor = Color(0xFF1B0F30),
            titleContentColor = TextC,
            textContentColor = TextC,
        )
    }

    Column(modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(R.drawable.foxhub_logo), null,
                Modifier.size(44.dp).clip(CircleShape).border(1.5.dp, Purple, CircleShape),
            )
            Spacer(Modifier.width(10.dp))
            Row {
                Text("Fox", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic, color = Color.White)
                Text("HUB", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic, color = Lilac)
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = {
                hidden = !hidden
                prefs.edit().putBoolean("hide_banners", hidden).apply()
            }) { Text(if (hidden) "Mostrar guias" else "Ocultar guias", color = Lilac, fontSize = 12.sp) }
        }
        if (!hidden) {
            Column {
                Text("Bem-vindo de volta,", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextC)
                Text("Jogador!", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic, color = Lilac)
            }
            if (wide) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GUIDES.forEach { GuideCard(it, Modifier.weight(1f)) }
                }
            } else {
                GUIDES.forEach { GuideCard(it, Modifier.fillMaxWidth()) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Info, null, tint = Lilac, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Mais ajuda", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextC)
            }
            if (wide) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HELP.forEach { (ic, t, b) -> HelpTile(ic, t, Modifier.weight(1f)) { info = t to b } }
                }
            } else {
                HELP.forEach { (ic, t, b) -> HelpTile(ic, t, Modifier.fillMaxWidth()) { info = t to b } }
            }
        }
    }
}

@Composable
private fun GuideCard(g: Guide, modifier: Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier.clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF2B1357), Color(0xFF150B2A))))
            .border(1.5.dp, Purple.copy(alpha = 0.85f), shape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val pill = RoundedCornerShape(50)
            Text(
                g.badge, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextC,
                modifier = Modifier.clip(pill).background(Color(0x553B1D7A)).border(1.dp, Purple.copy(alpha = 0.6f), pill)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            Text(g.title, fontSize = 19.sp, lineHeight = 23.sp, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic, color = TextC)
            Text(g.body, fontSize = 13.sp, lineHeight = 17.sp, color = Muted)
        }
        Spacer(Modifier.width(12.dp))
        Icon(g.icon, null, tint = Lilac, modifier = Modifier.size(48.dp))
    }
}

@Composable
private fun HelpTile(icon: ImageVector, text: String, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier.clip(shape).background(Color(0x442B1357)).border(1.dp, Purple.copy(alpha = 0.7f), shape)
            .clickable { onClick() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Lilac, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, fontWeight = FontWeight.SemiBold, color = TextC)
    }
}
