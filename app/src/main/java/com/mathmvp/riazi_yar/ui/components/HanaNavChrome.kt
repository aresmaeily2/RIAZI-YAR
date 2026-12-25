package com.mathmvp.riazi_yar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathmvp.riazi_yar.core.PersianUtils.toFa
import com.mathmvp.riazi_yar.ui.navigation.LessonPart

val HanaPink = Color(0xFFE91E63)
val HanaPinkSoft = Color(0xFFFCE4EC)
val HanaInk = Color(0xFF263238)
val HanaNavBlue = Color(0xFF1565C0)

/**
 * Top bar on every screen except Home's own header: big Back (→ in RTL) and Home buttons around the title.
 * Icons are auto-mirrored, so «back» points right in Persian (RTL) layouts.
 */
@Composable
fun HanaTopBar(
    title: String,
    showBack: Boolean,
    showHome: Boolean,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    Surface(color = Color.White, shadowElevation = 3.dp, modifier = Modifier.fillMaxWidth().testTag("hana_top_bar")) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 6.dp, vertical = 4.dp).heightIn(min = 60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                FilledTonalButton(
                    onClick = onBack,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.heightIn(min = 52.dp).testTag("nav_back")
                        .semantics { contentDescription = "بازگشت" }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("بازگشت", fontWeight = FontWeight.Bold)
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = HanaInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).padding(horizontal = 6.dp).testTag("nav_title")
            )
            if (showHome) {
                FilledTonalIconButton(
                    onClick = onHome,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = HanaPinkSoft, contentColor = HanaPink),
                    modifier = Modifier.size(52.dp).testTag("nav_home").semantics { contentDescription = "خانه" }
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(30.dp))
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}

/** Row of big chips so the child can jump to ANY part of the lesson. */
@Composable
fun LessonPartChips(current: LessonPart, onSelect: (LessonPart) -> Unit) {
    val scroll = rememberScrollState()
    LaunchedEffect(current) {
        // Keep the selected chip in view (≈ 110 dp per chip).
        scroll.animateScrollTo((current.ordinal * 260).coerceAtMost(scroll.maxValue))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF3F6FF))
            .horizontalScroll(scroll)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("lesson_part_chips"),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LessonPart.entries.forEach { p ->
            val sel = p == current
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (sel) HanaNavBlue else Color.White)
                    .border(2.dp, if (sel) HanaNavBlue else Color(0xFFBBDEFB), RoundedCornerShape(16.dp))
                    .clickable(onClick = { onSelect(p) })
                    .semantics { role = Role.Tab; selected = sel; contentDescription = "بخش ${p.labelFa}" }
                    .widthIn(min = 64.dp)
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("part_chip_${p.name}")
            ) {
                Text(p.emoji, fontSize = 20.sp)
                Text(p.labelFa, color = if (sel) Color.White else HanaInk, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

/**
 * (Emoji are never mirrored, so in RTL «درس قبل» uses ⏭ (points right) and «درس بعد» uses ⏮ (points left),
 * matching the auto-mirrored part arrows.)
 * Bottom bar inside a lesson: previous/next PART (big) and previous/next LESSON (smaller), RTL-correct:
 * «previous» sits on the right and points right, «next» on the left and points left.
 */
@Composable
fun LessonBottomBar(
    hasPrevPart: Boolean,
    hasNextPart: Boolean,
    hasPrevLesson: Boolean,
    hasNextLesson: Boolean,
    nextPartLabel: String,
    onPrevPart: () -> Unit,
    onNextPart: () -> Unit,
    onPrevLesson: () -> Unit,
    onNextLesson: () -> Unit
) {
    Surface(color = Color.White, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth().testTag("lesson_bottom_bar")) {
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onPrevLesson,
                enabled = hasPrevLesson,
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.weight(0.8f).heightIn(min = 56.dp).testTag("nav_prev_lesson")
                    .semantics { contentDescription = "درس قبلی" }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⏭", fontSize = 16.sp)
                    Text("درس قبل", fontSize = 12.sp, maxLines = 1)
                }
            }
            FilledTonalButton(
                onClick = onPrevPart,
                enabled = hasPrevPart,
                contentPadding = PaddingValues(horizontal = 6.dp),
                modifier = Modifier.weight(1f).heightIn(min = 56.dp).testTag("nav_prev_part")
                    .semantics { contentDescription = "بخش قبلی" }
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Text("قبلی", fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Button(
                onClick = onNextPart,
                enabled = hasNextPart,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                contentPadding = PaddingValues(horizontal = 6.dp),
                modifier = Modifier.weight(1.3f).heightIn(min = 56.dp).testTag("nav_next_part")
                    .semantics { contentDescription = "بخش بعدی: $nextPartLabel" }
            ) {
                Text(if (hasNextPart) "بعدی" else "پایان", fontWeight = FontWeight.Bold, maxLines = 1)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
            OutlinedButton(
                onClick = onNextLesson,
                enabled = hasNextLesson,
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.weight(0.8f).heightIn(min = 56.dp).testTag("nav_next_lesson")
                    .semantics { contentDescription = "درس بعدی" }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⏮", fontSize = 16.sp)
                    Text("درس بعد", fontSize = 12.sp, maxLines = 1)
                }
            }
        }
    }
}

/**
 * Step pager inside one part (example 2 of 3, question 5 of 30 …): previous / numbered steps / next.
 * The child can tap any number to jump straight to that step.
 */
@Composable
fun StepNavigator(
    current: Int,
    total: Int,
    label: String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    nextEnabled: Boolean = current < total - 1
) {
    if (total <= 0) return
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDE7)),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth().testTag("step_navigator")
    ) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilledTonalIconButton(
                    onClick = { onSelect(current - 1) },
                    enabled = current > 0,
                    modifier = Modifier.size(52.dp).testTag("step_prev").semantics { contentDescription = "گام قبلی" }
                ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(32.dp)) }
                Text(
                    "$label ${(current + 1).toFa()} از ${total.toFa()}",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).testTag("step_label")
                )
                FilledTonalIconButton(
                    onClick = { onSelect(current + 1) },
                    enabled = nextEnabled,
                    modifier = Modifier.size(52.dp).testTag("step_next").semantics { contentDescription = "گام بعدی" }
                ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(32.dp)) }
            }
            if (total in 2..40) {
                val scroll = rememberScrollState()
                LaunchedEffect(current) { scroll.animateScrollTo((current * 140).coerceAtMost(scroll.maxValue)) }
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(scroll),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(total) { i ->
                        val sel = i == current
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (sel) HanaPink else Color.White)
                                .border(2.dp, if (sel) HanaPink else Color(0xFFF8BBD0), CircleShape)
                                .clickable { onSelect(i) }
                                .semantics { contentDescription = "گام ${(i + 1).toFa()}"; selected = sel }
                                .testTag("step_dot_$i")
                        ) {
                            Text((i + 1).toFa(), color = if (sel) Color.White else HanaInk, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/** Big colourful home tile (emoji + short label) for children who can't read much yet. */
@Composable
fun BigTile(
    emoji: String,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sub: String? = null
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = color),
        modifier = modifier.heightIn(min = 112.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(emoji, fontSize = 38.sp)
            Text(label, style = MaterialTheme.typography.titleMedium, color = Color.White, textAlign = TextAlign.Center)
            if (sub != null) Text(sub, fontSize = 13.sp, color = Color.White.copy(alpha = 0.92f), textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}
