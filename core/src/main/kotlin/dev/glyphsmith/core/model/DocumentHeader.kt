package dev.glyphsmith.core.model

import kotlinx.serialization.Serializable

/**
 * Minimal document identity for the foundation milestone. This is deliberately
 * small: the full object model lands with the renderer milestone. Serialization
 * is exercised now so the format can evolve behind a versioned schema.
 */
@Serializable
data class DocumentHeader(
    val formatVersion: Int = FORMAT_VERSION,
    val title: String = "Untitled",
) {
    init {
        require(formatVersion >= 1) { "formatVersion must be >= 1" }
        require(title.isNotBlank()) { "title must not be blank" }
    }

    companion object {
        const val CURRENT = 1
        const val FORMAT_VERSION: Int = CURRENT
    }
}
