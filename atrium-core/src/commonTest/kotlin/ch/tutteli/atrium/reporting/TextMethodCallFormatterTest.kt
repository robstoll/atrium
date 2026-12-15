package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.text.impl.DefaultTextMethodCallFormatter
import ch.tutteli.atrium.specs.reporting.AbstractTextMethodCallFormatterTest
import kotlin.test.Test

class TextMethodCallFormatterTest :
    AbstractTextMethodCallFormatterTest({ DefaultTextMethodCallFormatter }) {
    @Test
    fun trigger_run_gutter() = Unit
}
