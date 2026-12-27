package ch.tutteli.atrium.api.verbs.factory

import ch.tutteli.atrium.api.fluent.en_GB.messageToContain
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.fluent.en_GB.toThrow
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.testfactories.TestFactory
import ch.tutteli.atrium.translations.DescriptionAnyExpectation.TO_EQUAL
import kotlin.test.Test

class DefaultExpectationVerbsTest {

    @TestFactory
    fun expectWithExpectationCreator() = testFactory {
        describe("fun `expect`") {
            it("evaluates the expectations the expectationCreator creates") {
                expect {
                    DefaultExpectationVerbs.expect(1) { toEqual(2) }
                }.toThrow<AssertionError> {
                    messageToContain(TO_EQUAL.getDefault())
                }
            }
        }
    }

    @Test
    fun trigger_run_gutter() = Unit
}
