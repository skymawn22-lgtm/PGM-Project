#!/usr/bin/env bash
# Aplica a marca FoxHUB sobre o código do GameNative (GPL-3.0). Uso: overlay.sh <pasta-do-gamenative> <pasta-foxhub>
set -euo pipefail
GN="$1"; FX="$2"
RES="$GN/app/src/main/res"

# Nome do app (todas as traduções)
grep -rl 'name="app_name">GameNative<' "$RES" | xargs sed -i 's#name="app_name">GameNative<#name="app_name">FoxHUB<#'
grep -rl 'name="login_app_name">GameNative<' "$RES" | xargs sed -i 's#name="login_app_name">GameNative<#name="login_app_name">FoxHUB<#'

# Ícone: logo da raposa sobre fundo roxo escuro
cp "$FX/foxhub_fg.png" "$RES/drawable-nodpi/foxhub_fg.png" 2>/dev/null || { mkdir -p "$RES/drawable-nodpi"; cp "$FX/foxhub_fg.png" "$RES/drawable-nodpi/foxhub_fg.png"; }
for n in ic_launcher ic_launcher_round; do
cat > "$RES/mipmap-anydpi-v26/$n.xml" <<'X'
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/foxhub_bg"/>
    <foreground android:drawable="@drawable/foxhub_fg"/>
</adaptive-icon>
X
done
cat > "$RES/values/foxhub_colors.xml" <<'X'
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="foxhub_bg">#2A0628</color>
</resources>
X
# Banners + logo + patches de código
mkdir -p "$GN/app/src/main/java/app/gamenative/foxhub"
cp "$FX/FoxHubBanners.kt" "$GN/app/src/main/java/app/gamenative/foxhub/FoxHubBanners.kt"
cp "$FX/foxhub_logo.png" "$RES/drawable-nodpi/foxhub_logo.png"
python3 "$FX/patch.py" "$GN"
echo "FoxHUB overlay aplicado"
