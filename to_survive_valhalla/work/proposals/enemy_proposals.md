# Návrh nových nepriateľov pre To Survive Valhalla (30 typov × 5 útokov)

Tento dokument obsahuje konceptuálny návrh **30 nových severských nepriateľov** (20 mytologicko-bojových + 10 nehumanoidných divých zvierat) pre 2D top-down survivor hru **To Survive Valhalla**. Každý nepriateľ má zadefinovanú rolu na bojisku, vizuálny štýl (pre 2D cel-shaded Canvas vykresľovanie), navrhované základné atribúty a **5 unikátnych útokov** (použiteľných pre štandardnú, elitnú alebo boss verziu).

*(Pre porovnanie mierky v hre: hrdina má rýchlosť `350 px/s`, `WalkingTree` `140 px/s`, `WildWolf` `210 px/s`, `AlphaWildWolfBoss` `260 px/s`.)*

---

## Prehľadová tabuľka (30 nepriateľov)

| # | Názov nepriateľa | Rola / Archetyp | Navrhovaná rýchlosť | Hlavný prvok |
| :-: | :--- | :--- | :---: | :--- |
| 1 | **Draugr Bojovník** *(Draugr Raider)* | Blízky boj / predná línia | `175 px/s` | Sekera a štít |
| 2 | **Draugr Lukostrelec** *(Draugr Bonebow)* | Strelec na diaľku | `155 px/s` | Prekliate šípy |
| 3 | **Ľadový Troll** *(Jötunn Frost Brute)* | Ťažký tank / AOE | `110 px/s` | Mráz a drvenie |
| 4 | **Temný Seidr Šaman** *(Dark Seidr Weaver)* | Podpora / mág | `145 px/s` | Kliatby a buffy |
| 5 | **Ohnivý Imp z Muspelheimu** *(Ember Imp)* | Rýchly samovražedný útočník | `265 px/s` | Oheň a výbuchy |
| 6 | **Helin Prízrak** *(Helheim Wraith)* | Prízračný prenasledovateľ | `200 px/s` | Prechod cez prekážky |
| 7 | **Krvavý Berserkr** *(Cursed Berserker)* | Agresívny melee damage | `230 px/s` | Zúrivosť podľa HP |
| 8 | **Runový Golem** *(Runestone Construct)* | Obrnený konštrukt | `95 px/s` | Runové lúče a bariéry |
| 9 | **Krkavec Skazy** *(Carrion Raven)* | Rýchly vzdušný náletník | `280 px/s` | Nálet v kŕdli |
| 10 | **Jörmungandrov Had** *(Midgard Venom Serpent)* | Jedovatý plaz | `195 px/s` | Jed a kyselinové stopy |
| 11 | **Svartalfský Alchymista** *(Dark Elf Bombsmith)* | Zónový kontrolér | `180 px/s` | Alchymistické banky |
| 12 | **Severský Medveď** *(Blighted Bjorn)* | Ťažká šelma | `185 px/s` | Nárazy a roztrhanie |
| 13 | **Padlá Valkýra** *(Fallen Frost Valkyrie)* | Mobilný elitný bojovník | `245 px/s` | Kopija a strmhlavé nálety |
| 14 | **Sopečný Surtling** *(Muspel Magma Stalker)* | Ohnivý zónovač | `160 px/s` | Láva a žeravé praskliny |
| 15 | **Koreňový Pavúk** *(Yggdrasil Webweaver)* | Kontrolér pohybu (CC) | `215 px/s` | Pavučiny a spomalenie |
| 16 | **Kostlivý Kopijník** *(Draugr Phalanx)* | Dlhý melee dosah | `150 px/s` | Formácie a bodnutia |
| 17 | **Búrkový Živel** *(Tempest Wisp)* | Elektrický mág | `220 px/s` | Blesky a preťaženie |
| 18 | **Niflheimský Mrazivec** *(Rime Stalker)* | Ľadový zabijak | `240 px/s` | Kĺzanie a ľadové ostne |
| 19 | **Mŕtvy Jarl** *(Dread Jarl)* | Veliteľ hordy | `165 px/s` | Roh vojny a ťažké seky |
| 20 | **Mesačný Tieň** *(Eclipse Hound / Hati's Kin)* | Mytologický tieňový lovec | `255 px/s` | Tma, klony a lunárne čepele |
| 21 | **Divoký Kanec** *(Iron-Tusk Boar)* | Divé zviera / nárazník | `215 px/s` | Priame rozbehy a kly |
| 22 | **Severský Rys** *(Frostfang Lynx)* | Divé zviera / prepadový lovec | `255 px/s` | Skoky zo zálohy a krvácanie |
| 23 | **Zúrivý Rosomák** *(Bloodclaw Wolverine)* | Divé zviera / neúnavný dravec | `225 px/s` | Rýchle pazúry a besnenie |
| 24 | **Obrovský Los** *(Elder Forest Moose)* | Divé zviera / ťažký kolos | `180 px/s` | Parohy a dupot kopýt |
| 25 | **Skalný Orol** *(Fjord Giant Eagle)* | Divé zviera / vzdušný predátor | `275 px/s` | Strmhlavý útok a víchor |
| 26 | **Polárna Líška** *(Rimefang Arctic Fox)* | Divé zviera / obratný klamár | `270 px/s` | Kľučkovanie a snehové klony |
| 27 | **Krvavý Netopier** *(Nightwing Giant Bat)* | Divé zviera / nočný lovec | `260 px/s` | Zvukové vlny a sanie života |
| 28 | **Praveký Zubor** *(Tundra Aurochs)* | Divé zviera / obrnený nájazdník | `170 px/s` | Rohy, prach a dupot stáda |
| 29 | **Nočná Sova** *(Phantom Snow Owl)* | Divé zviera / tichý lovec | `250 px/s` | Tichý nálet a mrazivé perie |
| 30 | **Mrazivý Mamut** *(Fimbulvetr Mammoth)* | Divé zviera / praveký titán | `120 px/s` | Kly, chobot a zemetrasenie |

---

## 1. Draugr Bojovník *(Draugr Raider)*
* **Koncept:** Nemŕtvy vikingský nájazdník s prasknutým okrúhlym štítom, zhrdzavenou bradatou sekerou a bledomodrými očami.
* **Vizuál a paleta:** Zvetraná modrosivá koža, zhrdzavené železo, potrhaná kožušina (`#1E262E`, `#4B5C6B`, `#8B5A3C`, `#67E8F9`).
* **Základné parametre:** `baseHp = 6`, `speed = 175 px/s`, `radius = 38 px`, `critChance = 0.10`.
* **5 útokov:**
  1. **Sek bradatou sekerou:** Klasický kontaktný úder s krátkym náprahom a malým oblúkom pred sebou (`2 HP`).
  2. **Náraz štítom (Shield Bash):** Krátky výpad dopredu (`140 px`) po `0.4 s` príprave; pri zásahu udelí `4 HP` a mierne odhodí hrdinu.
  3. **Obranný postoj (Shield Wall):** Na `2.5 s` zdvihne štít v smere na hráča — znižuje prijaté poškodenie spredu o `50 %`, spomalí sa o `35 %` a pri dotyku odrazí hráča.
  4. **Vrh zhrdzavenej sekery:** Na strednú vzdialenosť (`300–550 px`) hodí pomalú rotujúcu sekeru v priamej línii (`5 HP`).
  5. **Posmrtný zúfalý švih:** Pri poklese pod `25 % HP` vykoná jeden široký 360° otočkový sek okolo seba (`6 HP`, polomer `115 px`).

---

## 2. Draugr Lukostrelec *(Draugr Bonebow)*
* **Koncept:** Vyziabnutý kostlivý lovec s rohovým lukom, ktorý si od hrdinu udržiava odstup a zaplavuje bojisko projektilmi.
* **Vizuál a paleta:** Kosti, tmavozelený zotletý plášť, jedovato modrý hrot šípu (`#22282B`, `#697565`, `#D5D2C1`, `#38BDF8`).
* **Základné parametre:** `baseHp = 4`, `speed = 155 px/s`, `radius = 34 px`, drží odstup `380–520 px`.
* **5 útokov:**
  1. **Prekliaty šíp:** Priamy výstrel rýchleho šípu smerom na aktuálnu pozíciu hráča po `0.45 s` natiahnutí tetivy (`3 HP`).
  2. **Vejárová salva (3 šípy):** Vystrelí 3 šípy v rozptyle `30°` naraz, čím sťažuje uhýbanie do strany (`3 HP` za šíp).
  3. **Dážď kostných šípov:** Vystrelí do vzduchu a vyznačí na zemi kruh (`polomer 110 px`) pri hráčovi; po `1.0 s` dopadne salva šípov (`6 HP`).
  4. **Spomaľujúci mrazivý šíp:** Silnejší modrý šíp, ktorý pri zásahu na `2.5 s` spomalí pohyb hrdinu o `25 %` (`4 HP`).
  5. **Úskok s výstrelom (Disengage):** Ak sa hrdina priblíži pod `160 px`, lukostrelec odskočí dozadu o `180 px` a okamžite vystrelí rýchly obranný šíp (`2 HP`).

---

## 3. Ľadový Troll *(Jötunn Frost Brute)*
* **Koncept:** Mohutná pomalá hora ľadu a svalov z Jotunheimu, ktorá mení priestor okolo seba na zamrznutú pascu.
* **Vizuál a paleta:** Modrobiela skala a ľadové kryštály na ramenách, obrovský kyjak z ľadovca (`#1B2A38`, `#4C7594`, `#A8D8EA`, `#E0FBFC`).
* **Základné parametre:** `baseHp = 18`, `speed = 110 px/s`, `radius = 54 px`, odolný voči odhodeniu.
* **5 útokov:**
  1. **Drvivý úder kyjakom:** Pomalý, ale veľmi silný zvislý úder pred seba s výstražným kruhom (`polomer 110 px`, `8 HP`).
  2. **Ľadová trhlina (Frost Fissure):** Udrie do zeme a vyšle rovnú líniu vyrastajúcich ľadových hrotov (`dĺžka 450 px`, `6 HP`).
  3. **Hod ľadovým balvanom:** Odlomí kus ľadu a vrhne ho po oblúku na hráča; po dopade sa roztriešti na 4 menšie úlomky v tvare kríža (`5 HP` + `3 HP` úlomky).
  4. **Zamrznutá pôda (Rime Stomp):** Dupe oboma nohami a vytvorí pod sebou zamrznutú plochu (`polomer 200 px`, `6 s`), na ktorej sa hráč šmýka a je spomalený o `30 %`.
  5. **Trieštivá smrť / Ľadový výbuch:** Pri `50 % HP` alebo pri smrti vybuchne do 8 ľadových črepov letiacich do všetkých smerov (`4 HP` za črep).

---

## 4. Temný Seidr Šaman *(Dark Seidr Weaver)*
* **Koncept:** Zakuklený čarodejník s jelenou lebkou a runovou palicou, ktorý stojí v zadných radoch a zosilňuje ostatných nepriateľov.
* **Vizuál a paleta:** Čierno-fialový plášť, kostená maska, žiariace smaragdové a fialové runy (`#1A1423`, `#4A2B6B`, `#A855F7`, `#34D399`).
* **Základné parametre:** `baseHp = 5`, `speed = 145 px/s`, `radius = 34 px`.
* **5 útokov:**
  1. **Runová strela:** Pomalá fialová guľa, ktorá jemne zatáča smerom za hráčom (slabý homing počas `2.0 s`, `3 HP`).
  2. **Kruh uzdravenia svorky:** Vyčaruje zelený runový kruh (`polomer 220 px`), ktorý okolitým nepriateľom doplní `20 % HP`.
  3. **Kliatba slabosti (Hex Zone):** Pod hráčom sa rozsvieti fialový kruh (`polomer 120 px`, varovanie `0.9 s`); po aktivácii udelí `4 HP` a na `3 s` zvýši prijaté poškodenie hráča o `25 %`.
  4. **Štít z rún (Ward):** Zvolí najbližšieho spojenca (alebo seba) a na `4 s` mu dá runový štít pohlcujúci prvé `3` zásahy.
  5. **Krvavý rituál zrýchlenia:** Na `5 s` prepojí lúčmi až 3 blízkych nepriateľov a zvýši im rýchlosť pohybu o `+40 px/s`.

---

## 5. Ohnivý Imp z Muspelheimu *(Ember Imp)*
* **Koncept:** Drobný, chaotický a extrémne rýchly ohnivý démonik, ktorý sa vrhá k hráčovi a vybuchuje.
* **Vizuál a paleta:** Uhlíkové telo s prasklinami lávy, rožky, plápolajúci chvost (`#24110B`, `#8A220F`, `#FF5714`, `#FFD166`).
* **Základné parametre:** `baseHp = 2`, `speed = 265 px/s`, `radius = 24 px`.
* **5 útokov:**
  1. **Škrabnutie žeravým pazúrom:** Rýchly slabý útok pri dotyku s krátkym popálením (`1 HP` + `1 HP` po `1 s`).
  2. **Samovražedný záblesk (Volatile Detonation):** Keď sa dostane do `90 px` od hráča, zastaví sa, `0.7 s` sa nafukuje do bielo-oranžova a vybuchne (`polomer 130 px`, `8 HP`).
  3. **Pľuvanec uhlíka:** Vystrelí malú ohnivú iskru na krátku vzdialenosť (`260 px`, `3 HP`).
  4. **Chaotický kľučkovací beh:** Každé `2 s` prudko zmení uhol behu o `±40°` a zrýchli na `340 px/s` počas `0.6 s`, čím sa vyhýba priamym šípom.
  5. **Ohnivá mláka pri smrti:** Po zničení zanechá na zemi na `3 s` malú horiacu škvrnu (`polomer 65 px`, `1.5 HP / 0.5 s`).

---

## 6. Helin Prízrak *(Helheim Wraith)*
* **Koncept:** Vznášajúci sa tieňový duch z podsvetia Helheimu, ktorý ignoruje kolízie s ostatnými nepriateľmi a prepadáva zo zálohy.
* **Vizuál a paleta:** Polopriehľadný roztrhaný rubáš, tyrkysová hmla, prázdna kapucňa s dvoma bodmi svetla (`#0F172A`, `#1E3A4C`, `#2DD4BF`, `#CCFBF1`).
* **Základné parametre:** `baseHp = 5`, `speed = 200 px/s`, `radius = 34 px`.
* **5 útokov:**
  1. **Mrazivý dotyk podsvetia:** Kontaktný útok vysávajúci životnú silu (`2.5 HP`) a liečiaci prízrak o `1 HP`.
  2. **Fázový presun (Phase Blink):** Na `0.8 s` sa rozplynie do hmly (nezraniteľný) a zhmotní sa `220 px` za chrbtom hráča.
  3. **Kvílenie mŕtvych (Spectral Wail):** Vypustí kužeľovú vlnu smerom k hráčovi (`dosah 240 px`, uhol `60°`, `4 HP`), ktorá na `1.5 s` zníži rýchlosť hráča o `20 %`.
  4. **Reťaz duší (Soul Tether):** Pripojí k hráčovi tenké tyrkysové vlákno; ak sa hráč do `2.0 s` nevzdiali nad `280 px`, utrpí `6 HP` poškodenia.
  5. **Dvojitý prízračný švih:** Rýchly priesvitný prelet skrz pozíciu hráča po priamke (`dĺžka 320 px`, `5 HP`).

---

## 7. Krvavý Berserkr *(Cursed Berserker)*
* **Koncept:** Polonahý zúrivý bojovník v medvedej koži s dvoma sekerami, ktorý sa pri zranení mení na nezastaviteľný vír ocele.
* **Vizuál a paleta:** Medveďa kapucňa, vojnové maľovanie, krvavé sekery, pulzujúca červená para (`#2A1A17`, `#6B2D24`, `#C81E1E`, `#F97316`).
* **Základné parametre:** `baseHp = 9`, `speed = 230 px/s`, `radius = 38 px`, `critChance = 0.25`.
* **5 útokov:**
  1. **Dvojitý sek sekerami:** Dva rýchle údery po sebe (`0.25 s` rozostup) pri kontakte (`2 HP` + `2 HP`).
  2. **Vír čepelí (Whirlwind):** Na `2.0 s` sa roztočí okolo vlastnej osi, pohybuje sa za hráčom rýchlosťou `210 px/s` a každých `0.4 s` zraňuje všetko v okruhu `95 px` (`3 HP`).
  3. **Skok zúrivosti (Frenzy Leap):** Po `0.6 s` prikrčení vyskočí oblúkom na pozíciu hráča (`dosah 380 px`) a pri dopade spôsobí nárazovú vlnu (`polomer 110 px`, `7 HP`).
  4. **Krvavá zúrivosť (Bloodlust):** Za každých stratených `20 % HP` trvalo získa `+15 px/s` rýchlosti a `+10 %` šancu na crit.
  5. **Popravčí krížový sek:** Telegrafovaný tvar `X` pred bojovníkom (`0.55 s` príprava) s vysokým kritickým poškodením (`9 HP`).

---

## 8. Runový Golem *(Runestone Construct)*
* **Koncept:** Obrovské zoskupenie vznášajúcich sa kamenných blokov držaných pokope modrým runovým jadrom.
* **Vizuál a paleta:** Machová žula, praskliny plné svietiacej modrej energie, vyryté staroseverské runy (`#26292E`, `#525861`, `#3B82F6`, `#93C5FD`).
* **Základné parametre:** `baseHp = 24`, `speed = 95 px/s`, `radius = 50 px`.
* **5 útokov:**
  1. **Kamenná päsť:** Ťažký pomalý úder s krátkym dosahom (`5 HP`).
  2. **Rotujúce runové lúče:** Zastaví sa na `3.0 s` a vysiela 2 protiľahlé modré energetické lúče (`dĺžka 340 px`), ktoré sa pomaly otáčajú okolo golema (`3 HP / 0.4 s`).
  3. **Seizmický kruh:** Udrie päsťami do zeme a vytvorí expandujúci prstenec energie (`polomer 80 → 360 px`, `5 HP`), ktorý sa šíri von.
  4. **Runová mína:** Položí na zem svietiaci kamenný znak, ktorý po `1.2 s` alebo pri stúpení hráča vybuchne (`polomer 100 px`, `6 HP`).
  5. **Kamenná regenerácia:** Pri poklese pod `40 % HP` sa na `2.0 s` obalí levitujúcimi skalami (`-60 %` prijaté poškodenie) a obnoví si `15 % HP`.

---

## 9. Krkavec Skazy *(Carrion Raven)*
* **Koncept:** Nadprirodzene veľký čierny havran s červenými očami, ktorý krúži nad bojiskom a útočí rýchlymi náletmi.
* **Vizuál a paleta:** Lesklé modročierne perie, ostrý zobák a pazúry, jemná tieňová stopa pod krídlami (`#0B0E14`, `#1F2937`, `#475569`, `#EF4444`).
* **Základné parametre:** `baseHp = 2`, `speed = 280 px/s`, `radius = 26 px`.
* **5 útokov:**
  1. **Strmhlavý nálet (Swoop):** Zobrazí tenkú líniu letu (`0.5 s`) a vysokou rýchlosťou (`680 px/s`) preletí cez pozíciu hráča (`4 HP`).
  2. **Krúženie a klovanie:** Krúži tesne okolo hráča a opakovane do neho ďobe (`1.5 HP` každých `0.7 s`).
  3. **Salva ostrých pier:** Zastaví sa vo vzduchu a vystrelí 3 tmavé ostré perá v úzkom kuželi (`2.5 HP` za pero).
  4. **Zvolanie kŕdľa (Caw):** Zaskrieka a zrýchli všetkých havranov v okruhu `400 px` o `+50 px/s` na `4 s`.
  5. **Tieňový zhluk (Blinding Swoop):** Pri prelete tesne nad hráčom zanechá malý oblak tmavého peria (`polomer 90 px`, `2 s`), ktorý mierne znižuje viditeľnosť a poškodzuje za `1 HP / 0.5 s`.

---

## 10. Jörmungandrov Had *(Midgard Venom Serpent)*
* **Koncept:** Svižný obrí had s tmavozelenými šupinami, ktorý sa kľukato plazí a zamoruje terén jedom.
* **Vizuál a paleta:** Kĺbové segmentované telo, jedovaté zelené pruhy, rozoklaný jazyk a kvapkajúci jed (`#132A13`, `#31572C`, `#80ED99`, `#C7F9CC`).
* **Základné parametre:** `baseHp = 6`, `speed = 195 px/s`, `radius = 34 px`.
* **5 útokov:**
  1. **Jedovaté uštipnutie:** Kontaktný útok aplikujúci jed (`2 HP` ihneď + `1 HP/s` počas `3 s`).
  2. **Pľuvanec kyseliny:** Vystrelí oblúkom zelenú kvapku na predpokladanú pozíciu hráča; po dopade vytvorí jedovatú mláku (`polomer 95 px`, `5 s`, `1.5 HP / 0.5 s`).
  3. **Toxická stopa:** Počas `4 s` rýchleho plazenia zanecháva za chvostom reťaz jedovatých obláčikov (`1 HP / 0.5 s`).
  4. **Vymrštenie z klbka (Coil Strike):** Zvinie sa na `0.5 s` a bleskovo vystrelí prednú časť tela dopredu o `220 px` (`6 HP`).
  5. **Kužel jedovatej hmly:** Vypustí krátky široký dych zeleného jedu pred seba (`dosah 180 px`, uhol `75°`, `3 HP` + jed).

---

## 11. Svartalfský Alchymista *(Dark Elf Bombsmith)*
* **Koncept:** Zhrbený temný elf zo Svartalfheimu s opaskom plným svietiacich fľaštičiek, ktorý kontroluje bojisko bombami.
* **Vizuál a paleta:** Tmavá popolavá pokožka, kožená zástera, oranžové a jedovato zelené banky (`#1F1D24`, `#4A3F55`, `#F59E0B`, `#84CC16`).
* **Základné parametre:** `baseHp = 5`, `speed = 180 px/s`, `radius = 32 px`.
* **5 útokov:**
  1. **Ohnivá banka:** Hodí fľašku po oblúku na hráča; po dopade vybuchne (`polomer 105 px`, `5 HP`).
  2. **Kyselinová fľaša:** Rozbije sa a na `6 s` vytvorí bublajúcu zelenú kaluž (`polomer 115 px`, `1.5 HP / 0.5 s`).
  3. **Lepkavý decht (Tar Bomb):** Zasiahnutá plocha (`polomer 130 px`, `5 s`) silno spomalí hráča o `40 %`, bez priameho poškodenia.
  4. **Rozptyl 3 mini-bômb:** Pri ústupe rozhodí okolo seba 3 drobné časované bomby vybuchujúce po `1.2 s` (`4 HP` každá).
  5. **Elixír šialenstva:** Hodí fialovú banku na najbližšieho spojenca — tomu sa na `6 s` zväčší veľkosť o `25 %`, rýchlosť o `+35 px/s` a poškodenie o `+2`.

---

## 12. Severský Medveď *(Blighted Bjorn)*
* **Koncept:** Kolosálny zdivočený lesný medveď s prasknutými kmeňmi zarastenými v kožušine a hlbokým revom.
* **Vizuál a paleta:** Hustá tmavohnedá srsť, jazvy, obrovské pazúry, krvavá tlama (`#1F1510`, `#4A3222`, `#78523A`, `#DC2626`).
* **Základné parametre:** `baseHp = 15`, `speed = 185 px/s`, `radius = 48 px`.
* **5 útokov:**
  1. **Trhnutie labou:** Široký švih pazúrmi pred seba (`uhol 110°`, `dosah 95 px`, `4 HP`).
  2. **Drtivý rozbeh (Bear Stampede):** Krátka príprava (`0.7 s`) a mohutný rozbeh (`520 px/s`, `dĺžka 460 px`, `8 HP`), ktorý odtlačí všetko v ceste.
  3. **Rev lesa (Terrifying Roar):** Zastaví sa na zadných labách a zreve; tlaková vlna (`polomer 220 px`) udelí `3 HP` a na `1.5 s` mierne otrasie/spomalí hráča.
  4. **Zemný úder oboma labami:** Postaví sa na zadné a po `0.65 s` udrie pred seba do zeme (`polomer 135 px`, `7 HP`).
  5. **Krátke zovretie (Maul Combo):** Dva rýchle striedavé švihy ľavou a pravou labou (`3 HP` + `4 HP`) pri priamom kontakte.

---

## 13. Padlá Valkýra *(Fallen Frost Valkyrie)*
* **Koncept:** Skazená okrídlená bojovníčka s ľadovou kopijou, ktorá kombinuje rýchle nálety, vzdušné údery a prudké úskoky.
* **Vizuál a paleta:** Strieborno-čierna zbroj, rozstrapkané bielo-sivé krídla, žiariaca kopija (`#171D26`, `#64748B`, `#E2E8F0`, `#38BDF8`).
* **Základné parametre:** `baseHp = 14`, `speed = 245 px/s`, `radius = 38 px`, `critChance = 0.20`.
* **5 útokov:**
  1. **Rýchly bod kopijou:** Dlhý predĺžený výpad hrotom kopije (`dosah 150 px`, `4 HP`).
  2. **Vzdušný nálet (Valkyrie Dive):** Vzlietne mimo dosahu melee na `0.8 s`, vyznačí cieľový kruh pod hráčom a prudko dopadne (`polomer 125 px`, `9 HP`).
  3. **Krídlový poryv vetra:** Mávne krídlami a pošle širokú vlnu mrazivého vetra (`dĺžka 340 px`, `3 HP`), ktorá odtlačí hráča dozadu.
  4. **Vrh svetelnej kopije:** Hodí po priamke rýchlu energetickú kópiu svojej kopije (`rýchlosť 720 px/s`, `6 HP`).
  5. **Séria 3 kľučkovaných výpadov:** Vykoná 3 rýchle kratšie výpady v tvare cik-cak smerom na hráča (`4 HP` za zásah).

---

## 14. Sopečný Surtling *(Muspel Magma Stalker)*
* **Koncept:** Humanoidný ohnivý bojovník z roztavenej čadičovej skaly, ktorý postupne premieňa arénu na horúcu lávu.
* **Vizuál a paleta:** Čierna sopečná kôra, žiarivo oranžové škáry a horiace ramená (`#181212`, `#451A13`, `#EA580C`, `#FDE047`).
* **Základné parametre:** `baseHp = 12`, `speed = 160 px/s`, `radius = 42 px`.
* **5 útokov:**
  1. **Žeravý úder:** Kontaktný úder zapaľujúci hrdinu (`3 HP` + `1 HP/s` počas `2 s`).
  2. **Prasklina lávy (Magma Line):** Vyšle po zemi pomaly horiacu čiaru (`dĺžka 380 px`), ktorá po `0.8 s` vybuchne do stĺpov plameňa (`6 HP`).
  3. **Sopečný dážď (3 meteority):** Vyvolá 3 malé dopadové kruhy (`polomer 80 px`) v okolí hráča s odstupom `0.3 s` (`5 HP` každý).
  4. **Roztavená aura:** Pri pohybe zanecháva každé `1.2 s` malé lávové jazierko (`polomer 55 px`, trvanie `4 s`, `1.5 HP / 0.5 s`).
  5. **Ohnivá nova:** Pri strate každých `33 % HP` uvoľní kruhový prstenec plameňov (`polomer 210 px`, `6 HP`).

---

## 15. Koreňový Pavúk *(Yggdrasil Webweaver)*
* **Koncept:** Osemnohý lesný pavúk z hlbokých koreňov Yggdrasilu, ktorý obmedzuje pohyb hrdinu pavučinami.
* **Vizuál a paleta:** Tmavozelený až čierny chitín, žiarivo žlté oči v zhluku, strieborné vlákna (`#141A15`, `#2D3A2E`, `#A3E635`, `#E5E7EB`).
* **Základné parametre:** `baseHp = 4`, `speed = 215 px/s`, `radius = 30 px`.
* **5 útokov:**
  1. **Jedovaté kusadlá:** Rýchle uhryznutie s miernym jedom (`2 HP` + `0.5 HP/s` počas `3 s`).
  2. **Výstrel pavučiny (Web Snare):** Vystrelí lepkavú guľu pavučiny; pri zásahu alebo dopade vytvorí sieť (`polomer 110 px`, `5 s`) spomaľujúcu hráča o `45 %`.
  3. **Rýchly skok po pavučine:** Ak hráč stojí v pavučine, pavúk na neho skočí z diaľky `300 px` za dvojnásobné poškodenie (`5 HP`).
  4. **Vyliahnutie kokónu:** Položí na zem pulzujúci biely kokón; ak ho hráč do `3.5 s` nezničí, vyliahnu sa z neho `3` drobní pavúčikovia (`1 HP`, `260 px/s`).
  5. **Bočný úhyb (Skitter):** Pri zásahu projektilom rýchlo uskočí kolmo na smer strely o `90 px`.

---

## 16. Kostlivý Kopijník *(Draugr Phalanx)*
* **Koncept:** Staroveký padlý strážca s dlhou oštepovou kopijou, ktorý dokáže útočiť spoza chrbta iných nepriateľov.
* **Vizuál a paleta:** Ošúchaná krúžková zbroj, dlhá drevená kopija s bledomodrou runou, prilba s nánosníkom (`#20252C`, `#525E6B`, `#CBD5E1`, `#60A5FA`).
* **Základné parametre:** `baseHp = 7`, `speed = 150 px/s`, `radius = 36 px`.
* **5 útokov:**
  1. **Dlhý bod kopijou:** Zasiahne hráča až zo vzdialenosti `135 px` (pred bežným melee dosahom, `3 HP`).
  2. **Hradba kopijí (Brace):** Zaprie kopiju do zeme v smere na hráča na `1.5 s` — ak sa hráč priblíži spredu, dostane okamžitý protiúder (`6 HP`).
  3. **Prebodávajúci výpad:** Krok vpred s lineárnym bodnutím (`dĺžka 200 px`, úzka výstražná čiara `0.5 s`, `5 HP`).
  4. **Zametací oblúk ratišťom:** Široký obranný švih kopijou okolo seba (`polomer 105 px`, `3 HP`) s malým odhodením.
  5. **Formácia falangy:** Keď sú v okruhu `160 px` aspoň 2 ďalší kopijníci, všetci získajú `-25 %` prijaté poškodenie a synchronizovaný dlhý výpad.

---

## 17. Búrkový Živel *(Tempest Wisp)*
* **Koncept:** Praskajúca guľa čistej severskej búrky, ktorá skáče po bojisku a zosiela blesky.
* **Vizuál a paleta:** Vznášajúci sa elektrický vír s jasným jadrom a iskriacimi oblúkmi (`#1E1B4B`, `#4338CA`, `#38BDF8`, `#FEF08A`).
* **Základné parametre:** `baseHp = 5`, `speed = 220 px/s`, `radius = 30 px`.
* **5 útokov:**
  1. **Statický výboj:** Kontaktné poškodenie elektrinou (`2.5 HP`) pri priblížení.
  2. **Zavolanie blesku:** Označí modro-žltým krížom pozíciu pod hráčom (`polomer 85 px`); po `0.85 s` udrie zvislý blesk (`7 HP`).
  3. **Guľový blesk:** Vypustí pomalú iskriacu guľu, ktorá letí rovno `500 px` a po ceste každých `0.4 s` šľahá krátke iskry do strán (`3 HP`).
  4. **Elektrický skok (Blink Bolt):** Bleskovo sa teleportuje o `240 px` a medzi starou a novou pozíciou nechá na `0.4 s` elektrickú čiaru (`4 HP`).
  5. **Preťažená pulzná vlna:** Každých `6 s` vypustí statický impulz (`polomer 150 px`, `4 HP`), ktorý na `1.0 s` mierne spomalí hráča.

---

## 18. Niflheimský Mrazivec *(Rime Stalker)*
* **Koncept:** Kryštalický štvornohý ľadový lovec, ktorý kĺže po zemi ako korčule a útočí rýchlymi ľadovými čepieľkami.
* **Vizuál a paleta:** Ostré priesvitné ľadové tŕne na chrbte, mrazivý biely dych, hlboké modré oči (`#0C1E2E`, `#1D4E73`, `#7DD3FC`, `#F0F9FF`).
* **Základné parametre:** `baseHp = 7`, `speed = 240 px/s`, `radius = 35 px`, `critChance = 0.20`.
* **5 útokov:**
  1. **Mrazivé seknutie:** Rýchly útok s `20 %` šancou na spomalenie hráča o `20 %` na `1.5 s` (`2.5 HP`).
  2. **Ľadový sklz (Glacial Dash):** Po `0.5 s` zamierení sa kĺže po zamrznutej čiare (`dĺžka 420 px`, `6 HP`) a zanechá za sebou `3 s` klzkú ľadovú stopu.
  3. **Salva cencúľov:** Vystrelí `5` ostrých cencúľov v úzkom oblúku dopredu (`2.5 HP` za cencúľ).
  4. **Kryštálová klietka (Ice Ring):** Okolo hráča vyznačí kruh s malou medzerou; po `1.0 s` vyrastú ľadové kryštály blokujúce pohyb na `2.5 s` (dajú sa rozbiť útokom).
  5. **Mrazivý závoj (Frost Armor):** Na `4 s` sa obalí ľadovým pancierom — každý zásah od hráča na blízko vystrelí späť `1` malý ľadový úlomok (`2 HP`).

---

## 19. Mŕtvy Jarl *(Dread Jarl)*
* **Koncept:** Vysoký nemŕtvy vojvodca v kráľovskej krúžkovej zbroji s rohom vojny a obojručnou dánskou sekerou.
* **Vizuál a paleta:** Zdobená zhrdzavená zlatá koruna na prilbe, roztrhaný karmínový plášť, masívna dvojručná sekera (`#1C1917`, `#57534E`, `#B91C1C`, `#D97706`).
* **Základné parametre:** `baseHp = 22`, `speed = 165 px/s`, `radius = 46 px`, `critChance = 0.15`.
* **5 útokov:**
  1. **Obojručný kráľovský sek:** Široký predný polmesiac (`uhol 140°`, `dosah 130 px`, `6 HP`).
  2. **Zatrúbenie na roh vojny:** Spustí zlatú tlakovú vlnu, ktorá všetkým nepriateľom v okruhu `500 px` pridá na `8 s` `+25 px/s` rýchlosti a `+1` poškodenie.
  3. **Rozkaz k útoku (Summon Guard):** Pri `50 % HP` privolá okolo seba `3` verných *Draugr Bojovníkov* ako osobnú stráž.
  4. **Zdrvujúci dopad sekery:** Po `0.8 s` náprahu zatne sekeru do zeme a vyšle 3 rázové vlny v tvare vidlice dopredu (`dĺžka 380 px`, `7 HP`).
  5. **Krvavý príkaz (Execute Dash):** Ak má hráč pod `40 % HP`, Jarl vykoná krátky agresívny výpad dopredu (`260 px`, `9 HP`).

---

## 20. Mesačný Tieň *(Eclipse Hound / Hati's Kin)*
* **Koncept:** Mytologický tieňový predátor spojený s vlkom Hatim, ktorý loví mesiac — špecializuje sa na klony, zatmenie a lunárne čepele.
* **Vizuál a paleta:** Čierno-fialová silueta splývajúca s nocou, strieborný mesačný kosák na čele, bielo-fialové oči (`#09090B`, `#312E81`, `#A855F7`, `#F8FAFC`).
* **Základné parametre:** `baseHp = 16`, `speed = 255 px/s`, `radius = 40 px`, `critChance = 0.30`.
* **5 útokov:**
  1. **Tieňové zahryznutie:** Rýchly kritický úder z tieňa (`3 HP`, `30 %` crit).
  2. **Lunárny kosák:** Vystrelí široký strieborno-fialový polmesiac letiaci `550 px` v priamej línii (`5 HP`).
  3. **Rozdvojenie tieňa (Shadow Clone):** Vytvorí `2` slabé tieňové klony (`1 HP`), ktoré na `5 s` útočia na hráča z opačných strán (`2 HP` úder).
  4. **Skok z zatmenia:** Zmizne v čiernom kruhu pod sebou a po `0.7 s` vyskočí z tieňového portálu priamo pri hráčovi (`polomer 110 px`, `7 HP`).
  5. **Kruh zatmenia (Eclipse Zone):** Vytvorí tmavofialovú zónu (`polomer 240 px`, `6 s`), v ktorej má Mesačný Tieň `+40 px/s` rýchlosť a každé `1.5 s` vystrelí lunárny projektil smerom na hráča (`4 HP`).

---

# Nehumanoidní nepriatelia – Divé severské zvieratá (21–30)

## 21. Divoký Kanec *(Iron-Tusk Boar)*
* **Koncept:** Zavalitý zúrivý severský diviak so štetinatým hrebeňom a zahnutými ostrými klami, ktorý preráža všetko pred sebou.
* **Vizuál a paleta:** Hrubá čiernohnedá štetinatá srsť, bahno na bokoch, slonovinové zakrvavené kly, malé rozzúrené oči (`#1B1613`, `#4A3A31`, `#E5D9C3`, `#C92A2A`).
* **Základné parametre:** `baseHp = 7`, `speed = 215 px/s`, `radius = 36 px`, `critChance = 0.10`.
* **5 útokov:**
  1. **Nabratie klami:** Silný kontaktný úder hlavou nahor (`2.5 HP`) s miernym odhodením hrdinu.
  2. **Zúrivý rozbeh (Boar Rush):** Zahrabe kopýtkom (`0.55 s` príprava so šípkou) a rozbehne sa priamo vpred rýchlosťou `560 px/s` na vzdialenosť `380 px` (`6 HP`).
  3. **Rozhrabanie hliny a kameňov:** Prudko zabrzdí alebo zahrabe nohami a vyhodí pred seba `3` kusy hliny a skál v úzkom kuželi (`2 HP` každý).
  4. **Hrubá koža (Bristle Guard):** Počas rozbehu a `1.5 s` po ňom prijíma o `35 %` menšie poškodenie zo všetkých útokov.
  5. **Zúrivý švih hlavou:** Pri zásahu na blízko rýchlo švihne klami do polkruhu (`120°`, `4 HP`) a odtlačí hrdinu.

---

## 22. Severský Rys *(Frostfang Lynx)*
* **Koncept:** Štíhla, tichá horská mačkovitá šelma so štetinkami na ušiach, ktorá číha a útočí bleskovými skokmi s krvácaním.
* **Vizuál a paleta:** Škvrnitá strieborno-sivá srsť, dlhé uši s čiernymi špičkami, prenikavé žltozelené oči, ostré biele pazúry (`#23272D`, `#6C757D`, `#C5CED6`, `#D9F99D`).
* **Základné parametre:** `baseHp = 4`, `speed = 255 px/s`, `radius = 30 px`, `critChance = 0.30`.
* **5 útokov:**
  1. **Tržné pazúry:** Rýchly škrabanec spôsobujúci krvácanie (`2 HP` + `1 HP/s` počas `3 s`).
  2. **Skok zo zálohy (Predator Pounce):** Prikrčí sa (`0.45 s`), stlmí siluetu a bleskovo skočí oblúkom na hráča (`dosah 320 px`, `5 HP`).
  3. **Trojitý mačací výpad:** Vykoná 3 bleskové škrabnutia po sebe pri priamom kontakte (`1.5 HP` × 3).
  4. **Mrštný úskok do boku:** Pri priblížení projektilu dokáže raz za `4 s` uskočiť do strany o `110 px`.
  5. **Skok na hrdlo (Ambush Crit):** Ak sa rys priblíži zozadu za chrbát hrdinu, jeho ďalší útok má garantovaný kritický zásah (`2×` poškodenie).

---

## 23. Zúrivý Rosomák *(Bloodclaw Wolverine)*
* **Koncept:** Malá, no neuveriteľne tvrdohlavá a agresívna lesná šelma, ktorá sa vrhá na korisť bez ohľadu na vlastné zranenia.
* **Vizuál a paleta:** Nízke svalnaté telo, tmavohnedá srsť s bledým pruhom pozdĺž bokov, obrovské zahnuté pazúry (`#1A1412`, `#4E3629`, `#B08D6A`, `#EF4444`).
* **Základné parametre:** `baseHp = 6`, `speed = 225 px/s`, `radius = 28 px`, `critChance = 0.20`.
* **5 útokov:**
  1. **Zúrivé pazúry:** Extrémne rýchle kontaktné údery (`0.6 s` cooldown, `2 HP`).
  2. **Podhrabanie a výskok (Burrow Ambush):** Zahrabe sa do zeme (zanechá stopu hliny smerom k hráčovi na `1.0 s`) a vyskočí priamo pod ním (`5 HP`).
  3. **Zakusnutie (Latch Bite):** Pri zásahu sa na `1.2 s` zahryzne a spomalí hrdinu o `25 %`, pričom udelí `3 HP`.
  4. **Nepoddajná zúrivosť:** Keď klesne pod `40 % HP`, získa na `6 s` imunitu voči spomaleniu, `+45 px/s` rýchlosť a `+2` poškodenie.
  5. **Divoká otočka pazúrmi:** Zúrivé roztočenie na mieste hádžuce škrabance a hlinu do okruhu `85 px` (`4 HP`).

---

## 24. Obrovský Los *(Elder Forest Moose)*
* **Koncept:** Monumentálny severský los s rozložitým parožím zarasteným machom, ktorý valcuje les silou parohov a ťažkých kopýt.
* **Vizuál a paleta:** Hlboká tmavohnedá srsť, mohutný hrb, obrovské lopatovité parohy s ostrými hrotmi (`#1E1712`, `#4F3D2F`, `#C8B69E`, `#65A30D`).
* **Základné parametre:** `baseHp = 16`, `speed = 180 px/s`, `radius = 48 px`.
* **5 útokov:**
  1. **Široký zametací úder parohmi:** Široký predný oblúk (`uhol 150°`, `dosah 125 px`, `5 HP`) s výrazným odhodením.
  2. **Dupot prednými kopytami:** Postaví sa na zadné (`0.6 s` príprava) a dopadne prednými kopytami, čím vytvorí kruhovú otrasovú vlnu (`polomer 140 px`, `6 HP`).
  3. **Lesný cval (Antler Stampede):** Skloní hlavu s parohmi nízko k zemi a prebehne `480 px` rýchlosťou `490 px/s` (`8 HP`).
  4. **Zadný kopanec:** Ak hrdina útočí zozadu, los prudko vykopne zadnými nohami (`dosah 105 px`, `5 HP` + odhodenie).
  5. **Teritoriálne zaručanie:** Hlboký hlasný rev, ktorý na `5 s` pridá okolitým divým zvieratám v okruhu `420 px` `+20 px/s` rýchlosť a krátko otrasie obrazovkou.

---

## 25. Skalný Orol *(Fjord Giant Eagle)*
* **Koncept:** Obrovský severský orol z vysokých fjordov, ktorý krúži nad bojiskom a útočí z výšky ostrými pazúrmi a nárazmi vetra.
* **Vizuál a paleta:** Zlatohnedé operenie, mohutné rozpäté krídla s bielymi koncami, zakrivený zlatý zobák, tieň letiaceho dravca na zemi (`#271C14`, `#6E4B2A`, `#EAB308`, `#F8FAFC`).
* **Základné parametre:** `baseHp = 5`, `speed = 275 px/s`, `radius = 34 px`, `critChance = 0.20`.
* **5 útokov:**
  1. **Zatnutie pazúrov:** Rýchly preletový škrabanec pri kontakte (`3 HP`).
  2. **Strmhlavý nálet z výšky:** Vystúpi vysoko (zväčší a stlmí sa tieň na zemi pod hráčom na `0.8 s`) a prudko zletí na označené miesto (`polomer 105 px`, `7 HP`).
  3. **Náraz vetra z krídel:** Mohutne zamáva krídlami a vyšle pred seba širokú vlnu vetra (`dĺžka 320 px`, `3 HP`), ktorá odtlačí hráča dozadu.
  4. **Salva ostrých letiek:** Vo vzduchu rozhodí `4` ostré perá vejárovito dopredu (`2.5 HP` každé).
  5. **Vzdušný vír (Updraft Vortex):** Krúžením na mieste vytvorí na `3 s` malý veterný vír (`polomer 120 px`), ktorý mierne priťahuje hráča do stredu a udeľuje `1.5 HP / 0.5 s`.

---

## 26. Polárna Líška *(Rimefang Arctic Fox)*
* **Koncept:** Bleskovo rýchla biela šelma severu, ktorá sa nenechá chytiť v priamke — krúži v oblúkoch, víri sneh a mätie korisť.
* **Vizuál a paleta:** Snehobiela huňatá srsť s modrastým tieňom, veľký chvost, ľadovomodré oči (`#1E293B`, `#94A3B8`, `#F1F5F9`, `#38BDF8`).
* **Základné parametre:** `baseHp = 3`, `speed = 270 px/s`, `radius = 26 px`, `critChance = 0.25`.
* **5 útokov:**
  1. **Mrazivé chňapnutie:** Rýchle uhryznutie s miernym podchladením (`2 HP`, `-15 %` rýchlosť hráča na `1.5 s`).
  2. **Oblúkový flankovací úskok:** Namiesto priameho behu šprintuje v polkruhu okolo hráča rýchlosťou `360 px/s` a na konci prudko vyrazí na bok (`4 HP`).
  3. **Snehová stopa:** Počas `3 s` šprintu necháva za chvostom mrazivú snehovú čiaru (`trvanie 3.5 s`), ktorá spomaľuje hráča o `25 %`.
  4. **Vyhodenie snehu do očí:** Prudkou otočkou hodí kužeľ snehu (`dosah 150 px`, `2 HP`), ktorý na `1.5 s` mierne spomalí hráča.
  5. **Zimný prelud (Snow Mirage):** Pri `50 % HP` prudko odskočí a nechá na pôvodnom mieste `1` snehovú návnadu, ktorá po `1.2 s` alebo zásahu praskne do mrazivého oblaku (`polomer 90 px`, `3 HP`).

---

## 27. Krvavý Netopier *(Nightwing Giant Bat)*
* **Koncept:** Obrí nočný netopier z temných jaskýň, ktorý lieta trhavým letom, oslabuje korisť ultrazvukom a lieči sa jej krvou.
* **Vizuál a paleta:** Kožovité čierno-vínové krídla, špicaté uši, ostré tesáky, červené oči (`#140D12`, `#4C1D2D`, `#9F1239`, `#FB7185`).
* **Základné parametre:** `baseHp = 3`, `speed = 260 px/s`, `radius = 28 px`.
* **5 útokov:**
  1. **Sanie krvi (Vampiric Bite):** Kontaktné uhryznutie za `2 HP`, ktoré netopierovi vráti `2 HP`.
  2. **Ultrazvukový vresk (Sonic Cone):** Vypustí 3 rozširujúce sa zvukové oblúky v kuželi smerom na hráča (`dosah 260 px`, `3 HP` + krátke spomalenie).
  3. **Trhavý kľučkovací let:** Každých `1.5 s` prudko zmení výšku/uhol náletu, takže sa ťažšie triafa pomalými projektilmi.
  4. **Kruhový ultrazvukový impulz:** Keď je obkľúčený alebo zranený, vyšle 360° zvukovú vlnu (`polomer 150 px`, `3.5 HP`).
  5. **Privolanie malého roja:** Pri `50 % HP` zavrieska a z okraja obrazovky priletia `3` drobné netopiere (`1 HP`, `300 px/s`, `1 HP` úder).

---

## 28. Praveký Zubor *(Tundra Aurochs)*
* **Koncept:** Masívny praveký divý býk severskej tundry s obrovskou hrivou a ťažkými zahnutými rohmi — živé baranidlo.
* **Vizuál a paleta:** Tmavá čokoládovo-čierna huňatá predná časť, svetlejšie zadné nohy, masívne zahnuté rohy (`#171210`, `#3E2B22`, `#A89F91`, `#F59E0B`).
* **Základné parametre:** `baseHp = 19`, `speed = 170 px/s`, `radius = 48 px`.
* **5 útokov:**
  1. **Nabratie rohmi:** Ťažký kontaktný úder s veľkým odhodením (`4 HP`).
  2. **Hromový nájazd (Bull Charge):** Zahrabe kopytami a vypustí paru z nozdier (`0.75 s` príprava so šípkou), potom sa rúti vpred `520 px/s` na vzdialenosť `500 px` (`9 HP`).
  3. **Prachová clona:** Pri prudkom zastavení z nájazdu rozvíri okolo seba hustý oblak prachu (`polomer 150 px`, `3 s`), ktorý mierne spomaľuje hráča (`-20 %`).
  4. **Drtivý dupot:** Zadupanie všetkými nohami vytvorí 2 po sebe idúce kruhové vlny (`polomer 130 px` a `200 px`, `5 HP`).
  5. **Rozbeh stáda:** Ak sú nablízku ďalší zubry (do `300 px`), spustia nájazd synchrónne v rovnobežnej vlne.

---

## 29. Nočná Sova *(Phantom Snow Owl)*
* **Koncept:** Nehlučný obrovský dravec zimných lesov, ktorý plachtí nad korunami stromov a nečakane zosadá na korisť.
* **Vizuál a paleta:** Bielo-sivé pruhované operenie, široké tiché krídla, veľké svietiace zlaté oči (`#1E242B`, `#94A3B8`, `#F8FAFC`, `#FACC15`).
* **Základné parametre:** `baseHp = 5`, `speed = 250 px/s`, `radius = 32 px`, `critChance = 0.25`.
* **5 útokov:**
  1. **Nehlučný úder pazúrmi:** Kontaktný útok s vysokou šancou na crit (`2.5 HP`, `25 %` crit).
  2. **Tichý nočný nálet:** Na `1.0 s` spriehľadní siluetu na `35 %` a bez varovného zvuku preletí cez pozíciu hráča (`5 HP`).
  3. **Mrazivý závan krídel:** Jedným hlbokým záberom krídel vyšle polmesiac ľadového vzduchu (`dosah 260 px`, `3 HP`, spomalenie `-25 %` na `2 s`).
  4. **Zovretie pazúrmi (Talon Pin):** Pri zásahu na blízko na `0.8 s` pribrzdí hrdinu (`-40 %` rýchlosť) a hneď odletí o `160 px` do bezpečia.
  5. **Vejár ostrých pier:** Vypustí `5` rýchlych bielych pier v širokom rozptyle `60°` (`2 HP` za pero).

---

## 30. Mrazivý Mamut *(Fimbulvetr Mammoth)*
* **Koncept:** Kolosálny praveký srstnatý mamut pokrytý námrazou — najťažšie divé zviera severskej tundry, vhodné ako neskorý elitný nepriateľ alebo boss.
* **Vizuál a paleta:** Dlhá hrdzavohnedá srsť s cencúľmi ľadu, obrovské zakrivené kly, dlhý pohyblivý chobot, oblaky mrazivej pary (`#231814`, `#5C3D2E`, `#E2DDD5`, `#7DD3FC`).
* **Základné parametre:** `baseHp = 35`, `speed = 120 px/s`, `radius = 64 px`, imúnny voči odhodeniu.
* **5 útokov:**
  1. **Zametací švih klami:** Obrovský predný oblúk klami (`uhol 160°`, `dosah 165 px`, `7 HP` + silné odhodenie).
  2. **Úder chobotom (Trunk Slam):** Po `0.7 s` zdvihnutí chobota udrie priamo pred seba do línie (`dĺžka 240 px`, `šírka 80 px`, `9 HP`).
  3. **Zemetrasenie tundry:** Zdvihne predné nohy (`0.9 s` príprava) a dupnutím vyšle obrovskú expandujúcu rázovú vlnu (`polomer 340 px`, `8 HP`) s prasklinami v zemi.
  4. **Mrazivé zatrúbenie (Blizzard Trumpet):** Cez chobot vyfúkne široký kužeľ víchrice a ľadových kryštálov (`dosah 320 px`, uhol `70°`, `5 HP` + spomalenie `-35 %` na `3 s`).
  5. **Nezastaviteľný nájazd ľadovca:** Po `1.0 s` príprave sa rozbehne vpred (`400 px/s`, `dĺžka 560 px`, `12 HP`), pričom po celej dráhe necháva mrazivé ľadové úlomky (`2 HP` pri stúpení).

