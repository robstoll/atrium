package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.api.fluent.en_GB.feature
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.assertions.BasicDescriptiveAssertion
import ch.tutteli.atrium.core.falseProvider
import ch.tutteli.atrium.reporting.erroradjusters.NoOpAtriumErrorAdjuster
import ch.tutteli.atrium.reporting.translating.Untranslatable
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.test.Test

class AtriumErrorTest {

    @TestFactory
    fun creatingAnAtriumError() = testFactory {
        describe("creating an AtriumError") {
            it("has `null` as cause - regression for #303") {
                val e = AtriumError.create(
                    "hello world",
                    BasicDescriptiveAssertion(Untranslatable("no really the reason"), 1, falseProvider),
                    NoOpAtriumErrorAdjuster
                )
                expect(e).feature(Throwable::cause).toEqual(null)
            }
        }
    }

    @Test
    fun trigger_run_gutter() = Unit
}
