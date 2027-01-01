package com.example.nutridial.domain.usecase

/**
 * Finds wording in ingredient lists that suggests a phosphate additive. A match only indicates
 * possible presence and says nothing about the amount of phosphorus; no match proves nothing.
 *
 * NOT YET REVIEWED by a nephrologist or dietitian. Codes come from the Codex GSFA PHOSPHATES
 * group and the UK list of approved additives (starches and E541).
 */
class DetectPhosphateAdditives {
    /** Returns each match as written in [texts], without repeats. */
    operator fun invoke(texts: List<String>): List<String> = texts
        .flatMap { text -> names(text) + codes(text) }
        .distinctBy { it.lowercase() }

    /** The whole ingredient around the word, e.g. "disodium phosphate". */
    private fun names(text: String): List<String> = text
        .split(INGREDIENT_SEPARATOR)
        .map { it.trim() }
        .filter { NAME.containsMatchIn(it) }

    private fun codes(text: String): List<String> = CODE.findAll(text).map { it.value.trim() }.toList()

    private companion object {
        val INGREDIENT_SEPARATOR = Regex("""[,;:()\[\]\n]|\.(?!\d)""")

        /** Excludes phosphatides (lecithins), which are not phosphate additives. */
        val NAME = Regex("""phosphate|phosphoric|fosfat(?!id)|asam fosfor""", RegexOption.IGNORE_CASE)

        private const val NUMBERS =
            "338|339|340|341|342|343|450|451|452|541|542|1410|1412|1413|1414|1442"

        /** A bare or E/INS-prefixed code, but not a quantity such as "450 mg" or "1.450". */
        val CODE = Regex(
            """(?<![\p{L}\d])(?<!\d\.)(?:(?:E|INS)[ -]?)?(?:$NUMBERS)""" +
                """(?: ?\((?:[ivx]+|[a-e])\)|[ivx]+|[a-e])?""" +
                """(?![\p{L}\d])(?!\.\d)(?!\s*(?:mg|g|gr|gram|kg|ml|l|kkal|kcal|kj|iu|%)(?!\p{L}))""",
            RegexOption.IGNORE_CASE
        )
    }
}
