package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.text.impl.TextSameLineAssertionPairFormatter
import ch.tutteli.atrium.reporting.text.impl.TextSummaryAssertionGroupFormatter
import ch.tutteli.atrium.specs.reporting.AbstractAssertionFormatterTest
import kotlin.test.Test

class TextSummaryAssertionGroupFormatterAssertionFormatterTest :
    AbstractAssertionFormatterTest({ bulletPoints, controller, objectFormatter ->
        TextSummaryAssertionGroupFormatter(
            bulletPoints,
            controller,
            TextSameLineAssertionPairFormatter(objectFormatter)
        )
    }) {
    @Test
    fun trigger_run_gutter() = Unit
}
