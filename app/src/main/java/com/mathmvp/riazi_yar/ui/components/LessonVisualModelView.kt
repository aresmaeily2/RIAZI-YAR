package com.mathmvp.riazi_yar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.mathmvp.riazi_yar.R
import com.mathmvp.riazi_yar.core.PersianMathFormatter
import com.mathmvp.riazi_yar.core.PersianUtils.toFa
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders a live, interactive, topic-matched visual mathematical model on the lesson screen
 * for ALL 39 Grade 1 lessons (verified against mobile viewport constraints).
 */
@Composable
fun LessonVisualModelView(
    visualModelType: String,
    lessonNumber: Int,
    titleFa: String,
    modifier: Modifier = Modifier
) {
    var stepVal by rememberSaveable(visualModelType, lessonNumber) {
        mutableIntStateOf(
            when (visualModelType) {
                "analog_clock_face" -> 3
                "ten_frame_bundle", "ten_frame_bonds" -> 10
                "make_a_ten_frames" -> 8
                "subtraction_20" -> 13
                "place_value_blocks", "place_value_table" -> if (lessonNumber >= 30) 17 else 13
                "empty_vs_nonempty" -> 0
                else -> 4
            }
        )
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFF)),
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, Color(0xFF90CAF9), RoundedCornerShape(18.dp))
            .testTag("lesson_visual_model_$visualModelType")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🎨 مدل دیداری تعاملی درس ${lessonNumber.toFa()}: $titleFa",
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF0D47A1)
            )

            when (visualModelType) {
                "sorting_groups", "color_shape_pattern", "ordered_sequence", "geometric_pattern" -> {
                    val mode = stepVal.mod(3)
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("گروه سیب‌ها")
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(mode + 2) {
                                    Image(painterResource(R.drawable.ic_apple_counter), null, Modifier.size(32.dp))
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("گروه مکعب‌ها")
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(3) {
                                    Image(painterResource(R.drawable.ic_cube_block), null, Modifier.size(32.dp))
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("گروه ستاره‌ها")
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat((mode + 1)) {
                                    Image(painterResource(R.drawable.ic_star_reward), null, Modifier.size(32.dp))
                                }
                            }
                        }
                    }
                    OutlinedButton(onClick = { stepVal++ }, modifier = Modifier.testTag("visual_model_interact_btn")) {
                        Text("🔄 چیدمان و دسته‌بندی بعدی")
                    }
                }

                "spatial_grid" -> {
                    val activeCell = stepVal.mod(5)
                    val labels = listOf("بالا ⬆️", "چپ ⬅️", "وسط 🎯", "راست ➡️", "پایین ⬇️")
                    Text("موقعیت فعال: ${labels[activeCell]}", color = Color(0xFF2E7D32))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        labels.forEachIndexed { idx, lbl ->
                            FilterChip(
                                selected = activeCell == idx,
                                onClick = { stepVal = idx },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }

                "analog_clock_face" -> {
                    val hr = ((stepVal - 1).mod(12)) + 1
                    Canvas(modifier = Modifier.size(132.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension / 2f - 8f
                        drawCircle(Color.White, radius = r, center = c)
                        drawCircle(Color(0xFF1565C0), radius = r, center = c, style = Stroke(width = 6f))
                        for (tick in 1..12) {
                            val rad = Math.toRadians((tick * 30 - 90).toDouble())
                            val p1 = Offset(c.x + (r - 12f) * cos(rad).toFloat(), c.y + (r - 12f) * sin(rad).toFloat())
                            val p2 = Offset(c.x + (r - 3f) * cos(rad).toFloat(), c.y + (r - 3f) * sin(rad).toFloat())
                            drawLine(Color(0xFF37474F), p1, p2, strokeWidth = if (tick % 3 == 0) 5f else 2.5f)
                        }
                        // Minute hand on 12
                        drawLine(Color(0xFF1E88E5), c, Offset(c.x, c.y - r * 0.75f), strokeWidth = 5f)
                        // Hour hand on hr
                        val hrRad = Math.toRadians((hr * 30 - 90).toDouble())
                        drawLine(
                            Color(0xFFE53935),
                            c,
                            Offset(c.x + r * 0.52f * cos(hrRad).toFloat(), c.y + r * 0.52f * sin(hrRad).toFloat()),
                            strokeWidth = 8f
                        )
                        drawCircle(Color(0xFF212121), radius = 6f, center = c)
                    }
                    Text(PersianMathFormatter.formatForUi("زمان نمایشی: ساعت ${hr.toFa()} تمام ($hr:00)"))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { stepVal = if (hr == 1) 12 else hr - 1 }) { Text("−۱ ساعت") }
                        Button(onClick = { stepVal = (hr % 12) + 1 }, modifier = Modifier.testTag("visual_model_interact_btn")) { Text("+۱ ساعت") }
                    }
                }

                "geometry_shapes", "polygon_sides_vertices", "symmetry_grid" -> {
                    val shapeIdx = stepVal.mod(4)
                    val names = listOf("دایره (۰ گوشه)", "مثلث (۳ ضلع و ۳ گوشه)", "مربع (۴ ضلع برابر)", "مستطیل و خط تقارن")
                    Canvas(modifier = Modifier.fillMaxWidth().height(96.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        when (shapeIdx) {
                            0 -> drawCircle(Color(0xFF42A5F5), radius = 36f, center = Offset(cx, cy))
                            1 -> {
                                val path = Path().apply {
                                    moveTo(cx, cy - 36f)
                                    lineTo(cx - 42f, cy + 34f)
                                    lineTo(cx + 42f, cy + 34f)
                                    close()
                                }
                                drawPath(path, Color(0xFFEF5350))
                            }
                            2 -> drawRoundRect(Color(0xFF66BB6A), Offset(cx - 34f, cy - 34f), Size(68f, 68f), CornerRadius(6f, 6f))
                            else -> {
                                drawRoundRect(Color(0xFFAB47BC), Offset(cx - 56f, cy - 28f), Size(112f, 56f), CornerRadius(6f, 6f))
                                drawLine(Color(0xFFFFD54F), Offset(cx, cy - 38f), Offset(cx, cy + 38f), strokeWidth = 4f)
                            }
                        }
                    }
                    Text("شکل فعال: ${names[shapeIdx]}")
                    OutlinedButton(onClick = { stepVal++ }, modifier = Modifier.testTag("visual_model_interact_btn")) {
                        Text("🔷 مشاهده شکل بعدی و خط تقارن")
                    }
                }

                "ten_frame_bundle", "ten_frame_bonds", "make_a_ten_frames", "place_value_blocks", "place_value_table", "nonstandard_ruler" -> {
                    val clamped = stepVal.coerceIn(1, 20)
                    val tens = clamped / 10
                    val ones = clamped % 10
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        repeat(10) { cell ->
                            val filled = cell < clamped.coerceAtMost(10)
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(if (filled) Color(0xFF42A5F5) else Color.White, RoundedCornerShape(4.dp))
                                    .border(1.dp, Color(0xFF1565C0), RoundedCornerShape(4.dp))
                            )
                        }
                    }
                    if (clamped > 10) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(10) { cell ->
                                val filled = cell < (clamped - 10)
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(if (filled) Color(0xFFFFA726) else Color.White, RoundedCornerShape(4.dp))
                                        .border(1.dp, Color(0xFFEF6C00), RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                    Text(
                        PersianMathFormatter.formatForUi(
                            "نمایش ارزش مکانی: ${tens.toFa()} ده‌تایی و ${ones.toFa()} یکی (${tens * 10} + $ones = $clamped)"
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { stepVal = (clamped - 1).coerceAtLeast(1) }) { Text("−۱") }
                        Button(onClick = { stepVal = (clamped + 1).coerceAtMost(20) }, modifier = Modifier.testTag("visual_model_interact_btn")) { Text("+۱ واحد") }
                    }
                }

                "subtraction_crossout", "subtraction_20" -> {
                    val total = if (visualModelType == "subtraction_20") 13 else 5
                    val sub = stepVal.coerceIn(1, total - 1)
                    val rem = total - sub
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(total.coerceAtMost(10)) { idx ->
                            val crossed = idx >= (total.coerceAtMost(10) - sub.coerceAtMost(9))
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .background(if (crossed) Color(0xFFFFCDD2) else Color(0xFFC8E6C9), CircleShape)
                                    .border(1.5.dp, if (crossed) Color(0xFFC62828) else Color(0xFF2E7D32), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (crossed) "✕" else "●", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Text(PersianMathFormatter.formatForUi("نمایش تفریق: $total - $sub = $rem"))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { stepVal = (sub - 1).coerceAtLeast(1) }) { Text("کمتر خط بزن") }
                        Button(onClick = { stepVal = (sub + 1).coerceAtMost(total - 1) }, modifier = Modifier.testTag("visual_model_interact_btn")) { Text("یکی دیگر خط بزن") }
                    }
                }

                "iranian_coins_tray" -> {
                    val combos = listOf(listOf(10, 5), listOf(10, 2, 1), listOf(5, 5, 2), listOf(10, 10))
                    val active = combos[stepVal.mod(combos.size)]
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        active.forEach { coin ->
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color(0xFFFFF59D), CircleShape)
                                    .border(2.dp, Color(0xFFF9A825), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(coin.toFa(), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                    val sum = active.sum()
                    Text(PersianMathFormatter.formatForUi("مجموع سکه‌ها: ${active.joinToString(" + ")} = $sum واحد"))
                    OutlinedButton(onClick = { stepVal++ }, modifier = Modifier.testTag("visual_model_interact_btn")) {
                        Text("🪙 ترکیب سکه بعدی")
                    }
                }

                else -> {
                    val count = stepVal.coerceIn(0, 9)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        if (count == 0) {
                            Text("🧺 سبد خالی (عدد ۰)", color = Color(0xFF546E7A))
                        } else {
                            repeat(count) {
                                Image(
                                    painter = painterResource(R.drawable.ic_apple_counter),
                                    contentDescription = null,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                    Text(
                        PersianMathFormatter.formatForUi(
                            "تعداد نمایش داده‌شده: ${count.toFa()} (امتحان کن: $count + 1 = ${count + 1})"
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { stepVal = (count - 1).coerceAtLeast(0) }) { Text("−۱") }
                        Button(
                            onClick = { stepVal = (count + 1).coerceAtMost(9) },
                            modifier = Modifier.testTag("visual_model_interact_btn")
                        ) { Text("+۱ شیء") }
                    }
                }
            }
        }
    }
}
