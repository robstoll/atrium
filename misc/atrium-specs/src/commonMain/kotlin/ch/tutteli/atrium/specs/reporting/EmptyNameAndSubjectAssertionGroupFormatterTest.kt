package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.api.fluent.en_GB.notToContain
import ch.tutteli.atrium.api.fluent.en_GB.toContain
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.assertions.AssertionGroup
import ch.tutteli.atrium.assertions.AssertionGroupType
import ch.tutteli.atrium.assertions.builders.assertionBuilder
import ch.tutteli.atrium.reporting.AssertionFormatter
import ch.tutteli.atrium.reporting.AssertionFormatterController
import ch.tutteli.atrium.reporting.AssertionFormatterParameterObject
import ch.tutteli.atrium.reporting.impl.DefaultAssertionFormatterController
import ch.tutteli.atrium.reporting.translating.StringBasedTranslatable
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.reflect.KClass

abstract class EmptyNameAndSubjectAssertionGroupFormatterTest<T : AssertionGroupType>(
    private val testeeFactory: (AssertionFormatterController) -> AssertionFormatter,
    private val assertionGroupClass: KClass<T>,
    private val assertionGroupType: T,
    private val anonymousAssertionGroupType: T
) {

    private val testString = "bla blu"
    private val testSubject = "testSubject"

    @TestFactory
    fun formatGroup() = testFactory {
        describe("fun `${AssertionFormatter::formatGroup.name}`") {
            describe("has ${AssertionGroup::description.name} and ${AssertionGroup::representation.name}") {
                mapOf(
                    "object: ${assertionGroupClass.simpleName}" to anonymousAssertionGroupType,
                    "${assertionGroupType::class.simpleName}" to assertionGroupType
                ).forEach { (typeRepresentation, type) ->
                    describe("formatting an ${AssertionGroup::class.simpleName} of type $typeRepresentation") {
                        it("does not include ${AssertionGroup::description.name} nor ${AssertionGroup::representation.name}") {
                            val sb = StringBuilder()
                            val assertionGroup = assertionBuilder.customType(type)
                                .withDescriptionAndRepresentation(TestDescription.TEST_NAME, testSubject)
                                .withAssertions(emptyList())
                                .build()
                            val parameterObject = AssertionFormatterParameterObject.new(
                                sb,
                                alwaysTrueAssertionFilter
                            )
                            testeeFactory(DefaultAssertionFormatterController()).formatGroup(
                                assertionGroup,
                                parameterObject
                            ) { _, _ -> sb.append(testString) }
                            expect(sb.toString())
                                .notToContain(TestDescription.TEST_NAME.getDefault())
                                .notToContain(testSubject)
                                .toContain(testString)
                        }
                    }
                }
            }
        }
    }

    enum class TestDescription(override val value: String) : StringBasedTranslatable {
        TEST_NAME("testName"),
    }
}
