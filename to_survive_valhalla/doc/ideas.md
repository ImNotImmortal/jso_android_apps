# 💡 Nápady na zlepšenie hry – To Survive Valhalla

Zoznam 30 nápadov na nové zbrane, nepriateľov, mechaniky, vizuálne vylepšenia a obsah, ktoré je možné postupne pridávať do hry. Každú položku je možné priebežne odškrtávať (`[x]`).

---

## ⚔️ Nové aktívne útoky a zbrane

- [ ] **1. Gungnir (Odinova kopija)**  
  Ultrarýchla zlatá kopija, ktorá vždy cieli na nepriateľa s najvyšším HP, prerazí celú líniu príšer v smere letu a na konci dráhy vytvorí krátky runový výbuch.
- [ ] **2. Mrazivý dych Jotunheimu (Frost Nova)**  
  Pravidelná ľadová tlaková vlna šíriaca sa okolo hrdinu, ktorá poškodí všetkých blízkych nepriateľov a spomalí ich pohyb na niekoľko sekúnd (ideálna obrana proti rýchlym vlkom).
- [ ] **3. Huginn a Muninn (Odinove havrany)**  
  Dvojica havranov lietajúcich nad bojiskom, ktoré sa samostatne vrhajú na nepriateľov s najnižším HP a zároveň dokážu zbierať vzdialené XP guličky.
- [ ] **4. Runová pasca (Seidr Trap)**  
  Hrdina pri behu zanecháva na zemi svietiace runové kruhy. Keď do pasce vstúpi nepriateľ, kruh po krátkom záblesku vybuchne, zraní okolie a odhodí dav.
- [ ] **5. Lúč Bifröstu (Bifröst Beam)**  
  Mohutný zvislý stĺp svetla z neba, ktorý na chvíľu zasiahne najhustejšiu skupinu nepriateľov na obrazovke a opakovane spaľuje všetko vo svojom dosahu.
- [ ] **6. Náraz štítom (Shield Wave)**  
  Ťažký úder vikingským štítom v smere pohybu hráča, ktorý vyvolá rázovú vlnu, udelí poškodenie a silno odhodí (knockback) nepriateľov, čím uvoľní cestu na únik.
- [ ] **7. Jedovatá stopa Jörmungandra (Venom Trail)**  
  Za bežiacim hrdinom zostáva dočasná zelená toxická hmla, ktorá priebežne zraňuje a oslabuje prenasledovateľov za jeho chrbtom.
- [ ] **8. Kazdy tretí/piatý utok silnejší**

---

## 👹 Noví nepriatelia a bossovia

- [x] **8. Draugr Bojovník (Undead Viking)**  
  Implementovaný ako bežný nepriateľ **[Draugr Bojovník](enemies/draugr_raider.md)** (`DraugrRaider`) a jeho boss variant **[Dread Jarl](enemies/dread_jarl_boss.md)** (`DreadJarlBoss` so sekom sekerou, nárazom štítom s odhodením a 360° posmrtným švihom).
- [ ] **9. Ľadový Troll (Jötunn Brute)**  
  Pomalý, masívny nepriateľ s veľkým počtom životov, odolný voči odhodeniu, ktorý sa pri smrti roztriešti na ľadové úlomky zraňujúce okolie.
- [x] **10. Draugr Lukostrelec / Hádzač kopijí (Ranged Enemy)**  
  Implementovaný ako strelecký nepriateľ **[Draugr Lukostrelec](enemies/draugr_bonebow.md)** (`DraugrBonebow`, odstup `380–520 px`, *Prekliaty šíp* `3.0 HP`) a jeho boss variant **[Dread Huntsman](enemies/dread_huntsman_boss.md)** (`DreadHuntsmanBoss` s *Prekliatym šípom*, `30°` *Vejárovou salvou 3 šípov* a `110 px` *Dažďom kostných šípov*).
- [ ] **11. Temný Seidr Šaman (Support Enemy)**  
  Podporná jednotka v zadných radoch, ktorá každých pár sekúnd vyčaruje auru zrýchľujúcu alebo liečiacu nepriateľov okolo seba.
- [ ] **12. Ohnivý Imp z Muspelheimu (Ember Imp)**  
  Malý, veľmi rýchly nepriateľ s nízkym HP, ktorý pri priblížení k hrdinovi zasvieti a po krátkom varovaní vybuchne do plošného poškodenia.
- [ ] **13. Mini-Bossovia a Elitné varianty (každé 2–3 minúty)**  
  Väčšie, žiariace verzie bežných nepriateľov (napr. *Alfa Horský Vlk*, *Starobylý Ent*) s vlastným HP barom a garantovaným dropom truhly s vylepšením.
- [ ] **14. Mytologickí Bossovia (Fenrir, Surtr, Hel)**  
  Veľkí bossovia v 5., 10. a 15. minúte s telegrafovanými útokmi (červené varovné zóny na zemi, skoky, kruhové salvy projektilov) a vlastnou hudbou.

---

## 🛡️ Pasívne schopnosti, synergie a bojové mechaniky

- [ ] **15. Evolúcie zbraní (Weapon Evolutions)**  
  Kombinácia zbrane na maximálnej úrovni s prislúchajúcim pasívnym artefaktom ju premení na legendárnu podobu (napr. *Mjolnir + Prsteň Búrky = Búrkový Mjolnir* s výbojmi pri každom zásahu).
- [ ] **16. Pasívne artefakty (rozšírenie `passive/`)**  
  Pridanie pasívnych predmetov pri level-upe: *Brnenie Einherjar* (redukcia poškodenia), *Runové čižmy* (+rýchlosť), *Magnetický amulet* (+dosah zberu XP), *Krv Berserkra* (regenerácia HP) a *Odinovo oko* (+kritická šanca).
- [ ] **17. Aktívny úskok (Dodge Roll / Dash)**  
  Samostatné akčné tlačidlo s cooldownom (napr. 4 sekundy), ktoré umožní rýchly úskok v smere pohybu s krátkou nezraniteľnosťou (i-frames) cez nepriateľov.
- [ ] **18. Režim Berserkra (Rage Meter)**  
  Ukazovateľ zúrivosti, ktorý sa plní zabíjaním nepriateľov; po naplnení získa hrdina na niekoľko sekúnd červenú auru, +30 % rýchlosť útoku a zvýšené poškodenie.
- [ ] **19. Reroll, Banish a Skip na Level-Up obrazovke**  
  Obmedzený počet možností na pretočenie 3 ponúknutých kariet vylepšení alebo vyradenie nechcenej zbrane zo zvyšku hry.
- [ ] **20. Vzácnosti vylepšení (Common / Rare / Epic / Legendary)**  
  Farebné odlíšenie kariet pri level-upe podľa vzácnosti (sivá, modrá, fialová, zlatá), kde vzácnejšie karty dávajú citeľne silnejšie bonusy.

---

## 🗺️ Svet, udalosti a interaktivita mapy

- [ ] **21. Severské biómy a bohatšie prostredie**  
  Viacero máp (*Zasnežené hory Midgardu*, *Temný les Yggdrasilu*, *Sopečný Muspelheim*) s procedurálnym terénom, kameňmi, runovými obeliskami a efektmi počasia (sneženie, popol, hmla).
- [ ] **22. Rozbiteľné objekty na mape (Sudy, Runové kryštály, Ohniská)**  
  Náhodne rozmiestnené objekty v prostredí, z ktorých po zničení vypadnú bonusy: vikingské jedlo (+HP), magnet na všetky XP guličky, bomba zničiaca všetkých nepriateľov na obrazovke alebo zlato.
- [ ] **23. Dynamické udalosti a vlny (Swarm Events)**  
  Časované udalosti počas prežitia – napríklad *"Lov svorky"* (kruh vlkov obkľúči hráča), *"Hmla Niflheimu"* (znížená viditeľnosť + bonus XP) alebo *"Dážď meteoritov"*.
- [ ] **24. Svätyne Bohov (Shrines na mape)**  
  Zriedkavé oltáre rozmiestnené vo svete (so šípkou na okraji obrazovky). Zotrvanie v kruhu oltára na 3 sekundy udelí silné požehnanie alebo okamžitý level-up.

---

## 🎨 Vizuál, zvuk a „Game Feel“

- [ ] **25. Zvukové efekty a vikingský soundtrack (SFX & BGM)**  
  Pridanie zvukov pre výstrely luku, švih meča, údery Mjolniru, praskanie bleskov, zavýjanie vlkov, zbieranie XP a atmosférickej severskej hudby s ovládaním hlasitosti v nastaveniach.
- [ ] **26. Hit-flash, Knockback a časticové efekty (Game Juice)**  
  Krátke biele prebliknutie nepriateľa pri zásahu, jemné odhodenie po údere, mierny *screen shake* pri kritických zásahoch/výbuchoch, červená vineta pri zranení hráča a efekt rozpadu pri smrti nepriateľa.
- [x] **27. Detailná animácia hrdinu a ostatných nepriateľov**  
  Prepracovanie hrdinu (Viking) a `WalkingTree` do rovnako detailného a plynulo animovaného štýlu ako `WildWolf` (krok a vlajúci plášť pri behu, kývajúce sa konáre a korene stromu).

---

## 🏆 Progresia, UI a znovuhrateľnosť

- [ ] **28. Meta-progresia vo Valhalle (Trvalé vylepšenia)**  
  Zbieranie zlata alebo padlých duší počas hry a ich investovanie v hlavnom menu do trvalých bonusov (+Max HP, +Poškodenie, +Rýchlosť, +Zisk XP, štartovacia obnova života).
- [ ] **29. Výber viacerých hrateľných hrdinov**  
  Odomykateľné postavy s vlastným vzhľadom, počiatočnou zbraňou a unikátnou pasívnou výhodou (napr. *Björn Lovec* s Lukom, *Astrid Štítonoska* s Mečom a vyšším HP, *Torsten Runomág* s Reťazovým bleskom).
- [ ] **30. Podrobné štatistiky po hre, Bestiár a Výzvy (Achievements)**  
  Prehľadná výsledková obrazovka po Game Over (celkové poškodenie a DPS každej zbrane, počty zabitých nepriateľov podľa typu), denník príšer a systém výziev s odmenami.
