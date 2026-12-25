package com.mathmvp.riazi_yar.ui.interactions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathmvp.riazi_yar.R
import com.mathmvp.riazi_yar.content.PracticeQuestion
import com.mathmvp.riazi_yar.core.PersianMathFormatter
import com.mathmvp.riazi_yar.core.PersianUtils.toFa
import com.mathmvp.riazi_yar.core.StudentNames
import kotlin.math.roundToInt

@Composable
fun InteractionRouter(
    question: PracticeQuestion,
    studentName: String = StudentNames.NEUTRAL,
    onSpeakText: ((String) -> Unit)? = null,
    onEvaluated: (outcome: ValidationOutcome, hintsUsed: Int) -> Unit
) {
    var hintsUsed by rememberSaveable(question.questionId) { mutableIntStateOf(0) }
    var hintStage by rememberSaveable(question.questionId) { mutableIntStateOf(0) }
    val policy = question.feedbackPolicy
    val hintLevels = HintPolicy.availableLevels(policy)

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

        // Offered in IMMEDIATE and DEFERRED (assessment) mode alike whenever the question has hint text.
        if (HintPolicy.isHintButtonVisible(policy)) {
            OutlinedButton(
                onClick = {
                    if (hintStage < hintLevels) {
                        hintsUsed++
                        hintStage++
                        val hText = HintPolicy.hintText(policy, hintStage)
                        if (hText.isNotBlank()) onSpeakText?.invoke(hText)
                    }
                },
                enabled = hintStage < hintLevels,
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .testTag("btn_step_hint")
                    .semantics { contentDescription = "درخواست راهنمایی مرحله‌ای" }
            ) {
                Text("💡 راهنمای گام‌به‌گام هانا (${hintsUsed.toFa()})")
            }

            if (hintStage >= 1) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                    modifier = Modifier.fillMaxWidth().testTag("hint_panel")
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "راهنمای سطح ۱: ${PersianMathFormatter.formatForUi(HintPolicy.hintText(policy, 1), studentName)}",
                            color = Color(0xFFE65100)
                        )
                        if (hintStage >= 2) {
                            Text(
                                text = "راهنمای سطح ۲: ${PersianMathFormatter.formatForUi(HintPolicy.hintText(policy, 2), studentName)}",
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun Int.hasBit(i: Int): Boolean = ((this shr i) and 1) == 1

@Composable
private fun PoolItemGlyph(setup: PayloadInterpreter.DragSetup, item: PayloadInterpreter.PoolItem, size: Dp) {
    val palette = PayloadInterpreter.distractorPalette.filter { it != setup.targetColor.argb }
    val itemColor = if (item.matches || setup.attribute != PayloadInterpreter.SortAttribute.COLOR) {
        setup.targetColor.argb
    } else {
        palette[item.distractorIndex % palette.size]
    }
    val glyphSize = if (!item.matches && setup.attribute == PayloadInterpreter.SortAttribute.SIZE) size * 0.55f else size
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .then(
                if (setup.attribute == PayloadInterpreter.SortAttribute.COLOR && setup.emoji != null) {
                    Modifier.background(Color(itemColor).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                } else Modifier
            )
    ) {
        if (!item.matches && setup.attribute == PayloadInterpreter.SortAttribute.SHAPE) {
            val glyphs = listOf("▲", "■", "◆")
            Text(glyphs[item.distractorIndex % glyphs.size], color = Color(itemColor), fontSize = (size.value * 0.6f).sp)
        } else {
            CounterGlyph(setup.emoji, itemColor, size = glyphSize)
        }
    }
}

@Composable
private fun DragAndDropCountView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    val target = q.correctAnswer.value ?: q.payload.targetValue
    val setup = remember(q.questionId, q.payload, q.promptFa) {
        PayloadInterpreter.dragSetup(q.payload, q.promptFa, target, q.questionId)
    }
    // Bit i set = pool item i is in the basket (pool is at most 20 items).
    var droppedMask by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    val pool = setup.pool
    val droppedIdx = pool.indices.filter { droppedMask.hasBit(it) }
    val remainingIdx = pool.indices.filterNot { droppedMask.hasBit(it) }
    val objectLabel = setup.objectName ?: "شیء"

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("${objectLabel}‌ها را لمس کن یا به داخل سبد بکش.")
        if (setup.emoji == null && setup.objectName != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CounterGlyph(null, setup.targetColor.argb, size = 20.dp)
                Text("= ${setup.objectName}", style = MaterialTheme.typography.labelLarge)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            remainingIdx.chunked(6).forEach { rowIdx ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    rowIdx.forEach { idx ->
                        var offsetX by remember(q.questionId, droppedMask, idx) { mutableFloatStateOf(0f) }
                        var offsetY by remember(q.questionId, droppedMask, idx) { mutableFloatStateOf(0f) }
                        Box(
                            modifier = Modifier
                                .absoluteOffset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                                .size(48.dp)
                                .clickable { droppedMask = droppedMask or (1 shl idx) }
                                .pointerInput(q.questionId, droppedMask, idx) {
                                    detectDragGestures(
                                        onDragEnd = {
                                            if (offsetY > 25f) droppedMask = droppedMask or (1 shl idx)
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
                                .semantics { contentDescription = "$objectLabel شماره ${(idx + 1).toFa()}" }
                        ) {
                            PoolItemGlyph(setup, pool[idx], 48.dp)
                        }
                    }
                }
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 84.dp)
                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                .background(Color(0xFFE3F2FD), RoundedCornerShape(16.dp))
                .padding(8.dp)
        ) {
            Text("🧺 سبد شمارش (برای برداشتن، لمس کن)", style = MaterialTheme.typography.titleSmall)
            droppedIdx.chunked(8).forEach { rowIdx ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    rowIdx.forEach { idx ->
                        Box(
                            Modifier
                                .clickable { droppedMask = droppedMask and (1 shl idx).inv() }
                                .semantics { contentDescription = "برداشتن $objectLabel از سبد" }
                        ) { PoolItemGlyph(setup, pool[idx], 34.dp) }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { droppedIdx.lastOrNull()?.let { droppedMask = droppedMask and (1 shl it).inv() } },
                modifier = Modifier.heightIn(min = 52.dp)
            ) { Text("➖ کم کن") }
            if (setup.attribute == null) {
                // With a sorting criterion the child has to pick each object, so no blind "add one".
                OutlinedButton(
                    onClick = { remainingIdx.firstOrNull()?.let { droppedMask = droppedMask or (1 shl it) } },
                    modifier = Modifier.heightIn(min = 52.dp).testTag("drag_add_one")
                ) { Text("➕ اضافه کن") }
            }
            Button(
                onClick = {
                    val matching = droppedIdx.count { pool[it].matches }
                    val wrong = droppedIdx.size - matching
                    val outcome = if (setup.attribute != null) {
                        InteractionValidator.validateDragSort(matching, wrong, target)
                    } else {
                        InteractionValidator.validateDragCount(droppedIdx.size, target)
                    }
                    onResult(outcome)
                },
                modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("submit_interaction")
            ) { Text("بررسی پاسخ") }
        }
    }
}

@Composable
private fun NumberLineJumpView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    val target = q.correctAnswer.value ?: q.payload.targetValue
    val range = remember(q.questionId, q.payload, q.promptFa) { PayloadInterpreter.numberLineRange(q.payload, q.promptFa, target) }
    val minTick = range.first
    val maxTick = range.last
    val span = (maxTick - minTick).coerceAtLeast(1)
    var pos by rememberSaveable(q.questionId) { mutableIntStateOf(minTick) }
    val labelEvery = when {
        span <= 20 -> 1
        span <= 50 -> 5
        else -> 10
    }
    val density = LocalDensity.current

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("مهره نارنجی را روی محور جابه‌جا کن.", style = MaterialTheme.typography.titleMedium)
        // Number lines read left to right whatever the page direction.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .semantics { contentDescription = "محور اعداد از ${minTick.toFa()} تا ${maxTick.toFa()}" }
            ) {
                val padDp = 16.dp
                val widthDp = maxWidth
                val stepDp = (widthDp - padDp * 2) / span
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .pointerInput(q.questionId, span) {
                            detectTapGestures { offset ->
                                val padPx = with(density) { padDp.toPx() }
                                val step = (size.width - 2 * padPx).coerceAtLeast(1f) / span
                                pos = minTick + ((offset.x - padPx) / step).roundToInt().coerceIn(0, span)
                            }
                        }
                ) {
                    val padPx = padDp.toPx()
                    val y = size.height * 0.62f
                    drawLine(Color.DarkGray, Offset(padPx, y), Offset(size.width - padPx, y), strokeWidth = 6f)
                    val step = (size.width - 2 * padPx) / span
                    for (i in 0..span) {
                        val x = padPx + i * step
                        val major = (minTick + i) % 5 == 0
                        val tickH = if (major) 18f else 10f
                        drawLine(Color.Gray, Offset(x, y - tickH), Offset(x, y + tickH), strokeWidth = if (major) 4f else 2f)
                    }
                    val markerX = padPx + (pos - minTick) * step
                    drawCircle(Color(0xFFFB8C00), radius = 16f, center = Offset(markerX, y - 22f))
                }
                for (v in minTick..maxTick) {
                    if ((v - minTick) % labelEvery != 0 && v != maxTick) continue
                    val labelWidth = 26.dp
                    Text(
                        text = v.toFa(),
                        fontSize = if (span > 12) 11.sp else 14.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .width(labelWidth)
                            .absoluteOffset(x = padDp + stepDp * (v - minTick) - labelWidth / 2, y = 74.dp)
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { pos = (pos - 1).coerceAtLeast(minTick) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("−۱ چپ") }
            Button(onClick = { pos = (pos + 1).coerceAtMost(maxTick) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("numline_plus_one")) { Text("+۱ راست") }
            if (span >= 10) {
                OutlinedButton(onClick = { pos = (pos + 5).coerceAtMost(maxTick) }, modifier = Modifier.heightIn(min = 52.dp)) { Text("+۵") }
            }
        }
        Button(
            onClick = { onResult(InteractionValidator.validateNumberLine(pos, target)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("submit_interaction")
        ) { Text("تأیید موقعیت روی محور") }
    }
}

@Composable
private fun TallyMarkBuilderView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    val target = q.correctAnswer.value ?: q.payload.targetValue
    val allowBundles = remember(q.questionId, q.payload, q.promptFa) { PayloadInterpreter.tallyAllowsBundles(q.payload, q.promptFa, target) }
    val maxStrokes = PayloadInterpreter.tallyMaxStrokes(q.payload, target)
    var bundles by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    var singles by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    val strokes = bundles * 5 + singles

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (allowBundles) "هر ۴ خط با خط پنجم (خط کج) یک دسته ۵تایی می‌شود." else "برای هر چیز یک خط بکش.")
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp))
                    .semantics { contentDescription = "چوب‌خط‌های کشیده‌شده" }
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
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (allowBundles) {
                Button(
                    onClick = { if (strokes + 5 <= maxStrokes) bundles++ },
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("tally_add_bundle")
                ) { Text("+ بسته ۵تایی") }
            }
            Button(
                onClick = {
                    if (strokes < maxStrokes) {
                        // The fifth stroke is the diagonal that closes four singles into a bundle.
                        if (allowBundles && singles == 4) { bundles++; singles = 0 } else singles++
                    }
                },
                modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("tally_add_single")
            ) { Text(if (allowBundles && singles == 4) "+ خط کج (پنجمی)" else "+ خط تکی") }
            OutlinedButton(onClick = { bundles = 0; singles = 0 }, modifier = Modifier.heightIn(min = 52.dp)) { Text("پاک") }
        }
        Button(
            onClick = { onResult(InteractionValidator.validateTallyMarks(bundles, singles, target, allowBundles)) },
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
    // payload.criteria is NOT shown: for many questions it is the answer itself. The pattern the
    // child must continue is part of the prompt.
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
    val answer = q.correctAnswer.value ?: q.payload.targetValue
    val setup = remember(q.questionId, q.payload, q.promptFa) { PayloadInterpreter.balanceSetup(q.payload, q.promptFa, answer) }
    var added by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    val rightTotal = setup.rightKnownValue + added
    val diff = rightTotal - setup.leftValue
    val tiltOffset = diff.coerceIn(-5, 5) * 6f

    // Only the known terms are printed; the child's part is «؟» until they place weights.
    val leftText = setup.leftLabel?.let { PersianMathFormatter.formatEquationLtr(it) } ?: "؟"
    val rightText = PersianMathFormatter.formatEquationLtr(
        if (setup.rightKnownLabel != null) "${setup.rightKnownLabel} + ؟" else "؟"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "کفه چپ: $leftText | کفه راست: $rightText",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.testTag("balance_pans_label")
        )
        Text("وزنه‌هایی که تو در کفه راست گذاشتی: ${added.toFa()}")

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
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
                drawRoundRect(Color(0xFFFFA726), Offset(rightX - 36f, rightY), Size(72f, 16f), CornerRadius(6f, 6f))
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { added = (added - 1).coerceAtLeast(0) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("−۱") }
            Button(onClick = { added = (added + 1).coerceAtMost(setup.maxAdd) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+۱") }
            Button(onClick = { added = (added + 2).coerceAtMost(setup.maxAdd) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+۲") }
            if (setup.maxAdd >= 5) {
                Button(onClick = { added = (added + 5).coerceAtMost(setup.maxAdd) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+۵") }
            }
            OutlinedButton(onClick = { added = 0 }, modifier = Modifier.heightIn(min = 48.dp)) { Text("صفر") }
        }
        Button(
            onClick = { onResult(InteractionValidator.validateBalanceScale(added, setup.answer)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("submit_interaction")
        ) { Text("ثبت تعادل ترازو") }
    }
}

@Composable
private fun SymmetryBoard(q: PracticeQuestion, target: Int, onResult: (ValidationOutcome) -> Unit) {
    val setup = remember(q.questionId, q.payload, q.promptFa) {
        PayloadInterpreter.symmetrySetup(q.payload, q.promptFa, target, q.questionId)
    }
    var rightMask by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    val cellColor = Color(setup.color.argb)
    // The axis is red unless the cells themselves are red.
    val axisColor = if (setup.color.argb == 0xFFE53935) Color(0xFF263238) else Color(0xFFE53935)
    val cellSize = 34.dp

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("خانه‌های سمت راستِ خط تقارن را طوری روشن کن که قرینهٔ دقیقِ سمت چپ شوند:")
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 6.dp).testTag("symmetry_board")
            ) {
                // Left half: outer column (d = 1) first, then the column next to the axis (d = 0).
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(setup.rows) { r ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (d in listOf(1, 0)) {
                                val lit = setup.leftMask.hasBit(r * 2 + d)
                                Box(
                                    modifier = Modifier
                                        .size(cellSize)
                                        .background(if (lit) cellColor else Color(0xFFECEFF1), RoundedCornerShape(6.dp))
                                        .border(1.dp, Color.Gray, RoundedCornerShape(6.dp))
                                )
                            }
                        }
                    }
                }
                Box(modifier = Modifier.width(4.dp).height(cellSize * setup.rows + 6.dp * (setup.rows - 1)).background(axisColor))
                // Right half: column next to the axis (d = 0) first, then the outer one (d = 1).
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(setup.rows) { r ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (d in listOf(0, 1)) {
                                val bit = r * 2 + d
                                val isOn = rightMask.hasBit(bit)
                                Box(
                                    modifier = Modifier
                                        .size(cellSize)
                                        .background(if (isOn) cellColor else Color.White, RoundedCornerShape(6.dp))
                                        .border(1.5.dp, Color(0xFF1565C0), RoundedCornerShape(6.dp))
                                        .clickable { rightMask = rightMask xor (1 shl bit) }
                                        .testTag("sym_right_$bit")
                                )
                            }
                        }
                    }
                }
            }
        }
        Button(
            onClick = { onResult(InteractionValidator.validateSymmetryMirror(setup.leftMask, rightMask)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("submit_interaction")
        ) { Text("تأیید پاسخ هندسه") }
    }
}

@Composable
private fun GeometryShapeBuilderView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    val target = q.correctAnswer.value ?: q.payload.targetValue
    val criteria = q.payload.criteria
    if (criteria.startsWith("تقارن")) {
        SymmetryBoard(q, target, onResult)
        return
    }
    val isSides = criteria.startsWith("اضلاع")
    var selectedVal by rememberSaveable(q.questionId) { mutableIntStateOf(if (isSides) -1 else 0) }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isSides) {
            Text("تعداد ضلع‌ها را انتخاب کن:", style = MaterialTheme.typography.titleMedium)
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
            onClick = { onResult(InteractionValidator.validateGeometryBuilder(selectedVal, target, isSymmetry = false)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("submit_interaction")
        ) {
            Text("تأیید پاسخ هندسه")
        }
    }
}

@Composable
private fun AnalogClockSetterView(q: PracticeQuestion, onResult: (ValidationOutcome) -> Unit) {
    val targetHour = (q.correctAnswer.value ?: q.payload.targetValue).coerceIn(1, 12)
    val numerals = remember(q.questionId, q.payload) { PayloadInterpreter.clockNumerals(q.payload) }
    var currentHour by rememberSaveable(q.questionId) { mutableIntStateOf(12) }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // No digital read-out of the set time: the child reads it from the hands.
        Text("عقربهٔ کوتاه (قرمز) را جابه‌جا کن.", style = MaterialTheme.typography.titleMedium)
        Canvas(
            modifier = Modifier
                .size(164.dp)
                .semantics { contentDescription = "ساعت آموزشی" }
        ) {
            drawClockFace(currentHour, numerals)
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
    val setup = remember(q.questionId, q.payload, q.promptFa) { PayloadInterpreter.placeValueSetup(q.payload, q.promptFa, target) }
    var tens by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    var ones by rememberSaveable(q.questionId) { mutableIntStateOf(0) }
    val total = tens * 10 + ones

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF1F8E9), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Text("بسته‌های ده‌تایی: ${tens.toFa()}")
            (0 until tens).chunked(5).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach {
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
            Text("مکعب‌های یکی: ${ones.toFa()}")
            (0 until ones).chunked(10).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    row.forEach {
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
            Button(
                onClick = { if (tens < setup.maxTens && total + 10 <= setup.maxTotal) tens++ },
                modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("pv_plus_ten")
            ) { Text("+ بسته ۱۰تایی") }
            Button(
                onClick = { if (ones < setup.maxOnes && total < setup.maxTotal) ones++ },
                modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("pv_plus_one")
            ) { Text("+ مکعب یکی") }
            OutlinedButton(onClick = { tens = 0; ones = 0 }, modifier = Modifier.heightIn(min = 50.dp)) { Text("پاک") }
        }
        if (ones >= 10 && tens < setup.maxTens) {
            OutlinedButton(
                onClick = { tens++; ones -= 10 },
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("pv_make_bundle")
            ) { Text("🔗 ۱۰ مکعب یکی را یک بسته ده‌تایی کن") }
        }
        Button(
            onClick = { onResult(InteractionValidator.validatePlaceValueBlocks(tens, ones, target, setup.requireBundle)) },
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
    val answer = q.correctAnswer.value ?: q.payload.targetValue
    val visual = remember(q.questionId, q.payload, q.promptFa) { PayloadInterpreter.multipleChoiceVisual(q.payload, q.promptFa, answer) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (visual != null) QuestionVisualView(visual)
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
