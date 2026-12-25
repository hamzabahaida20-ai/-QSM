@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package ma.juris.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import ma.juris.data.SettingsStore
import ma.juris.ui.theme.AccentNames
import ma.juris.ui.theme.AccentPreview

import androidx.compose.material.icons.filled.School

@Composable
fun SettingsScreen(nav: NavHostController) {
    val app = rememberApp()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val s by app.settings.flow.collectAsState(initial = SettingsStore.Settings())
    val laws by app.repo.laws.collectAsState(initial = emptyList())
    val historyTotal by app.repo.quizHistoryTotal.collectAsState(initial = 0)
    var clearDialog by remember { mutableStateOf(false) }
    val versionName = remember {
        try {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHero("الإعدادات", "خصّص التطبيق كما يناسبك", Icons.Filled.Settings, iconSize = 56)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // ───────── المظهر ─────────
            SettingsGroup("المظهر", Icons.Filled.Palette) {
                Text("الوضع", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "حسب النظام", 1 to "فاتح", 2 to "ليلي").forEach { (v, label) ->
                        FilterChip(selected = s.themeMode == v, onClick = { scope.launch { app.settings.setTheme(v) } }, label = { Text(label) })
                    }
                }
                Text("لوحة الألوان", style = MaterialTheme.typography.labelLarge)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AccentNames.forEachIndexed { i, name ->
                        AccentOption(
                            name = name,
                            primary = AccentPreview[i].first,
                            secondary = AccentPreview[i].second,
                            selected = s.accent == i,
                            modifier = Modifier.weight(1f),
                        ) { scope.launch { app.settings.setAccent(i) } }
                    }
                }
            }

            // ───────── القراءة ─────────
            SettingsGroup("القراءة", Icons.Filled.TextFields) {
                ReadingPreview(s.fontScale, s.lineSpacing, remember(s.readerFont) { ReaderFonts.resolve(ctx, s.readerFont) }, s.warmMode, s.warmStrength)
                SliderRow("حجم الخط", "${(s.fontScale * 100).toInt()}%", s.fontScale, 0.8f..1.8f) {
                    scope.launch { app.settings.setFontScale(it) }
                }
                SliderRow("المسافة بين الأسطر", String.format("%.1f", s.lineSpacing), s.lineSpacing, 1.4f..2.4f) {
                    scope.launch { app.settings.setLineSpacing(it) }
                }
                Text("نوع الخط", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ReaderFonts.available(ctx).forEach { f ->
                        FilterChip(
                            selected = s.readerFont == f.key,
                            onClick = { scope.launch { app.settings.setReaderFont(f.key) } },
                            label = { Text(f.label, fontFamily = ReaderFonts.resolve(ctx, f.key)) },
                        )
                    }
                }
                SwitchRow("إبقاء الشاشة مضاءة أثناء القراءة", "لا ينطفئ الهاتف وأنت تقرأ مادة", s.keepScreenOn) {
                    scope.launch { app.settings.setKeepScreenOn(it) }
                }
                Text("القراءة الدافئة (تخفيف الضوء الأزرق)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "إيقاف", 1 to "في الوضع الليلي", 2 to "دائماً").forEach { (v, label) ->
                        FilterChip(selected = s.warmMode == v, onClick = { scope.launch { app.settings.setWarmMode(v) } }, label = { Text(label) })
                    }
                }
                if (s.warmMode != 0) {
                    SliderRow("شدة الدفء", "${(s.warmStrength * 100).toInt()}%", s.warmStrength, 0.1f..1f) {
                        scope.launch { app.settings.setWarmStrength(it) }
                    }
                }
            }

            // ───────── الاختبارات ─────────
            SettingsGroup("الاختبارات", Icons.Filled.School) {
                Text("نظام التنقيط", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "عادي (الخطأ = 0)", 1 to "كندي (الخطأ = −1)").forEach { (v, label) ->
                        FilterChip(selected = s.quizMode == v, onClick = { scope.launch { app.settings.setQuizMode(v) } }, label = { Text(label) })
                    }
                }
                Text("عدد الأسئلة في الاختبار", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(10, 20, 30, 50, 100, 0).forEach { n ->
                        FilterChip(
                            selected = s.quizCount == n,
                            onClick = { scope.launch { app.settings.setQuizCount(n) } },
                            label = { Text(if (n == 0) "مفتوح" else "$n") },
                        )
                    }
                }
                Text(
                    "«مفتوح» اختبار بلا نهاية تتجدد أسئلته باستمرار حتى تضغط «إنهاء». للحصول على عدد آخر استعمل شاشة الاختبارات.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "سجل الأسئلة السابقة: $historyTotal سؤالاً",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { clearDialog = true }, enabled = historyTotal > 0) { Text("مسح السجل") }
                }
            }

            // ───────── حول التطبيق ─────────
            SettingsGroup("حول التطبيق", Icons.Filled.Info) {
                if (versionName.isNotBlank()) Text("الإصدار $versionName", fontWeight = FontWeight.Bold)
                Text(
                    "«الاختبارات القانونية» — اختبارات اختيار من متعدد تُصاغ في كل مرة من نصوص مواد القوانين المضمّنة في التطبيق (${laws.size} قانوناً)، " +
                        "دون بنك أسئلة جاهز، وبلا تكرار لما سبق عرضه. أداة للمراجعة والتدرّب، ولا تغني عن الرجوع إلى النصوص المنشورة في الجريدة الرسمية. " +
                        "يعمل التطبيق دون إنترنت ولا يجمع أي بيانات.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (clearDialog) {
        AlertDialog(
            onDismissRequest = { clearDialog = false },
            title = { Text("مسح سجل الأسئلة؟") },
            text = { Text("بعد المسح قد تظهر لك أسئلة سبق أن رأيتها، ويبدأ ترجيح المواد الأقل ظهوراً من جديد.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { app.repo.quizHistoryClear() }
                    clearDialog = false
                    Toast.makeText(ctx, "تم المسح", Toast.LENGTH_SHORT).show()
                }) { Text("مسح", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { clearDialog = false }) { Text("إلغاء") } },
        )
    }
}

// ───────────────────────── مكوّنات الإعدادات ─────────────────────────

@Composable
private fun SettingsGroup(title: String, icon: ImageVector, content: @Composable () -> Unit) {
    FlatCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconBadge(icon, size = 36)
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            content()
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SliderRow(title: String, valueLabel: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(valueLabel, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun AccentOption(
    name: String,
    primary: androidx.compose.ui.graphics.Color,
    secondary: androidx.compose.ui.graphics.Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    FlatCard(
        modifier = modifier,
        onClick = onClick,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(primary))
                Box(Modifier.size(14.dp).clip(CircleShape).background(secondary))
            }
            Text(
                name,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) cs.primary else cs.onSurfaceVariant,
            )
            if (selected) Icon(Icons.Filled.Check, contentDescription = "محدد", tint = cs.primary, modifier = Modifier.size(16.dp))
            else Spacer(Modifier.size(16.dp))
        }
    }
}

/** معاينة مباشرة لتأثير حجم الخط والمسافة والنوع. النص مجرّد مثال وليس نصاً قانونياً. */
@Composable
private fun ReadingPreview(fontScale: Float, lineSpacing: Float, family: FontFamily, warmMode: Int, warmStrength: Float) {
    val size = 18f * fontScale
    Box(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .warmFilter(warmMode, warmStrength)
            .padding(14.dp),
    ) {
        Text(
            "هكذا سيظهر نص المادة أثناء القراءة؛ اضبط الحجم والمسافة حتى تجد ما يريح عينيك.",
            fontSize = size.sp,
            lineHeight = (size * lineSpacing).sp,
            fontFamily = family,
        )
    }
}

