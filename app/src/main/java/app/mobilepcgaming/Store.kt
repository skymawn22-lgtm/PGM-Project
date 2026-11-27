package app.mobilepcgaming

import android.content.Context
import android.content.SharedPreferences

/** Armazenamento local (privado do app). Nada sai do aparelho. */
class Store(context: Context) {
    private val p: SharedPreferences =
        context.getSharedPreferences("mpcg", Context.MODE_PRIVATE)

    var steamId: String?
        get() = p.getString("steamId", null)
        set(v) { p.edit().putString("steamId", v).apply() }

    var apiKey: String
        get() = p.getString("apiKey", "") ?: ""
        set(v) { p.edit().putString("apiKey", v).apply() }

    /** -1 = não verificado, 0 = não encontrado, 1 = possui */
    fun ownership(appId: Int): Int = p.getInt("own_$appId", -1)
    fun setOwnership(appId: Int, v: Int) { p.edit().putInt("own_$appId", v).apply() }

    fun scale(appId: Int, default: Int): Int = p.getInt("scale_$appId", default)
    fun fps(appId: Int): Int = p.getInt("fps_$appId", 40)
    fun saveSettings(appId: Int, scale: Int, fps: Int) {
        p.edit().putInt("scale_$appId", scale).putInt("fps_$appId", fps).apply()
    }

    fun history(): List<Pair<Long, String>> {
        val raw = p.getString("history", "") ?: ""
        return raw.lines().filter { it.contains("|") }.mapNotNull { line ->
            val i = line.indexOf('|')
            val t = line.substring(0, i).toLongOrNull()
            if (t == null) null else t to line.substring(i + 1)
        }
    }

    fun addHistory(text: String) {
        val clean = text.replace("\n", " ")
        val lines = (p.getString("history", "") ?: "").lines().filter { it.isNotBlank() }
        val updated = (lines + "${System.currentTimeMillis()}|$clean").takeLast(50)
        p.edit().putString("history", updated.joinToString("\n")).apply()
    }

    fun clearAccount() {
        p.edit().remove("steamId").remove("apiKey").remove("own_$COTL_APP_ID").apply()
    }
}
