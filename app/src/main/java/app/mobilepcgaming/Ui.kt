package app.mobilepcgaming

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlowCard(
    modifier: Modifier = Modifier,
    accent: Color = C.Purple,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF2B1357), Color(0xFF150B2A))))
            .border(1.5.dp, accent.copy(alpha = 0.85f), shape),
        content = content,
    )
}

@Composable
fun Pill(text: String, icon: ImageVector? = null) {
    val shape = RoundedCornerShape(50)
    Row(
        Modifier.clip(shape).background(Color(0x553B1D7A)).border(1.dp, C.Purple.copy(alpha = 0.6f), shape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(14.dp), tint = C.Text)
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = C.Text)
    }
}

@Composable
fun ActionButton(
    text: String,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = C.Purple, contentColor = Color.White,
            disabledContainerColor = Color(0xFF3A2A55), disabledContentColor = C.Muted,
        ),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun Wordmark(size: TextUnit = 28.sp) {
    Row {
        Text("Fox", fontSize = size, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic, color = Color.White)
        Text("HUB", fontSize = size, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic, color = C.Lilac)
    }
}

@Composable
fun Avatar(size: Int) {
    Image(
        painterResource(R.drawable.logo), null,
        Modifier.size(size.dp).clip(CircleShape).border(1.5.dp, C.Purple, CircleShape),
    )
}

@Composable
fun Page(wide: Boolean, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(if (wide) 24.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (wide) 16.dp else 14.dp),
        content = content,
    )
}

@Composable
fun SectionTitle(text: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = C.Lilac, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = C.Text)
    }
}

@Composable
fun MessageBar(vm: AppViewModel) {
    val m = vm.message ?: return
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.clip(shape).background(Color(0x333B1D7A)).border(1.dp, C.Lilac.copy(alpha = 0.6f), shape)
            .clickable { vm.message = null }.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Info, null, tint = C.Lilac, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(m, color = C.Text, fontSize = 14.sp)
    }
}

data class InfoText(val title: String, val body: String)

@Composable
fun InfoDialog(info: InfoText, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Entendi", color = C.Lilac) } },
        title = { Text(info.title, fontWeight = FontWeight.Bold) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) { Text(info.body) } },
        containerColor = C.Card,
        titleContentColor = C.Text,
        textContentColor = C.Text,
    )
}
