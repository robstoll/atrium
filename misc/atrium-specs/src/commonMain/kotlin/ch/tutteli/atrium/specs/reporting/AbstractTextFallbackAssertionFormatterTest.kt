package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.api.fluent.en_GB.toContain
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.assertions.*
import ch.tutteli.atrium.assertions.builders.assertionBuilder
import ch.tutteli.atrium.assertions.builders.root
import ch.tutteli.atrium.core.polyfills.fullName
import ch.tutteli.atrium.reporting.AssertionFormatter
import ch.tutteli.atrium.reporting.AssertionFormatterController
import ch.tutteli.atrium.reporting.AssertionFormatterParameterObject
import ch.tutteli.atrium.reporting.ObjectFormatter
import ch.tutteli.atrium.reporting.impl.AssertionFormatterControllerBasedFacade
import ch.tutteli.atrium.reporting.impl.DefaultAssertionFormatterController
import ch.tutteli.atrium.reporting.text.impl.TextFallbackAssertionFormatter
import ch.tutteli.atrium.reporting.text.impl.TextSameLineAssertionPairFormatter
import ch.tutteli.atrium.reporting.translating.Untranslatable
import ch.tutteli.atrium.specs.lineSeparator
import ch.tutteli.atrium.specs.toEqualDescr
import ch.tutteli.atrium.testfactories.TestFactory
import ch.tutteli.atrium.translations.DescriptionAnyExpectation.NOT_TO_EQUAL
import ch.tutteli.atrium.translations.DescriptionAnyExpectation.TO_BE_THE_INSTANCE
import ch.tutteli.atrium.translations.DescriptionAnyExpectation.TO_EQUAL
import kotlin.reflect.KClass

@Suppress("FunctionName")
abstract class AbstractTextFallbackAssertionFormatterTest(
    private val testeeFactory: (Map<KClass<out BulletPointIdentifier>, String>, AssertionFormatterController, ObjectFormatter) -> AssertionFormatter
) {

    private val testee = testeeFactory(
        AssertionFormatterSpecBase.bulletPoints,
        DefaultAssertionFormatterController(),
        ToStringObjectFormatter
    )

    private val unsupportedAssertion = object : Assertion {
        override fun holds() = false
    }

    @TestFactory
    fun canFormat() = testFactory {
        describe("fun `${AssertionFormatter::canFormat.name}`") {
            describe("check that it always returns true even for...") {
                it("... an anonymous class of ${Assertion::class.simpleName}") {
                    testee.canFormat(unsupportedAssertion)
                }
                it("... an anonymous class of ${AssertionGroup::class.simpleName} with an anonymous ${AssertionGroupType::class.simpleName}") {
                    testee.canFormat(object : AssertionGroup {
                        override val type = object : AssertionGroupType {}
                        override val description = Untranslatable("outer group")
                        override val representation = "subject of outer group"
                        override val assertions = emptyList<Assertion>()
                    })
                }
            }
        }
    }

    @TestFactory
    fun formatNonGroup() = testFactory {
        describe("fun `${AssertionFormatter::formatNonGroup.name}`") {
            describe("unsupported ${Assertion::class.simpleName}") {
                it("writes whether the assertion holds including a message telling the type is unsupported") {
                    val sb = StringBuilder()
                    val parameterObject = AssertionFormatterParameterObject.new(sb, alwaysTrueAssertionFilter)
                    testee.formatNonGroup(unsupportedAssertion, parameterObject)
                    expect(sb) {
                        toContain("false")
                        toContain("Unsupported type ${unsupportedAssertion::class.fullName}")
                    }
                }
            }
            describe("assertion of type ${DescriptiveAssertion::class.simpleName}") {
                it("writes ${DescriptiveAssertion::description.name} and ${DescriptiveAssertion::representation.name} on the same line separated by colon and space") {
                    val sb = StringBuilder()
                    val parameterObject = AssertionFormatterParameterObject.new(sb, alwaysTrueAssertionFilter)
                    val assertion =
                        assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(TO_BE_THE_INSTANCE, "bli").build()
                    testee.formatNonGroup(assertion, parameterObject)
                    expect(sb.toString()).toEqual("$lineSeparator${TO_BE_THE_INSTANCE.getDefault()}: bli")
                }
            }
            describe("assertion of type ${RepresentationOnlyAssertion::class.simpleName}") {
                it("writes ${RepresentationOnlyAssertion::representation.name} without any additional colon or such") {
                    val sb = StringBuilder()
                    val parameterObject = AssertionFormatterParameterObject.new(sb, alwaysTrueAssertionFilter)
                    val assertion = assertionBuilder.representationOnly.failing.withRepresentation("hello").build()
                    testee.formatNonGroup(assertion, parameterObject)
                    expect(sb.toString()).toEqual("${lineSeparator}hello")
                }
            }
        }
    }

    @TestFactory
    fun formatGroup() = testFactory {
        describe("fun `${AssertionFormatter::formatGroup.name}`") {
            describe("${AssertionGroup::class.simpleName} with type ${RootAssertionGroupType::class.simpleName} with multiple assertions") {
                val facade = AssertionFormatterControllerBasedFacade(DefaultAssertionFormatterController())
                facade.register {
                    testeeFactory(AssertionFormatterSpecBase.bulletPoints, it, ToStringObjectFormatter)
                }

                describe("only ${DescriptiveAssertion::class.simpleName}") {
                    it("uses the system line separator to separate the assertions") {
                        val sb = StringBuilder()
                        facade.format(
                            object : AssertionGroup {
                                override val type = RootAssertionGroupType
                                override val description = Untranslatable("group")
                                override val representation = "subject of group"
                                override val assertions = listOf(
                                    assertionBuilder.descriptive.failing
                                        .withDescriptionAndRepresentation(TO_BE_THE_INSTANCE, "b")
                                        .build(),
                                    assertionBuilder.descriptive.failing
                                        .withDescriptionAndRepresentation(TO_EQUAL, "d")
                                        .build()
                                )
                            },
                            sb,
                            alwaysTrueAssertionFilter
                        )

                        expect(sb).toContain(
                            "group: subject of group$lineSeparator" +
                                "${AssertionFormatterSpecBase.bulletPoint} ${TO_BE_THE_INSTANCE.getDefault()}: b$lineSeparator" +
                                "${AssertionFormatterSpecBase.bulletPoint} $toEqualDescr: d"
                        )
                    }
                }

                describe("${AssertionGroup::class.simpleName} with an unsupported ${AssertionGroupType::class.simpleName} and an unsupported ${Assertion::class.simpleName}") {

                    val indentBulletPoint = " ".repeat(AssertionFormatterSpecBase.bulletPoint.length + 1)
                    it("uses the system line separator to separate the assertions") {
                        val sb = StringBuilder()
                        facade.format(
                            object : AssertionGroup {
                                override val type = RootAssertionGroupType
                                override val description = Untranslatable("outer group")
                                override val representation = "subject of outer group"
                                override val assertions = listOf(
                                    object : AssertionGroup {
                                        override val type = object : AssertionGroupType {}
                                        override val description = Untranslatable("inner group")
                                        override val representation = "subject of inner group"
                                        override val assertions = listOf(
                                            assertionBuilder.descriptive.failing
                                                .withDescriptionAndRepresentation(TO_BE_THE_INSTANCE, "b")
                                                .build(),
                                            assertionBuilder.descriptive.failing
                                                .withDescriptionAndRepresentation(TO_EQUAL, "d")
                                                .build()
                                        )
                                    },
                                    unsupportedAssertion
                                )
                            },
                            sb,
                            alwaysTrueAssertionFilter
                        )

                        expect(sb).toContain(
                            "outer group: subject of outer group$lineSeparator" +
                                "${AssertionFormatterSpecBase.bulletPoint} inner group: subject of inner group$lineSeparator" +
                                "$indentBulletPoint${AssertionFormatterSpecBase.bulletPoint} ${TO_BE_THE_INSTANCE.getDefault()}: b$lineSeparator" +
                                "$indentBulletPoint${AssertionFormatterSpecBase.bulletPoint} $toEqualDescr: d",
                            "${AssertionFormatterSpecBase.bulletPoint} Unsupported type ${unsupportedAssertion::class.fullName}"
                        )
                    }
                }
            }
        }
    }

    @TestFactory
    fun format() = testFactory {
        describe("fun `${TextFallbackAssertionFormatter::format.name}`") {
            describe("a ${AssertionGroup::class.simpleName} of type ${RootAssertionGroupType::class.simpleName}") {
                it("includes the group ${AssertionGroup::description.name}, its ${AssertionGroup::representation.name} as well as the ${AssertionGroup::assertions.name}") {
                    val squarePoint = "▪"
                    val facade = AssertionFormatterControllerBasedFacade(DefaultAssertionFormatterController())
                    facade.register {
                        TextFallbackAssertionFormatter(
                            mapOf(RootAssertionGroupType::class to "$squarePoint "),
                            it,
                            TextSameLineAssertionPairFormatter(
                                ToStringObjectFormatter
                            ), ToStringObjectFormatter
                        )
                    }
                    val assertionGroup = with(assertionBuilder) {
                        assertionBuilder.root.withDescriptionAndRepresentation(DummyTranslation.TRANSLATION_KEY, "subject")
                            .withAssertions(
                                descriptive.failing.withDescriptionAndRepresentation(TO_EQUAL, "bli").build(),
                                descriptive.failing.withDescriptionAndRepresentation(NOT_TO_EQUAL, "bye").build()
                            )
                            .build()
                    }
                    val sb = StringBuilder()
                    facade.format(assertionGroup, sb, alwaysTrueAssertionFilter)
                    expect(sb.toString()).toEqual(
                        "${DummyTranslation.TRANSLATION_KEY.getDefault()}: subject$lineSeparator" +
                            "$squarePoint $toEqualDescr: bli$lineSeparator" +
                            "$squarePoint ${NOT_TO_EQUAL.getDefault()}: bye"
                    )
                }
            }
        }
    }
}
