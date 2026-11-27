package app.mobilepcgaming

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.StatFs

data class DeviceInfo(
    val soc: String,
    val abi: String,
    val arm64: Boolean,
    val ramGb: Double,
    val freeGb: Double,
    val vulkan: Boolean,
    val android: Int,
    val screen: String,
    val adrenoLikely: Boolean,
)

enum class Level { OK, WARN, FAIL }
data class Check(val level: Level, val title: String, val detail: String)
data class Profile(val name: String, val scale: Int)

object Diagnostics {
    private const val GB = 1024.0 * 1024.0 * 1024.0

    fun collect(ctx: Context): DeviceInfo {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val stat = StatFs(ctx.filesDir.absolutePath)
        val dm = ctx.resources.displayMetrics
        val manu = if (Build.VERSION.SDK_INT >= 31) Build.SOC_MANUFACTURER else Build.MANUFACTURER
        val model = if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL else Build.HARDWARE
        val adreno = manu.contains("QTI", true) || manu.contains("Qualcomm", true) ||
            Build.HARDWARE.equals("qcom", true)
        return DeviceInfo(
            soc = "$manu $model".trim(),
            abi = Build.SUPPORTED_ABIS.joinToString(", "),
            arm64 = Build.SUPPORTED_64_BIT_ABIS.contains("arm64-v8a"),
            ramGb = mi.totalMem / GB,
            freeGb = stat.availableBytes / GB,
            vulkan = ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION),
            android = Build.VERSION.SDK_INT,
            screen = "${dm.widthPixels}x${dm.heightPixels}",
            adrenoLikely = adreno,
        )
    }

    /** Limiares iniciais (heurística). Serão calibrados com testes reais na Fase 5. */
    fun checks(d: DeviceInfo): List<Check> = listOf(
        if (d.arm64) Check(Level.OK, "Arquitetura ARM64", d.abi)
        else Check(Level.FAIL, "Arquitetura ARM64", "Não suportada: ${d.abi}"),
        when {
            d.ramGb >= 7.0 -> Check(Level.OK, "Memória RAM", "%.1f GB".format(d.ramGb))
            d.ramGb >= 5.0 -> Check(Level.WARN, "Memória RAM", "%.1f GB (justo para tradução x86 + jogo)".format(d.ramGb))
            else -> Check(Level.FAIL, "Memória RAM", "%.1f GB (insuficiente)".format(d.ramGb))
        },
        if (d.vulkan) Check(Level.OK, "Vulkan", "Suportado")
        else Check(Level.FAIL, "Vulkan", "Não detectado"),
        if (d.adrenoLikely) Check(Level.OK, "GPU", "Provável Adreno (compatível com Turnip)")
        else Check(Level.WARN, "GPU", "Provável não-Adreno: sem Turnip, desempenho tende a ser bem menor"),
        if (d.freeGb >= 10.0) Check(Level.OK, "Espaço livre", "%.1f GB".format(d.freeGb))
        else Check(Level.WARN, "Espaço livre", "%.1f GB (motor + jogo podem exigir mais)".format(d.freeGb)),
        Check(Level.FAIL, "Motor de compatibilidade", "Wine/Box64/DXVK ainda não incluídos nesta versão (Fase 2)"),
    )

    fun autoProfile(d: DeviceInfo): Profile = when {
        d.ramGb >= 10.5 && d.adrenoLikely && d.vulkan -> Profile("Alto", 100)
        d.ramGb >= 7.0 && d.vulkan -> Profile("Médio", 75)
        else -> Profile("Baixo", 50)
    }
}
