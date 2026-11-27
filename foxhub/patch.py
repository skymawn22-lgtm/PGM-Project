#!/usr/bin/env python3
"""Aplica as alterações do FoxHUB no código do GameNative (commit fixo). Falha alto se algo não casar."""
import re, sys
GN = sys.argv[1]

def edit(path, fn):
    p = f"{GN}/{path}"
    s = open(p, encoding="utf-8").read()
    n = fn(s)
    assert n != s, f"sem alteração em {path}"
    open(p, "w", encoding="utf-8").write(n)

def sub1(s, old, new):
    assert s.count(old) == 1, f"trecho não único/ausente: {old[:60]!r} ({s.count(old)})"
    return s.replace(old, new)

# 1) Paleta roxa FoxHUB
COLORS = {
    "customBackground": "0A0510", "customCard": "120A20", "customPrimary": "7C3AED",
    "customSecondary": "2A1848", "customMuted": "2A1848", "customAccent": "B66DFF",
    "PluviaPrimary": "7C3AED", "PluviaBackground": "0A0510", "PluviaSurface": "1B0F30",
    "PluviaSurfaceElevated": "2A1848", "PluviaCard": "120A20", "PluviaSecondary": "2A1848",
    "PluviaCyan": "B66DFF", "PluviaPurple": "A855F7", "PluviaPink": "EF4444", "PluviaBorder": "4C2A85",
}
def recolor(s):
    for name, hexv in COLORS.items():
        s, n = re.subn(rf"(val {name} = Color\()0x[0-9A-Fa-f]{{8}}(\))", rf"\g<1>0xFF{hexv}\g<2>", s)
        assert n == 1, f"cor {name}: {n}"
    return s
edit("app/src/main/java/app/gamenative/ui/theme/Color.kt", recolor)

# 2) Download robusto: retomada (Range), timeouts curtos, tentativas, progresso correto
NEW_FETCH = '''suspend fun fetchFile(
            url: String,
            dest: File,
            onProgress: (Float) -> Unit,
        ) = withContext<Unit>(Dispatchers.IO) {
            val tmp = File(dest.absolutePath + ".part")
            val client = SteamUtils.http.newBuilder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(45, TimeUnit.SECONDS)
                .build()
            var lastError: Exception? = null
            for (attempt in 1..4) {
                try {
                    val have = if (tmp.exists()) tmp.length() else 0L
                    val reqB = Request.Builder().url(url)
                    if (have > 0) reqB.header("Range", "bytes=$have-")
                    client.newCall(reqB.build()).execute().use { rsp ->
                        if (rsp.code == 416) {
                            tmp.delete()
                            error("HTTP 416")
                        }
                        check(rsp.isSuccessful) { "HTTP ${rsp.code}" }
                        val body = rsp.body ?: error("empty body")
                        val resumed = rsp.code == 206
                        val offset = if (resumed) have else 0L
                        val total = if (body.contentLength() > 0) body.contentLength() + offset else -1L
                        java.io.FileOutputStream(tmp, resumed).use { out ->
                            body.byteStream().copyTo(out, 64 * 1024) { read ->
                                onProgress(
                                    if (total > 0) (offset + read).toFloat() / total
                                    else app.gamenative.utils.LOADING_PROGRESS_UNKNOWN,
                                )
                            }
                        }
                        if (total > 0 && tmp.length() != total) error("incomplete download")
                    }
                    if (!tmp.renameTo(dest)) {
                        tmp.copyTo(dest, overwrite = true)
                        tmp.delete()
                    }
                    return@withContext
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                    Timber.w(e, "Download attempt $attempt failed for $url")
                    val m = e.message ?: ""
                    if (m.startsWith("HTTP 4") && m != "HTTP 416" && m != "HTTP 408" && m != "HTTP 429") break
                    delay(2000L * attempt)
                }
            }
            throw lastError ?: IOException("download failed: $url")
        }

        '''
def fetch(s):
    a = s.index("suspend fun fetchFile(\n")
    b = s.index("suspend fun fetchFileWithFallback(")
    assert s.count("suspend fun fetchFile(\n") == 1
    return s[:a] + NEW_FETCH + s[b:]
edit("app/src/main/java/app/gamenative/service/SteamService.kt", fetch)

# 3) Banners no topo da biblioteca
LP = "app/src/main/java/app/gamenative/ui/screen/library/components/LibraryListPane.kt"
def lp(s):
    s = sub1(s, "                        ) {\n                            items(\n                                count = state.appInfoList.size,",
        "                        ) {\n                            item(key = \"FOXHUB_BANNERS\", span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {\n"
        "                                app.gamenative.foxhub.FoxHubBanners()\n                            }\n"
        "                            items(\n                                count = state.appInfoList.size,")
    s = sub1(s, "listState.animateScrollToItem(targetOfScroll, -100)", "listState.animateScrollToItem(targetOfScroll + 1, -100)")
    return s
edit(LP, lp)

# 4) Banners também na tela de "entre na sua conta"
SP = "app/src/main/java/app/gamenative/ui/screen/library/components/LibrarySourceNotLoggedInSplash.kt"
def sp(s):
    s = sub1(s, "import androidx.compose.foundation.background\n",
        "import androidx.compose.foundation.background\nimport androidx.compose.foundation.rememberScrollState\nimport androidx.compose.foundation.verticalScroll\n")
    s = sub1(s, "            .background(MaterialTheme.colorScheme.surface)\n            .padding(32.dp),\n        horizontalAlignment = Alignment.CenterHorizontally,\n        verticalArrangement = Arrangement.Center,\n    ) {\n",
        "            .background(MaterialTheme.colorScheme.surface)\n            .verticalScroll(rememberScrollState())\n            .padding(start = 16.dp, end = 16.dp, top = 88.dp, bottom = 32.dp),\n        horizontalAlignment = Alignment.CenterHorizontally,\n        verticalArrangement = Arrangement.Top,\n    ) {\n"
        "        app.gamenative.foxhub.FoxHubBanners()\n        Spacer(modifier = Modifier.height(24.dp))\n")
    return s
edit(SP, sp)
print("patch ok")
