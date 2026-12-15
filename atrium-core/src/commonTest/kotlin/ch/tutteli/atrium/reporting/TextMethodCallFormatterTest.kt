package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.reporting.text.impl.DefaultTextMethodCallFormatter

object TextMethodCallFormatterTest : ch.tutteli.atrium.specs.reporting.AbstractTextMethodCallFormatterTest(
    { DefaultTextMethodCallFormatter }
)
