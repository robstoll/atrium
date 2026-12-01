package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.impl.OnlyFailureReporter
import ch.tutteli.atrium.specs.reporting.AbstractOnlyFailureReporterTest
import kotlin.test.Test

class OnlyFailureReporterTest : AbstractOnlyFailureReporterTest(
    ::OnlyFailureReporter
) {
    @Test
    fun trigger_run_gutter() = Unit
}
