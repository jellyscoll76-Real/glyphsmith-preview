package dev.glyphsmith.preview.effects

import dev.glyphsmith.preview.model.TextLayer

object BuiltInTextEffects {
    private fun number(id: String, label: String, default: Float, min: Float, max: Float) =
        EffectParameterSpec(
            id = id,
            label = label,
            kind = EffectParameterKind.Number,
            defaultValue = EffectParameterValue.Number(default),
            min = min,
            max = max,
        )

    private fun color(id: String, label: String, default: Int) =
        EffectParameterSpec(
            id = id,
            label = label,
            kind = EffectParameterKind.Color,
            defaultValue = EffectParameterValue.Color(default),
        )

    val plugins: List<TextEffectPlugin> = listOf(
        object : TextEffectPlugin {
            override val descriptor = EffectDescriptor(
                id = "glyphsmith.text.shadow",
                displayName = "Drop Shadow",
                category = "Lighting",
                description = "Offset and soften a text shadow.",
                parameters = listOf(
                    color("color", "Shadow color", 0xFF000000.toInt()),
                    number("blur", "Blur", 24f, 0f, 100f),
                    number("offset_x", "Horizontal offset", 10f, -100f, 100f),
                    number("offset_y", "Vertical offset", 12f, -100f, 100f),
                    number("opacity", "Opacity", 0.75f, 0f, 1f),
                ),
            )

            override fun apply(layer: TextLayer, parameters: Map<String, EffectParameterValue>) = layer.copy(
                shadowColor = (parameters["color"] as? EffectParameterValue.Color)?.argb ?: 0xFF000000.toInt(),
                shadowBlur = (parameters["blur"] as? EffectParameterValue.Number)?.value?.coerceIn(0f, 100f) ?: 24f,
                shadowX = (parameters["offset_x"] as? EffectParameterValue.Number)?.value?.coerceIn(-100f, 100f) ?: 10f,
                shadowY = (parameters["offset_y"] as? EffectParameterValue.Number)?.value?.coerceIn(-100f, 100f) ?: 12f,
                shadowOpacity = (parameters["opacity"] as? EffectParameterValue.Number)?.value?.coerceIn(0f, 1f) ?: 0.75f,
            )
        },
        object : TextEffectPlugin {
            override val descriptor = EffectDescriptor(
                id = "glyphsmith.text.outline",
                displayName = "Outline",
                category = "Typography",
                description = "Draw a colored stroke around text.",
                parameters = listOf(
                    color("color", "Outline color", 0xFF000000.toInt()),
                    number("width", "Outline width", 8f, 0f, 48f),
                ),
            )

            override fun apply(layer: TextLayer, parameters: Map<String, EffectParameterValue>) = layer.copy(
                strokeColor = (parameters["color"] as? EffectParameterValue.Color)?.argb ?: 0xFF000000.toInt(),
                strokeWidth = (parameters["width"] as? EffectParameterValue.Number)?.value?.coerceIn(0f, 48f) ?: 8f,
            )
        },
        object : TextEffectPlugin {
            override val descriptor = EffectDescriptor(
                id = "glyphsmith.text.gradient",
                displayName = "Gradient Fill",
                category = "Color",
                description = "Fill text with a two-color gradient.",
                parameters = listOf(
                    color("start", "Start color", 0xFFFFD95A.toInt()),
                    color("end", "End color", 0xFFE83F72.toInt()),
                    number("angle", "Angle", 0f, 0f, 360f),
                ),
            )

            override fun apply(layer: TextLayer, parameters: Map<String, EffectParameterValue>) = layer.copy(
                gradientEnabled = true,
                gradientStart = (parameters["start"] as? EffectParameterValue.Color)?.argb ?: 0xFFFFD95A.toInt(),
                gradientEnd = (parameters["end"] as? EffectParameterValue.Color)?.argb ?: 0xFFE83F72.toInt(),
                gradientAngle = (parameters["angle"] as? EffectParameterValue.Number)?.value?.coerceIn(0f, 360f) ?: 0f,
            )
        },
        object : TextEffectPlugin {
            override val descriptor = EffectDescriptor(
                id = "glyphsmith.text.extrusion",
                displayName = "3D Extrusion",
                category = "Depth",
                description = "Create layered depth behind text.",
                parameters = listOf(
                    number("depth", "Depth", 20f, 0f, 100f),
                    number("darken", "Darken", 40f, 0f, 100f),
                ),
            )

            override fun apply(layer: TextLayer, parameters: Map<String, EffectParameterValue>) = layer.copy(
                depthEnabled = true,
                depth = (parameters["depth"] as? EffectParameterValue.Number)?.value?.coerceIn(0f, 100f) ?: 20f,
                darken = (parameters["darken"] as? EffectParameterValue.Number)?.value?.coerceIn(0f, 100f) ?: 40f,
            )
        },
        object : TextEffectPlugin {
            override val descriptor = EffectDescriptor(
                id = "glyphsmith.text.bend",
                displayName = "Bend",
                category = "Transform",
                description = "Curve the baseline of text.",
                parameters = listOf(number("amount", "Bend amount", 35f, -100f, 100f)),
            )

            override fun apply(layer: TextLayer, parameters: Map<String, EffectParameterValue>) = layer.copy(
                bend = (parameters["amount"] as? EffectParameterValue.Number)?.value?.coerceIn(-100f, 100f) ?: 35f,
            )
        },
    )

    fun registerAll() {
        plugins.forEach(EffectPluginRegistry::register)
    }
}
