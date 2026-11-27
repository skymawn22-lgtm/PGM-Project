package app.mobilepcgaming

import android.app.Application
import android.content.Context
import android.net.Uri
import android.webkit.CookieManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)

    val device: DeviceInfo = Diagnostics.collect(app)
    val checks: List<Check> = Diagnostics.checks(device)
    val profile: Profile = Diagnostics.autoProfile(device)

    var steamId by mutableStateOf(store.steamId)
        private set
    var apiKey by mutableStateOf(store.apiKey)
        private set
    var ownership by mutableIntStateOf(store.ownership(COTL_APP_ID))
        private set
    var history by mutableStateOf(store.history().reversed())
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)

    var scale by mutableIntStateOf(store.scale(COTL_APP_ID, profile.scale))
    var fpsTarget by mutableIntStateOf(store.fps(COTL_APP_ID))

    private fun log(text: String) {
        store.addHistory(text)
        history = store.history().reversed()
    }

    var loginOpen by mutableStateOf(false)
        private set

    fun startLogin() {
        message = null
        loginOpen = true
    }

    /** Chamado pela tela de login: uri = resposta da Steam, null = usuário fechou. */
    fun onLoginResult(uri: Uri?) {
        loginOpen = false
        if (uri != null) handleSteamCallback(uri)
    }

    private fun handleSteamCallback(uri: Uri) {
        viewModelScope.launch {
            busy = true
            val id = SteamAuth.verify(uri)
            busy = false
            if (id != null) {
                store.steamId = id
                steamId = id
                message = "Conta Steam conectada."
                log("Conta Steam conectada")
            } else {
                message = "Não foi possível validar o login com a Steam."
            }
        }
    }

    fun setManualSteamId(id: String) {
        val clean = id.trim()
        if (Regex("^\\d{17}$").matches(clean)) {
            store.steamId = clean
            steamId = clean
            message = "SteamID64 salvo (sem login). Posse só pode ser verificada com chave de API."
            log("SteamID64 informado manualmente")
        } else {
            message = "SteamID64 inválido: use 17 dígitos."
        }
    }

    fun saveApiKey(key: String) {
        val clean = key.trim()
        store.apiKey = clean
        apiKey = clean
        message = if (clean.isEmpty()) "Chave removida." else "Chave salva neste aparelho."
    }

    fun checkOwnership() {
        val id = steamId ?: return
        if (apiKey.isBlank()) { message = "Informe sua chave de API na aba Conta."; return }
        viewModelScope.launch {
            busy = true
            when (val r = SteamApi.checkOwnership(id, apiKey, COTL_APP_ID)) {
                is OwnResult.Owned -> {
                    store.setOwnership(COTL_APP_ID, 1); ownership = 1
                    message = "$COTL_NAME encontrado na sua biblioteca."
                    log("Posse de $COTL_NAME confirmada")
                }
                is OwnResult.NotFound -> {
                    store.setOwnership(COTL_APP_ID, 0); ownership = 0
                    message = "Não encontrado. Compre o jogo na Steam ou deixe a lista de jogos pública."
                    log("Posse de $COTL_NAME não encontrada")
                }
                is OwnResult.Error -> message = "Falha na verificação: ${r.msg}"
            }
            busy = false
        }
    }

    fun saveGameSettings() {
        store.saveSettings(COTL_APP_ID, scale, fpsTarget)
        message = "Configurações salvas."
        log("Configurações de $COTL_NAME salvas: $scale% / alvo $fpsTarget FPS")
    }

    fun logout() {
        store.clearAccount()
        try { CookieManager.getInstance().removeAllCookies(null) } catch (_: Exception) {}
        steamId = null
        apiKey = ""
        ownership = -1
        message = "Conta desconectada."
        log("Conta desconectada")
    }
}
