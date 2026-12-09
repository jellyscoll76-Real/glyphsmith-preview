package dev.glyphsmith.preview.effects

import dev.glyphsmith.preview.model.TextLayer

enum class EffectParameterKind {
    Number,
    Color,
    Toggle,
    Text,
}

sealed interface EffectParameterValue {
    data class Number(val value: Float) : EffectParameterValue
    data class Color(val argb: Int) : EffectParameterValue
    data class Toggle(val enabled: Boolean) : EffectParameterValue
    data class Text(val value: String) : EffectParameterValue
}

data class EffectParameterSpec(
    val id: String,
    val label: String,
    val kind: EffectParameterKind,
    val defaultValue: EffectParameterValue,
    val min: Float? = null,
    val max: Float? = null,
)

data class EffectDescriptor(
    val id: String,
    val displayName: String,
    val category: String,
    val description: String,
    val parameters: List<EffectParameterSpec>,
    val apiVersion: Int = 1,
)

interface TextEffectPlugin {
    val descriptor: EffectDescriptor

    /** Returns a new layer; the source document and original layer must remain immutable. */
    fun apply(layer: TextLayer, parameters: Map<String, EffectParameterValue>): TextLayer
}

/**
 * Runtime registry for built-in and app-module effects.
 *
 * Extensions register at application startup. User-imported .glyphfx packs are
 * handled separately as validated data-only presets; they never supply executable code.
 */
object EffectPluginRegistry {
    private val plugins = LinkedHashMap<String, TextEffectPlugin>()

    @Synchronized
    fun register(plugin: TextEffectPlugin) {
        val id = plugin.descriptor.id
        require(id.matches(Regex("[a-z][a-z0-9_.-]{2,95}"))) { "Invalid effect ID: $id" }
        require(plugin.descriptor.apiVersion == 1) { "Unsupported effect API version." }
        require(plugin.descriptor.parameters.map { it.id }.distinct().size == plugin.descriptor.parameters.size) {
            "Effect parameter IDs must be unique."
        }
        plugins[id] = plugin
    }

    @Synchronized
    fun get(id: String): TextEffectPlugin? = plugins[id]

    @Synchronized
    fun all(): List<EffectDescriptor> = plugins.values
        .map { it.descriptor }
        .sortedWith(compareBy<EffectDescriptor> { it.category }.thenBy { it.displayName })

    @Synchronized
    fun apply(
        id: String,
        layer: TextLayer,
        values: Map<String, EffectParameterValue> = emptyMap(),
    ): TextLayer? {
        val plugin = plugins[id] ?: return null
        val validIds = plugin.descriptor.parameters.mapTo(hashSetOf()) { it.id }
        val safeValues = values.filterKeys { it in validIds }
        return plugin.apply(layer, safeValues)
    }
}
