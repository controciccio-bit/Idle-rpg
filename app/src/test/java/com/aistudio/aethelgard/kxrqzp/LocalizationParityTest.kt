package com.aistudio.aethelgard.kxrqzp

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.ui.i18n.AppLanguage
import com.aistudio.aethelgard.kxrqzp.ui.i18n.LocaleHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalizationParityTest {

    private fun resolveStringsFile(relativePath: String): File {
        val direct = File(relativePath)
        if (direct.exists()) return direct
        val fromRoot = File("app", relativePath)
        if (fromRoot.exists()) return fromRoot
        error("Unable to locate strings resource file at $relativePath")
    }

    private fun parseStringsXml(file: File): Map<String, String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = doc.getElementsByTagName("string")
        val map = linkedMapOf<String, String>()
        for (i in 0 until nodes.length) {
            val el = nodes.item(i)
            val nameAttr = el.attributes?.getNamedItem("name")?.nodeValue ?: continue
            map[nameAttr] = el.textContent ?: ""
        }
        return map
    }

    private fun extractFormatSpecifiers(value: String): List<String> {
        val regex = Regex("%(\\d+\\$)?[-#+ 0,(]*\\d*(\\.\\d+)?[dfs]")
        return regex.findAll(value).map { it.value }.toList()
    }

    @Test
    fun `italian and english strings files have identical keys and format specifiers`() {
        val itStrings = parseStringsXml(resolveStringsFile("src/main/res/values/strings.xml"))
        val enStrings = parseStringsXml(resolveStringsFile("src/main/res/values-en/strings.xml"))

        assertTrue("Expected substantial localized string table", itStrings.size >= 400)
        assertEquals(
            "Missing or extra keys between values/strings.xml and values-en/strings.xml",
            itStrings.keys,
            enStrings.keys
        )

        itStrings.forEach { (key, itVal) ->
            val enVal = enStrings.getValue(key)
            assertFalse("Empty Italian string for $key", itVal.isBlank())
            assertFalse("Empty English string for $key", enVal.isBlank())

            val itSpecs = extractFormatSpecifiers(itVal)
            val enSpecs = extractFormatSpecifiers(enVal)
            assertEquals("Format specifier mismatch for key=$key", itSpecs, enSpecs)
        }
    }

    @Test
    fun `locale helper resolves auto italian and english deterministically`() {
        assertEquals(Locale.ITALIAN, LocaleHelper.resolveLocale(AppLanguage.AUTO, Locale.ITALIAN))
        assertEquals(Locale.ENGLISH, LocaleHelper.resolveLocale(AppLanguage.AUTO, Locale.ENGLISH))
        assertEquals(Locale.ENGLISH, LocaleHelper.resolveLocale(AppLanguage.AUTO, Locale.FRENCH))
        assertEquals(Locale.ITALIAN, LocaleHelper.resolveLocale(AppLanguage.IT, Locale.ENGLISH))
        assertEquals(Locale.ENGLISH, LocaleHelper.resolveLocale(AppLanguage.EN, Locale.ITALIAN))
    }

    @Test
    fun `game settings store persists runtime language choice`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store1 = GameSettingsStore(context)
        store1.setLanguage(AppLanguage.EN)
        assertEquals(AppLanguage.EN, store1.settings.value.language)

        val store2 = GameSettingsStore(context)
        assertEquals(AppLanguage.EN, store2.settings.value.language)

        store2.setLanguage(AppLanguage.IT)
        assertEquals(AppLanguage.IT, GameSettingsStore(context).settings.value.language)

        store2.setLanguage(AppLanguage.AUTO)
        assertEquals(AppLanguage.AUTO, GameSettingsStore(context).settings.value.language)
    }

    @Test
    fun `localized context loads distinct strings for it and en`() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val itCtx = LocaleHelper.localizedContext(base, AppLanguage.IT)
        val enCtx = LocaleHelper.localizedContext(base, AppLanguage.EN)

        assertEquals("Eroi", itCtx.getString(R.string.tab_heroes))
        assertEquals("Heroes", enCtx.getString(R.string.tab_heroes))
        assertEquals("Forgia", itCtx.getString(R.string.tab_forge))
        assertEquals("Forge", enCtx.getString(R.string.tab_forge))
    }
}
