package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.assertions.BulletPointIdentifier
import ch.tutteli.atrium.reporting.text.impl.TextSameLineAssertionPairFormatter
import ch.tutteli.atrium.reporting.text.impl.TextSummaryAssertionGroupFormatter
import ch.tutteli.atrium.specs.reporting.ToStringObjectFormatter
import org.spekframework.spek2.Spek
import kotlin.reflect.KClass

// still Spek based, the remaining spec is migrated to kotlin-test in #2345
class TextSummaryAssertionGroupFormatterSpec : Spek({

    include(AtriumsAssertionFormatterSpec)

}) {
    object AtriumsAssertionFormatterSpec : ch.tutteli.atrium.specs.reporting.AssertionFormatterSpec(
        factory(), "[Atrium's AssertionFormatterSpec] "
    )

    companion object {
        private fun factory() =
            { bulletPoints: Map<KClass<out BulletPointIdentifier>, String>, controller: AssertionFormatterController, objectFormatter: ObjectFormatter ->
                TextSummaryAssertionGroupFormatter(
                    bulletPoints,
                    controller,
                    TextSameLineAssertionPairFormatter(objectFormatter)
                )
            }
    }
}
