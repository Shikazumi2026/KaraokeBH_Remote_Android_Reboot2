
# Karaoke BH Remote (Android) — Reboot Starter

WebView que abre **o mesmo `remote.html`** do seu servidor (`server.js`).

## Como usar
1. **Clone** este projeto no Android Studio (Hedgehog+).  
2. Gere o **Gradle Wrapper** se não existir (**Android Studio faz isso automaticamente**).  
3. Rode **Run ▶** para instalar no dispositivo.
4. No app: menu **⋮ → Configurar URL** e informe `http://<IP_DO_PC>:8787/remote.html`.

> Dica: deixe `DEFAULT_REMOTE_URL` vazio (força configurar) ou troque no código por um IP padrão da sua LAN.

## Requisitos
- JDK 17, AGP 8.5.x, Kotlin 1.9.x
- `usesCleartextTraffic=true` + `INTERNET` já configurados no Manifest.

## CI (Debug)
- Workflow **Android CI (Debug)**: `push`/`PR` em `main` e **Run workflow** manual.  
- Artifact: `app-debug.apk`.

## Estrutura
- `app/src/main/java/com/karaokebh/remote/MainActivity.kt` — WebView + Dialog de URL
- `app/src/main/res/layout/activity_main.xml` — Toolbar + WebView
- `app/src/main/res/menu/main_menu.xml` — Ações: Configurar URL / Recarregar

---

> Caso queira **modo offline (assets)** com o `remote.html` empacotado, seguimos no **PR 2**.
