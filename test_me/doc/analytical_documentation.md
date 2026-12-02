# Analytická dokumentácia aplikácie Test me

## 1. Úvod a cieľ aplikácie
**Test me** je moderná mobilná aplikácia pre Android postavená na frameworku **Jetpack Compose** a architektúre **Material 3**. Hlavným cieľom aplikácie je umožniť používateľom importovať, vytvárať, spravovať a absolvovať interaktívne testy z ľubovoľných tém prostredníctvom JSON formátu. 

Aplikácia podporuje tradičné testy s výberom z viacerých možností (ABC / Testová ABC) aj pokročilé **otvorené otázky vyhodnocované pomocou umelej inteligencie (AI)** s podporou hlasového diktovania.

---

## 2. Architektúra a štruktúra projektového kódu
Projekt dodržiava moderné štandardy Android vývoja:
- **UI Vrstva:** Jetpack Compose, Material 3, plne reaktívne stavové riadenie (`remember`, `mutableStateOf`).
- **Navigácia:** Vlastný stavový router (`Screen` sealed interface) s plynulými prechodmi (`Crossfade`).
- **Úložisko dát:** Lokálne súborové úložisko (`context.filesDir/tests/`) a SharedPreferences pre nastavenia.

### Kľúčové balíky a komponenty:
- `com.example.testme.model`: Dátové modely `Question`, `TestFolder`, `QuestionType`.
- `com.example.testme.data`: 
  - `TestRepository`: Správa a perzistencia testov v lokálnom úložisku.
  - `AnswerEvaluator`: Sémantické vyhodnocovanie otvorených otázok s podporou synonymiky a bez diakritiky.
  - `AppSettings` & `AppStrings`: Správa dynamickej lokalizácie a farebných tém.
- `com.example.testme.ui.screens`: Hlavné obrazovky (`HomeScreen`, `FolderDetailScreen`, `QuizScreen`, `QuizResultScreen`).
- `com.example.testme.ui.dialogs`: Konfiguračné a editačné modály (`ImportJsonDialog`, `EditFolderDialog`, `AddQuestionDialog`, `EditQuestionDialog`, `SettingsDialog`, `VoiceDictationDialog`).

---

## 3. Dátový model a perzistencia
### 3.1 Formát JSON vstupu
Aplikácia prijíma dáta v štruktúrovanom JSON formáte:
```json
{
  "title": "Názov testu",
  "description": "Popis témy",
  "questions": [
    {
      "id": "1",
      "type": "multiple_choice",
      "text": "Aké je hlavné mesto Slovenska?",
      "options": ["Košice", "Bratislava", "Žilina", "Nitra"],
      "correctIndex": 1
    },
    {
      "id": "2",
      "type": "open",
      "text": "Vysvetlite pojem fotosyntéza.",
      "sampleAnswer": "Proces premeny svetelnej energie na chemickú.",
      "keywords": ["svetlo", "energia", "chemicka"]
    }
  ]
}
```

### 3.2 Lokálne úložisko
Všetky importované alebo vytvorené testy sú automaticky perzistované vo forme `.json` súborov v adresári `context.filesDir/tests/`. Tým je zaručené, že dáta zostanú zachované aj po reštartovaní alebo vypnutí aplikácie.

---

## 4. Kľúčové funkcionality

### 4.1 Správa priečinkov a otázok (CRUD)
- **Import:** Možnosť nahrať JSON súbor zo zariadenia alebo ho vložiť cez textový dialóg.
- **Zdieľanie:** Každý test v zozname obsahuje tlačidlo na okamžité skopírovanie kompletnej JSON štruktúry do schránky.
- **Editácia skupiny:** Dlhým podržaním (long-press) na karte priečinka je možné upraviť jeho názov a popis.
- **Správa otázok:** Dlhým podržaním na ľubovoľnú otázku v zozname sa otvorí kontextové menu s možnosťou **Upraviť** alebo **Odstrániť**.

### 4.2 Kvízový režim (Mini test)
- Umožňuje spustiť test výberom počtu otázok pomocou **horizontálneho rolovania (`LazyRow`)**.
- Výber otázok do testu je **vždy náhodný** (`shuffled().take(count)`).
- **Okamžitá spätná väzba:** Pri ABC otázkach sa po kliknutí na odpoveď okamžite zobrazí správnosť (zelená/červená).

### 4.3 AI Vyhodnocovanie otvorených otázok (`AnswerEvaluator`)
- Umožňuje používateľovi písať odpovede vlastnými slovami.
- **Sémantická a synonymická analýza:**
  - Ignoruje diakritiku (napr. *Varšava* vs *Varsava*).
  - Rozpoznáva multilingválne synonymá (napr. *Varsava*, *Warsaw*, *Warszawa*).
  - Využíva fuzzy Levenshteinovu vzdialenosť pre toleranciu preklepov.
- Vrací percentuálnu zhodu (0 – 100 %), stav správnosti a podrobný AI komentár.

### 4.4 Hlasové diktovanie s pauzou (`VoiceDictationDialog`)
- Využíva natívne API `SpeechRecognizer` pre diktovanie reči na text v reálnom čase (`sk-SK`, `cs-CZ`, `en-US`).
- **Nepretržité nahrávanie:** Mikrofón zostáva aktívny bez automatického vypínania pri tichu.
- **Tlačidlo Pozastaviť / Pokračovať:** Umožňuje nahrávanie kedykoľvek pozastaviť a znova obnoviť bez zatvorenia modalu.
- **Upraviteľný text:** Rozpoznaný text sa zobrazuje v živom náhľade (`OutlinedTextField`), kde ho môže používateľ ručne mazať alebo upravovať.

### 4.5 Lokalizácia a nastavenia (`AppStrings`, `AppSettings`)
- **Živá zmena nastavení:** Zmeny farebného režimu (Systém / Svetlý / Tmavý) a jazyka (Slovenčina / Čeština / English) sa uplatňujú **okamžite v reálnom čase**.
- **Lokalizácia rozhrania:** Všetky aplikačné popisy a tlačidlá sa prispôsobia zvolenému jazyku (texty otázok definované používateľom zostávajú zachované).

### 4.6 Adaptívne rozvrhnutie pre mobily a tablety
- **`LazyVerticalGrid`:** Zoznam priečinkov a otázok sa na mobilných zariadeniach zobrazuje v 1 stĺpci a na tabletoch sa automaticky rozkladá do 2 až 3 stĺpcov podľa dostupnej šírky displeja (`minSize = 300.dp` / `340.dp`).
- **Obmedzenie šírky (`widthIn`):** Modály a testové karty využívajú optimálne obmedzenia šírky, aby neboli na veľkých tabletových obrazovkách natiahnuté a neprehľadné.

---

## 5. Návrhy na zlepšenie a budúci rozvoj (10 návrhov)

1. **Integrácia On-Device LLM (ML Kit GenAI Prompt API / Gemini Nano):**
   - Nahradiť pravidlové a sémantické hodnotenie plnohodnotným lokálnym jazykovým modelom Gemini Nano spusteným priamo na čipe telefónu pre ešte prirodzenejšie hodnotenie otvorených odpovedí bez pripojenia na internet.

2. **História a Štatistiky výsledkov (Analytics & Progress Tracking):**
   - Vytvorenie dedikovanej obrazovky so štatistikami, grafmi úspešnosti v čase, priemerným časom odpovedania a prehľadom tém, v ktorých robí používateľ najčastejšie chyby.

3. **Algoritmus inteligentného opakovania (Spaced Repetition / Leitnerov systém):**
   - Implementácia algoritmu, ktorý používateľovi prednostne ponúka tie otázky, na ktoré v minulosti odpovedal nesprávne, čím sa zvýši efektivita učenia.

4. **Cloudová synchronizácia a záloha (Firebase / Google Drive):**
   - Možnosť prihlásiť sa používateľským účtom a zálohovať svoje vytvorené testové priečinky do cloudu s automatickou synchronizáciou medzi smartfónom a tabletom.

5. **Export a Import do iných formátov (PDF, CSV, Anki):**
   - Pridanie podpory pre export vyhodnoteného testu do PDF dokumentu (vhodné pre učiteľov/študentov) a import kartičiek z populárnych študijných platforiem ako Anki, Quizlet alebo CSV tabuliek.

6. **Časový limit na test a jednotlivé otázky (Timer & Exam Mode):**
   - Voliteľné nastavenie odpočítavania času (napr. 30 sekúnd na otázku alebo 15 minút na celý test) pre reálnu simuláciu školských a štátnicových skúšok.

7. **Multimediálne otázky (Obrázky a Zvukové ukážky):**
   - Rozšírenie JSON dátového modelu o polia `imageUrl` a `audioUrl`, čo umožní vytvárať geografické poznávačky, anatomické schematické testy alebo jazykové počúvacie testy.

8. **Súťažný Multiplayer režim (Live Quiz / Bluetooth & Local Wi-Fi):**
   - Možnosť prepojiť dve alebo viaceré zariadenia cez lokálnu sieť alebo Bluetooth a súťažiť v odpovedaní na otázky v reálnom čase na rýchlosť.

9. **Kategórie, Štítky a Farebné rozlíšenie priečinkov:**
   - Pridanie štítkov (napr. *Škola*, *Práca*, *Jazyky*), filtrovania a možnosti zvoliť si vlastnú farbu alebo ikonu pre každý testový priečinok.

10. **Widgety na plochu (Android AppWidget / Glance):**
    - Vytvorenie widgetu "Otázka dňa" na domovskú obrazovku Androidu, ktorý používateľovi počas dňa pasívne zobrazuje náhodné otázky z jeho priečinkov pre rýchle precvičovanie.
