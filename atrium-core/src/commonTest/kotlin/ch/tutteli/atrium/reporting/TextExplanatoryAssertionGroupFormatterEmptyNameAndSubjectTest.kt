package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.assertions.DefaultExplanatoryAssertionGroupType
import ch.tutteli.atrium.assertions.ExplanatoryAssertionGroupType
import ch.tutteli.atrium.reporting.text.impl.TextExplanatoryAssertionGroupFormatter
import ch.tutteli.atrium.specs.reporting.EmptyNameAndSubjectAssertionGroupFormatterTest
import kotlin.test.Test

class TextExplanatoryAssertionGroupFormatterEmptyNameAndSubjectTest :
    EmptyNameAndSubjectAssertionGroupFormatterTest<ExplanatoryAssertionGroupType>(
        { assertionFormatterController ->
            TextExplanatoryAssertionGroupFormatter(
                mapOf(ExplanatoryAssertionGroupType::class to "*"),
                assertionFormatterController
            )
        },
        ExplanatoryAssertionGroupType::class,
        DefaultExplanatoryAssertionGroupType,
        object : ExplanatoryAssertionGroupType {}
    ) {
    @Test
    fun trigger_run_gutter() = Unit
}
