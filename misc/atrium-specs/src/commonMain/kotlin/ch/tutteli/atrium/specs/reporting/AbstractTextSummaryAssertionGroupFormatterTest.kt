package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.api.fluent.en_GB.toBeEmpty
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.assertions.*
import ch.tutteli.atrium.assertions.builders.assertionBuilder
import ch.tutteli.atrium.reporting.AssertionFormatter
import ch.tutteli.atrium.reporting.AssertionFormatterController
import ch.tutteli.atrium.reporting.impl.DefaultAssertionFormatterController
import ch.tutteli.atrium.reporting.translating.Untranslatable
import ch.tutteli.atrium.specs.AssertionVerb
import ch.tutteli.atrium.specs.lineSeparator
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.arrow
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.featureBulletPoint
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.indentArrow
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.indentFeatureBulletPoint
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.indentListBulletPoint
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.listBulletPoint
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.reflect.KClass

@Suppress("FunctionName")
abstract class AbstractTextSummaryAssertionGroupFormatterTest(
    private val testeeFactory: (Map<KClass<out BulletPointIdentifier>, String>, AssertionFormatterController) -> AssertionFormatter
) {


    private val successBulletPoint = "(/)"
    private val indentSuccessBulletPoint = " ".repeat(successBulletPoint.length + 1)
    private val failingBulletPoint = "(x)"
    private val indentFailingBulletPoint = " ".repeat(failingBulletPoint.length + 1)

    private val facade = AssertionFormatterSpecBase.createFacade(
        mapOf(
            PrefixSuccessfulSummaryAssertion::class to "$successBulletPoint ",
            PrefixFailingSummaryAssertion::class to "$failingBulletPoint "
        )
    ) { bulletPoints, controller, _ ->
        testeeFactory(bulletPoints, controller)
    }

    private val onlyFailingAssertionFilter: (Assertion) -> Boolean = { !it.holds() }

    @TestFactory
    fun canFormat() = testFactory {
        describe("fun `${AssertionFormatter::canFormat.name}`") {
            it("returns true for an ${AssertionGroup::class.simpleName} with type object: ${SummaryAssertionGroupType::class.simpleName}") {
                val testee = testeeFactory(
                    AssertionFormatterSpecBase.bulletPoints,
                    DefaultAssertionFormatterController()
                )
                val result = testee.canFormat(
                    assertionBuilder.customType(object : SummaryAssertionGroupType {})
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
            describe("${AssertionGroup::class.simpleName} of ${DefaultSummaryAssertionGroupType::class.simpleName} and does not hold") {
                val assertions = listOf(
                    assertionBuilder.descriptive.holding.withDescriptionAndRepresentation(
                        AssertionVerb.EXPECT,
                        1
                    ).build(),
                    assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                        AssertionVerb.EXPECT_THROWN,
                        2
                    ).build()
                )
                val summaryAssertionGroup = assertionBuilder.customType(DefaultSummaryAssertionGroupType)
                    .withDescriptionAndRepresentation(AssertionVerb.EXPECT, 22)
                    .withAssertions(assertions)
                    .build()

                describe("format directly the group (no prefix given)") {
                    it("puts the assertions one under the other, does not filter out successful ones and indicates whether they hold or not") {
                        val sb = StringBuilder()
                        facade.format(
                            summaryAssertionGroup,
                            sb, onlyFailingAssertionFilter
                        )
                        expect(sb.toString()).toEqual(
                            lineSeparator
                                + "${AssertionVerb.EXPECT.getDefault()}: 22$lineSeparator"
                                + "$successBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                + "$failingBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2"
                        )
                    }
                }

                describe("in an ${AssertionGroup::class.simpleName} of type ${FeatureAssertionGroupType::class.simpleName}") {
                    it("puts the assertions one under the other and indents the second one including a prefix") {
                        val featureAssertions = listOf(
                            summaryAssertionGroup,
                            assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                                AssertionVerb.EXPECT,
                                20
                            ).build()
                        )
                        val featureAssertionGroup = assertionBuilder.feature
                            .withDescriptionAndRepresentation(AssertionVerb.EXPECT, 10)
                            .withAssertions(featureAssertions)
                            .build()
                        val sb = StringBuilder()
                        facade.format(
                            featureAssertionGroup,
                            sb, onlyFailingAssertionFilter
                        )
                        expect(sb.toString()).toEqual(
                            lineSeparator
                                + "$arrow ${AssertionVerb.EXPECT.getDefault()}: 10$lineSeparator"
                                + "$indentArrow$featureBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 22$lineSeparator"
                                + "$indentArrow$indentFeatureBulletPoint$successBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                + "$indentArrow$indentFeatureBulletPoint$failingBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2$lineSeparator"
                                + "$indentArrow$featureBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 20"
                        )
                    }
                }

                describe("in an ${AssertionGroup::class.simpleName} of type ${ListAssertionGroupType::class.simpleName}") {
                    val listAssertions = listOf(
                        summaryAssertionGroup,
                        assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                            AssertionVerb.EXPECT,
                            20
                        ).build()
                    )
                    val listAssertionGroup = assertionBuilder.list
                        .withDescriptionAndRepresentation(AssertionVerb.EXPECT, 10)
                        .withAssertions(listAssertions)
                        .build()

                    it("puts the assertions one under the other and indents the second one including a prefix") {
                        val sb = StringBuilder()
                        facade.format(
                            listAssertionGroup,
                            sb, onlyFailingAssertionFilter
                        )
                        expect(sb.toString()).toEqual(
                            lineSeparator
                                + "${AssertionVerb.EXPECT.getDefault()}: 10$lineSeparator"
                                + "$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 22$lineSeparator"
                                + "$indentListBulletPoint$successBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                + "$indentListBulletPoint$failingBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2$lineSeparator"
                                + "$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 20"
                        )
                    }

                    describe("in another ${AssertionGroup::class.simpleName} of type ${ListAssertionGroupType::class.simpleName}") {
                        it("puts the assertions one under the other and indents as the other assertions but adds an extra indent to the second assertion including a prefix") {
                            val listAssertions2 = listOf(
                                listAssertionGroup,
                                assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                                    AssertionVerb.EXPECT_THROWN,
                                    30
                                ).build()
                            )
                            val listAssertionGroup2 = assertionBuilder.list
                                .withDescriptionAndRepresentation(AssertionVerb.EXPECT, 5)
                                .withAssertions(listAssertions2)
                                .build()
                            val sb = StringBuilder()
                            facade.format(
                                listAssertionGroup2,
                                sb, onlyFailingAssertionFilter
                            )
                            expect(sb.toString()).toEqual(
                                lineSeparator
                                    + "${AssertionVerb.EXPECT.getDefault()}: 5$lineSeparator"
                                    + "$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 10$lineSeparator"
                                    + "$indentListBulletPoint$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 22$lineSeparator"
                                    + "$indentListBulletPoint$indentListBulletPoint$successBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                    + "$indentListBulletPoint$indentListBulletPoint$failingBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2$lineSeparator"
                                    + "$indentListBulletPoint$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 20$lineSeparator"
                                    + "$listBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 30"
                            )
                        }
                    }
                }

                describe("in another ${AssertionGroup::class.simpleName} of type object: ${SummaryAssertionGroupType::class.simpleName}") {
                    val summaryAssertions = listOf(
                        assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                            AssertionVerb.EXPECT,
                            21
                        ).build(),
                        summaryAssertionGroup,
                        assertionBuilder.summary
                            .withDescription(AssertionVerb.EXPECT_THROWN)
                            .withAssertions(
                                assertionBuilder.descriptive.holding.withDescriptionAndRepresentation(
                                    AssertionVerb.EXPECT,
                                    30
                                ).build(),
                                assertionBuilder.descriptive.holding.withDescriptionAndRepresentation(
                                    AssertionVerb.EXPECT,
                                    31
                                ).build()
                            )
                            .build()
                    )
                    val summaryAssertionGroup2 = assertionBuilder.customType(object : SummaryAssertionGroupType {})
                        .withDescriptionAndRepresentation(AssertionVerb.EXPECT, 10)
                        .withAssertions(summaryAssertions)
                        .build()

                    it("puts the assertions one under the other and adds an extra indent to the second one") {
                        val sb = StringBuilder()
                        facade.format(
                            summaryAssertionGroup2,
                            sb, onlyFailingAssertionFilter
                        )
                        expect(sb.toString()).toEqual(
                            lineSeparator
                                + "${AssertionVerb.EXPECT.getDefault()}: 10$lineSeparator"
                                + "$failingBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 21$lineSeparator"
                                + "$failingBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 22$lineSeparator"
                                + "$indentFailingBulletPoint$successBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                + "$indentFailingBulletPoint$failingBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2$lineSeparator"
                                + "$successBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}:  (Text)$lineSeparator"
                                + "$indentSuccessBulletPoint$successBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 30$lineSeparator"
                                + "$indentSuccessBulletPoint$successBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 31"
                        )
                    }
                }
            }
            describe("${AssertionGroup::class.simpleName} of ${DefaultSummaryAssertionGroupType::class.simpleName} and group holds") {
                it("The group is not formatted since it is filtered out") {
                    val assertions = listOf(
                        assertionBuilder.descriptive.holding.withDescriptionAndRepresentation(
                            AssertionVerb.EXPECT,
                            1
                        ).build()
                    )
                    val summaryAssertionGroup = assertionBuilder.summary
                        .withDescription(AssertionVerb.EXPECT)
                        .withAssertions(assertions)
                        .build()
                    val sb = StringBuilder()
                    facade.format(
                        summaryAssertionGroup,
                        sb, onlyFailingAssertionFilter
                    )
                    expect(sb.toString()).toBeEmpty()
                }
            }
        }
    }
}
