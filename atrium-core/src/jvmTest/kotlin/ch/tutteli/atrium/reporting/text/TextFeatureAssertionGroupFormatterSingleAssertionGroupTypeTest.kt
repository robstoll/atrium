package ch.tutteli.atrium.reporting.text

import ch.tutteli.atrium.assertions.DefaultFeatureAssertionGroupType
import ch.tutteli.atrium.assertions.FeatureAssertionGroupType
import ch.tutteli.atrium.specs.reporting.AbstractSingleAssertionGroupTypeFormatterTest
import kotlin.test.Test

class TextFeatureAssertionGroupFormatterSingleAssertionGroupTypeTest :
    AbstractSingleAssertionGroupTypeFormatterTest<FeatureAssertionGroupType>(
        TextFeatureAssertionGroupFormatterTest.factory(),
        FeatureAssertionGroupType::class,
        object : FeatureAssertionGroupType {},
        DefaultFeatureAssertionGroupType
    ) {
    @Test
    fun trigger_run_gutter() = Unit
}
