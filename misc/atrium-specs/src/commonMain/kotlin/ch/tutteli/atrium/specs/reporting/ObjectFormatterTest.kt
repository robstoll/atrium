package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.api.fluent.en_GB.toBeTheInstance
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.reporting.ObjectFormatter
import ch.tutteli.atrium.reporting.Text
import ch.tutteli.atrium.reporting.translating.StringBasedTranslatable
import kotlin.test.Test

@Suppress("FunctionName")
abstract class ObjectFormatterTest(
    private val testeeFactory: () -> ObjectFormatter
) {

    private val translatedText = "es gilt"

    @Test
    fun null__returns_null() {
        val i: Int? = null
        expect(testeeFactory().format(i)).toEqual("null")
    }

    @Test
    fun a_Text__returns_the_containing_string() {
        expect(testeeFactory().format(Text("hello"))).toEqual("hello")
    }

    @Test
    fun a_Translatable__returns_the_default_translation() {
        expect(testeeFactory().format(DummyTranslation.TRANSLATION_KEY)).toBeTheInstance(DummyTranslation.TRANSLATION_KEY.getDefault())
    }
}

enum class DummyTranslation(override val value: String) : StringBasedTranslatable {
    TRANSLATION_KEY("dummy translation");
}
