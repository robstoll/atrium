package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.assertions.DefaultSummaryAssertionGroupType
import ch.tutteli.atrium.assertions.SummaryAssertionGroupType
import ch.tutteli.atrium.reporting.text.impl.TextSameLineAssertionPairFormatter
import ch.tutteli.atrium.reporting.text.impl.TextSummaryAssertionGroupFormatter
import ch.tutteli.atrium.specs.reporting.AbstractSingleAssertionGroupTypeFormatterTest
import kotlin.test.Test

class TextSummaryAssertionGroupFormatterSingleAssertionGroupTypeTest :
    AbstractSingleAssertionGroupTypeFormatterTest<SummaryAssertionGroupType>(
        { bulletPoints, controller, objectFormatter ->
            TextSummaryAssertionGroupFormatter(
                bulletPoints,
                controller,
                TextSameLineAssertionPairFormatter(objectFormatter)
            )
        },
        SummaryAssertionGroupType::class,
        DefaultSummaryAssertionGroupType,
        object : SummaryAssertionGroupType {}
    ) {
    @Test
    fun trigger_run_gutter() = Unit
}
