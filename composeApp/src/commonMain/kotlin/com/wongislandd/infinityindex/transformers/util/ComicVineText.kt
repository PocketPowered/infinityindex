package com.wongislandd.infinityindex.transformers.util

internal fun String?.toComicVinePlainText(): String? {
    if (this.isNullOrBlank()) return null
    return replace(Regex("(?i)<br\\s*/?>|</?(?:p|li|div|h[1-6]|blockquote|tr|figure)\\b[^>]*>"), "\n")
        .replace(Regex("<[^>]+>"), "")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&ndash;", "–")
        .replace("&mdash;", "—")
        .replace("&rsquo;", "’")
        .replace("&nbsp;", " ")
        .replace(Regex("[ \\t]+"), " ")
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()
        .ifEmpty { null }
}
