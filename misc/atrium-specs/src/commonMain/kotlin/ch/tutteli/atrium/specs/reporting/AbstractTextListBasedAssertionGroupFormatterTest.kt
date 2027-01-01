package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.assertions.*
import ch.tutteli.atrium.assertions.builders.assertionBuilder
import ch.tutteli.atrium.reporting.AssertionFormatter
import ch.tutteli.atrium.reporting.AssertionFormatterController
import ch.tutteli.atrium.reporting.ObjectFormatter
import ch.tutteli.atrium.reporting.impl.DefaultAssertionFormatterController
import ch.tutteli.atrium.reporting.text.TextAssertionPairFormatter
import ch.tutteli.atrium.reporting.text.impl.TextFallbackAssertionFormatter
import ch.tutteli.atrium.reporting.text.impl.TextFeatureAssertionGroupFormatter
import ch.tutteli.atrium.reporting.translating.StringBasedTranslatable
import ch.tutteli.atrium.reporting.translating.Untranslatable
import ch.tutteli.atrium.specs.AssertionVerb
import ch.tutteli.atrium.specs.lineSeparator
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.arrow
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.bulletPoints
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.indentArrow
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.reflect.KClass

@Suppress("FunctionName")
abstract class AbstractTextListBasedAssertionGroupFormatterTest<T : AssertionGroupType>(
    private val testeeFactory: (Map<KClass<out BulletPointIdentifier>, String>, AssertionFormatterController, ObjectFormatter) -> AssertionFormatter,
    private val assertionGroupClass: KClass<T>,
    private val assertionGroupType: T,
    private val anonymousAssertionGroupType: T
) {

    private val assertions = listOf(
        assertionBuilder.descriptive.holding.withDescriptionAndRepresentation(AssertionVerb.EXPECT, 1).build(),
        assertionBuilder.descriptive.holding.withDescriptionAndRepresentation(AssertionVerb.EXPECT_THROWN, 2).build()
    )
    private val listAssertionGroup = assertionBuilder.customType(anonymousAssertionGroupType)
        .withDescriptionAndRepresentation(TestTranslatable.PLACEHOLDER, 2)
        .withAssertions(assertions)
        .build()

    @TestFactory
    fun canFormat() = testFactory {
        describe("fun `${AssertionFormatter::canFormat.name}`") {
            val testee = testeeFactory(bulletPoints, DefaultAssertionFormatterController(), ToStringObjectFormatter)
            it("returns true for an ${AssertionGroup::class.simpleName} with type object: ${assertionGroupClass.simpleName}") {
                val result = testee.canFormat(
                    assertionBuilder.customType(anonymousAssertionGroupType)
                        .withDescriptionAndRepresentation(Untranslatable.EMPTY, 1)
                        .withAssertions(emptyList())
                        .build()
                )
                expect(result).toEqual(true)
            }
        }
    }

    @TestFactory
    fun formatGroup() = testFactory {
        describe("fun `${AssertionFormatter::formatGroup.name}`") {
            mapOf(
                "•" to "▪",
                "[]" to "{}"
            ).forEach { (listBulletPoint, bulletPoint) ->
                val listIndent = " ".repeat(listBulletPoint.length + 1)
                val indent = " ".repeat(bulletPoint.length + 1)
                describe("listBulletPoint: $listBulletPoint, bulletPoint: $bulletPoint") {
                    val bulletPoints = mapOf(
                        RootAssertionGroupType::class to "$bulletPoint ",
                        ListAssertionGroupType::class to "$listBulletPoint ",
                        PrefixFeatureAssertionGroupHeader::class to "$arrow ",
                        FeatureAssertionGroupType::class to "$bulletPoint "
                    )
                    val facade = AssertionFormatterSpecBase.createFacade()
                    val sameLineTextAssertionPairFormatter =
                        TextAssertionPairFormatter.newSameLine(ToStringObjectFormatter)
                    facade.register {
                        testeeFactory(bulletPoints, it, ToStringObjectFormatter)
                    }
                    facade.register {
                        TextFeatureAssertionGroupFormatter(bulletPoints, it, sameLineTextAssertionPairFormatter)
                    }
                    facade.register {
                        TextFallbackAssertionFormatter(
                            bulletPoints,
                            it,
                            sameLineTextAssertionPairFormatter,
                            ToStringObjectFormatter
                        )
                    }

                    describe("${AssertionGroup::class.simpleName} of type object: ${assertionGroupClass.simpleName}") {
                        describe("format directly the group") {
                            it("includes the group ${AssertionGroup::description.name}, its ${AssertionGroup::representation.name} as well as the ${AssertionGroup::assertions.name} which are prepended with a `$listBulletPoint` as bullet point") {
                                val sb = StringBuilder()
                                facade.format(
                                    listAssertionGroup,
                                    sb,
                                    alwaysTrueAssertionFilter
                                )
                                expect(sb.toString()).toEqual(
                                    lineSeparator
                                        + "placeholder %s: 2$lineSeparator"
                                        + "$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                        + "$listBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2"
                                )
                            }
                        }

                        describe("in an ${AssertionGroup::class.simpleName} of type ${DefaultFeatureAssertionGroupType::class.simpleName}") {
                            val featureAssertions = listOf(
                                listAssertionGroup,
                                assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                                    AssertionVerb.EXPECT,
                                    20
                                ).build()
                            )
                            val featureAssertionGroup = assertionBuilder.feature
                                .withDescriptionAndRepresentation(AssertionVerb.EXPECT, 10)
                                .withAssertions(featureAssertions)
                                .build()
                            it("indents the group ${AssertionGroup::description.name} as well as the ${AssertionGroup::assertions.name} accordingly - uses `$listBulletPoint` for each assertion and `$bulletPoint` for each element in the list group") {
                                val sb = StringBuilder()
                                facade.format(
                                    featureAssertionGroup,
                                    sb,
                                    alwaysTrueAssertionFilter
                                )
                                expect(sb.toString()).toEqual(
                                    lineSeparator
                                        + "$arrow ${AssertionVerb.EXPECT.getDefault()}: 10$lineSeparator"
                                        + "$indentArrow$bulletPoint placeholder %s: 2$lineSeparator"
                                        + "$indentArrow$indent$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                        + "$indentArrow$indent$listBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2$lineSeparator"
                                        + "$indentArrow$bulletPoint ${AssertionVerb.EXPECT.getDefault()}: 20"
                                )
                            }
                            describe("in another ${AssertionGroup::class.simpleName} of type ${assertionGroupType::class.simpleName}") {
                                it("indents the group ${AssertionGroup::description.name} as well as the ${AssertionGroup::assertions.name} accordingly - uses `$listBulletPoint` for each assertion and `$bulletPoint` for each element in the list group") {
                                    val listAssertions = listOf(
                                        assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                                            AssertionVerb.EXPECT,
                                            5
                                        ).build(), featureAssertionGroup,
                                        assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                                            AssertionVerb.EXPECT,
                                            30
                                        ).build()
                                    )
                                    val listAssertionGroup2 = assertionBuilder
                                        .customType(assertionGroupType)
                                        .withDescriptionAndRepresentation(AssertionVerb.EXPECT_THROWN, 10)
                                        .withAssertions(listAssertions)
                                        .build()
                                    val sb = StringBuilder()
                                    facade.format(
                                        listAssertionGroup2,
                                        sb,
                                        alwaysTrueAssertionFilter
                                    )
                                    expect(sb.toString()).toEqual(
                                        lineSeparator
                                            + "${AssertionVerb.EXPECT_THROWN.getDefault()}: 10$lineSeparator"
                                            + "$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 5$lineSeparator"
                                            + "$listBulletPoint $arrow ${AssertionVerb.EXPECT.getDefault()}: 10$lineSeparator"
                                            + "$listIndent$indentArrow$bulletPoint placeholder %s: 2$lineSeparator"
                                            + "$listIndent$indentArrow$indent$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                            + "$listIndent$indentArrow$indent$listBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2$lineSeparator"
                                            + "$listIndent$indentArrow$bulletPoint ${AssertionVerb.EXPECT.getDefault()}: 20$lineSeparator"
                                            + "$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 30"
                                    )
                                }
                            }
                        }
                        describe("in another ${AssertionGroup::class.simpleName} of type ${assertionGroupClass.simpleName}") {
                            it("indents the group ${AssertionGroup::description.name} as well as the ${AssertionGroup::assertions.name} accordingly - uses `$listBulletPoint` for each assertion and `$bulletPoint` for each element in the list group") {
                                val listAssertions = listOf(
                                    assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                                        AssertionVerb.EXPECT,
                                        5
                                    ).build(),
                                    listAssertionGroup,
                                    assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                                        AssertionVerb.EXPECT,
                                        30
                                    ).build()
                                )
                                val listAssertionGroup2 = assertionBuilder.customType(anonymousAssertionGroupType)
                                    .withDescriptionAndRepresentation(AssertionVerb.EXPECT_THROWN, 10)
                                    .withAssertions(listAssertions)
                                    .build()
                                val sb = StringBuilder()
                                facade.format(
                                    listAssertionGroup2,
                                    sb,
                                    alwaysTrueAssertionFilter
                                )
                                expect(sb.toString()).toEqual(
                                    lineSeparator
                                        + "${AssertionVerb.EXPECT_THROWN.getDefault()}: 10$lineSeparator"
                                        + "$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 5$lineSeparator"
                                        + "$listBulletPoint placeholder %s: 2$lineSeparator"
                                        + "$listIndent$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                        + "$listIndent$listBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2$lineSeparator"
                                        + "$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 30"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    enum class TestTranslatable(override val value: String) : StringBasedTranslatable {
        DATE_KNOWN("%tD is a %tA"),
        DATE_UNKNOWN("only %tA"),
        PLACEHOLDER("placeholder %s")
    }
}
