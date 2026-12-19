package com.mathmvp.riazi_yar.ui.interactions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.mathmvp.riazi_yar.R
import com.mathmvp.riazi_yar.content.PracticeQuestion
import com.mathmvp.riazi_yar.core.PersianMathFormatter
import com.mathmvp.riazi_yar.core.PersianUtils.toFa
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun InteractionRouter(
    question: PracticeQuestion,
    studentName: String = "هانا",
    onSpeakText: ((String) -> Unit)? = null,
    onEvaluated: (outcome: ValidationOutcome, hintsUsed: Int) -> Unit
) {
    var hintsUsed by rememberSaveable(question.questionId) { mutableIntStateOf(0) }
    var hintStage by rememberSaveable(question.questionId) { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        when (question.interactionType) {
            "drag_and_drop_count" -> DragAndDropCountView(question) { onEvaluated(it, hintsUsed) }
            "number_line_jump" -> NumberLineJumpView(question) { onEvaluated(it, hintsUsed) }
            "tally_mark_builder" -> TallyMarkBuilderView(question) { onEvaluated(it, hintsUsed) }
            "pattern_completer" -> PatternCompleterView(question, studentName, onSpeakText) { onEvaluated(it, hintsUsed) }
            "balance_scale_equation" -> BalanceScaleView(question) { onEvaluated(it, hintsUsed) }
            "visual_multiple_choice" -> VisualMultipleChoiceView(question, studentName, onSpeakText) { onEvaluated(it, hintsUsed) }
            "geometry_shape_builder" -> GeometryShapeBuilderView(question) { onEvaluated(it, hintsUsed) }
            "analog_clock_setter" -> AnalogClockSetterView(question) { onEvaluated(it, hintsUsed) }
            "place_value_blocks" -> PlaceValueBlocksView(question) { onEvaluated(it, hintsUsed) }
            else -> Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "خطای محتوا: نوع تعامل «${question.interactionType}» پشتیبانی نمی‌شود.",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        if (question.feedbackPolicy.showImmediateFeedback) {
            OutlinedButton(
                onClick = {
                    hintsUsed++
                    hintStage = (hintStage + 1).coerceAtMost(2)
                    val hText = if (hintStage == 1) question.feedbackPolicy.hintOnFirstErrorFa else question.feedbackPolicy.scaffoldedHintFa
                    if (hText.isNotBlank()) onSpeakText?.invoke(hText)
                },
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .testTag("btn_step_hint")
                    .semantics { contentDescription = "درخواست راهنمایی مرحله‌ای" }
            ) {
                Text("💡 راهنمای گام‌به‌گام هانا (${hintsUsed.toFa()})")
            }

            if (hintStage >= 1 && question.feedbackPolicy.hintOnFirstErrorFa.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "راهنمای سطح ۱: ${PersianMathFormatter.formatForUi(question.feedbackPolicy.hintOnFirstErrorFa, studentName)}",
                            color = Color(0xFFE65100)
                        )
                        if (hintStage >= 2 && question.feedbackPolicy.scaffoldedHintFa.isNotBlank()) {
                            Text(
                                text = "راهنمای سطح ۲: ${PersianMathFormatter.formatForUi(question.feedbackPolicy.scaffoldedHintFa, studentName)}",
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DragAndDropCountView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    val target = q.correctAnswer.value ?: q.payload.targetValue
    val totalPool = q.payload.itemsCount.coerceAtLeast(target + 2).coerceIn(3, 18)
    var droppedCount by rememberSaveable(q.questionId) { mutableIntStateOf(0) }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("اشیاء را لمس کن یا به داخل سبد بکش (${droppedCount.toFa()} عدد در سبد)")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val remaining = (totalPool - droppedCount).coerceIn(0, 6)
            for (idx in 1..remaining) {
                var offsetX by remember(q.questionId, droppedCount, idx) { mutableFloatStateOf(0f) }
                var offsetY by remember(q.questionId, droppedCount, idx) { mutableFloatStateOf(0f) }
                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                        .size(52.dp)
                        .clickable { if (droppedCount < totalPool) droppedCount++ }
                        .pointerInput(q.questionId, droppedCount, idx) {
                            detectDragGestures(
                                onDragEnd = {
                                    if (offsetY > 25f && droppedCount < totalPool) droppedCount++
                                    offsetX = 0f
                                    offsetY = 0f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    offsetX += dragAmount.x
                                    offsetY += dragAmount.y
                                }
                            )
                        }
                        .semantics { contentDescription = "سیب شمارشی شماره ${idx.toFa()}" }
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_apple_counter),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                .background(Color(0xFFE3F2FD), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🧺 سبد شمارش: ${droppedCount.toFa()} شیء",
                style = MaterialTheme.typography.titleMedium
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { if (droppedCount > 0) droppedCount-- },
                modifier = Modifier.heightIn(min = 52.dp)
            ) { Text("➖ کم کن") }
            OutlinedButton(
                onClick = { if (droppedCount < totalPool) droppedCount++ },
                modifier = Modifier.heightIn(min = 52.dp).testTag("drag_add_one")
            ) { Text("➕ اضافه کن") }
            Button(
                onClick = { onResult(InteractionValidator.validateDragCount(droppedCount, target)) },
                modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("submit_interaction")
            ) { Text("بررسی پاسخ") }
        }
    }
}

@Composable
private fun NumberLineJumpView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    var pos by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    val target = q.correctAnswer.value ?: q.payload.targetValue
    val maxTick = 20

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("موقعیت مهره روی محور اعداد (چپ به راست): ${pos.toFa()}", style = MaterialTheme.typography.titleMedium)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .pointerInput(q.questionId) {
                    detectTapGestures { offset ->
                        val step = (size.width - 40f).coerceAtLeast(1f) / maxTick
                        val tapped = ((offset.x - 20f) / step).roundToInt().coerceIn(0, maxTick)
                        pos = tapped
                    }
                }
                .semantics { contentDescription = "محور اعداد از ۰ تا ۲۰، مکان فعلی ${pos.toFa()}" }
        ) {
            val y = size.height * 0.65f
            drawLine(Color.DarkGray, Offset(20f, y), Offset(size.width - 20f, y), strokeWidth = 6f)
            val step = (size.width - 40f) / maxTick
            for (i in 0..maxTick) {
                val x = 20f + i * step
                val tickH = if (i % 5 == 0) 18f else 10f
                drawLine(Color.Gray, Offset(x, y - tickH), Offset(x, y + tickH), strokeWidth = if (i % 5 == 0) 4f else 2f)
            }
            val markerX = 20f + pos * step
            drawCircle(Color(0xFFFB8C00), radius = 16f, center = Offset(markerX, y - 16f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { pos = (pos - 1).coerceAtLeast(0) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("−۱ چپ") }
            Button(onClick = { pos = (pos + 1).coerceAtMost(maxTick) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("numline_plus_one")) { Text("+۱ راست") }
            OutlinedButton(onClick = { pos = (pos + 5).coerceAtMost(maxTick) }, modifier = Modifier.heightIn(min = 52.dp)) { Text("+۵") }
        }
        Button(
            onClick = { onResult(InteractionValidator.validateNumberLine(pos, target)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("submit_interaction")
        ) { Text("تأیید موقعیت روی محور") }
    }
}

@Composable
private fun TallyMarkBuilderView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    var bundles by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    var singles by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    val target = q.correctAnswer.value ?: q.payload.targetValue
    val currentTotal = bundles * 5 + singles

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("بسته‌های ۵تایی: ${bundles.toFa()} | چوب‌خط تکی: ${singles.toFa()} | مجموع: ${currentTotal.toFa()}")
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp))
        ) {
            var x = 24f
            repeat(bundles) {
                for (i in 0..3) drawLine(Color(0xFF1E88E5), Offset(x + i * 10f, 12f), Offset(x + i * 10f, 54f), 5f)
                drawLine(Color(0xFFE53935), Offset(x - 4f, 48f), Offset(x + 36f, 16f), 5f)
                x += 58f
            }
            repeat(singles) {
                drawLine(Color(0xFF1E88E5), Offset(x, 12f), Offset(x, 54f), 5f)
                x += 12f
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { bundles++ }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("+ بسته ۵تایی") }
            Button(onClick = { singles++ }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("+ خط تکی") }
            OutlinedButton(onClick = { bundles = 0; singles = 0 }, modifier = Modifier.heightIn(min = 52.dp)) { Text("پاک") }
        }
        Button(
            onClick = { onResult(InteractionValidator.validateTallyMarks(bundles, singles, target)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("submit_interaction")
        ) { Text("بررسی چوب‌خط") }
    }
}

@Composable
private fun PatternCompleterView(
    q: PracticeQuestion,
    studentName: String,
    onSpeakText: ((String) -> Unit)?,
    onResult: (ValidationOutcome) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "الگو: ${PersianMathFormatter.formatForUi(q.payload.criteria, studentName)}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(14.dp)
            )
        }
        q.options.forEach { opt ->
            val formattedLabel = PersianMathFormatter.formatForUi(opt.labelFa, studentName)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        onResult(InteractionValidator.validateOptionSelection(opt, q.correctAnswer, isPattern = true))
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("option_${opt.id}")
                ) {
                    Text(formattedLabel)
                }
                if (onSpeakText != null) {
                    OutlinedButton(
                        onClick = { onSpeakText(opt.labelFa) },
                        modifier = Modifier.heightIn(min = 52.dp)
                    ) { Text("🔊") }
                }
            }
        }
    }
}

@Composable
private fun BalanceScaleView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    var rightWeight by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    val leftTarget = q.correctAnswer.value ?: q.payload.targetValue
    val diff = rightWeight - leftTarget
    val tiltOffset = diff.coerceIn(-5, 5) * 6f

    val balanceStatusFa = when {
        diff == 0 -> PersianMathFormatter.formatForUi("⚖️ ترازو در تعادل کامل است! ($leftTarget = $rightWeight)")
        diff < 0 -> "⬇️ کفه چپ سنگین‌تر است؛ به کفه راست وزنه اضافه کن"
        else -> "⬇️ کفه راست سنگین‌تر شد؛ از کفه راست کم کن"
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "کفه چپ (هدف): ${leftTarget.toFa()} | کفه راست (شما): ${rightWeight.toFa()}",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = balanceStatusFa,
            color = if (diff == 0) Color(0xFF2E7D32) else Color(0xFFE65100)
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(Color(0xFFFAFAFA), RoundedCornerShape(12.dp))
        ) {
            val cx = size.width / 2f
            val baseY = size.height - 14f
            val pivotY = 42f
            val fulcrum = Path().apply {
                moveTo(cx, pivotY)
                lineTo(cx - 24f, baseY)
                lineTo(cx + 24f, baseY)
                close()
            }
            drawPath(fulcrum, Color(0xFF546E7A))
            val leftX = cx - 105f
            val rightX = cx + 105f
            val leftY = pivotY - tiltOffset
            val rightY = pivotY + tiltOffset
            drawLine(Color(0xFF37474F), Offset(leftX, leftY), Offset(rightX, rightY), strokeWidth = 7f)
            drawRoundRect(Color(0xFF42A5F5), Offset(leftX - 36f, leftY), Size(72f, 16f), CornerRadius(6f, 6f))
            drawRoundRect(
                if (diff == 0) Color(0xFF66BB6A) else Color(0xFFFFA726),
                Offset(rightX - 36f, rightY),
                Size(72f, 16f),
                CornerRadius(6f, 6f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { rightWeight = (rightWeight - 1).coerceAtLeast(0) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("−۱") }
            Button(onClick = { rightWeight += 1 }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+۱") }
            Button(onClick = { rightWeight += 2 }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+۲") }
            Button(onClick = { rightWeight += 5 }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+۵") }
            OutlinedButton(onClick = { rightWeight = 0 }, modifier = Modifier.heightIn(min = 48.dp)) { Text("صفر") }
        }
        Button(
            onClick = { onResult(InteractionValidator.validateBalanceScale(rightWeight, leftTarget)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("submit_interaction")
        ) { Text("ثبت تعادل ترازو") }
    }
}

@Composable
private fun GeometryShapeBuilderView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    val target = q.correctAnswer.value ?: q.payload.targetValue
    val criteria = q.payload.criteria
    val isSymmetry = criteria.startsWith("تقارن")
    val isSides = criteria.startsWith("اضلاع")
    var selectedVal by rememberSaveable(q.questionId) { mutableIntStateOf(if (isSymmetry) 0 else 1) }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isSymmetry) {
            Text("خانه‌های سمت راستِ خط تقارن قرمز را روشن کن تا قرینه سمت چپ (${target.toFa()} خانه) شود:")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(4) { idx ->
                        val lit = idx < target
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(if (lit) Color(0xFF42A5F5) else Color(0xFFECEFF1), RoundedCornerShape(6.dp))
                                .border(1.dp, Color.Gray, RoundedCornerShape(6.dp))
                        )
                    }
                }
                Box(modifier = Modifier.width(4.dp).height(170.dp).background(Color(0xFFE53935)))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    var mask by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
                    repeat(4) { idx ->
                        val isOn = ((mask shr idx) and 1) == 1
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(if (isOn) Color(0xFF42A5F5) else Color.White, RoundedCornerShape(6.dp))
                                .border(1.5.dp, Color(0xFF1565C0), RoundedCornerShape(6.dp))
                                .clickable {
                                    mask = mask xor (1 shl idx)
                                    selectedVal = Integer.bitCount(mask)
                                }
                        )
                    }
                }
            }
            Text("خانه‌های روشن‌شده در سمت راست: ${selectedVal.toFa()}")
        } else if (isSides) {
            val shapeNames = mapOf(0 to "دایره (۰ گوشه)", 3 to "مثلث (۳ ضلع)", 4 to "مربع/مستطیل (۴ ضلع)", 5 to "پنج‌ضلعی (۵ ضلع)", 6 to "شش‌ضلعی (۶ ضلع)")
            Text("تعداد ضلع/گوشه انتخاب‌شده: ${selectedVal.toFa()} (${shapeNames[selectedVal] ?: "چندضلعی"})", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0, 3, 4, 5, 6).forEach { v ->
                    FilterChip(
                        selected = selectedVal == v,
                        onClick = { selectedVal = v },
                        label = { Text("${v.toFa()} ضلع") }
                    )
                }
            }
        } else {
            val shapeCards = listOf(1 to "⚪ دایره", 2 to "🔺 مثلث", 3 to "🟩 مربع", 4 to "🟦 مستطیل")
            Text("شکل هندسی مورد نظر را لمس کن:")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                shapeCards.forEach { (code, title) ->
                    val chosen = selectedVal == code
                    OutlinedButton(
                        onClick = { selectedVal = code },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (chosen) Color(0xFFE3F2FD) else Color.Transparent
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 54.dp)
                    ) {
                        Text(title)
                    }
                }
            }
        }

        Button(
            onClick = { onResult(InteractionValidator.validateGeometryBuilder(selectedVal, target, isSymmetry)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("submit_interaction")
        ) {
            Text("تأیید پاسخ هندسه")
        }
    }
}

@Composable
private fun AnalogClockSetterView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    val targetHour = (q.correctAnswer.value ?: q.payload.targetValue).coerceIn(1, 12)
    var currentHour by rememberSaveable(q.questionId) { mutableIntStateOf(12) }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = PersianMathFormatter.formatForUi("ساعت تنظیم‌شده فعلی: ساعت ${currentHour.toFa()} تمام ($currentHour:00)"),
            style = MaterialTheme.typography.titleMedium
        )
        Canvas(modifier = Modifier.size(164.dp)) {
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
            // Long minute hand at 12
            drawLine(Color(0xFF1E88E5), c, Offset(c.x, c.y - r * 0.76f), strokeWidth = 5f)
            // Short hour hand at currentHour
            val hRad = Math.toRadians((currentHour * 30 - 90).toDouble())
            drawLine(
                Color(0xFFD32F2F),
                c,
                Offset(c.x + r * 0.50f * cos(hRad).toFloat(), c.y + r * 0.50f * sin(hRad).toFloat()),
                strokeWidth = 9f
            )
            drawCircle(Color.Black, radius = 7f, center = c)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { currentHour = if (currentHour == 1) 12 else currentHour - 1 },
                modifier = Modifier.weight(1f).heightIn(min = 50.dp)
            ) { Text("⏪ −۱ ساعت") }
            Button(
                onClick = { currentHour = (currentHour % 12) + 1 },
                modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("clock_plus_hour")
            ) { Text("+۱ ساعت ⏩") }
        }
        Button(
            onClick = { onResult(InteractionValidator.validateAnalogClock(currentHour, targetHour)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("submit_interaction")
        ) { Text("ثبت ساعت تنظیم‌شده") }
    }
}

@Composable
private fun PlaceValueBlocksView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    val target = q.correctAnswer.value ?: q.payload.targetValue
    var tens by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    var ones by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    val total = tens * 10 + ones

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = PersianMathFormatter.formatForUi(
                "بسته ۱۰تایی: ${tens.toFa()} | مکعب یکی: ${ones.toFa()} | مجموع فعلی: ${total.toFa()}"
            ),
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF1F8E9), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text("میله‌های ۱۰تایی (${tens.toFa()})")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(tens.coerceAtMost(3)) {
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(64.dp)
                                .background(Color(0xFF43A047), RoundedCornerShape(4.dp))
                                .border(1.dp, Color(0xFF1B5E20), RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text("مکعب‌های یکی (${ones.toFa()})")
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(ones.coerceAtMost(9)) {
                        Image(
                            painter = painterResource(R.drawable.ic_cube_block),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { if (tens < 2) tens++ }, modifier = Modifier.weight(1f).heightIn(min = 50.dp)) { Text("+ بسته ۱۰تایی") }
            Button(onClick = { if (ones < 20) ones++ }, modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("pv_plus_one")) { Text("+ مکعب یکی") }
            OutlinedButton(onClick = { tens = 0; ones = 0 }, modifier = Modifier.heightIn(min = 50.dp)) { Text("پاک") }
        }
        Button(
            onClick = { onResult(InteractionValidator.validatePlaceValueBlocks(tens, ones, target)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("submit_interaction")
        ) { Text("بررسی مقدار ساخته‌شده") }
    }
}

@Composable
private fun VisualMultipleChoiceView(
    q: PracticeQuestion,
    studentName: String,
    onSpeakText: ((String) -> Unit)?,
    onResult: (ValidationOutcome) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (q.options.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "خطای محتوا: گزینه‌های این سؤال در فایل JSON تعریف نشده‌اند.",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        } else {
            q.options.forEach { opt ->
                val formattedLabel = PersianMathFormatter.formatForUi(opt.labelFa, studentName)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = {
                            onResult(InteractionValidator.validateOptionSelection(opt, q.correctAnswer, isPattern = false))
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 54.dp).testTag("option_${opt.id}")
                    ) {
                        Text(formattedLabel, style = MaterialTheme.typography.titleMedium)
                    }
                    if (onSpeakText != null) {
                        OutlinedButton(
                            onClick = { onSpeakText(opt.labelFa) },
                            modifier = Modifier.heightIn(min = 54.dp)
                        ) { Text("🔊") }
                    }
                }
            }
        }
    }
}
