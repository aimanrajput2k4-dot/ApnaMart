# Apna Mart — Grocery Delivery App 🛒

A premium grocery delivery platform with **three separate views**:

- 🛒 **Customer View** — Browse & shop fresh groceries, place orders, track deliveries
- 🛵 **Rider View** — Manage assigned deliveries, update order status, track earnings
- ⚙️ **Owner / Admin View** — Full control: edit every product, category, order, rider, coupon & broadcast promos

---

## 🌐 Web App (Shareable Link)

A fully functional **web version** of Apna Mart is deployed on Zaro. Anyone can open the link — customers can shop directly, and owner/rider views are protected by a passcode.

- **Shareable link**: open the Zaro app named **"Apna Mart — Owner / Rider / Customer"** from your workspace's Apps tab, then click the **Share** button to copy the public URL and send it to anyone.
- **Owner / Rider passcode**: `2026`
- **Data**: All products, categories, orders, riders, coupons and broadcasts are stored in editable `.table` files under `/apna-mart-data/` — any change the owner makes in the app is instantly persisted and visible to customers.

---

## 📱 Android Source Project (Kotlin + Jetpack Compose)

This zip also contains the original Android source (the AI Studio project) with **all build-breaking errors fixed**:

### 🐛 Bugs Fixed
1. **Wrong Gemini model name** — the code called `gemini-3.5-flash:generateContent`, which doesn't exist. Changed to `gemini-1.5-flash:generateContent`. (See `app/src/main/java/com/example/data/api/GeminiService.kt`.)
2. **google-services plugin required a missing `google-services.json`** — the Firebase plugin caused Gradle sync/build failures. Removed the `google-services` plugin and the Firebase BOM/dependencies that depended on it, since the app doesn't actually use Firebase Auth / Firestore / AppCheck. Gemini is called directly via Retrofit.
3. **Signing config for release** — as noted in the original README, remove the `signingConfig = signingConfigs.getByName("debugConfig")` line from `app/build.gradle.kts` before running a release build (kept for debug builds).

### 🚀 Run Locally
Prerequisites: [Android Studio](https://developer.android.com/studio) (Iguana or newer) + JDK 17.

1. Unzip and open the folder in Android Studio.
2. Let Gradle sync. Approve any suggested platform / SDK downloads.
3. Create a file named `.env` in the project root (next to `.env.example`) and put:
   ```
   GEMINI_API_KEY=your_real_api_key_here
   ```
   (Get a key at https://aistudio.google.com/apikey — the AI Assistant tab uses it. Without it the app just shows a friendly "offline mode" message.)
4. Plug in an Android device or start an emulator (API 24+) and hit **Run**.

### 🔐 Owner / Rider Access (Android)
Same passcode as the web app: **`2026`**
Tap Profile tab → App View Custody card → Rider / Admin → enter passcode.

---

## 🗂️ Project Structure

```
apna-mart/
├─ app/                         # Android app module
│  ├─ build.gradle.kts          # Module build config (Firebase removed, Gemini model fixed)
│  └─ src/main/
│     ├─ AndroidManifest.xml
│     ├─ java/com/example/
│     │  ├─ MainActivity.kt              # Nav shell (Customer / Rider / Admin)
│     │  ├─ data/
│     │  │  ├─ model/Entities.kt         # Room entities
│     │  │  ├─ db/AppDatabase.kt         # Room database
│     │  │  ├─ db/AppDaos.kt             # DAOs
│     │  │  ├─ repository/               # Business logic + seed data
│     │  │  └─ api/GeminiService.kt      # Gemini REST client (model fixed)
│     │  └─ ui/
│     │     ├─ theme/                    # Compose theme (green + orange)
│     │     ├─ viewmodel/                # Single AndroidViewModel
│     │     └─ screens/                  # All screens (Customer/Rider/Admin + AI + Profile)
│     └─ res/                             # Drawables, launcher icons, colors, strings
├─ build.gradle.kts             # Top-level (google-services removed)
├─ gradle/libs.versions.toml    # Version catalog
├─ settings.gradle.kts
├─ ADMIN_GUIDE.md               # Owner walkthrough (still applies to Android)
└─ README.md                    # This file
```

---

## 🎯 Feature Summary

| Feature | Customer | Rider | Owner |
|---|---|---|---|
| Browse products | ✓ | — | ✓ |
| Search & filter by category | ✓ | — | ✓ |
| Add to cart / place order | ✓ | — | — |
| Apply promo code | ✓ | — | — |
| Track order live | ✓ | — | ✓ |
| Update assigned order status | — | ✓ | ✓ |
| See earnings & delivery history | — | ✓ | ✓ |
| Add / edit / delete products | — | — | ✓ |
| Manage categories | — | — | ✓ |
| Manage riders | — | — | ✓ |
| Create promo codes | — | — | ✓ |
| Broadcast push notifications | — | — | ✓ |

---

## 📤 Sharing

To share the web version with anyone:
1. Open **Zaro** (https://app.zaro.ai).
2. Go to the **Apps** tab.
3. Find **Apna Mart — Owner / Rider / Customer**.
4. Click the **Share** button on the app to generate a public link. Send it to your teammates, testers, or customers.

That's it — no install needed, works in any browser.
