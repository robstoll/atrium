package ch.tutteli.atrium.creating

import ch.tutteli.atrium.api.verbs.internal.factories.InternalExpectationVerbs
import ch.tutteli.atrium.specs.verbs.AbstractExpectationVerbsContractTest
import kotlin.test.Test

class InternalExpectationVerbsTest : AbstractExpectationVerbsContractTest(InternalExpectationVerbs) {

    @Test
    fun trigger_run_gutter() = Unit
}
