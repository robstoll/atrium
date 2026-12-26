package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.assertions.BulletPointIdentifier
import ch.tutteli.atrium.reporting.text.impl.TextExplanatoryAssertionGroupFormatter
import org.spekframework.spek2.Spek
import kotlin.reflect.KClass

// keeps the suites which are not migrated yet (see #2314 for the migrated TextExplanatory based suites,
// they now live in TextExplanatoryAssertionGroupFormatterTest and its sibling test classes)
class TextExplanatoryAssertionGroupFormatterSpec : Spek({

    include(AtriumsAssertionFormatterSpec)

}) {
    object AtriumsAssertionFormatterSpec : ch.tutteli.atrium.specs.reporting.AssertionFormatterSpec(
        factoryWithObjectFormatter(), "[Atrium's AssertionFormatterSpec] "
    )

    companion object {
        private fun factory() =
            { bulletPoints: Map<KClass<out BulletPointIdentifier>, String>, assertionFormatterController: AssertionFormatterController ->
                TextExplanatoryAssertionGroupFormatter(
                    bulletPoints,
                    assertionFormatterController
                )
            }

        private fun factoryWithObjectFormatter() =
            { bulletPoints: Map<KClass<out BulletPointIdentifier>, String>, assertionFormatterController: AssertionFormatterController, _: ObjectFormatter ->
                factory()(bulletPoints, assertionFormatterController)
            }
    }
}
