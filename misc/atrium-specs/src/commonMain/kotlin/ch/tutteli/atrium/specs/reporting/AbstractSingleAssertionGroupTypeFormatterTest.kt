package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.api.fluent.en_GB.*
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.assertions.Assertion
import ch.tutteli.atrium.assertions.AssertionGroup
import ch.tutteli.atrium.assertions.AssertionGroupType
import ch.tutteli.atrium.assertions.BulletPointIdentifier
import ch.tutteli.atrium.assertions.builders.assertionBuilder
import ch.tutteli.atrium.core.polyfills.fullName
import ch.tutteli.atrium.reporting.AssertionFormatter
import ch.tutteli.atrium.reporting.AssertionFormatterController
import ch.tutteli.atrium.reporting.AssertionFormatterParameterObject
import ch.tutteli.atrium.reporting.ObjectFormatter
import ch.tutteli.atrium.reporting.impl.DefaultAssertionFormatterController
import ch.tutteli.atrium.reporting.translating.Untranslatable
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.reflect.KClass

@Suppress("FunctionName")
abstract class AbstractSingleAssertionGroupTypeFormatterTest<out T : AssertionGroupType>(
    testeeFactory: (Map<KClass<out BulletPointIdentifier>, String>, AssertionFormatterController, ObjectFormatter) -> AssertionFormatter,
    private val supportedAssertionGroupTypeClass: KClass<T>,
    private val supportedAssertionGroupType: T,
    supportedAnonymousAssertionGroupType: T
) {

    private val testee = testeeFactory(
        mapOf(),
        DefaultAssertionFormatterController(),
        ToStringObjectFormatter,
    )

    private val unsupportedAssertion = object : Assertion {
        override fun holds() = false
    }
    private val unsupportedAssertionGroup = assertionBuilder.customType(object : AssertionGroupType {})
        .withDescriptionAndRepresentation(Untranslatable.EMPTY, 1)
        .withAssertions(emptyList())
        .build()
    private val supportedAssertionGroupWithAnonymousType =
        assertionBuilder.customType(supportedAnonymousAssertionGroupType)
            .withDescriptionAndRepresentation(Untranslatable.EMPTY, 1)
            .withAssertions(emptyList())
            .build()
    private val supportedAnonymousAssertionGroupWithAnonymousType = object : AssertionGroup {
        override val description = Untranslatable("test")
        override val type = supportedAnonymousAssertionGroupType
        override val representation = 1
        override val assertions: List<Assertion> = emptyList()
    }
    private val supportedAssertionGroup = assertionBuilder.customType(supportedAssertionGroupType)
        .withDescriptionAndRepresentation(Untranslatable.EMPTY, 1)
        .withAssertions(emptyList())
        .build()
    private val supportedAnonymousAssertionGroup = object : AssertionGroup {
        override val description = Untranslatable("test")
        override val type = supportedAssertionGroupType
        override val representation = 1
        override val assertions: List<Assertion> = emptyList()
    }

    private val doNotFormatChildren: (AssertionFormatterParameterObject, (Assertion) -> Unit) -> Unit = { _, _ -> }

    private fun newParameterObject(sb: StringBuilder) =
        AssertionFormatterParameterObject.new(sb, alwaysTrueAssertionFilter)

    @TestFactory
    fun canFormat() = testFactory {
        describe("fun `${AssertionFormatter::canFormat.name}`") {
            it("returns true for an anonymous ${AssertionGroup::class.simpleName} with type object: ${supportedAssertionGroupTypeClass.simpleName}") {
                val result = testee.canFormat(supportedAnonymousAssertionGroupWithAnonymousType)
                expect(result).toEqual(true)
            }
            it("returns true for an ${AssertionGroup::class.simpleName} with type object: ${supportedAssertionGroupTypeClass.simpleName}") {
                val result = testee.canFormat(supportedAssertionGroupWithAnonymousType)
                expect(result).toEqual(true)
            }
            it("returns true for an anonymous ${AssertionGroup::class.simpleName} with type ${supportedAssertionGroupType::class.simpleName}") {
                val result = testee.canFormat(supportedAnonymousAssertionGroup)
                expect(result).toEqual(true)
            }
            it("returns true for an ${AssertionGroup::class.simpleName} with type ${supportedAssertionGroupType::class.simpleName}") {
                val result = testee.canFormat(supportedAssertionGroup)
                expect(result).toEqual(true)
            }

            it("returns false for an ${AssertionGroup::class.simpleName} with type object: ${AssertionGroupType::class.simpleName}") {
                val result = testee.canFormat(unsupportedAssertionGroup)
                expect(result).toEqual(false)
            }

            it("returns false for an object : ${Assertion::class.simpleName}") {
                val result = testee.canFormat(unsupportedAssertion)
                expect(result).toEqual(false)
            }
        }
    }

    @TestFactory
    fun formatNonGroup() = testFactory {
        describe("fun `${AssertionFormatter::formatNonGroup.name}`") {
            it("throws an UnsupportedOperationException") {
                val sb = StringBuilder()
                expect {
                    testee.formatNonGroup(unsupportedAssertion, newParameterObject(sb))
                }.toThrow<UnsupportedOperationException> { messageToContain(supportedAssertionGroupTypeClass.fullName) }
                expect(sb).toBeEmpty()
            }
        }
    }

    @TestFactory
    fun formatGroup() = testFactory {
        describe("fun `${AssertionFormatter::formatGroup.name}`") {
            it("throws an UnsupportedOperationException for an ${AssertionGroup::class.simpleName} with type object: ${AssertionGroupType::class.simpleName}") {
                val sb = StringBuilder()
                expect {
                    testee.formatGroup(unsupportedAssertionGroup, newParameterObject(sb), doNotFormatChildren)
                }.toThrow<UnsupportedOperationException> { messageToContain(supportedAssertionGroupTypeClass.fullName) }
                expect(sb).toBeEmpty()
            }

            it("does not throw if an anonymous ${AssertionGroup::class.simpleName} of type object: ${supportedAssertionGroupTypeClass.simpleName} is passed") {
                testee.formatGroup(
                    supportedAnonymousAssertionGroupWithAnonymousType,
                    newParameterObject(StringBuilder()),
                    doNotFormatChildren
                )
            }

            it("does not throw if an anonymous ${AssertionGroup::class.simpleName} of type ${supportedAssertionGroup::class.simpleName} is passed") {
                testee.formatGroup(
                    supportedAnonymousAssertionGroup,
                    newParameterObject(StringBuilder()),
                    doNotFormatChildren
                )
            }

            it("does not throw if an ${AssertionGroup::class.simpleName} of type object: ${supportedAssertionGroupTypeClass.simpleName} is passed") {
                testee.formatGroup(
                    supportedAssertionGroupWithAnonymousType,
                    newParameterObject(StringBuilder()),
                    doNotFormatChildren
                )
            }

            it("does not throw if an ${AssertionGroup::class.simpleName} of type ${supportedAssertionGroup::class.simpleName} is passed") {
                testee.formatGroup(
                    supportedAssertionGroup,
                    newParameterObject(StringBuilder()),
                    doNotFormatChildren
                )
            }
        }
    }
}
