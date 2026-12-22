package com.sebastian.gaticitas.domain

import java.text.Normalizer
import java.util.Locale

private val COMBINING_MARKS = Regex("\\p{Mn}+")
private val WHITESPACE = Regex("\\s+")

/** Lowercase, no accents, single spaces: "  Gómez  " and "gomez" compare equal. */
fun normalizeName(text: String): String =
    Normalizer
        .normalize(text.trim(), Normalizer.Form.NFD)
        .replace(COMBINING_MARKS, "")
        .lowercase(Locale.ROOT)
        .replace(WHITESPACE, " ")
