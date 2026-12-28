package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.api.fluent.en_GB.feature
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.assertions.AssertionGroup
import ch.tutteli.atrium.assertions.BulletPointIdentifier
import ch.tutteli.atrium.assertions.DefaultListAssertionGroupType
import ch.tutteli.atrium.assertions.FeatureAssertionGroupType
import ch.tutteli.atrium.assertions.builders.assertionBuilder
import ch.tutteli.atrium.reporting.AssertionFormatter
import ch.tutteli.atrium.reporting.AssertionFormatterController
import ch.tutteli.atrium.reporting.ObjectFormatter
import ch.tutteli.atrium.reporting.impl.DefaultAssertionFormatterController
import ch.tutteli.atrium.reporting.text.TextAssertionPairFormatter
import ch.tutteli.atrium.reporting.text.impl.TextFallbackAssertionFormatter
import ch.tutteli.atrium.reporting.text.impl.TextListAssertionGroupFormatter
import ch.tutteli.atrium.reporting.translating.Untranslatable
import ch.tutteli.atrium.specs.AssertionVerb
import ch.tutteli.atrium.specs.lineSeparator
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.arrow
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.bulletPoints
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.featureBulletPoint
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.indentArrow
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.indentFeatureBulletPoint
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.indentListBulletPoint
import ch.tutteli.atrium.specs.reporting.AssertionFormatterSpecBase.Companion.listBulletPoint
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.reflect.KClass

@Suppress("FunctionName")
abstract class AbstractTextFeatureAssertionGroupFormatterTest(
    private val testeeFactory: (Map<KClass<out BulletPointIdentifier>, String>, AssertionFormatterController, ObjectFormatter) -> AssertionFormatter
) {

    private val assertions = listOf(
        assertionBuilder.descriptive.holding.withDescriptionAndRepresentation(AssertionVerb.EXPECT, 1).build(),
        assertionBuilder.descriptive.holding.withDescriptionAndRepresentation(AssertionVerb.EXPECT_THROWN, 2).build()
    )
    private val featureAssertionGroup = assertionBuilder
        .customType(object : FeatureAssertionGroupType {})
        .withDescriptionAndRepresentation(Untranslatable("placeholder %s"), 2)
        .withAssertions(assertions)
        .build()

    @TestFactory
    fun canFormat() = testFactory {
        describe("fun `${AssertionFormatter::canFormat.name}`") {
            val testee = testeeFactory(
                bulletPoints,
                DefaultAssertionFormatterController(),
                ToStringObjectFormatter,
            )
            it("returns true for an ${AssertionGroup::class.simpleName} with type object: ${FeatureAssertionGroupType::class.simpleName}") {
                expect(testee).feature {
                    f(
                        it::canFormat, assertionBuilder
                            .customType(object : FeatureAssertionGroupType {})
                            .withDescriptionAndRepresentation(Untranslatable.EMPTY, 1)
                            .withAssertions(emptyList())
                            .build()
                    )
                }.toEqual(true)
            }
        }
    }

    @TestFactory
    fun formatGroup() = testFactory {
        describe("fun `${AssertionFormatter::formatGroup.name}`") {
            val sameLineTextAssertionPairFormatter = TextAssertionPairFormatter.newSameLine(ToStringObjectFormatter)
            val facade = AssertionFormatterSpecBase.createFacade()
            facade.register {
                testeeFactory(bulletPoints, it, ToStringObjectFormatter)
            }
            facade.register {
                TextListAssertionGroupFormatter(bulletPoints, it, sameLineTextAssertionPairFormatter)
            }
            facade.register {
                TextFallbackAssertionFormatter(
                    bulletPoints,
                    it,
                    sameLineTextAssertionPairFormatter,
                    ToStringObjectFormatter
                )
            }

            describe("${AssertionGroup::class.simpleName} of type ${FeatureAssertionGroupType::class.simpleName}") {
                describe("format directly the group") {
                    it("starts feature ${AssertionGroup::description.name} with '$arrow' followed by the feature ${AssertionGroup::representation.name} and prepends the ${AssertionGroup::assertions.name} all prefixed with a `$featureBulletPoint`") {
                        val sb = StringBuilder()
                        facade.format(
                            featureAssertionGroup,
                            sb,
                            alwaysTrueAssertionFilter
                        )
                        expect(sb.toString()).toEqual(
                            lineSeparator
                                + "$arrow placeholder %s: 2$lineSeparator"
                                + "$indentArrow$featureBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                + "$indentArrow$featureBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2"
                        )
                    }
                }

                describe("in an ${AssertionGroup::class.simpleName} of type ${DefaultListAssertionGroupType::class.simpleName}") {
                    val listAssertions = listOf(
                        featureAssertionGroup,
                        assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                            AssertionVerb.EXPECT,
                            20
                        ).build()
                    )
                    val listAssertionGroup = assertionBuilder.list
                        .withDescriptionAndRepresentation(AssertionVerb.EXPECT, 10)
                        .withAssertions(listAssertions)
                        .build()
                    it("does only indent the assertions but not the feature") {
                        val sb = StringBuilder()
                        facade.format(
                            listAssertionGroup,
                            sb,
                            alwaysTrueAssertionFilter
                        )
                        expect(sb.toString()).toEqual(
                            lineSeparator
                                + "${AssertionVerb.EXPECT.getDefault()}: 10$lineSeparator"
                                + "$listBulletPoint $arrow placeholder %s: 2$lineSeparator"
                                + "$indentListBulletPoint$indentArrow$featureBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                + "$indentListBulletPoint$indentArrow$featureBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2$lineSeparator"
                                + "$listBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 20"
                        )
                    }
                }
                describe("in another ${AssertionGroup::class.simpleName} of type ${FeatureAssertionGroupType::class.simpleName}") {
                    it("indents the group ${AssertionGroup::description.name} as well as the ${AssertionGroup::assertions.name} accordingly - uses `$featureBulletPoint` for each assertion and `$listBulletPoint` for each element in the list group") {
                        val featureAssertions = listOf(
                            assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                                AssertionVerb.EXPECT,
                                5
                            ).build(), featureAssertionGroup,
                            assertionBuilder.descriptive.failing.withDescriptionAndRepresentation(
                                AssertionVerb.EXPECT,
                                30
                            ).build()
                        )
                        val featureAssertionGroup2 = assertionBuilder
                            .customType(object : FeatureAssertionGroupType {})
                            .withDescriptionAndRepresentation(AssertionVerb.EXPECT_THROWN, 10)
                            .withAssertions(featureAssertions)
                            .build()
                        val sb = StringBuilder()
                        facade.format(
                            featureAssertionGroup2,
                            sb,
                            alwaysTrueAssertionFilter
                        )
                        expect(sb.toString()).toEqual(
                            lineSeparator
                                + "$arrow ${AssertionVerb.EXPECT_THROWN.getDefault()}: 10$lineSeparator"
                                + "$indentArrow$featureBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 5$lineSeparator"
                                + "$indentArrow$featureBulletPoint $arrow placeholder %s: 2$lineSeparator"
                                + "$indentArrow$indentFeatureBulletPoint$indentArrow$featureBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 1$lineSeparator"
                                + "$indentArrow$indentFeatureBulletPoint$indentArrow$featureBulletPoint ${AssertionVerb.EXPECT_THROWN.getDefault()}: 2$lineSeparator"
                                + "$indentArrow$featureBulletPoint ${AssertionVerb.EXPECT.getDefault()}: 30"
                        )
                    }
                }
            }
        }
    }
}
