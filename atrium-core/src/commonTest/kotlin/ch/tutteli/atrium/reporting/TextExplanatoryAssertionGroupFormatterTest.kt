package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.text.impl.TextExplanatoryAssertionGroupFormatter
import ch.tutteli.atrium.specs.reporting.AbstractTextExplanatoryAssertionGroupFormatterTest
import kotlin.test.Test

class TextExplanatoryAssertionGroupFormatterTest :
    AbstractTextExplanatoryAssertionGroupFormatterTest({ bulletPoints, assertionFormatterController ->
        TextExplanatoryAssertionGroupFormatter(bulletPoints, assertionFormatterController)
    }) {
    @Test
    fun trigger_run_gutter() = Unit
}
