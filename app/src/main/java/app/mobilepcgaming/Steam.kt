package app.mobilepcgaming

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

const val COTL_APP_ID = 1313140
const val COTL_NAME = "Cult of the Lamb"

/** Login via Steam OpenID 2.0 (mecanismo oficial). A senha é digitada só no site da Steam. */
object SteamAuth {
    private const val ENDPOINT = "https://steamcommunity.com/openid/login"
    /** Endereço https interceptado dentro do WebView; nunca é carregado de fato. */
    const val RETURN_TO = "https://skymawn22-lgtm.github.io/PGM-Project/steam-callback"
    private val idRegex = Regex("^https://steamcommunity\\.com/openid/id/(\\d{17})$")

    fun loginUri(): Uri = Uri.parse(ENDPOINT).buildUpon()
        .appendQueryParameter("openid.ns", "http://specs.openid.net/auth/2.0")
        .appendQueryParameter("openid.mode", "checkid_setup")
        .appendQueryParameter("openid.return_to", RETURN_TO)
        .appendQueryParameter("openid.realm", RETURN_TO)
        .appendQueryParameter("openid.identity", "http://specs.openid.net/auth/2.0/identifier_select")
        .appendQueryParameter("openid.claimed_id", "http://specs.openid.net/auth/2.0/identifier_select")
        .build()

    /** Confirma a resposta junto à Steam (check_authentication). Retorna o SteamID64 ou null. */
    suspend fun verify(data: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val claimed = data.getQueryParameter("openid.claimed_id") ?: return@withContext null
            val steamId = idRegex.find(claimed)?.groupValues?.get(1) ?: return@withContext null
            if (data.getQueryParameter("openid.return_to") != RETURN_TO) return@withContext null

            val names = data.queryParameterNames.filter { it.startsWith("openid.") }
            val body = names.joinToString("&") { name ->
                val value = if (name == "openid.mode") "check_authentication"
                else data.getQueryParameter(name) ?: ""
                URLEncoder.encode(name, "UTF-8") + "=" + URLEncoder.encode(value, "UTF-8")
            }
            val c = URL(ENDPOINT).openConnection() as HttpURLConnection
            c.requestMethod = "POST"
            c.doOutput = true
            c.connectTimeout = 10000
            c.readTimeout = 10000
            c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            c.outputStream.use { it.write(body.toByteArray()) }
            val reply = c.inputStream.bufferedReader().use { it.readText() }
            if (reply.contains("is_valid:true")) steamId else null
        } catch (e: Exception) {
            null
        }
    }
}

sealed class OwnResult {
    data object Owned : OwnResult()
    data object NotFound : OwnResult()
    data class Error(val msg: String) : OwnResult()
}

/** Web API oficial. Exige a chave do próprio usuário e perfil/jogos públicos. */
object SteamApi {
    suspend fun checkOwnership(steamId: String, key: String, appId: Int): OwnResult =
        withContext(Dispatchers.IO) {
            try {
                val url = URL(
                    "https://api.steampowered.com/IPlayerService/GetOwnedGames/v1/" +
                        "?key=" + URLEncoder.encode(key, "UTF-8") +
                        "&steamid=" + steamId +
                        "&include_appinfo=false&include_played_free_games=true"
                )
                val c = url.openConnection() as HttpURLConnection
                c.connectTimeout = 10000
                c.readTimeout = 15000
                val code = c.responseCode
                if (code == 401 || code == 403) return@withContext OwnResult.Error("Chave de API inválida ($code)")
                if (code !in 200..299) return@withContext OwnResult.Error("Erro HTTP $code")
                val text = c.inputStream.bufferedReader().use { it.readText() }
                val games = JSONObject(text).optJSONObject("response")?.optJSONArray("games")
                    ?: return@withContext OwnResult.NotFound
                for (i in 0 until games.length()) {
                    if (games.getJSONObject(i).optInt("appid") == appId) return@withContext OwnResult.Owned
                }
                OwnResult.NotFound
            } catch (e: Exception) {
                OwnResult.Error(e.message ?: "Erro de rede")
            }
        }
}
