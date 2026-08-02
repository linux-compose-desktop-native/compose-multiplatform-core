/*
 * Copyright 2026
 * Licensed under the Apache License, Version 2.0.
 */

package androidx.compose.ui.text.intl

import androidx.compose.runtime.Immutable
import androidx.compose.ui.InternalComposeUiApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import platform.posix.getenv

@Immutable
actual class Locale actual constructor(languageTag: String) {
    private val normalizedTag = normalizeLanguageTag(languageTag)
    private val components = normalizedTag.split('-')

    actual val language: String = components.firstOrNull().orEmpty().lowercase()
    actual val script: String = components.firstOrNull {
        it.length == 4 && it.all(Char::isLetter)
    }?.replaceFirstChar(Char::uppercaseChar).orEmpty()
    actual val region: String = components.firstOrNull {
        (it.length == 2 && it.all(Char::isLetter)) ||
            (it.length == 3 && it.all(Char::isDigit))
    }?.uppercase().orEmpty()

    actual fun toLanguageTag(): String = normalizedTag
    actual override fun equals(other: Any?): Boolean =
        other is Locale && normalizedTag.equals(other.normalizedTag, ignoreCase = true)
    actual override fun hashCode(): Int = normalizedTag.lowercase().hashCode()
    actual override fun toString(): String = normalizedTag

    actual companion object {
        actual val current: Locale
            get() = platformLocaleDelegate.current[0]
    }
}

internal actual fun createPlatformLocaleDelegate(): PlatformLocaleDelegate =
    object : PlatformLocaleDelegate {
        override val current: LocaleList
            get() = LocaleList(Locale(currentLanguageTag()))
    }

@OptIn(ExperimentalForeignApi::class)
private fun currentLanguageTag(): String {
    val value = getenv("LC_ALL")?.toKString()
        ?.takeIf(String::isNotBlank)
        ?: getenv("LC_MESSAGES")?.toKString()?.takeIf(String::isNotBlank)
        ?: getenv("LANG")?.toKString()?.takeIf(String::isNotBlank)
        ?: "en-US"
    return normalizeLanguageTag(value)
}

private fun normalizeLanguageTag(value: String): String {
    val raw = value.substringBefore('.').substringBefore('@').replace('_', '-')
    if (raw.isBlank() || raw == "C" || raw == "POSIX") return "en-US"
    return raw.split('-').filter(String::isNotBlank).mapIndexed { index, component ->
        when {
            index == 0 -> component.lowercase()
            component.length == 4 -> component.lowercase().replaceFirstChar(Char::uppercaseChar)
            component.length == 2 -> component.uppercase()
            else -> component
        }
    }.joinToString("-")
}

@InternalComposeUiApi
actual fun Locale.isRtl(): Boolean = language in setOf(
    "ar", "dv", "fa", "ha", "he", "iw", "ji", "ps", "sd", "ug", "ur", "yi"
)
