package com.example.testme.data

import android.content.Context
import com.example.testme.model.Question
import com.example.testme.model.QuestionType
import com.example.testme.model.TestFolder
import java.io.File

class TestRepository(private val context: Context) {

    private val testsDir = File(context.filesDir, "tests").apply {
        if (!exists()) {
            mkdirs()
        }
    }

    init {
        // Always ensure sample tests exist and are up to date
        seedSampleTests()
    }

    fun getAllTestFolders(): List<TestFolder> {
        val files = testsDir.listFiles { _, name -> name.endsWith(".json") } ?: return emptyList()
        return files.mapNotNull { file ->
            runCatching {
                val content = file.readText()
                TestFolder.fromJsonObject(content)
            }.getOrNull()
        }.sortedByDescending { it.createdAt }
    }

    fun getTestFolderById(id: String): TestFolder? {
        val file = File(testsDir, "$id.json")
        if (!file.exists()) return null
        return runCatching {
            TestFolder.fromJsonObject(file.readText())
        }.getOrNull()
    }

    fun saveTestFolder(folder: TestFolder): Boolean {
        return runCatching {
            val file = File(testsDir, "${folder.id}.json")
            file.writeText(folder.toJsonObject().toString(2))
            true
        }.getOrDefault(false)
    }

    fun importJson(jsonContent: String, defaultTitle: String = "Importovaný test"): Result<TestFolder> {
        return runCatching {
            var folder = TestFolder.fromJsonObject(jsonContent)
            if (folder.title.isBlank() || folder.title == "Nový test") {
                folder = folder.copy(title = defaultTitle)
            }
            if (folder.questions.isEmpty()) {
                throw IllegalArgumentException("JSON neobsahuje žiadne platné otázky.")
            }
            saveTestFolder(folder)
            folder
        }
    }

    fun deleteTestFolder(id: String): Boolean {
        val file = File(testsDir, "$id.json")
        return if (file.exists()) file.delete() else false
    }

    fun seedSampleV4CapitalsTest(): TestFolder {
        val v4Sample = TestFolder(
            id = "v4_capitals_sample",
            title = "Hlavné mestá krajín V4",
            description = "Test vedomostí o hlavných mestách Vyšehradskej štvorky - všetky otázky sú otvorené",
            questions = listOf(
                Question(
                    id = "v4_1",
                    text = "Aké je hlavné mesto Slovenska?",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Hlavným mestom Slovenska je Bratislava.",
                    keywords = listOf("Bratislava")
                ),
                Question(
                    id = "v4_2",
                    text = "Ktoré mesto je hlavným mestom Českej republiky?",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Hlavným mestom Českej republiky je Praha.",
                    keywords = listOf("Praha")
                ),
                Question(
                    id = "v4_3",
                    text = "Ktoré je hlavné mesto Poľska?",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Hlavným mestom Poľska je Varšava.",
                    keywords = listOf("Varsava", "Warsaw")
                ),
                Question(
                    id = "v4_4",
                    text = "Aké je hlavné mesto Maďarska?",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Hlavným mestom Maďarska je Budapešť.",
                    keywords = listOf("Budapest")
                ),
                Question(
                    id = "v4_5",
                    text = "Vymenujte všetky 4 štáty Vyšehradskej skupiny (V4) a ich hlavné mestá.",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Vyšehradskú skupinu V4 tvoria Slovensko (Bratislava), Česko (Praha), Poľsko (Varšava) a Maďarsko (Budapešť).",
                    keywords = listOf("Slovensko", "Bratislava", "Cesko", "Praha", "Polsko", "Varsava", "Madarsko", "Budapest")
                )
            )
        )
        saveTestFolder(v4Sample)
        return v4Sample
    }

    fun seedSampleOpenQuestionsTest(): TestFolder {
        val openSample = TestFolder(
            id = "open_questions_sample",
            title = "Všeobecné vedomosti (Otvorené AI otázky)",
            description = "Ukážkový test pozostávajúci výhradne z otvorených otázok vyhodnocovaných prostredníctvom AI",
            questions = listOf(
                Question(
                    id = "oq1",
                    text = "Vysvetlite, čo je to fotosyntéza a aký má význam.",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Fotosyntéza je biologický proces, pri ktorom rastliny premieňajú slnečné svetlo, vodu a oxid uhličitý na organické látky (glukózu) a uvoľňujú kyslík.",
                    keywords = listOf("slnecne", "voda", "oxid uhlicity", "glukoza", "kyslik")
                ),
                Question(
                    id = "oq2",
                    text = "Vysvetlite, prečo nastáva striedanie dňa a noci na Zemi.",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Striedanie dňa a noci je spôsobené rotáciou Zeme okolo svojej vlastnej osi raz za 24 hodín.",
                    keywords = listOf("rotacia", "otacanie", "osi", "Zeme", "24 hodin")
                ),
                Question(
                    id = "oq3",
                    text = "Čo je to gravitácia?",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Gravitácia je príťažlivá sila, ktorou sa hmotné telesá vzájomne priťahujú v závislosti od ich hmotnosti a vzdialenosti.",
                    keywords = listOf("sila", "pritazlivost", "hmotnost", "teleso", "pritahovanie")
                ),
                Question(
                    id = "oq4",
                    text = "Opíšte hlavnú funkciu srdca v ľudskom tele.",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Srdce funguje ako svalová pumpa, ktorá pumpuje krv cez cievny systém a distribuuje kyslík a živiny do celého tela.",
                    keywords = listOf("pumpa", "krv", "kyslik", "ziviny", "cievy")
                ),
                Question(
                    id = "oq5",
                    text = "Čo je to atmosféra a prečo je dôležitá pre Zem?",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Atmosféra je plynný obal Zeme, ktorý obsahuje kyslík potrebný pre dýchanie, chráni povrch pred nebezpečným žiarením a reguluje teplotu.",
                    keywords = listOf("plynny obal", "kyslik", "dychanie", "ziarenie", "teplota")
                )
            )
        )
        saveTestFolder(openSample)
        return openSample
    }

    fun seedSampleTests() {
        val sampleGeografia = TestFolder(
            id = "geo_sample",
            title = "Geografia a Príroda",
            description = "Kombinovaný test: výber z možností aj otvorené AI otázky",
            questions = listOf(
                Question(
                    id = "g1",
                    text = "Aké je hlavné mesto Slovenska?",
                    options = listOf("Košice", "Bratislava", "Žilina", "Banská Bystrica"),
                    correctIndex = 1
                ),
                Question(
                    id = "g2",
                    text = "Vysvetlite, čo je to fotosyntéza a prečo je dôležitá.",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Fotosyntéza je proces, pri ktorom rastliny pomocou slnečnej energie, vody a oxidu uhličitého vyrábajú glukózu a uvoľňujú kyslík.",
                    keywords = listOf("slnecne", "voda", "oxid uhlicity", "glukoza", "kyslik")
                ),
                Question(
                    id = "g3",
                    text = "Ktorý je najvyšší vrch Slovenska?",
                    options = listOf("Kriváň", "Gerlachovský štít", "Rysy", "Lomnický štít"),
                    correctIndex = 1
                ),
                Question(
                    id = "g4",
                    text = "Opíšte kolobeh vody v prírode.",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Voda sa vyparuje z oceánov a zeme, tvorí oblaky (zrážky), prší späť na zem a riekami steká do mora.",
                    keywords = listOf("vyparovanie", "oblaky", "zrazky", "dazd", "rieky")
                )
            )
        )

        val sampleIT = TestFolder(
            id = "it_sample",
            title = "IT a Programovanie v Kotline",
            description = "Test pre vývojárov z oblasti Android a Kotlin",
            questions = listOf(
                Question(
                    id = "it1",
                    text = "Ktoré kľúčové slovo v Kotline sa používa pre nemenné (read-only) premenné?",
                    options = listOf("var", "val", "const", "let"),
                    correctIndex = 1
                ),
                Question(
                    id = "it2",
                    text = "Čo je to Jetpack Compose a aká je jeho hlavná výhoda?",
                    type = QuestionType.OPEN_ENDED,
                    sampleAnswer = "Jetpack Compose je moderný deklaratívny UI toolkit pre Android, ktorý zjednodušuje tvorbu používateľského rozhrania pomocou Kotlinu.",
                    keywords = listOf("deklarativny", "ui", "toolkit", "android", "kotlin")
                ),
                Question(
                    id = "it3",
                    text = "Ktorý výnimkový typ nastáva pri prístupe k null hodnote bez bezpečného volania?",
                    options = listOf("IllegalArgumentException", "IndexOutOfBoundsException", "NullPointerException", "ClassCastException"),
                    correctIndex = 2
                )
            )
        )

        saveTestFolder(sampleGeografia)
        saveTestFolder(sampleIT)
        seedSampleOpenQuestionsTest()
        seedSampleV4CapitalsTest()
    }
}
