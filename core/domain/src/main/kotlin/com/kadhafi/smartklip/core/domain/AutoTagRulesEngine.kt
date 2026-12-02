package com.kadhafi.smartklip.core.domain

import java.util.Locale
import javax.inject.Inject

/**
 * Suggests lightweight local tags from a bookmark's domain without requiring network calls.
 */
class AutoTagRulesEngine
    @Inject
    constructor() {
        private val domainTagMap =
            mapOf(
                "github.com" to "dev",
                "gitlab.com" to "dev",
                "stackoverflow.com" to "dev",
                "kotlinlang.org" to "kotlin",
                "developer.android.com" to "android",
                "youtube.com" to "video",
                "youtu.be" to "video",
                "vimeo.com" to "video",
                "figma.com" to "design",
                "dribbble.com" to "design",
                "layers.to" to "design",
                "behance.net" to "design",
                "medium.com" to "article",
                "dev.to" to "article",
                "substack.com" to "article",
            )

        fun suggestTags(domain: String): List<String> {
            val normalizedDomain = domain.lowercase(Locale.ROOT).removePrefix("www.")
            val directMatch = domainTagMap[normalizedDomain]
            if (directMatch != null) return listOf(directMatch)

            val suffixMatch =
                domainTagMap.entries
                    .firstOrNull { (key, _) -> normalizedDomain.endsWith(".$key") }
                    ?.value
            return if (suffixMatch != null) listOf(suffixMatch) else emptyList()
        }
    }
