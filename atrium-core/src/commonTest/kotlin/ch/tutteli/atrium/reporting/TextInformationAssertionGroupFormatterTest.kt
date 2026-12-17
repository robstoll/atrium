package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.text.impl.TextExplanatoryAssertionGroupFormatter
import ch.tutteli.atrium.specs.reporting.AbstractTextInformationAssertionGroupFormatterTest
import kotlin.test.Test

class TextInformationAssertionGroupFormatterTest :
    AbstractTextInformationAssertionGroupFormatterTest({ bulletPoints, assertionFormatterController ->
        TextExplanatoryAssertionGroupFormatter(bulletPoints, assertionFormatterController)
    },
    withIndent = false) {
    @Test
    fun trigger_run_gutter() = Unit
}
