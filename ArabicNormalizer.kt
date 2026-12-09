package com.example.data

object ArabicNormalizer {
  private val DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

  fun normalizeForSearch(input: String): String {
    if (input.isBlank()) return ""
    val stripped = DIACRITICS_REGEX.replace(input.trim(), "")
    val sb = StringBuilder(stripped.length)
    for (ch in stripped) {
      sb.append(
        when (ch) {
          'أ', 'إ', 'آ', 'ٱ' -> 'ا'
          'ى' -> 'ي'
          'ة' -> 'ه'
          'ؤ' -> 'و'
          'ئ' -> 'ي'
          else -> ch
        }
      )
    }
    return sb.toString()
  }

  fun stripDiacriticsOnly(input: String): String =
    DIACRITICS_REGEX.replace(input.trim(), "")
}
