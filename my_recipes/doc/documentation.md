# Analytická Dokumentácia Aplikácie "Knižnica Receptov" 📖

## 1. Úvod a Účel Aplikácie
Aplikácia **Knižnica Receptov** je moderná mobilná aplikácia pre systém Android vyvinutá v systéme Jetpack Compose a jazyku Kotlin. Aplikácia slúži používateľom ako osobná kuchárska kniha pre prehľadnú správu, vyhľadávanie, tvorbu, úpravu, zdieľanie a import kuchárskych receptov.

### Hlavné ciele aplikácie:
- **Správa receptov:** Možnosť vytvárať, upravovať, mazať a uchovávať vlastné recepty.
- **Interaktívne vyhovovanie používateľom:** Inteligentné vyhľadávanie podľa názvu, kategórií aj ingrediencií s okamžitými návrhmi (autocomplete).
- **Integrovateľnosť s AI:** Unikátna integrácia s externými AI chatmi (ChatGPT, Claude, Gemini) pomocou univerzálneho promptu a JSON formátu na okamžitý import/export receptov.
- **Bohavé multimédiá:** Správa galérie fotiek pre každý recept, voľba vlastného emotikonu ikony a celoobrazovkový prehliadač fotiek s pokročilým gestom pinch-to-zoom.

---

## 2. Architektúra Aplikácie
Aplikácia dodržiava odporúčanú architektúru Google pre Android aplikácie **MVVM (Model-View-ViewModel)** so štruktúrou prúdov údajov Unidirectional Data Flow (UDF).

```
┌────────────────────────────────────────────────────────┐
│                   UI Layer (Views)                     │
│  RecipeScreen, RecipeCard, RecipeDetailSheet, ...      │
└──────────────────────────▲─────────────────────────────┘
                           │ StateFlow / Events
┌──────────────────────────┴─────────────────────────────┐
│                 ViewModel Layer                        │
│                 RecipeViewModel                        │
└──────────────────────────▲─────────────────────────────┘
                           │ Data Access
┌──────────────────────────┴─────────────────────────────┐
│                   Data Layer                           │
│  Recipe, RecipeStorage, SampleData, AppStrings         │
└────────────────────────────────────────────────────────┘
```

- **Model Layer:** Tradičné dátové triedy (`Recipe`), lokálne JSON úložisko (`RecipeStorage`) a vzorové údaje (`SampleData`).
- **ViewModel Layer:** `RecipeViewModel` uchováva stav aplikácie pomocou `StateFlow`, filtruje recepty, spravuje vyhľadávanie a spracováva používateľské akcie.
- **View Layer:** Deklaratívne Jetpack Compose komponenty reagujúce na stavy emitované z `RecipeViewModel`.

---

## 3. Dátový Model a Trvalé Úložisko

### 3.1 Dátový Model `Recipe`
Trieda [Recipe.kt](file:///C:/Users/janso/Documents/Github/jso_android_apps/my_recipes/app/src/main/java/com/example/my_recipes/data/Recipe.kt) reprezentuje jednotný model receptu:

| Atribút | Typ | Popis |
| :--- | :--- | :--- |
| `id` | `String` | Unikátny identifikátor receptu (UUID / timestamp) |
| `title` | `String` | Názov receptu |
| `categories` | `List<String>` | Zoznam priradených kategórií/tagov |
| `prepTimeMinutes` | `Int` | Čas prípravy v minútach |
| `difficulty` | `String` | Náročnosť (`Ľahké`, `Stredné`, `Náročné`) |
| `calories` | `Int` | Kalórie na 1 porciu (v kcal) |
| `servings` | `Int` | Počet porcií (predvolene 4) |
| `description` | `String` | Krátky popis receptu |
| `ingredients` | `List<String>` | Zoznam ingrediencií |
| `instructions` | `List<String>` | Postup prípravy (kroky) |
| `iconEmoji` | `String` | Emotikon ikona receptu |
| `photoUris` | `List<String>` | URIs uložených fotografií v lokálnej galérii |

### 3.2 Úložisko `RecipeStorage`
Trvalé uchovávanie údajov spracováva [RecipeStorage.kt](file:///C:/Users/janso/Documents/Github/jso_android_apps/my_recipes/app/src/main/java/com/example/my_recipes/data/RecipeStorage.kt):
- **JSON Persistencia:** Recepty sa serializujú do súboru `recipes_storage.json` v internom úložisku aplikácie (`context.filesDir`).
- **Správa Obrázkov:** Vybrané fotky z galérie zariadenia sa komprimujú a trvalo kopírujú do adresára `recipe_images/` v internom úložisku aplikácie.

---

## 4. Prehľad Užívateľského Rozhrania a Funkcionalít

### 4.1 Hlavná Obrazovka (`RecipeScreen` & `RecipeCard`)
- **Vyhľadávací panel:** `RecipeSearchBar` podporuje okamžitý autocomplete s filtrami podľa názvu, kategórie a ingrediencií. Po výbere návrhu sa zoznam zatvorí a klávesnica sa automaticky skryje.
- **Karty receptov ([RecipeCard.kt](file:///C:/Users/janso/Documents/Github/jso_android_apps/my_recipes/app/src/main/java/com/example/my_recipes/ui/components/RecipeCard.kt)):**
  - Kompaktný dizajn bez zbytočných tlačidiel pre maximálny priestor textu.
  - Zobrazenie ikony emotikonu (ak je vybraný) alebo prvej fotky ako náhľadu.
  - Zobrazenie kategórií, náročnosti, názvu a popisu.
  - Riadok meta atribútov na jednej línii: `Čas (min.)`, `Porcie` a `Kalórie (kcal)`.
  - **Gestá:** Krátke ťuknutie otvorí detail receptu, dlhé podržanie (Long Press) vyvolá potvrdzovací dialóg pre zmazanie receptu.

### 4.2 Detail Receptu (`RecipeDetailSheet`)
- Otvára sa ako interaktívny `ModalBottomSheet`.
- **Hlavička:** Zobrazuje dominantný náhľad ikony/fotky a tlačidlá akcií:
  - **Zdieľať (Share):** Generuje štruktúrovaný JSON receptu a kopíruje ho do schránky s Toast notifikáciou.
  - **Upraviť (Edit):** Otvára formulár pre úpravu.
  - **Zatvoriť (`X`):** Zavrie detail.
- **Informácie:** Prehľad času, počtu porcií, kalórií na porciu a galéria fotiek.
- **Interaktívne ingrediencie:** Zoznam ingrediencií s zaškrtávacími políčkami (Checkbox) pre pohodlné varenie.
- **Kroky postupu:** Číslované kroky prípravy.

### 4.3 Celoobrazovkový Prehliadač Fotiek (`FullScreenPhotoDialog`)
- **Gestá Zoomu:** Podpora pre dvoch-prstové gestá (pinch-to-zoom od 1.0x do 5.0x) so stredom priblíženia okolo fokálneho bodu prstov (`centroid`).
- **Posun (Pan):** Plynulý posun zväčšenej fotky s ohraničením okrajov obrazovky.
- **Double Tap:** Dvojité poklepanie priblíži fotku na 2.5x na dané miesto alebo ju zmenší späť na 1.0x.
- **Pager Integration:** Keď je fotka zväčšená, posúvanie stránok v Pageri sa automaticky pozastaví pre plynulý posun fotky.

### 4.4 Formulár Tvorby a Úpravy Receptu (`RecipeFormDialog`)
- **Tlačidlá pod hlavičkou:**
  - **`AI prompt`:** Skopíruje do schránky pripravený univerzálny prompt pre AI chat s Toast notifikáciou.
  - **`Načítať JSON`:** Otvorí modal pre vloženie JSON textu alebo zvyčajné načítanie zo schránky na 1-klik.
- **Práca s ikonami (Emotikony):**
  - Tlačidlo **`+`** otvára dialóg pre vloženie vlastného emotikonu z klávesnice zariadenia (s automatickým fokusom a vyvolaním klávesnice).
  - Vložený vlastný emotikon sa pridá do ponuky ikon receptu.
  - Opätovné kliknutie na zvolený emotikon ho vypne (odselectuje).
- **Správa galérie fotiek:**
  - Dlhé podržanie (Long Press) na ľubovoľnej fotke z galérie ju presunie na prvé miesto, nastaví ako hlavný náhľad receptu a vyvolá Toast notifikáciu.
- **Čas, porcie a kalórie:**
  - Prehľadný riadok s jednoslovnými popismi (`Čas`, `Porcie`, `Kalórie`) a vstavanými suffixmi (`min.`, `kcal`).

---

## 5. Integrácia s AI a JSON Dátová Výmena
Aplikácia umožňuje bezšvovú výmenu údajov s AI modelmi:
1. Používateľ vo formulári klikne na **AI prompt** (prompt sa skopíruje do schránky).
2. Vloží prompt do AI chatu (ChatGPT, Claude, Gemini...). Prompt inštruuje AI, aby:
   - Vygenerovala recept vo formáte JSON uzavretom v Markdown bloku kódu (```json ... ```) pre skopírovanie na 1-klik.
   - Odhadla počet porcií (`servings`) a vypočítala kalórie na 1 porciu (`calories`).
3. Vygenerovaný JSON používateľ skopíruje a v aplikácii klikne na **Načítať JSON** -> **Vložiť text zo schránky** -> **Načítať a vyplniť**.
4. Robustné parsovanie v `JsonImportModal` automaticky namapuje všetky polia (vrátane aliasov pre ingrediencie, postup, čas, kalórie či porcie) a vyplní celý formulár.

---

## 6. Lokalizácia a Témovanie
- **Lokalizácia ([AppStrings.kt](file:///C:/Users/janso/Documents/Github/jso_android_apps/my_recipes/app/src/main/java/com/example/my_recipes/ui/AppStrings.kt)):** Podpora pre slovenčinu (SK), češtinu (CS), angličtinu (EN) a automatickú detekciu podľa systému.
- **Témovanie (`ThemeMode`):** Podpora pre Svetlý režim, Tmavý režim a Predvolený systémový režim Material 3.

---

## 7. Technický Súhrn
- **Programovací jazyk:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **Asynchrónnosť:** Kotlin Coroutines & StateFlow
- **Nahrávanie obrázkov:** Coil (`coil.compose.AsyncImage`)
- **JSON Spracovanie:** `org.json`
- **Build System:** Gradle (AGP)
