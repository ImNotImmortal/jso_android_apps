# Jazyky a Lokalizácia (Language & i18n)

Dokumentácia pre systém lokalizácie a správy jazykov v hre **To Survive Valhalla**.

Súbor v kóde: `com/example/tosurvivevalhalla/language/LanguageManager.kt`

---

## 🌐 Podporované Jazyky (`GameLanguage`)

Kódový základ využíva **Angličtinu** ako hlavný jazyk. Hra podporuje 4 možnosti:

1. **`SYSTEM` (Podľa systému):** Automaticky deteguje jazyk zariadenia cez `Locale.getDefault().language`. Ak je zariadenie v slovenčine, zvolí Slovenčinu; ak v češtine, Češtinu; inak Angličtinu.
2. **`SLOVAK` (Slovenčina)**
3. **`CZECH` (Čeština)**
4. **`ENGLISH` (English)**

---

## 🛠️ Správa a Preklad v Kóde (`LanguageManager`)

* Preklad sa získava volaním:
  ```kotlin
  LanguageManager.getString(StringKey.PAUSE_TITLE)
  ```
* Podporuje argumenty a formátovanie:
  ```kotlin
  LanguageManager.getString(StringKey.SURVIVED_TIME, "02:15")
  ```
* Zmena jazyka nastaví `LanguageManager.currentLanguage = newLanguage`. Preklad v celom rozhraní sa **okamžite zmení v aktuálnom ráme**.

---

## 🎛️ Okno Nastavení (Settings Modal)

* V Pause menu pribudlo tlačidlo **"SETTINGS" / "NASTAVENIA"**.
* Po kliknutí sa otvorí modal nastavení so 4 tlačidlami jazykov a tlačidlom **"BACK" / "SPÄŤ"**.
* Práve zvolený jazyk je zvýraznený **zlatým pozadím a rámikom**.
