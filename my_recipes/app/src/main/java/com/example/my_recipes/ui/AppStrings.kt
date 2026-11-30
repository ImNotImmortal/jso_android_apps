package com.example.my_recipes.ui

import java.util.Locale

class AppStrings(val langCode: String) {
    private val actualLang: String
        get() {
            if (langCode == "system") {
                val sys = Locale.getDefault().language.lowercase()
                return if (sys == "cs" || sys == "en") sys else "sk"
            }
            return langCode
        }

    val appTitle: String
        get() = when (actualLang) {
            "cs" -> "Knihovna receptů 📖"
            "en" -> "Recipe Library 📖"
            else -> "Knižnica receptov 📖"
        }

    val searchSubtitle: String
        get() = when (actualLang) {
            "cs" -> "Hledat podle názvu nebo surovin"
            "en" -> "Search by name or ingredients"
            else -> "Vyhľadaj podľa názvu alebo surovín"
        }

    val searchPlaceholder: String
        get() = when (actualLang) {
            "cs" -> "Hledat recept, ingredienci..."
            "en" -> "Search recipe, ingredient..."
            else -> "Hľadať recept, ingredienciu..."
        }

    val allCategory: String
        get() = when (actualLang) {
            "cs" -> "Všechny"
            "en" -> "All"
            else -> "Všetky"
        }

    fun translateCategory(cat: String): String {
        return when (cat.lowercase()) {
            "všetky", "všechny", "all" -> allCategory
            "tradičné", "tradiční", "traditional" -> when (actualLang) { "cs" -> "Tradiční"; "en" -> "Traditional"; else -> "Tradičné" }
            "polievky", "polévky", "soups" -> when (actualLang) { "cs" -> "Polévky"; "en" -> "Soups"; else -> "Polievky" }
            "hlavné jedlá", "hlavní jídla", "main dishes" -> when (actualLang) { "cs" -> "Hlavní jídla"; "en" -> "Main Dishes"; else -> "Hlavné jedlá" }
            "dezerty", "desserts" -> when (actualLang) { "cs" -> "Dezerty"; "en" -> "Desserts"; else -> "Dezerty" }
            "šaláty", "saláty", "salads" -> when (actualLang) { "cs" -> "Saláty"; "en" -> "Salads"; else -> "Šaláty" }
            "rýchle", "rychlé", "quick" -> when (actualLang) { "cs" -> "Rychlé"; "en" -> "Quick"; else -> "Rýchle" }
            "talianske", "italské", "italian" -> when (actualLang) { "cs" -> "Italské"; "en" -> "Italian"; else -> "Talianske" }
            else -> cat
        }
    }

    fun translateDifficulty(diff: String): String {
        return when (diff.lowercase()) {
            "ľahké", "lehké", "easy" -> when (actualLang) { "cs" -> "Lehké"; "en" -> "Easy"; else -> "Ľahké" }
            "stredné", "střední", "medium" -> when (actualLang) { "cs" -> "Střední"; "en" -> "Medium"; else -> "Stredné" }
            "náročné", "náročné / těžké", "hard" -> when (actualLang) { "cs" -> "Náročné"; "en" -> "Hard"; else -> "Náročné" }
            else -> diff
        }
    }

    val foundRecipes: (Int) -> String
        get() = { count ->
            when (actualLang) {
                "cs" -> "Nalezené recepty ($count)"
                "en" -> "Found recipes ($count)"
                else -> "Nájdené recepty ($count)"
            }
        }

    val noRecipesFound: String
        get() = when (actualLang) {
            "cs" -> "Nenalezeny žádné recepty"
            "en" -> "No recipes found"
            else -> "Nenašli sa žiadne recepty"
        }

    val tryDifferentSearch: String
        get() = when (actualLang) {
            "cs" -> "Zkus upravit vyhledávání nebo vybrat jinou kategorii"
            "en" -> "Try adjusting search or selecting another category"
            else -> "Skús upraviť vyhľadávanie alebo vybrať inú kategóriu"
        }

    val newRecipe: String
        get() = when (actualLang) { "cs" -> "Nový recept"; "en" -> "New recipe"; else -> "Nový recept" }

    val aiChef: String
        get() = when (actualLang) { "cs" -> "AI Šéf"; "en" -> "AI Chef"; else -> "AI Šéf" }

    val settings: String
        get() = when (actualLang) { "cs" -> "Nastavení"; "en" -> "Settings"; else -> "Nastavenia" }

    val ingredientsTitle: (Int) -> String
        get() = { size ->
            when (actualLang) {
                "cs" -> "Ingredience ($size)"
                "en" -> "Ingredients ($size)"
                else -> "Ingrediencie ($size)"
            }
        }

    val instructionsTitle: String
        get() = when (actualLang) { "cs" -> "Postup přípravy"; "en" -> "Preparation steps"; else -> "Postup prípravy" }

    val cancel: String
        get() = when (actualLang) { "cs" -> "Zrušit"; "en" -> "Cancel"; else -> "Zrušiť" }

    val save: String
        get() = when (actualLang) { "cs" -> "Uložit"; "en" -> "Save"; else -> "Uložiť" }

    val close: String
        get() = when (actualLang) { "cs" -> "Zavřít"; "en" -> "Close"; else -> "Zatvoriť" }

    val favorites: String
        get() = when (actualLang) { "cs" -> "Oblíbené"; "en" -> "Favorites"; else -> "Obľúbené" }

    val searchSuggestions: String
        get() = when (actualLang) { "cs" -> "Navrhované výsledky"; "en" -> "Suggested results"; else -> "Navrhované výsledky" }

    val searchBarPlaceholder: String
        get() = when (actualLang) {
            "cs" -> "Hledat recept, ingredienci..."
            "en" -> "Search recipe, ingredient..."
            else -> "Hľadať recept, ingredienciu..."
        }

    // Settings Dialog Strings
    val settingsTitle: String
        get() = when (actualLang) { "cs" -> "Nastavení aplikace ⚙️"; "en" -> "App Settings ⚙️"; else -> "Nastavenia aplikácie ⚙️" }

    val languageSection: String
        get() = when (actualLang) { "cs" -> "Jazyk aplikace"; "en" -> "App Language"; else -> "Jazyk aplikácie" }

    val themeSection: String
        get() = when (actualLang) { "cs" -> "Vzhled aplikace"; "en" -> "App Appearance"; else -> "Vzhľad aplikácie" }

    val themeSystem: String
        get() = when (actualLang) { "cs" -> "📱 Výchozí (podle systému)"; "en" -> "📱 Default (System)"; else -> "📱 Predvolený (podľa systému)" }

    val themeDark: String
        get() = when (actualLang) { "cs" -> "🌙 Tmavý režim"; "en" -> "🌙 Dark mode"; else -> "🌙 Tmavý režim" }

    val themeLight: String
        get() = when (actualLang) { "cs" -> "☀️ Světlý režim"; "en" -> "☀️ Light mode"; else -> "☀️ Svetlý režim" }

    val langSystem: String
        get() = when (actualLang) { "cs" -> "⚙️ Výchozí (systémový)"; "en" -> "⚙️ Default (System)"; else -> "⚙️ Predvolený (systémový)" }

    val langSlovak: String
        get() = when (actualLang) { "cs" -> "🇸🇰 Slovenština"; "en" -> "🇸🇰 Slovak"; else -> "🇸🇰 Slovenčina" }

    val langCzech: String
        get() = when (actualLang) { "cs" -> "🇨🇿 Čeština"; "en" -> "🇨🇿 Czech"; else -> "🇨🇿 Čeština" }

    val langEnglish: String
        get() = when (actualLang) { "cs" -> "🇬🇧 Angličtina"; "en" -> "🇬🇧 English"; else -> "🇬🇧 Angličtina" }

    val done: String
        get() = when (actualLang) { "cs" -> "Hotovo"; "en" -> "Done"; else -> "Hotovo" }

    // AI Chef Strings
    val aiTitle: String
        get() = when (actualLang) { "cs" -> "AI Šéfkuchař 👨‍🍳"; "en" -> "AI Chef 👨‍🍳"; else -> "AI Šéfkuchár 👨‍🍳" }

    val aiSubtitle: String
        get() = when (actualLang) { "cs" -> "Generátor receptů pomocí AI"; "en" -> "AI Recipe Generator"; else -> "Generátor receptov pomocou AI" }

    val aiGreeting: String
        get() = when (actualLang) {
            "cs" -> "Ahoj! Jsem tvůj AI Šéfkuchař 👨‍🍳✨. Napiš mi, na co máš chuť nebo jaké suroviny máš doma v lednici, a já ti vymyslím skvělý recept!"
            "en" -> "Hello! I am your AI Chef 👨‍🍳✨. Tell me what you're craving or what ingredients you have at home, and I'll create a great recipe for you!"
            else -> "Ahoj! Som tvoj AI Šéfkuchár 👨‍🍳✨. Napíš mi, na čo máš chuť alebo aké suroviny máš doma v chladničke, a ja ti vymyslím skvelý recept!"
        }

    val aiPrompt1: String get() = when (actualLang) { "cs" -> "⚡ Rychlá večeře do 15 minut"; "en" -> "⚡ Quick dinner under 15 mins"; else -> "⚡ Rýchla večera do 15 minút" }
    val aiPrompt2: String get() = when (actualLang) { "cs" -> "🥦 Zdravý oběd bez masa"; "en" -> "🥦 Healthy vegetarian lunch"; else -> "🥦 Zdravý obed bez mäsa" }
    val aiPrompt3: String get() = when (actualLang) { "cs" -> "🍰 Nepečený jahodový dezert"; "en" -> "🍰 No-bake strawberry dessert"; else -> "🍰 Nepečený jahodový dezert" }
    val aiPrompt4: String get() = when (actualLang) { "cs" -> "🍳 Co uvařit z vajíček a brambor?"; "en" -> "🍳 What to cook with eggs and potatoes?"; else -> "🍳 Čo uvariť z vajíčok a zemiakov?" }

    val aiPlaceholder: String get() = when (actualLang) { "cs" -> "Napiš co chceš uvařit..."; "en" -> "Type what you want to cook..."; else -> "Napíš čo chceš uvariť..." }
    val aiLoading: String get() = when (actualLang) { "cs" -> "AI Šéfkuchař vymýšlí recept..."; "en" -> "AI Chef is generating a recipe..."; else -> "AI Šéfkuchár vymýšľa recept..." }
    val aiSaveRecipe: String get() = when (actualLang) { "cs" -> "Uložit do knihovny receptů"; "en" -> "Save to recipe library"; else -> "Uložiť do knižnice receptov" }
    val aiRecipeAdded: String get() = when (actualLang) { "cs" -> "Přidáno do receptů ✓"; "en" -> "Added to recipes ✓"; else -> "Pridané do receptov ✓" }

    // Recipe Form Strings
    val newRecipeHeader: String get() = when (actualLang) { "cs" -> "Nový recept 📝"; "en" -> "New recipe 📝"; else -> "Nový recept 📝" }
    val editRecipeHeader: String get() = when (actualLang) { "cs" -> "Upravit recept ✏️"; "en" -> "Edit recipe ✏️"; else -> "Upraviť recept ✏️" }
    val loadJsonButtonText: String get() = when (actualLang) { "cs" -> "Načíst JSON"; "en" -> "Load JSON"; else -> "Načítať JSON" }
    val recipeTitleLabel: String get() = when (actualLang) { "cs" -> "Název receptu"; "en" -> "Recipe title"; else -> "Názov receptu" }
    val recipeIconLabel: String get() = when (actualLang) { "cs" -> "Ikona receptu"; "en" -> "Recipe icon"; else -> "Ikona receptu" }
    val tagsButtonText: (String) -> String get() = { tags -> when (actualLang) { "cs" -> "🏷️ Tagy: $tags"; "en" -> "🏷️ Tags: $tags"; else -> "🏷️ Tagy: $tags" } }
    val prepTimeLabel: String get() = when (actualLang) { "cs" -> "Čas"; "en" -> "Time"; else -> "Čas" }
    val caloriesLabel: String get() = when (actualLang) { "cs" -> "Kalorie"; "en" -> "Calories"; else -> "Kalórie" }
    val difficultyHeader: String get() = when (actualLang) { "cs" -> "Náročnost"; "en" -> "Difficulty"; else -> "Náročnosť" }
    val descriptionLabel: String get() = when (actualLang) { "cs" -> "Krátký popis"; "en" -> "Short description"; else -> "Krátky popis" }
    val ingredientsLabel: String get() = when (actualLang) { "cs" -> "Ingredience (každá na novém řádku)"; "en" -> "Ingredients (each on a new line)"; else -> "Ingrediencie (každá na novom riadku)" }
    val instructionsLabel: String get() = when (actualLang) { "cs" -> "Postup přípravy (každý krok na novém řádku)"; "en" -> "Instructions (each step on a new line)"; else -> "Postup prípravy (každý krok na novom riadku)" }
    val addRecipeAction: String get() = when (actualLang) { "cs" -> "Přidat recept"; "en" -> "Add recipe"; else -> "Pridať recept" }
    val saveChangesAction: String get() = when (actualLang) { "cs" -> "Uložit změny"; "en" -> "Save changes"; else -> "Uložiť zmeny" }

    // JSON Modal Strings
    val jsonModalTitle: String get() = when (actualLang) { "cs" -> "Vložit recept z JSON 📋"; "en" -> "Paste recipe from JSON 📋"; else -> "Vložiť recept z JSON 📋" }
    val jsonModalSubtitle: String get() = when (actualLang) { "cs" -> "Vlož JSON řetězec vygenerovaný pomocí AI. Údaje se automaticky vyplní do formuláře."; "en" -> "Paste JSON string generated by AI. Data will be auto-filled."; else -> "Vlož JSON reťazec vygenerovaný pomocou AI. Údaje sa automaticky vyplnia do formulára." }
    val pasteClipboard: String get() = when (actualLang) { "cs" -> "Vložit text ze schránky"; "en" -> "Paste from clipboard"; else -> "Vložiť text zo schránky" }
    val loadAndFill: String get() = when (actualLang) { "cs" -> "Načíst a vyplnit"; "en" -> "Load and fill"; else -> "Načítať a vyplniť" }

    // Tag Management Modal Strings
    val tagModalTitle: String get() = when (actualLang) { "cs" -> "Spravovat tagy 🏷️"; "en" -> "Manage tags 🏷️"; else -> "Spravovať tagy 🏷️" }
    val tagModalSubtitle: String get() = when (actualLang) { "cs" -> "Vyber předvolené kategorie nebo přidej vlastní tag:"; "en" -> "Select default categories or add a custom tag:"; else -> "Vyber predvolené kategórie alebo pridaj vlastný tag:" }
    val customTagLabel: String get() = when (actualLang) { "cs" -> "Vlastní tag"; "en" -> "Custom tag"; else -> "Vlastný tag" }
    val currentTagsHeader: String get() = when (actualLang) { "cs" -> "Aktuálně zvolené tagy:"; "en" -> "Currently selected tags:"; else -> "Aktuálne zvolené tagy:" }
    val saveTagsAction: String get() = when (actualLang) { "cs" -> "Uložit tagy"; "en" -> "Save tags"; else -> "Uložiť tagy" }
    val customEmojiLabel: String get() = when (actualLang) { "cs" -> "Vlastní emotikon (ikona)"; "en" -> "Custom emoji (icon)"; else -> "Vlastný emotikon (ikona)" }

    // Delete Dialog Strings
    val deleteRecipeTitle: String
        get() = when (actualLang) { "cs" -> "Odstranit recept 🗑️"; "en" -> "Delete recipe 🗑️"; else -> "Odstrániť recept 🗑️" }

    val deleteRecipeConfirm: (String) -> String
        get() = { title ->
            when (actualLang) {
                "cs" -> "Opravdu chcete odstranit recept \"$title\"? Tato akce nelze vrátit zpět."
                "en" -> "Are you sure you want to delete the recipe \"$title\"? This action cannot be undone."
                else -> "Naozaj chcete odstrániť recept \"$title\"? Túto akciu nie je možné vrátiť späť."
            }
        }

    val delete: String
        get() = when (actualLang) { "cs" -> "Odstranit"; "en" -> "Delete"; else -> "Odstrániť" }

    // Recipe Prompt Strings
    val recipePromptButtonText: String get() = "AI prompt"
    val promptModalTitle: String get() = when (actualLang) { "cs" -> "Prompt pro AI 🤖"; "en" -> "AI Recipe Prompt 🤖"; else -> "Prompt pre AI 🤖" }
    val promptModalSubtitle: String get() = when (actualLang) {
        "cs" -> "Zkopíruj tento prompt a vlož jej do libovolného AI chatu (ChatGPT, Claude, Gemini). AI ti vygeneruje recept ve formátu JSON pro tlačítko 'Načíst json recept'."
        "en" -> "Copy this prompt and paste it into any AI chat (ChatGPT, Claude, Gemini). AI will generate a recipe in JSON format for the 'Load json recipe' button."
        else -> "Skopíruj tento prompt a vlož ho do ľubovoľného AI chatu (ChatGPT, Claude, Gemini). AI ti vygeneruje recept vo formáte JSON pre tlačidlo 'Načítať json recept'."
    }
    val copyPromptButton: String get() = when (actualLang) { "cs" -> "Kopírovat prompt"; "en" -> "Copy prompt"; else -> "Kopírovať prompt" }
    val promptCopiedToast: String get() = when (actualLang) { "cs" -> "Prompt zkopírován! 📋"; "en" -> "Prompt copied! 📋"; else -> "Prompt skopírovaný! 📋" }
    val thumbnailSetToast: String get() = when (actualLang) { "cs" -> "Fotka byla nastavena jako náhled receptu 🖼️"; "en" -> "Photo set as recipe thumbnail 🖼️"; else -> "Fotka bola nastavená ako náhľad receptu 🖼️" }
    val recipeJsonCopiedToast: String get() = when (actualLang) { "cs" -> "JSON receptu byl zkopírován do schránky! 📋"; "en" -> "Recipe JSON copied to clipboard! 📋"; else -> "JSON receptu bol skopírovaný do schránky! 📋" }

    val servingsLabel: String get() = when (actualLang) { "cs" -> "Porce"; "en" -> "Servings"; else -> "Porcie" }
    val servingsUnit: String get() = when (actualLang) { "cs" -> "porcí"; "en" -> "servings"; else -> "porcií" }
    val servingUnit: String get() = when (actualLang) { "cs" -> "porce"; "en" -> "serving"; else -> "porcia" }

    val universalRecipePrompt: String
        get() = when (actualLang) {
            "cs" -> """Vygeneruj mi recept ve formátu JSON, který přesně odpovídá následující struktuře, abych ho mohl importovat do aplikace Recepty. Odpověz POUZE v Markdown bloku kódu (```json ... ```) s čistým JSON objektem, aby ho bylo možné v chatu zkopírovat jedním kliknutím.
Odhadni počet porcí (servings) a vypočítej kalorie na 1 porci (calories v kcal na porci).

Požadovaná JSON struktura:
{
  "title": "Název receptu",
  "iconEmoji": "🍲",
  "description": "Krátký chutný popis receptu",
  "prepTimeMinutes": 30,
  "servings": 4,
  "calories": 450,
  "difficulty": "Střední",
  "categories": ["Hlavní jídla", "Tradiční"],
  "ingredients": [
    "500g suroviny 1",
    "2ks suroviny 2",
    "1 ČL sůl"
  ],
  "instructions": [
    "1. Krok přípravy...",
    "2. Krok přípravy...",
    "3. Krok přípravy..."
  ]
}

Platné možnosti pro "difficulty": "Lehké", "Střední", "Náročné"
Platné možnosti pro "categories": "Tradiční", "Polévky", "Hlavní jídla", "Dezerty", "Saláty", "Rychlé", "Italské"

Můj recept / suroviny: 
""".trimIndent()
            "en" -> """Generate a recipe in JSON format that strictly matches the following structure so I can import it into my Recipes app. Respond ONLY inside a Markdown code block (```json ... ```) with a clean JSON object so it can be copied in the chat with a single click.
Estimate the number of servings (servings) and calculate calories per serving (calories in kcal per serving).

Required JSON structure:
{
  "title": "Recipe Title",
  "iconEmoji": "🍲",
  "description": "Short delicious description",
  "prepTimeMinutes": 30,
  "servings": 4,
  "calories": 450,
  "difficulty": "Medium",
  "categories": ["Main Dishes", "Traditional"],
  "ingredients": [
    "500g ingredient 1",
    "2 pcs ingredient 2",
    "1 tsp salt"
  ],
  "instructions": [
    "1. Preparation step 1...",
    "2. Preparation step 2...",
    "3. Preparation step 3..."
  ]
}

Valid options for "difficulty": "Easy", "Medium", "Hard"
Valid options for "categories": "Traditional", "Soups", "Main Dishes", "Desserts", "Salads", "Quick", "Italian"

My recipe request / ingredients: 
""".trimIndent()
            else -> """Vygeneruj mi recept vo formáte JSON, ktorý presne zodpovedá nasledujúcej štruktúre, aby som ho mohol importovať do aplikácie Recepty. Odpovedaj IBA v Markdown bloku kódu (```json ... ```) s čistým JSON objektom, aby sa dal v chate skopírovať jedným kliknutím.
Odhadni počet porcií (servings) a vypočítaj kalórie na 1 porciu (calories v kcal na porciu).

Požadovaná JSON štruktúra:
{
  "title": "Názov receptu",
  "iconEmoji": "🍲",
  "description": "Krátky chutný popis receptu",
  "prepTimeMinutes": 30,
  "servings": 4,
  "calories": 450,
  "difficulty": "Stredné",
  "categories": ["Hlavné jedlá", "Tradičné"],
  "ingredients": [
    "500g surovina 1",
    "2ks surovina 2",
    "1 ČL soľ"
  ],
  "instructions": [
    "1. Krok prípravy...",
    "2. Krok prípravy...",
    "3. Krok prípravy..."
  ]
}

Platné možnosti pre "difficulty": "Ľahké", "Stredné", "Náročné"
Platné možnosti pre "categories": "Tradičné", "Polievky", "Hlavné jedlá", "Dezerty", "Šaláty", "Rýchle", "Talianske"

Môj recept / suroviny: 
""".trimIndent()
        }
}
