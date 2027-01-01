package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.assertions.BulletPointIdentifier
import ch.tutteli.atrium.assertions.DefaultListAssertionGroupType
import ch.tutteli.atrium.assertions.ListAssertionGroupType
import ch.tutteli.atrium.reporting.AssertionFormatter
import ch.tutteli.atrium.reporting.AssertionFormatterController
import ch.tutteli.atrium.reporting.ObjectFormatter
import kotlin.reflect.KClass

@Suppress("FunctionName")
abstract class AbstractTextListAssertionGroupFormatterTest(
    testeeFactory: (Map<KClass<out BulletPointIdentifier>, String>, AssertionFormatterController, ObjectFormatter) -> AssertionFormatter
) : AbstractTextListBasedAssertionGroupFormatterTest<ListAssertionGroupType>(
    testeeFactory,
    ListAssertionGroupType::class,
    DefaultListAssertionGroupType,
    object : ListAssertionGroupType {}
)
