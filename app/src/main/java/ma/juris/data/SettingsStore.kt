package ma.juris.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDs by preferencesDataStore(name = "settings")

class SettingsStore(private val ctx: Context) {

    data class Settings(
        // ---- المظهر ----
        /** 0 = حسب النظام، 1 = فاتح، 2 = ليلي */
        val themeMode: Int = 0,
        /** لوحة الألوان: 0 = نيلي مراكشي، 1 = زمردي، 2 = عنابي */
        val accent: Int = 3,
        // ---- القراءة ----
        val fontScale: Float = 1f,
        val lineSpacing: Float = 1.8f,
        /** نوع خط القراءة: "default" أو "serif" أو اسم ملف خط من assets/fonts */
        val readerFont: String = "default",
        /** القراءة الدافئة (تخفيف الأزرق): 0 = إيقاف، 1 = في الوضع الليلي فقط، 2 = دائماً */
        val warmMode: Int = 0,
        val warmStrength: Float = 0.5f,
        val keepScreenOn: Boolean = false,
        // ---- النصوص ----
        /** الحزم المضمّنة التي استُوردت: اسم الملف|البصمة|معرّف القانون */
        val bundled: Set<String> = emptySet(),
        /** مفتاح نسخة الاستيراد (رقم البناء + إصدار المعالجة): إن تغيّر أُعيد فحص الحزم كلها */
        val bundledKey: String = "",
        // ---- الاختبارات ----
        /** عدد أسئلة الاختبار */
        val quizCount: Int = 20,
        /** نظام التنقيط: 0 = عادي (خطأ أو ترك = 0)، 1 = كندي (خطأ = -1) */
        val quizMode: Int = 0,
    )

    private object K {
        val theme = intPreferencesKey("theme")
        val accent = intPreferencesKey("accent")
        val font = floatPreferencesKey("font_scale")
        val line = floatPreferencesKey("line_spacing")
        val serif = booleanPreferencesKey("serif_reader")
        val readerFont = stringPreferencesKey("reader_font")
        val warmMode = intPreferencesKey("warm_mode")
        val warmStrength = floatPreferencesKey("warm_strength")
        val quizCount = intPreferencesKey("quiz_count")
        val quizMode = intPreferencesKey("quiz_mode")
        val keepOn = booleanPreferencesKey("keep_screen_on")
        val bundled = stringSetPreferencesKey("bundled_packs")
        val bundledKey = stringPreferencesKey("bundled_key")
    }

    val flow: Flow<Settings> = ctx.settingsDs.data.map { p ->
        Settings(
            themeMode = p[K.theme] ?: 0,
            accent = p[K.accent] ?: 3,
            fontScale = p[K.font] ?: 1f,
            lineSpacing = p[K.line] ?: 1.8f,
            // ترحيل الإعداد القديم (Serif) إلى الاختيار الجديد
            readerFont = p[K.readerFont] ?: if (p[K.serif] == true) "serif" else "default",
            warmMode = p[K.warmMode] ?: 0,
            warmStrength = p[K.warmStrength] ?: 0.5f,
            quizCount = p[K.quizCount] ?: 20,
            quizMode = p[K.quizMode] ?: 0,
            keepScreenOn = p[K.keepOn] ?: false,
            bundled = p[K.bundled] ?: emptySet(),
            bundledKey = p[K.bundledKey] ?: "",
        )
    }

    suspend fun current(): Settings = flow.first()

    suspend fun setTheme(v: Int) { ctx.settingsDs.edit { it[K.theme] = v } }
    suspend fun setAccent(v: Int) { ctx.settingsDs.edit { it[K.accent] = v.coerceIn(0, 3) } }
    suspend fun setFontScale(v: Float) { ctx.settingsDs.edit { it[K.font] = v.coerceIn(0.8f, 1.8f) } }
    suspend fun setLineSpacing(v: Float) { ctx.settingsDs.edit { it[K.line] = v.coerceIn(1.4f, 2.4f) } }
    suspend fun setWarmMode(v: Int) { ctx.settingsDs.edit { it[K.warmMode] = v.coerceIn(0, 2) } }
    suspend fun setWarmStrength(v: Float) { ctx.settingsDs.edit { it[K.warmStrength] = v.coerceIn(0.1f, 1f) } }
    suspend fun setQuizCount(v: Int) { ctx.settingsDs.edit { it[K.quizCount] = v.coerceIn(0, 500) } }
    suspend fun setQuizMode(v: Int) { ctx.settingsDs.edit { it[K.quizMode] = v.coerceIn(0, 1) } }
    suspend fun setReaderFont(v: String) { ctx.settingsDs.edit { it[K.readerFont] = v } }
    suspend fun setKeepScreenOn(v: Boolean) { ctx.settingsDs.edit { it[K.keepOn] = v } }
    suspend fun setBundled(v: Set<String>, key: String) { ctx.settingsDs.edit { it[K.bundled] = v; it[K.bundledKey] = key } }
}
