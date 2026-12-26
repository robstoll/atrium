package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.assertions.DefaultExplanatoryAssertionGroupType
import ch.tutteli.atrium.assertions.ExplanatoryAssertionGroupType
import ch.tutteli.atrium.reporting.text.impl.TextExplanatoryAssertionGroupFormatter
import ch.tutteli.atrium.specs.reporting.AbstractSingleAssertionGroupTypeFormatterTest
import kotlin.test.Test

class TextExplanatoryAssertionGroupFormatterSingleAssertionGroupTypeTest :
    AbstractSingleAssertionGroupTypeFormatterTest<ExplanatoryAssertionGroupType>(
        { bulletPoints, assertionFormatterController, _ ->
            TextExplanatoryAssertionGroupFormatter(bulletPoints, assertionFormatterController)
        },
        ExplanatoryAssertionGroupType::class,
        object : ExplanatoryAssertionGroupType {},
        DefaultExplanatoryAssertionGroupType
    ) {
    @Test
    fun trigger_run_gutter() = Unit
}
