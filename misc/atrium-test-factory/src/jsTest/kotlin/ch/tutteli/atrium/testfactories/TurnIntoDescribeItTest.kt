package ch.tutteli.atrium.testfactories

import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.factories.InternalExpectationVerbs
import ch.tutteli.atrium.testfactories.expect.ExpectTestExecutable
import ch.tutteli.atrium.testfactories.expect.createExpectTestExecutableFactory
import ch.tutteli.atrium.testfactories.mocha.turnIntoDescribeIt
import kotlin.test.Test

class TurnIntoDescribeItTest {

    @Test
    fun leaf_display_names_are_cleaned_when_collected_into_a_single_test() {
        installCapturingStubs()
        try {
            val nodes = buildTestNodes<ExpectTestExecutable> {
                describe("level.one") {
                    describe("level.two") {
                        it("leaf.three") { }
                    }
                }
            }
            turnIntoDescribeIt(
                nodes,
                createExpectTestExecutableFactory(InternalExpectationVerbs),
                isFirstDescribe = true
            )
        } finally {
            restoreStubs()
        }
        val itNames = readCapturedItNames()

        expect(itNames.size).toEqual(1)
        expect(itNames[0]).toEqual("level․two - leaf․three")
    }

    private fun installCapturingStubs() {
        js("globalThis.__TurnIntoDescribeItTest_origDescribe = globalThis.describe")
        js("globalThis.__TurnIntoDescribeItTest_origIt = globalThis.it")
        js("globalThis.__TurnIntoDescribeItTest_itNames = []")
        js("globalThis.__TurnIntoDescribeItTest_describeNames = []")
        js("globalThis.describe = function (name, block) { globalThis.__TurnIntoDescribeItTest_describeNames.push(name); block(); }")
        js("globalThis.it = function (name, block) { globalThis.__TurnIntoDescribeItTest_itNames.push(name); }")
    }

    private fun restoreStubs() {
        js("globalThis.describe = globalThis.__TurnIntoDescribeItTest_origDescribe")
        js("globalThis.it = globalThis.__TurnIntoDescribeItTest_origIt")
    }

    private fun readCapturedItNames(): Array<String> =
        js("globalThis.__TurnIntoDescribeItTest_itNames").unsafeCast<Array<String>>()
}
