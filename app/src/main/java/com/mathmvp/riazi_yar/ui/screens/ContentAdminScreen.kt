package com.mathmvp.riazi_yar.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.mathmvp.riazi_yar.BuildConfig
import com.mathmvp.riazi_yar.media.ContentSync
import kotlinx.coroutines.launch

/** Owner / content-management panel (behind the parent gate). */
@Composable
fun ContentAdminScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val sync = remember { ContentSync.get(context) }
    val status by sync.status.collectAsState()
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val appVersion = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"

    fun run(label: String, block: suspend () -> String) {
        if (busy) return
        busy = true; message = "$label…"
        scope.launch { message = runCatching { block() }.getOrElse { "خطا: ${it.message}" }; busy = false }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) run("ورود محتوا") {
            sync.importContent(uri).fold({ "ورود محتوا انجام شد: $it فایل" }, { "ورود محتوا رد شد: ${it.message}" })
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("content_admin"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("پنل مالک — مدیریت محتوا", style = MaterialTheme.typography.headlineSmall) }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("نسخه برنامه: $appVersion")
                    Text("نسخه: ${if (status.edition == "online") "آنلاین" else "آفلاین"}")
                    Text("نسخه محتوای نصب‌شده: ${sync.installedVersion() ?: "-"}", Modifier.testTag("content_version"))
                    if (sync.isOnline) Text("نسخه محتوای مخزن: ${status.remoteVersion ?: "بررسی نشده"}")
                    Text("وضعیت: ${status.state}  (${status.filesDone}/${status.filesTotal})")
                    status.lastError?.let { Text("آخرین خطا: $it", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
        if (status.videos.isNotEmpty()) item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("وضعیت دانلود فیلم‌ها", style = MaterialTheme.typography.titleSmall)
                    status.videos.toSortedMap().forEach { (id, st) -> Text("$id: $st") }
                }
            }
        }
        if (sync.isOnline) {
            item {
                Button(onClick = { run("بروزرسانی") { if (sync.checkForUpdates(force = true)) "محتوا بروز شد" else "بروزرسانی کامل نشد؛ محتوای قبلی فعال است" } },
                    enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("btn_force_update")) { Text("اجبار به بروزرسانی محتوا") }
            }
            item {
                OutlinedButton(onClick = { run("دانلود همه فیلم‌ها") { "${sync.downloadAllVideos()} فیلم آماده است" } },
                    enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("دانلود همه فیلم‌ها برای استفاده بدون اینترنت") }
            }
        }
        item {
            OutlinedButton(onClick = { run("بررسی سلامت") { sync.healthCheck().let { "سالم: ${it.ok}، تعمیر/حذف: ${it.repaired.size}، ناسازگار در بسته: ${it.missing.size}" } } },
                enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("btn_health_check")) { Text("بررسی سلامت فایل‌ها") }
        }
        item {
            OutlinedButton(onClick = { run("پاک کردن Cache") { sync.clearCache(); "Cache پاک شد" } },
                enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("btn_clear_cache")) { Text("پاک کردن Cache") }
        }
        item {
            OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/zip", "application/octet-stream")) },
                enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("ورود محتوا (فایل zip)") }
        }
        item {
            OutlinedButton(onClick = {
                val report = sync.exportReport(appVersion)
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Hana Math content report")
                    putExtra(Intent.EXTRA_TEXT, report)
                }
                context.startActivity(Intent.createChooser(send, "ارسال گزارش"))
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("خروجی گزارش") }
        }
        message?.let { item { Text(it, Modifier.testTag("content_admin_message")) } }
        item { TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("بازگشت") } }
    }
}
