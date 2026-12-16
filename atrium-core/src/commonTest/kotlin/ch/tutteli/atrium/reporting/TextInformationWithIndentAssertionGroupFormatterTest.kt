package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.text.impl.TextExplanatoryAssertionGroupFormatter
import ch.tutteli.atrium.specs.reporting.AbstractTextInformationAssertionGroupFormatterTest
import kotlin.test.Test

class TextInformationWithIndentAssertionGroupFormatterTest :
    AbstractTextInformationAssertionGroupFormatterTest({ bulletPoints, assertionFormatterController ->
        TextExplanatoryAssertionGroupFormatter(bulletPoints, assertionFormatterController)
    },
    withIndent = true) {
    @Test
    fun trigger_run_gutter() = Unit
}
