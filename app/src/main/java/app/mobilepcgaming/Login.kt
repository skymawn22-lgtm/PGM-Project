package app.mobilepcgaming

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Login Steam (OpenID) numa janela dentro do app. O endereço real aparece no topo.
 * Quando a Steam redireciona para RETURN_TO, a resposta é capturada aqui (sem depender do navegador).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SteamLoginScreen(onResult: (Uri?) -> Unit) {
    BackHandler { onResult(null) }
    var host by remember { mutableStateOf("steamcommunity.com") }
    var loading by remember { mutableStateOf(true) }

    Column(Modifier.fillMaxSize().background(C.Bg)) {
        Row(
            Modifier.fillMaxWidth().background(C.Bar).padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onResult(null) }) {
                Icon(Icons.Filled.Close, "Fechar", tint = Color.White)
            }
            Icon(Icons.Filled.Lock, null, tint = C.Green, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(host, color = C.Text, fontSize = 14.sp, maxLines = 1)
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = C.Purple)
        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            val u = request.url
                            if (u.toString().startsWith(SteamAuth.RETURN_TO)) {
                                onResult(u)
                                return true
                            }
                            if (!request.isForMainFrame) return false
                            val h = u.host ?: ""
                            val ok = u.scheme == "https" &&
                                (h.endsWith("steamcommunity.com") || h.endsWith("steampowered.com"))
                            return !ok
                        }

                        override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                            loading = true
                            Uri.parse(url ?: "").host?.let { host = it }
                        }

                        override fun onPageFinished(view: WebView, url: String?) {
                            loading = false
                        }
                    }
                    loadUrl(SteamAuth.loginUri().toString())
                }
            },
        )
    }
}
