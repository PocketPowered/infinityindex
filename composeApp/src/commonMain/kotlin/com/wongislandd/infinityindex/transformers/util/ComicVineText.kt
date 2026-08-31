package com.wongislandd.infinityindex.transformers.util

internal fun String?.toComicVinePlainText(): String? {
    if (this.isNullOrBlank()) return null
    return replace(Regex("(?i)<br\\s*/?>|</p>|</li>|</div>"), "\n")
        .replace(Regex("<[^>]+>"), "")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&nbsp;", " ")
        .replace(Regex("[ \\t]+"), " ")
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()
        .ifEmpty { null }
}
