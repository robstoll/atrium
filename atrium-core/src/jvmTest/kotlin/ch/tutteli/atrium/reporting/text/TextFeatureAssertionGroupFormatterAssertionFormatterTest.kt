package ch.tutteli.atrium.reporting.text

import ch.tutteli.atrium.reporting.text.impl.TextFeatureAssertionGroupFormatter
import ch.tutteli.atrium.reporting.text.impl.TextSameLineAssertionPairFormatter
import ch.tutteli.atrium.specs.reporting.AbstractAssertionFormatterTest
import kotlin.test.Test

class TextFeatureAssertionGroupFormatterAssertionFormatterTest :
    AbstractAssertionFormatterTest({ bulletPoints, controller, objectFormatter ->
        TextFeatureAssertionGroupFormatter(
            bulletPoints,
            controller,
            TextSameLineAssertionPairFormatter(objectFormatter)
        )
    }) {
    @Test
    fun trigger_run_gutter() = Unit
}
