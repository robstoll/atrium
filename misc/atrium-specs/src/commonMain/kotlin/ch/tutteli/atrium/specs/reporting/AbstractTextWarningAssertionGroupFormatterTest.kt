package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.assertions.BulletPointIdentifier
import ch.tutteli.atrium.assertions.WarningAssertionGroupType
import ch.tutteli.atrium.assertions.builders.assertionBuilder
import ch.tutteli.atrium.reporting.AssertionFormatter
import ch.tutteli.atrium.reporting.AssertionFormatterController
import kotlin.reflect.KClass

@Suppress("FunctionName")
abstract class AbstractTextWarningAssertionGroupFormatterTest(
    testeeFactory: (Map<KClass<out BulletPointIdentifier>, String>, AssertionFormatterController) -> AssertionFormatter
) : TextExplanatoryBasedAssertionGroupFormatterTest<WarningAssertionGroupType>(
    testeeFactory,
    WarningAssertionGroupType::class,
    WarningAssertionGroupType,
    { assertionBuilder.explanatoryGroup.withWarningType.withAssertions(it).build() }
)
