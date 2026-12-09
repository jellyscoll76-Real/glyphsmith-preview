package dev.banatext.app.model

import android.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Editable scene graph. Coordinates and effects use document-space units (1080 × 1080). */
data class EditorDocument(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled",
    val width: Int = 1080,
    val height: Int = 1080,
    val backgroundColor: Int = Color.TRANSPARENT,
    val gradientEnabled: Boolean = false,
    val gradientStart: Int = Color.WHITE,
    val gradientEnd: Int = Color.BLACK,
    val gradientAngle: Float = 0f,
    val backgroundImageUri: String? = null,
    val layers: List<TextLayer> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    fun toJson(): String = JSONObject().apply {
        put("schema", 1); put("id", id); put("title", title)
        put("width", width); put("height", height); put("backgroundColor", backgroundColor)
        put("gradientEnabled", gradientEnabled); put("gradientStart", gradientStart)
        put("gradientEnd", gradientEnd); put("gradientAngle", gradientAngle.toDouble())
        put("backgroundImageUri", backgroundImageUri ?: JSONObject.NULL)
        put("updatedAt", updatedAt)
        put("layers", JSONArray().also { array -> layers.forEach { array.put(it.toJson()) } })
    }.toString()

    companion object {
        fun fromJson(value: String): EditorDocument {
            val json = JSONObject(value)
            val source = json.optJSONArray("layers") ?: JSONArray()
            val parsed = buildList {
                for (index in 0 until source.length()) {
                    source.optJSONObject(index)?.let { add(TextLayer.fromJson(it)) }
                }
            }
            val uri = json.optString("backgroundImageUri").takeIf { it.isNotBlank() && it != "null" }
            return EditorDocument(
                id = json.optString("id", UUID.randomUUID().toString()),
                title = json.optString("title", "Untitled"),
                width = json.optInt("width", 1080).coerceIn(64, 8192),
                height = json.optInt("height", 1080).coerceIn(64, 8192),
                backgroundColor = json.optInt("backgroundColor", Color.TRANSPARENT),
                gradientEnabled = json.optBoolean("gradientEnabled", false),
                gradientStart = json.optInt("gradientStart", Color.WHITE),
                gradientEnd = json.optInt("gradientEnd", Color.BLACK),
                gradientAngle = json.optDouble("gradientAngle", 0.0).toFloat(),
                backgroundImageUri = uri, layers = parsed,
                updatedAt = json.optLong("updatedAt", System.currentTimeMillis()),
            )
        }
    }
}

data class TextLayer(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "Your text",
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val fontSize: Float = 46f,
    val zoom: Float = 356f,
    val wrapWidth: Float = 237f,
    val fontFamily: String = "sans-serif",
    val fontPath: String? = null,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strike: Boolean = false,
    val alignment: String = "center",
    val color: Int = Color.WHITE,
    val opacity: Float = 1f,
    val strokeColor: Int = Color.BLACK,
    val strokeWidth: Float = 0f,
    val highlightColor: Int = 0xFFFFFF00.toInt(),
    val highlightOpacity: Float = 1f,
    val highlightEnabled: Boolean = false,
    val backgroundColor: Int = Color.TRANSPARENT,
    val backgroundOpacity: Float = 0f,
    val backgroundPadding: Float = 18f,
    val backgroundRadius: Float = 30f,
    val letterSpacing: Float = 0f,
    val lineSpacing: Float = 0f,
    val rotation: Float = 0f,
    val verticalRotation: Float = 0f,
    val horizontalRotation: Float = 0f,
    val depthEnabled: Boolean = false,
    val depth: Float = 20f,
    val darken: Float = 40f,
    val depthColor: Int = Color.BLACK,
    val perspective: Int = 0,
    val bend: Float = 0f,
    val shadowColor: Int = Color.BLACK,
    val shadowOpacity: Float = 0.75f,
    val shadowBlur: Float = 25f,
    val shadowX: Float = 10f,
    val shadowY: Float = 12f,
    val gradientEnabled: Boolean = false,
    val gradientStart: Int = 0xFFFFD95A.toInt(),
    val gradientEnd: Int = 0xFFE83F72.toInt(),
    val gradientAngle: Float = 0f,
    val textureUri: String? = null,
    val blendEnabled: Boolean = false,
    val eraseStrokes: List<EraseStroke> = emptyList(),
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("text", text); put("x", x.toDouble()); put("y", y.toDouble())
        put("fontSize", fontSize.toDouble()); put("zoom", zoom.toDouble()); put("wrapWidth", wrapWidth.toDouble())
        put("fontFamily", fontFamily); put("fontPath", fontPath ?: JSONObject.NULL)
        put("bold", bold); put("italic", italic); put("underline", underline); put("strike", strike)
        put("alignment", alignment); put("color", color); put("opacity", opacity.toDouble())
        put("strokeColor", strokeColor); put("strokeWidth", strokeWidth.toDouble())
        put("highlightColor", highlightColor); put("highlightOpacity", highlightOpacity.toDouble())
        put("highlightEnabled", highlightEnabled)
        put("backgroundColor", backgroundColor); put("backgroundOpacity", backgroundOpacity.toDouble())
        put("backgroundPadding", backgroundPadding.toDouble()); put("backgroundRadius", backgroundRadius.toDouble())
        put("letterSpacing", letterSpacing.toDouble()); put("lineSpacing", lineSpacing.toDouble())
        put("rotation", rotation.toDouble()); put("verticalRotation", verticalRotation.toDouble())
        put("horizontalRotation", horizontalRotation.toDouble())
        put("depthEnabled", depthEnabled); put("depth", depth.toDouble())
        put("darken", darken.toDouble()); put("depthColor", depthColor)
        put("perspective", perspective); put("bend", bend.toDouble())
        put("shadowColor", shadowColor); put("shadowOpacity", shadowOpacity.toDouble())
        put("shadowBlur", shadowBlur.toDouble()); put("shadowX", shadowX.toDouble()); put("shadowY", shadowY.toDouble())
        put("gradientEnabled", gradientEnabled); put("gradientStart", gradientStart)
        put("gradientEnd", gradientEnd); put("gradientAngle", gradientAngle.toDouble())
        put("textureUri", textureUri ?: JSONObject.NULL); put("blendEnabled", blendEnabled)
        put("eraseStrokes", JSONArray().also { array -> eraseStrokes.forEach { array.put(it.toJson()) } })
    }

    companion object {
        fun fromJson(j: JSONObject) = TextLayer(
            id = j.optString("id", UUID.randomUUID().toString()),
            text = j.optString("text", "Your text"),
            x = j.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f),
            y = j.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f),
            fontSize = j.optDouble("fontSize", 46.0).toFloat().coerceIn(4f, 420f),
            zoom = j.optDouble("zoom", 356.0).toFloat().coerceIn(1f, 1000f),
            wrapWidth = j.optDouble("wrapWidth", 237.0).toFloat().coerceIn(1f, 1080f),
            fontFamily = j.optString("fontFamily", "sans-serif"),
            fontPath = j.optString("fontPath").takeIf { it.isNotBlank() && it != "null" },
            bold = j.optBoolean("bold", false), italic = j.optBoolean("italic", false),
            underline = j.optBoolean("underline", false), strike = j.optBoolean("strike", false),
            alignment = j.optString("alignment", "center"), color = j.optInt("color", Color.WHITE),
            opacity = j.optDouble("opacity", 1.0).toFloat().coerceIn(0f, 1f),
            strokeColor = j.optInt("strokeColor", Color.BLACK),
            strokeWidth = j.optDouble("strokeWidth", 0.0).toFloat().coerceIn(0f, 48f),
            highlightColor = j.optInt("highlightColor", 0xFFFFFF00.toInt()),
            highlightOpacity = j.optDouble("highlightOpacity", 1.0).toFloat().coerceIn(0f, 1f),
            highlightEnabled = j.optBoolean("highlightEnabled", false),
            backgroundColor = j.optInt("backgroundColor", Color.TRANSPARENT),
            backgroundOpacity = j.optDouble("backgroundOpacity", 0.0).toFloat().coerceIn(0f, 1f),
            backgroundPadding = j.optDouble("backgroundPadding", 18.0).toFloat().coerceIn(0f, 100f),
            backgroundRadius = j.optDouble("backgroundRadius", 30.0).toFloat().coerceIn(0f, 100f),
            letterSpacing = j.optDouble("letterSpacing", 0.0).toFloat().coerceIn(-20f, 80f),
            lineSpacing = j.optDouble("lineSpacing", 0.0).toFloat().coerceIn(-60f, 120f),
            rotation = j.optDouble("rotation", 0.0).toFloat().coerceIn(-180f, 180f),
            verticalRotation = j.optDouble("verticalRotation", 0.0).toFloat().coerceIn(-80f, 80f),
            horizontalRotation = j.optDouble("horizontalRotation", 0.0).toFloat().coerceIn(-80f, 80f),
            depthEnabled = j.optBoolean("depthEnabled", false),
            depth = j.optDouble("depth", 20.0).toFloat().coerceIn(0f, 100f),
            darken = j.optDouble("darken", 40.0).toFloat().coerceIn(0f, 100f),
            depthColor = j.optInt("depthColor", Color.BLACK),
            perspective = j.optInt("perspective", 0).coerceIn(0, 4),
            bend = j.optDouble("bend", 0.0).toFloat().coerceIn(-100f, 100f),
            shadowColor = j.optInt("shadowColor", Color.BLACK),
            shadowOpacity = j.optDouble("shadowOpacity", 0.75).toFloat().coerceIn(0f, 1f),
            shadowBlur = j.optDouble("shadowBlur", 25.0).toFloat().coerceIn(0f, 100f),
            shadowX = j.optDouble("shadowX", 10.0).toFloat().coerceIn(-100f, 100f),
            shadowY = j.optDouble("shadowY", 12.0).toFloat().coerceIn(-100f, 100f),
            gradientEnabled = j.optBoolean("gradientEnabled", false),
            gradientStart = j.optInt("gradientStart", 0xFFFFD95A.toInt()),
            gradientEnd = j.optInt("gradientEnd", 0xFFE83F72.toInt()),
            gradientAngle = j.optDouble("gradientAngle", 0.0).toFloat().coerceIn(0f, 360f),
            textureUri = j.optString("textureUri").takeIf { it.isNotBlank() && it != "null" },
            blendEnabled = j.optBoolean("blendEnabled", false),
            eraseStrokes = j.optJSONArray("eraseStrokes")?.let { array ->
                buildList {
                    for (index in 0 until array.length()) array.optJSONObject(index)?.let { add(EraseStroke.fromJson(it)) }
                }
            }.orEmpty(),
        )
    }
}

data class MaskPoint(val x: Float, val y: Float)

data class EraseStroke(
    val points: List<MaskPoint>,
    val width: Float,
    val opacity: Float,
    val hardness: Float,
    val mode: String = "erase",
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("points", JSONArray().also { array -> points.forEach { p -> array.put(JSONArray().put(p.x.toDouble()).put(p.y.toDouble())) } })
        put("width", width.toDouble()); put("opacity", opacity.toDouble())
        put("hardness", hardness.toDouble()); put("mode", mode)
    }

    companion object {
        fun fromJson(json: JSONObject): EraseStroke {
            val pointsJson = json.optJSONArray("points") ?: JSONArray()
            val points = buildList {
                for (i in 0 until pointsJson.length()) {
                    val pair = pointsJson.optJSONArray(i) ?: continue
                    if (pair.length() >= 2) add(MaskPoint(pair.optDouble(0, 0.0).toFloat(), pair.optDouble(1, 0.0).toFloat()))
                }
            }
            return EraseStroke(
                points = points,
                width = json.optDouble("width", 50.0).toFloat().coerceIn(1f, 300f),
                opacity = json.optDouble("opacity", 1.0).toFloat().coerceIn(0f, 1f),
                hardness = json.optDouble("hardness", 0.5).toFloat().coerceIn(0f, 1f),
                mode = json.optString("mode", "erase").takeIf { it == "erase" || it == "restore" } ?: "erase",
            )
        }
    }
}
