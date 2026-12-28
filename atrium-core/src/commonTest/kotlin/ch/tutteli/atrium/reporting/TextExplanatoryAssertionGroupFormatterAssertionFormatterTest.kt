package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.text.impl.TextExplanatoryAssertionGroupFormatter
import ch.tutteli.atrium.specs.reporting.AbstractAssertionFormatterTest
import kotlin.test.Test

class TextExplanatoryAssertionGroupFormatterAssertionFormatterTest :
    AbstractAssertionFormatterTest({ bulletPoints, assertionFormatterController, _ ->
        TextExplanatoryAssertionGroupFormatter(bulletPoints, assertionFormatterController)
    }) {
    @Test
    fun trigger_run_gutter() = Unit
}
