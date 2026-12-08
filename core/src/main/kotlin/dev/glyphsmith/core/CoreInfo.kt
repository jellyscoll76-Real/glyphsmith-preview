package dev.glyphsmith.core

/**
 * Build-time identity for the core module. Used by the app to surface the
 * core schema version and by tests to pin compatibility expectations.
 */
object CoreInfo {
    const val MODULE_NAME: String = "glyphsmith-core"
    const val DOCUMENT_FORMAT_VERSION: Int = 1
    const val VERSION_NAME: String = "0.1.0-preview"
    const val VERSION_CODE: Int = 1
}
