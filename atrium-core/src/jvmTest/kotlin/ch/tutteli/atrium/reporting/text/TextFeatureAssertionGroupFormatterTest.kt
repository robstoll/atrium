package ch.tutteli.atrium.reporting.text

import ch.tutteli.atrium.assertions.BulletPointIdentifier
import ch.tutteli.atrium.reporting.AssertionFormatterController
import ch.tutteli.atrium.reporting.ObjectFormatter
import ch.tutteli.atrium.reporting.text.impl.TextFeatureAssertionGroupFormatter
import ch.tutteli.atrium.reporting.text.impl.TextSameLineAssertionPairFormatter
import ch.tutteli.atrium.specs.reporting.AbstractTextFeatureAssertionGroupFormatterTest
import kotlin.reflect.KClass
import kotlin.test.Test

class TextFeatureAssertionGroupFormatterTest : AbstractTextFeatureAssertionGroupFormatterTest(factory()) {

    @Test
    fun trigger_run_gutter() = Unit

    companion object {
        internal fun factory() =
            { bulletPoints: Map<KClass<out BulletPointIdentifier>, String>, controller: AssertionFormatterController, objectFormatter: ObjectFormatter ->
                TextFeatureAssertionGroupFormatter(
                    bulletPoints,
                    controller,
                    TextSameLineAssertionPairFormatter(objectFormatter)
                )
            }
    }
}
