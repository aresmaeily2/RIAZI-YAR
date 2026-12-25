package com.mathmvp.riazi_yar.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mathmvp.riazi_yar.R

enum class HanaPose(
    val fileKey: String,
    val titleFa: String,
    @DrawableRes val drawableRes: Int
) {
    HAPPY_WELCOME("hana_happy_welcome", "خوشامدگویی هانا", R.drawable.hana_happy_welcome),
    THINKING("hana_thinking", "فکر کردن هانا", R.drawable.hana_thinking),
    SURPRISED("hana_surprised", "تعجب و کشف هانا", R.drawable.hana_surprised),
    EXPLAINING("hana_explaining", "توضیح دادن هانا", R.drawable.hana_explaining),
    COUNTING("hana_counting", "شمارش با هانا", R.drawable.hana_counting),
    SOLVING("hana_solving", "حل مسئله با هانا", R.drawable.hana_solving),
    MANIPULATIVES("hana_manipulatives", "کار با ابزارهای ریاضی هانا", R.drawable.hana_manipulatives),
    CELEBRATING("hana_celebrating", "جشن موفقیت هانا", R.drawable.hana_celebrating),
    GUIDING_ERROR("hana_guiding_error", "راهنمایی مهربانانه هانا", R.drawable.hana_guiding_error),
    TRY_AGAIN("hana_try_again", "تشویق به تلاش دوباره هانا", R.drawable.hana_try_again);

    companion object {
        fun fromKey(key: String?): HanaPose =
            entries.find { it.fileKey == key } ?: HAPPY_WELCOME
    }
}

@Composable
fun HanaMascotCard(
    pose: HanaPose,
    headlineFa: String,
    messageFa: String,
    onSpeakClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("hana_mascot_${pose.fileKey}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFFFF4F7), Color(0xFFF0F7FF))
                    )
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = pose.drawableRes),
                contentDescription = pose.titleFa,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(2.dp, Color(0xFFF48FB1), RoundedCornerShape(18.dp))
                    .semantics { contentDescription = pose.titleFa }
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = headlineFa,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF880E4F)
                )
                Text(
                    text = messageFa,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF263238)
                )
                if (onSpeakClick != null) {
                    TextButton(
                        onClick = onSpeakClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("hana_speak_btn")
                    ) {
                        Text("🔊 بشنو", color = Color(0xFF1565C0), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
