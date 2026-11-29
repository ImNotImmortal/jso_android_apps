package com.example.my_recipes.data

object SampleData {
    val categories = listOf("Všetky", "Tradičné", "Polievky", "Hlavné jedlá", "Dezerty", "Šaláty", "Rýchle", "Talianske")

    val recipes = listOf(
        Recipe(
            id = "1",
            title = "Bryndzové halušky",
            categories = listOf("Tradičné", "Hlavné jedlá"),
            prepTimeMinutes = 35,
            difficulty = "Stredné",
            calories = 650,
            servings = 4,
            description = "Tradičné slovenské národné jedlo zo zemiakového cesta, poctivej bryndze a chrumkavej slaninky.",
            ingredients = listOf(
                "700 g zemiakov",
                "300 g hladkej múky",
                "1 ks vajce",
                "250 g bryndze",
                "150 g údenej slaniny",
                "100 ml kyslej smotany",
                "Soľ podľa chuti"
            ),
            instructions = listOf(
                "Zemiaky očistíme a nastrúhame na jemnom strúhadle.",
                "Pridáme vajce, soľ a postupne primiešame múku, kým nevznikne primerane husté cesto.",
                "Vo veľkom hrnci necháme zovrieť osolenú vodu.",
                "Cesto pretláčame cez haluškovač priamo do vriacej vody.",
                "Keď halušky vyplávajú na povrch, varíme ich ešte 2 minúty a potom ich vyberieme.",
                "V miske zmiešame teplé halušky s bryndzou a trochou kyslej smotany.",
                "Slaninu nakrájame na kocky a opražíme do chrumkava. Podávame s opraženou slaninkou a výpekom."
            ),
            iconEmoji = "🥓"
        ),
        Recipe(
            id = "2",
            title = "Kotlíkový guľáš",
            categories = listOf("Tradičné", "Polievky", "Hlavné jedlá"),
            prepTimeMinutes = 120,
            difficulty = "Stredné",
            calories = 580,
            servings = 6,
            description = "Hustý a voňavý guľáš z hovädzieho a bravčového mäsa so zemiakmi a divokým korením.",
            ingredients = listOf(
                "500 g hovädzieho mäsa",
                "500 g bravčového pleca",
                "4 ks veľkej cibule",
                "600 g zemiakov",
                "3 strúčiky cesnaku",
                "2 PL mletej červenej papriky",
                "1 ČL rasce",
                "2 ks čerstvej papriky",
                "2 ks rajčín",
                "Soľ, čierne korenie, majoránka"
            ),
            instructions = listOf(
                "Cibuľu nakrájame nadrobno a opražíme na masti do sklovita.",
                "Pridáme nakrájané mäso, orestujeme ho a posypeme mletou červenou paprikou.",
                "Podlejeme trochou vody alebo vývaru, pridáme rascu, cesnak a dusíme pod pokrievkou.",
                "Po hodine dusenia pridáme nakrájanú papriku, rajčiny a zemiaky nakrájané na kocky.",
                "Dovaríme, kým zemiaky a mäso nezmäknú. Na záver dochutíme majoránkou a soľou."
            ),
            iconEmoji = "🍲"
        ),
        Recipe(
            id = "3",
            title = "Krémová hovädzia sviečková na smotane",
            categories = listOf("Hlavné jedlá", "Tradičné"),
            prepTimeMinutes = 90,
            difficulty = "Náročné",
            calories = 720,
            servings = 4,
            description = "Lahodná sviečková na smotane s koreňovou zeleninou, brusnicami a domáca knedľa.",
            ingredients = listOf(
                "800 g hovädzej sviečkovej alebo stehna",
                "2 ks mrkvy",
                "1 ks petržlenu",
                "1/2 ks zeleru",
                "2 ks cibule",
                "200 ml smotany na šľahanie",
                "2 PL plnotučnej horčice",
                "Citrónová šťava, divoké korenie (bobkový list, nové korenie)",
                "Brusnicový džem k podávaniu"
            ),
            instructions = listOf(
                "Mäso osolíme, okoreníme a sprudka opražíme zo všetkých strán na oleji.",
                "Na výpeku opražíme nakrájanú koreňovú zeleninu a cibuľu do zlatista.",
                "Pridáme horčicu, korenie, vrátime mäso a zalejeme vodou. Dusíme do zmäknutia.",
                "Mäso vyberieme, vyberieme bobkový list a zeleninu rozmixujeme do hladka.",
                "Pridáme smotanu, dochutíme citrónovou šťavou a soľou. Podávame s knedľou a brusnicami."
            ),
            iconEmoji = "🥩"
        ),
        Recipe(
            id = "4",
            title = "Vianočná kapustnica so klobásou a hubami",
            categories = listOf("Polievky", "Tradičné"),
            prepTimeMinutes = 75,
            difficulty = "Stredné",
            calories = 420,
            servings = 6,
            description = "Poctivá kyslá kapustnica s údeným mäsom, domácou klobáskou a sušenými dubákmi.",
            ingredients = listOf(
                "500 g kyslej kapusty",
                "300 g údeného mäsa",
                "2 ks domácej klobásy",
                "50 g sušených húb",
                "1 ks cibule",
                "2 strúčiky cesnaku",
                "10 ks sušených sliviek",
                "Mletá červená paprika, bobkový list, čierne korenie"
            ),
            instructions = listOf(
                "Sušené huby namočíme vopred do teplej vody.",
                "V hrnci uvaríme údené mäso s bobkovým listom a čiernym korením.",
                "Pridáme prekrojenú kyslú kapustu, namočené huby aj s vodou a nakrájanú cibuľu.",
                "Po 45 minútach pridáme klobásu a sušené slivky.",
                "Keď je všetko mäkké, klobásu a údené mäso vyberieme, nakrájame a vrátime späť."
            ),
            iconEmoji = "🥣"
        ),
        Recipe(
            id = "5",
            title = "Krémová hokkaido tekvicová polievka",
            categories = listOf("Polievky", "Rýchle"),
            prepTimeMinutes = 30,
            difficulty = "Ľahké",
            calories = 240,
            servings = 4,
            description = "Jemná a hrejivá polievka z pečenej tekvice Hokkaido s kokosovým mliekom a opraženými semienkami.",
            ingredients = listOf(
                "1 ks tekvice Hokkaido",
                "1 ks cibule",
                "2 strúčiky cesnaku",
                "200 ml kokosového mlieka",
                "1 ČL mletého zázvoru",
                "700 ml zeleninového vývaru",
                "Tekvicové semienka na ozdobu",
                "Olivový olej, soľ, korenie"
            ),
            instructions = listOf(
                "Tekvicu poumývame, rozkrojíme, vydlabeme semienka a nakrájame na kocky (šupku necháme).",
                "Cibuľu a cesnak opražíme na hrnci s olivovým olejom.",
                "Pridáme tekvicu, zázvor, podlejeme vývarom a varíme cca 20 minút do zmäknutia.",
                "Polievku rozmixujeme ponorným mixérom dohladka.",
                "Vmiešame kokosové mlieko, dochutíme soľou a podávame posypané opraženými semienkami."
            ),
            iconEmoji = "🎃"
        ),
        Recipe(
            id = "6",
            title = "Talianska Pizza Margherita",
            categories = listOf("Hlavné jedlá", "Talianske"),
            prepTimeMinutes = 40,
            difficulty = "Stredné",
            calories = 520,
            servings = 2,
            description = "Klasická neapolská pizza s paradajkovým základom, čerstvou mozzarellou a bazalkou.",
            ingredients = listOf(
                "400 g hladkej múky (typ 00)",
                "250 ml vlažnej vody",
                "7 g sušeného droždia",
                "1 ČL cukru",
                "2 PL olivového oleja",
                "200 g lúpaných rajčín (San Marzano)",
                "200 g čerstvej mozzarelly",
                "Čerstvá bazalka, soľ"
            ),
            instructions = listOf(
                "Z vody, droždia a cukru pripravíme kvások.",
                "Zmiesime múku, kvások, olej a soľ do hladkého cesta a necháme kysnúť 1 hodinu.",
                "Cesto rozvaľkáme na tenký okrúhly tvar.",
                "Potrieme rozmixovanými rajčinami so štipkou soli, obložíme plátkami mozzarelly.",
                "Pečieme na najvyššej teplote (250 °C) cca 8 - 10 minút. Ozdobíme lístkami bazalky."
            ),
            iconEmoji = "🍕"
        ),
        Recipe(
            id = "7",
            title = "Spaghetti Carbonara",
            categories = listOf("Hlavné jedlá", "Talianske", "Rýchle"),
            prepTimeMinutes = 20,
            difficulty = "Stredné",
            calories = 610,
            servings = 4,
            description = "Pravé talianske špagety bez smotany, len s guanciale, žĺtkami a syrom Pecorino Romano.",
            ingredients = listOf(
                "400 g špagiet",
                "150 g guanciale alebo pancetty",
                "4 ks vaječných žĺtkov",
                "1 ks celého vajca",
                "100 g syra Pecorino Romano alebo Parmigiano Reggiano",
                "Čerstvo mleté čierne korenie",
                "Soľ do vody na špagety"
            ),
            instructions = listOf(
                "Špagety uvaríme vo vriacej osolenej vode al dente.",
                "Guanciale nakrájame na prúžky a opražíme na panvici na miernom ohni do chrumkava.",
                "V miske vyšľaháme žĺtky, celé vajce, nastrúhaný syr a veľa čierneho korenia.",
                "Uvarené špagety presunieme priamo do panvice s guanciale (odstavíme z ohňa!).",
                "Vlejeme vajíčkovú zmes, pridáme naberačku vody zo špagiet a rýchlo miešame, kým nevznikne krémová omáčka."
            ),
            iconEmoji = "🍝"
        ),
        Recipe(
            id = "8",
            title = "Nadýchané domáce palacinky",
            categories = listOf("Dezerty", "Rýchle"),
            prepTimeMinutes = 25,
            difficulty = "Ľahké",
            calories = 380,
            servings = 4,
            description = "Jemné a tenké palacinky plnené obľúbeným džemom, tvarohom alebo lieskovoorieškovým krémom.",
            ingredients = listOf(
                "500 ml mlieka",
                "200 g hladkej múky",
                "2 ks vajec",
                "1 balíček vanilkového cukru",
                "Štipka soli",
                "Olej na pečenie",
                "Jahodový džem, nutella alebo tvaroh na plnenie"
            ),
            instructions = listOf(
                "Mlieko, múku, vajcia, vanilkový cukor a štipku soli spolu vyšľaháme na hladké riedke cesto.",
                "Cesto necháme 10 minút odstáť.",
                "Rozpálenú panvicu jemne potrieme olejom.",
                "Nalievame tenkú vrstvu cesta a pečieme z oboch strán do zlatista.",
                "Naplníme džemom alebo čokoládou, zrolujeme a posypeme práškovým cukrom."
            ),
            iconEmoji = "🥞"
        ),
        Recipe(
            id = "9",
            title = "Tradičné talianske Tiramisu",
            categories = listOf("Dezerty", "Talianske"),
            prepTimeMinutes = 30,
            difficulty = "Stredné",
            calories = 490,
            servings = 6,
            description = "Dezert z piškót namáčaných v silnej káve s amarettom a lahodného krému z Mascarpone.",
            ingredients = listOf(
                "500 g Mascarpone",
                "4 ks čerstvých vajec (rozdelených na žĺtky a bielky)",
                "100 g práškového cukru",
                "300 g dlhých piškót (Savoiardi)",
                "300 ml silnej uvarenej kávy (espresso)",
                "3 PL likéru Amaretto alebo rumu",
                "Kakaový prášok na posypanie"
            ),
            instructions = listOf(
                "Žĺtky vyšľaháme s cukrom do svetlej peny, potom vmiešame Mascarpone.",
                "Z bielkov vyšľaháme tuhý sneh a jemne ho zapracujeme do mascarpone krému.",
                "Kávu zmiešame s Amarettom.",
                "Piškóty krátko namáčame v káve a ukladáme na dno formy.",
                "Rovnomerne rozotrieme polovicu krému, uložíme druhú vrstvu namočených piškót a druhú časť krému.",
                "Dáme vychladiť do chladničky aspoň na 4 hodiny. Pred podávaním husté posypeme kakaom."
            ),
            iconEmoji = "🍰"
        ),
        Recipe(
            id = "10",
            title = "Caesar šalát s grilovaným kuracím mäsom",
            categories = listOf("Šaláty", "Rýchle"),
            prepTimeMinutes = 25,
            difficulty = "Ľahké",
            calories = 350,
            servings = 2,
            description = "Chrumkavý rímsky šalát s domácom dresingom, grilovaným kuracím prsom, krutónmi a hoblinami parmezánu.",
            ingredients = listOf(
                "2 hlávky rímskeho šalátu",
                "300 g kuracích prsníkov",
                "50 g parmezánu",
                "2 plátky hriankového chleba na krutóny",
                "3 PL majonézy alebo bieleho jogurtu",
                "1 ČL dijonskej horčice",
                "1 strúčik cesnaku",
                "2 ks sardeliek (anchovies)",
                "Olivový olej, citrónová šťava, soľ, čierne korenie"
            ),
            instructions = listOf(
                "Kuracie prsia osolíme, okoreníme a ugrilujeme na panvici. Nakrájame na plátky.",
                "Chlieb nakrájame na kocky a opražíme na olivovom oleji do chrumkava (krutóny).",
                "Dresing: vymiešame majonézu, horčicu, pretlačený cesnak, nasekané sardelky, citrónovú šťavu a soľ.",
                "Rímsky šalát nakrájame na sústa a premiešame s dresingom.",
                "Na vrch uložíme teplé kuracie mäso, krutóny a posypeme hoblinami parmezánu."
            ),
            iconEmoji = "🥗"
        )
    )
}
