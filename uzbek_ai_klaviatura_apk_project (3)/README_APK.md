# Aqlli O‘zbekcha Klaviatura — O‘rnatiladigan Android APK Loyihasi

Ushbu loyiha **100% oflayn**, **internetsiz**, real `InputMethodService` asosidagi mustaqil Android klaviaturasi.

## Yangi qo‘shilgan yaxshilanishlar
- `assets/keyboard.html` — barcha tashqi CDN (`tailwindcss`, `fonts.googleapis`) olib tashlandi; WebView darhol oflayn yuklanadi.
- **Parol maydoni himoyasi** (`onImeSetInputType`) — parol yozilayotganda avto-tuzatish va AI xotira saqlash avtomatik to‘xtatiladi.
- **Native Android vibratsiya** (`HapticFeedbackConstants.KEYBOARD_TAP`).
- **Adaptive Launcher Icon** (`ic_launcher.xml` qorong‘u Liquid Glass uslubida).
- **MainActivity sinov oynasi** — holat indikatorlari va native `EditText` test maydoni.
- **GitHub Actions avtomatik APK yig‘uvchi** (`.github/workflows/build-apk.yml`).

## Haqiqiy `.apk` olishning 2 usuli

### 1-usul: Android Studio orqali (kompyuterda)
1. ZIP arxivni ochib **Android Studio** da papkani tanlang.
2. Gradle sinxronizatsiyasi tugagach: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
3. Tayyor fayl: `app/build/outputs/apk/debug/app-debug.apk`.

### 2-usul: GitHub Actions orqali (Android Studio o‘rnatmasdan, bepul!)
1. GitHub’da yangi repository oching va ushbu arxiv ichidagi fayllarni yuklang.
2. **Actions → Build Android APK → Run workflow** ni bosing.
3. ~2 daqiqada tayyor **`app-debug.apk`** faylini yuklab olib telefoningizga o‘rnating.
