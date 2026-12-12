package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.impl.DefaultAssertionFormatterController
import ch.tutteli.atrium.specs.reporting.AbstractAssertionFormatterControllerTest
import kotlin.test.Test

class AssertionFormatterControllerTest : AbstractAssertionFormatterControllerTest(
    ::DefaultAssertionFormatterController
) {
    @Test
    fun trigger_run_gutter() = Unit
}
