package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.impl.OnlyFailureReporter

class OnlyFailureReporterTest : ch.tutteli.atrium.specs.reporting.AbstractOnlyFailureReporterTest(
    ::OnlyFailureReporter
)
