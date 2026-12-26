package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

enum class FountainNibSize(val labelTr: String, val widthDp: Float, val code: String) {
    FINE("İnce", 2.0f, "F"),
    MEDIUM("Orta", 3.4f, "M"),
    BOLD("Kalın", 5.2f, "B"),
    ;

    companion object {
        fun fromCode(code: String): FountainNibSize =
            entries.firstOrNull { it.code == code } ?: MEDIUM
    }
}

data class NormalizedPoint(val x: Float, val y: Float)

data class InkStroke(
    val ink: FountainInkColor,
    val nib: FountainNibSize,
    val points: List<NormalizedPoint>,
)

@Keep
@IgnoreExtraProperties
data class DeskInkDocument(
    val userId: String = "",
    val monthKey: String = "",
    val inkData: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

object InkCodec {
    private const val MAX_ENCODED_LEN = 18_000
    private const val MAX_STROKES = 160

    fun monthKey(year: Int, month: Int): String =
        "%04d-%02d".format(Locale.US, year, (month + 1).coerceIn(1, 12))

    private fun inkCode(ink: FountainInkColor): String = when (ink) {
        FountainInkColor.ROYAL_BLUE -> "R"
        FountainInkColor.CRIMSON -> "C"
        FountainInkColor.EMERALD -> "E"
        FountainInkColor.SEPIA -> "S"
    }

    private fun inkFromCode(code: String): FountainInkColor = when (code) {
        "C" -> FountainInkColor.CRIMSON
        "E" -> FountainInkColor.EMERALD
        "S" -> FountainInkColor.SEPIA
        else -> FountainInkColor.ROYAL_BLUE
    }

    /**
     * Compact serialized format: "R|M|0.123,0.456;0.145,0.460\nC|F|..."
     * Coordinates are normalized (0..1) relative to the Desk Calendar page bounds.
     */
    fun encode(strokes: List<InkStroke>): String {
        val builder = StringBuilder()
        var count = 0
        for (stroke in strokes.takeLast(MAX_STROKES)) {
            if (stroke.points.isEmpty()) continue
            val encodedPts = stroke.points.joinToString(";") { p ->
                val x = p.x.coerceIn(0f, 1f)
                val y = p.y.coerceIn(0f, 1f)
                "%.3f,%.3f".format(Locale.US, x, y)
            }
            val line = "${inkCode(stroke.ink)}|${stroke.nib.code}|$encodedPts"
            val needed = if (builder.isEmpty()) line.length else line.length + 1
            if (builder.length + needed > MAX_ENCODED_LEN) break
            if (builder.isNotEmpty()) builder.append('\n')
            builder.append(line)
            count++
        }
        return builder.toString()
    }

    fun decode(raw: String): List<InkStroke> {
        if (raw.isBlank()) return emptyList()
        return raw.lineSequence().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size != 3) return@mapNotNull null
            val ink = inkFromCode(parts[0])
            val nib = FountainNibSize.fromCode(parts[1])
            val pts = parts[2].split(";").mapNotNull { pair ->
                val xy = pair.split(",")
                if (xy.size != 2) return@mapNotNull null
                val x = xy[0].toFloatOrNull() ?: return@mapNotNull null
                val y = xy[1].toFloatOrNull() ?: return@mapNotNull null
                NormalizedPoint(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))
            }
            if (pts.isEmpty()) null else InkStroke(ink = ink, nib = nib, points = pts)
        }.toList()
    }
}
