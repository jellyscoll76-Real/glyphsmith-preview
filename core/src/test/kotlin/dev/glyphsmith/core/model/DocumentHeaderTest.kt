package dev.glyphsmith.core.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DocumentHeaderTest {

    @Test
    fun `round trip preserves format version and title`() {
        val original = DocumentHeader(title = "My sample")
        val json = Json.encodeToString(original)
        val decoded = Json.decodeFromString<DocumentHeader>(json)
        assertEquals(original, decoded)
        assertEquals(DocumentHeader.FORMAT_VERSION, decoded.formatVersion)
    }

    @Test
    fun `blank title is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            DocumentHeader(title = "   ")
        }
    }

    @Test
    fun `invalid format version is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            DocumentHeader(formatVersion = 0)
        }
    }
}
