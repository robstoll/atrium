package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.api.fluent.en_GB.message
import ch.tutteli.atrium.api.fluent.en_GB.toBeEmpty
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.fluent.en_GB.toThrow
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.assertions.Assertion
import ch.tutteli.atrium.assertions.AssertionGroup
import ch.tutteli.atrium.assertions.BulletPointIdentifier
import ch.tutteli.atrium.assertions.RootAssertionGroupType
import ch.tutteli.atrium.reporting.AssertionFormatter
import ch.tutteli.atrium.reporting.AssertionFormatterController
import ch.tutteli.atrium.reporting.AssertionFormatterParameterObject
import ch.tutteli.atrium.reporting.ObjectFormatter
import ch.tutteli.atrium.reporting.impl.DefaultAssertionFormatterController
import ch.tutteli.atrium.reporting.translating.Untranslatable
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.reflect.KClass

abstract class AbstractAssertionFormatterTest(
    testeeFactory: (Map<KClass<out BulletPointIdentifier>, String>, AssertionFormatterController, ObjectFormatter) -> AssertionFormatter
) {

    private val testee = testeeFactory(
        mapOf(),
        DefaultAssertionFormatterController(),
        ToStringObjectFormatter,
    )

    @TestFactory
    fun format() = testFactory {
        describe("fun `${AssertionFormatter::format.name}`") {
            it("throws an UnsupportedOperationException if ${AssertionGroup::class.simpleName} is passed") {
                val sb = StringBuilder()
                val parameterObject = AssertionFormatterParameterObject.new(sb, alwaysTrueAssertionFilter)
                expect {
                    testee.format(object : AssertionGroup {
                        override val description = Untranslatable("test")
                        override val type = RootAssertionGroupType
                        override val representation = 1
                        override val assertions: List<Assertion> = emptyList()
                    }, parameterObject)
                }.toThrow<UnsupportedOperationException> { message { toEqual(AssertionFormatter.CALL_FORMAT_GROUP) } }
                expect(sb).toBeEmpty()
            }
        }
    }
}
