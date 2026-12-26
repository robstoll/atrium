package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.assertions.BulletPointIdentifier
import ch.tutteli.atrium.reporting.text.impl.TextSameLineAssertionPairFormatter
import ch.tutteli.atrium.reporting.text.impl.TextSummaryAssertionGroupFormatter
import ch.tutteli.atrium.specs.reporting.AbstractTextSummaryAssertionGroupFormatterTest
import ch.tutteli.atrium.specs.reporting.ToStringObjectFormatter
import kotlin.reflect.KClass
import kotlin.test.Test

class TextSummaryAssertionGroupFormatterTest :
    AbstractTextSummaryAssertionGroupFormatterTest(
        { bulletPoints: Map<KClass<out BulletPointIdentifier>, String>, controller: AssertionFormatterController ->
            TextSummaryAssertionGroupFormatter(
                bulletPoints,
                controller,
                TextSameLineAssertionPairFormatter(
                    ToStringObjectFormatter
                )
            )
        }
    ) {
    @Test
    fun trigger_run_gutter() = Unit
}
