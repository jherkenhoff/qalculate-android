package com.jherkenhoff.qalculate.ui.common

fun mathExpressionPlainText(
    mathExpressionString: String
): String {
    // The trailing `[\s\S]` consumes any character that no other alternative
    // matches (e.g. a lone `<` or a bare `&`), so nothing is silently dropped.
    val tokens = Regex("""<.*?>|(&[a-z]+;)|([^<&]+)|[\s\S]""").findAll(mathExpressionString)

    return tokens.joinToString("") {
        when (it.value) {
            "<i>" -> ""
            "</i>" -> ""
            "<span style=\"color:#800000\">" -> ""
            "<span style=\"color:#005858\">" -> ""
            "<span style=\"color:#585800\">" -> ""
            "<span style=\"color:#008000\">" -> ""
            "</span>" -> ""
            "<sup>" -> "^("
            "</sup>" -> ")"
            "<sub>" -> ""
            "</sub>" -> ""
            "<small>" -> ""
            "</small>" -> ""
            "&nbsp;" -> ""
            "&lt;" -> "<"
            "&gt;" -> ">"
            "&amp;" -> "&"
            else -> it.value
        }
    }
}