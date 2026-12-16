package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.api.fluent.en_GB.toBeTheInstance
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.reporting.ObjectFormatter
import ch.tutteli.atrium.reporting.Text
import ch.tutteli.atrium.reporting.translating.StringBasedTranslatable
import ch.tutteli.atrium.reporting.translating.Translatable
import ch.tutteli.atrium.reporting.translating.Translator
import kotlin.test.Test

@Suppress("FunctionName")
abstract class ObjectFormatterTest(
    private val testeeFactory: (Translator) -> ObjectFormatter
) {

    private val translatedText = "es gilt"

    // hand-written fake instead of mockk so that the tests also run on js
    // (mockk is stubbed via js-stubs as mockk itself does not support js)
    private val translator = object : Translator {
        override fun translate(translatable: Translatable): String = translatedText
    }
    private val testee = testeeFactory(translator)

    @Test
    fun null__returns_null() {
        val i: Int? = null
        expect(testee.format(i)).toEqual("null")
    }

    @Test
    fun a_Text__returns_the_containing_string() {
        expect(testee.format(Text("hello"))).toEqual("hello")
    }

    @Test
    fun a_Translatable__returns_the_translated_string() {
        expect(testee.format(DummyTranslation.TRANSLATION_KEY)).toBeTheInstance(translatedText)
    }
}

enum class DummyTranslation(override val value: String) : StringBasedTranslatable {
    TRANSLATION_KEY("dummy translation");
}
