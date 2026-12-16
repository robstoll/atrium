package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.text.impl.TextExplanatoryAssertionGroupFormatter
import ch.tutteli.atrium.specs.reporting.AbstractTextWarningAssertionGroupFormatterTest
import kotlin.test.Test

class TextWarningAssertionGroupFormatterTest :
    AbstractTextWarningAssertionGroupFormatterTest({ bulletPoints, assertionFormatterController ->
        TextExplanatoryAssertionGroupFormatter(bulletPoints, assertionFormatterController)
    }) {
    @Test
    fun trigger_run_gutter() = Unit
}
