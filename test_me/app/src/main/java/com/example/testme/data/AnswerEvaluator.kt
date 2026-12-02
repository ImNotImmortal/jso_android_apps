package com.example.testme.data

import com.example.testme.model.Question
import java.text.Normalizer
import java.util.Locale

data class OpenAnswerEvaluation(
    val isCorrect: Boolean,
    val scorePercentage: Int,
    val feedback: String,
    val matchedKeywords: List<String>,
    val missingKeywords: List<String>
)

object AnswerEvaluator {

    private val synonymGroups = listOf(
        setOf("varsava", "warsaw", "warszawa", "warschau"),
        setOf("bratislava", "pressburg", "pozsony"),
        setOf("praha", "prague", "prag", "praga"),
        setOf("budapest", "ofen"),
        setOf("slovensko", "slovakia", "slowakei", "slovenska"),
        setOf("cesko", "ceska", "czechia", "czech republic", "tschechien", "ceskej"),
        setOf("polsko", "polska", "poland", "polen"),
        setOf("madarsko", "madarska", "hungary", "magyarorszag", "ungarn"),
        setOf("fotosynteza", "photosynthesis", "fotosyntesis"),
        setOf("gravitacia", "gravity", "gravitation"),
        setOf("atmosfera", "atmosphere")
    )

    fun evaluate(userAnswer: String, question: Question): OpenAnswerEvaluation {
        val cleanUser = normalize(userAnswer)
        val sample = question.sampleAnswer ?: ""
        val cleanSample = normalize(sample)

        if (cleanUser.isBlank()) {
            return OpenAnswerEvaluation(
                isCorrect = false,
                scorePercentage = 0,
                feedback = "AI Vyhodnotenie: Odpoveď bola prázdna.",
                matchedKeywords = emptyList(),
                missingKeywords = question.keywords
            )
        }

        val userWords = cleanUser.split("[^a-z0-9]+".toRegex()).filter { it.isNotBlank() }
        val sampleWords = cleanSample.split("[^a-z0-9]+".toRegex()).filter { it.isNotBlank() }

        val keywords = question.keywords
        val matchedKw = mutableListOf<String>()
        val missingKw = mutableListOf<String>()

        if (keywords.isNotEmpty()) {
            for (kw in keywords) {
                val cleanKw = normalize(kw)
                val isMatched = checkKeywordMatch(cleanUser, userWords, cleanKw)
                if (isMatched) {
                    matchedKw.add(kw)
                } else {
                    missingKw.add(kw)
                }
            }
        } else {
            // Extract keywords from sample answer if not provided explicitly
            val autoKw = sampleWords.filter { it.length > 3 }
            for (kw in autoKw) {
                if (checkKeywordMatch(cleanUser, userWords, kw)) {
                    matchedKw.add(kw)
                } else {
                    missingKw.add(kw)
                }
            }
        }

        val totalKwCount = if (keywords.isNotEmpty()) keywords.size else (matchedKw.size + missingKw.size).coerceAtLeast(1)
        val kwRatio = matchedKw.size.toFloat() / totalKwCount.coerceAtLeast(1)

        // Fuzzy token overlap with sample answer
        val overlapCount = userWords.count { uWord ->
            sampleWords.any { sWord ->
                uWord.contains(sWord) || sWord.contains(uWord) || isSynonymMatch(uWord, sWord) || isFuzzyMatch(uWord, sWord)
            }
        }

        val overlapRatio = if (sampleWords.isNotEmpty()) {
            (overlapCount.toFloat() / sampleWords.size).coerceAtMost(1f)
        } else 0f

        var finalScore = ((kwRatio * 75f) + (overlapRatio * 25f)).toInt().coerceIn(0, 100)

        if (kwRatio >= 1.0f) {
            finalScore = 100
        } else if (kwRatio >= 0.75f && finalScore < 85) {
            finalScore = 85
        }

        val isCorrect = finalScore >= 60

        val feedback = when {
            finalScore >= 90 -> {
                val kwInfo = if (matchedKw.isNotEmpty()) " (Rozpoznané pojmy: ${matchedKw.joinToString(", ")})" else ""
                "AI Vyhodnotenie: Vynikajúco! Odpoveď je presná a vecne správna.$kwInfo"
            }
            finalScore >= 60 -> {
                val missingInfo = if (missingKw.isNotEmpty()) " Chýbali pojmy: ${missingKw.joinToString(", ")}." else ""
                "AI Vyhodnotenie: Správne! Odpoveď bola rozpoznaná a akceptovaná.$missingInfo"
            }
            finalScore >= 30 -> {
                val missingInfo = if (missingKw.isNotEmpty()) " Chýbali kľúčové pojmy: ${missingKw.joinToString(", ")}." else ""
                "AI Vyhodnotenie: Čiastočná zhoda.$missingInfo Skontrolujte vzorovú odpoveď."
            }
            else -> {
                "AI Vyhodnotenie: Odpoveď sa nezhoduje s očakávanou odpoveďou."
            }
        }

        return OpenAnswerEvaluation(
            isCorrect = isCorrect,
            scorePercentage = finalScore,
            feedback = feedback,
            matchedKeywords = matchedKw,
            missingKeywords = missingKw
        )
    }

    private fun checkKeywordMatch(cleanUserText: String, userWords: List<String>, cleanKw: String): Boolean {
        // Direct substring match without diacritics
        if (cleanUserText.contains(cleanKw)) return true

        // Check synonyms (e.g. Warsaw vs Varsava)
        val synonymGroup = synonymGroups.firstOrNull { group -> group.contains(cleanKw) }
        if (synonymGroup != null) {
            if (userWords.any { word -> synonymGroup.contains(word) }) return true
            if (synonymGroup.any { syn -> cleanUserText.contains(syn) }) return true
        }

        // Fuzzy match for typos (e.g. Varsawa vs Varsava)
        return userWords.any { word -> isFuzzyMatch(word, cleanKw) }
    }

    private fun isSynonymMatch(word1: String, word2: String): Boolean {
        val group1 = synonymGroups.firstOrNull { it.contains(word1) } ?: return false
        return group1.contains(word2)
    }

    private fun isFuzzyMatch(word1: String, word2: String): Boolean {
        if (word1.length < 3 || word2.length < 3) return word1 == word2
        val maxDist = if (word2.length > 5) 2 else 1
        return levenshtein(word1, word2) <= maxDist
    }

    private fun levenshtein(lhs: CharSequence, rhs: CharSequence): Int {
        val lhsLength = lhs.length
        val rhsLength = rhs.length

        var cost = IntArray(lhsLength + 1) { it }
        var newCost = IntArray(lhsLength + 1)

        for (i in 1..rhsLength) {
            newCost[0] = i
            for (j in 1..lhsLength) {
                val match = if (lhs[j - 1] == rhs[i - 1]) 0 else 1
                val costReplace = cost[j - 1] + match
                val costInsert = cost[j] + 1
                val costDelete = newCost[j - 1] + 1
                newCost[j] = minOf(costReplace, costInsert, costDelete)
            }
            val swap = cost
            cost = newCost
            newCost = swap
        }
        return cost[lhsLength]
    }

    private fun normalize(text: String): String {
        val temp = Normalizer.normalize(text.lowercase(Locale.getDefault()), Normalizer.Form.NFD)
        return temp.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "").trim()
    }
}
