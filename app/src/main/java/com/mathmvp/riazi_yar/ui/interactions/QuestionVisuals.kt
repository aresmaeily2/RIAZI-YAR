package com.mathmvp.riazi_yar.ui.interactions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathmvp.riazi_yar.core.PersianUtils.toFa
import com.mathmvp.riazi_yar.ui.interactions.PayloadInterpreter.QuestionVisual
import kotlin.math.cos
import kotlin.math.sin

/** One counter: the object's emoji, or a coloured disc when no emoji is known. */
@Composable
fun CounterGlyph(emoji: String?, argb: Long, size: Dp = 30.dp, crossed: Boolean = false) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
        if (emoji != null) {
            Text(emoji, fontSize = (size.value * 0.72f).sp, textAlign = TextAlign.Center)
        } else {
            Box(Modifier.size(size * 0.8f).background(Color(argb), CircleShape))
        }
        if (crossed) {
            Text("✕", color = Color(0xFFD32F2F), fontSize = (size.value * 0.8f).sp)
        }
    }
}

/** Counters in rows of five, so a group can be counted at a glance. */
@Composable
private fun CounterRows(group: PayloadInterpreter.CounterGroup) {
    val crossedFrom = group.count - group.crossedOut
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        (0 until group.count).chunked(5).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { i -> CounterGlyph(group.emoji, group.argb, crossed = i >= crossedFrom) }
            }
        }
    }
}

/** Draws a multiple-choice question's stimulus (never its answer). */
@Composable
fun QuestionVisualView(visual: QuestionVisual) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F8FF)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("question_visual")
            .semantics { contentDescription = "تصویر سؤال" }
    ) {
        Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
            when (visual) {
                is QuestionVisual.Counters -> Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    visual.groups.forEach { CounterRows(it) }
                }
                is QuestionVisual.TenFrame -> TenFrameView(visual.filled, visual.total, visual.emoji)
                is QuestionVisual.Sequence -> {
                    val numeric = visual.tokens.all { t -> t.all { it.isDigit() } || t == "؟" || t == "?" }
                    val direction = if (numeric) LayoutDirection.Ltr else LocalLayoutDirection.current
                    CompositionLocalProvider(LocalLayoutDirection provides direction) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            visual.tokens.forEach { t -> SequenceChip(if (t.all { it.isDigit() }) t.toFa() else t) }
                        }
                    }
                }
                is QuestionVisual.SizeSequence -> Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    visual.sizes.forEach { s ->
                        if (s == null) SequenceChip("؟")
                        else Box(Modifier.size((12 + s * 10).dp).background(Color(0xFF7E57C2), CircleShape))
                    }
                }
                is QuestionVisual.DotGroups -> Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    visual.counts.forEach { c ->
                        if (c == null) SequenceChip("؟")
                        else Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(c) { Box(Modifier.size(10.dp).background(Color(0xFF37474F), CircleShape)) }
                        }
                    }
                }
                is QuestionVisual.Clock -> Canvas(Modifier.size(150.dp)) {
                    drawClockFace(visual.hour, (1..12).toList())
                }
                is QuestionVisual.Shape -> ShapeView(visual.kind)
                is QuestionVisual.LengthStrips -> CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        visual.lengths.forEachIndexed { idx, n ->
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(n) {
                                    Box(
                                        Modifier
                                            .size(width = 16.dp, height = 22.dp)
                                            .background(if (idx == 0) Color(0xFF90CAF9) else Color(0xFFFFCC80), RoundedCornerShape(3.dp))
                                            .border(1.dp, Color(0xFF455A64), RoundedCornerShape(3.dp))
                                    )
                                }
                            }
                        }
                    }
                }
                is QuestionVisual.Coins -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    visual.values.forEach { v ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(if (v >= 10) 52.dp else if (v >= 5) 44.dp else 36.dp)
                                .background(Color(0xFFFFD54F), CircleShape)
                                .border(2.dp, Color(0xFFF9A825), CircleShape)
                        ) { Text(v.toFa(), style = MaterialTheme.typography.titleMedium) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SequenceChip(text: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .background(Color.White, RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFF90A4AE), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) { Text(text, fontSize = 22.sp) }
}

/** A ten frame (rows of five); [total] 20 draws two frames. */
@Composable
fun TenFrameView(filled: Int, total: Int, emoji: String?) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            (0 until total).chunked(10).forEach { frame ->
                Column(
                    Modifier.border(2.dp, Color(0xFF37474F), RoundedCornerShape(4.dp)).padding(2.dp)
                ) {
                    frame.chunked(5).forEach { row ->
                        Row {
                            row.forEach { i ->
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(36.dp).border(1.dp, Color(0xFF90A4AE))
                                ) {
                                    if (i < filled) CounterGlyph(emoji, 0xFFE53935, size = 28.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShapeView(kind: PayloadInterpreter.ShapeKind) {
    Canvas(Modifier.size(width = 150.dp, height = 110.dp)) {
        val stroke = Stroke(width = 6f)
        val color = Color(0xFF1E88E5)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.42f
        when (kind) {
            PayloadInterpreter.ShapeKind.CIRCLE -> drawCircle(color, r, Offset(cx, cy), style = stroke)
            PayloadInterpreter.ShapeKind.SQUARE ->
                drawRect(color, Offset(cx - r, cy - r), androidx.compose.ui.geometry.Size(2 * r, 2 * r), style = stroke)
            PayloadInterpreter.ShapeKind.RECTANGLE ->
                drawRect(color, Offset(cx - r * 1.6f, cy - r * 0.8f), androidx.compose.ui.geometry.Size(3.2f * r, 1.6f * r), style = stroke)
            else -> {
                val n = when (kind) {
                    PayloadInterpreter.ShapeKind.TRIANGLE -> 3
                    PayloadInterpreter.ShapeKind.PENTAGON -> 5
                    else -> 6
                }
                val path = Path()
                for (k in 0 until n) {
                    val a = Math.toRadians(-90.0 + k * 360.0 / n)
                    val x = cx + r * cos(a).toFloat()
                    val y = cy + r * sin(a).toFloat()
                    if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, color, style = stroke)
            }
        }
    }
}

/** Analog clock face with the hour hand on [hour] and the minute hand on 12. */
fun DrawScope.drawClockFace(hour: Int, numerals: List<Int>) {
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension / 2f - 8f
    drawCircle(Color(0xFFFFFDE7), radius = r, center = c)
    drawCircle(Color(0xFF1565C0), radius = r, center = c, style = Stroke(width = 7f))
    for (h in 1..12) {
        val rad = Math.toRadians((h * 30 - 90).toDouble())
        val p1 = Offset(c.x + (r - 14f) * cos(rad).toFloat(), c.y + (r - 14f) * sin(rad).toFloat())
        val p2 = Offset(c.x + (r - 4f) * cos(rad).toFloat(), c.y + (r - 4f) * sin(rad).toFloat())
        drawLine(Color(0xFF263238), p1, p2, strokeWidth = if (h % 3 == 0) 6f else 3f)
    }
    if (numerals.isNotEmpty()) {
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.rgb(38, 50, 56)
            textSize = r * 0.2f
            textAlign = android.graphics.Paint.Align.CENTER
        }
        for (h in numerals) {
            val rad = Math.toRadians((h * 30 - 90).toDouble())
            val x = c.x + (r - 34f) * cos(rad).toFloat()
            val y = c.y + (r - 34f) * sin(rad).toFloat() + paint.textSize / 3f
            drawContext.canvas.nativeCanvas.drawText(h.toFa(), x, y, paint)
        }
    }
    // Long minute hand at 12
    drawLine(Color(0xFF1E88E5), c, Offset(c.x, c.y - r * 0.76f), strokeWidth = 5f)
    // Short hour hand
    val hRad = Math.toRadians((hour * 30 - 90).toDouble())
    drawLine(
        Color(0xFFD32F2F),
        c,
        Offset(c.x + r * 0.50f * cos(hRad).toFloat(), c.y + r * 0.50f * sin(hRad).toFloat()),
        strokeWidth = 9f
    )
    drawCircle(Color.Black, radius = 7f, center = c)
}
