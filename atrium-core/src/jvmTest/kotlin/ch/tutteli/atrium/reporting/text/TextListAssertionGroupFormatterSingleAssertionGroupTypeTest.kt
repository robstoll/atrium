package ch.tutteli.atrium.reporting.text

import ch.tutteli.atrium.assertions.DefaultListAssertionGroupType
import ch.tutteli.atrium.assertions.ListAssertionGroupType
import ch.tutteli.atrium.reporting.text.impl.TextListAssertionGroupFormatter
import ch.tutteli.atrium.reporting.text.impl.TextSameLineAssertionPairFormatter
import ch.tutteli.atrium.specs.reporting.AbstractSingleAssertionGroupTypeFormatterTest
import kotlin.test.Test

class TextListAssertionGroupFormatterSingleAssertionGroupTypeTest :
    AbstractSingleAssertionGroupTypeFormatterTest<ListAssertionGroupType>(
        { bulletPoints, assertionFormatterController, objectFormatter ->
            TextListAssertionGroupFormatter(
                bulletPoints,
                assertionFormatterController,
                TextSameLineAssertionPairFormatter(objectFormatter)
            )
        },
        ListAssertionGroupType::class,
        object : ListAssertionGroupType {},
        DefaultListAssertionGroupType
    ) {
    @Test
    fun trigger_run_gutter() = Unit
}
