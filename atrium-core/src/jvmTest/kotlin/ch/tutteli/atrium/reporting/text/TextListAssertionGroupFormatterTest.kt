package ch.tutteli.atrium.reporting.text

import ch.tutteli.atrium.reporting.text.impl.TextListAssertionGroupFormatter
import ch.tutteli.atrium.reporting.text.impl.TextSameLineAssertionPairFormatter
import ch.tutteli.atrium.specs.reporting.AbstractTextListAssertionGroupFormatterTest
import kotlin.test.Test

class TextListAssertionGroupFormatterTest : AbstractTextListAssertionGroupFormatterTest(
    { bulletPoints, assertionFormatterController, objectFormatter ->
        TextListAssertionGroupFormatter(
            bulletPoints,
            assertionFormatterController,
            TextSameLineAssertionPairFormatter(objectFormatter)
        )
    }
) {
    @Test
    fun trigger_run_gutter() = Unit
}
