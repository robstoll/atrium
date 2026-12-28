package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.text.impl.TextFallbackAssertionFormatter
import ch.tutteli.atrium.reporting.text.impl.TextSameLineAssertionPairFormatter
import ch.tutteli.atrium.specs.reporting.AbstractAssertionFormatterTest
import kotlin.test.Test

class TextFallbackAssertionFormatterAssertionFormatterTest :
    AbstractAssertionFormatterTest({ bulletPoints, assertionFormatterController, objectFormatter ->
        TextFallbackAssertionFormatter(
            bulletPoints,
            assertionFormatterController,
            TextSameLineAssertionPairFormatter(objectFormatter),
            objectFormatter
        )
    }) {
    @Test
    fun trigger_run_gutter() = Unit
}
