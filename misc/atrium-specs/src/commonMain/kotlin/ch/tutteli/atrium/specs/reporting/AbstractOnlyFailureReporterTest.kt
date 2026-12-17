package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.api.fluent.en_GB.notToContain
import ch.tutteli.atrium.api.fluent.en_GB.toBeEmpty
import ch.tutteli.atrium.api.fluent.en_GB.toContain
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.assertions.Assertion
import ch.tutteli.atrium.assertions.AssertionGroup
import ch.tutteli.atrium.assertions.DescriptiveAssertion
import ch.tutteli.atrium.assertions.RootAssertionGroupType
import ch.tutteli.atrium.assertions.builders.assertionBuilder
import ch.tutteli.atrium.assertions.builders.invisibleGroup
import ch.tutteli.atrium.assertions.builders.root
import ch.tutteli.atrium.reporting.AssertionFormatter
import ch.tutteli.atrium.reporting.AssertionFormatterController
import ch.tutteli.atrium.reporting.AssertionFormatterFacade
import ch.tutteli.atrium.reporting.Reporter
import ch.tutteli.atrium.reporting.Text
import ch.tutteli.atrium.reporting.impl.AssertionFormatterControllerBasedFacade
import ch.tutteli.atrium.reporting.impl.DefaultAssertionFormatterController
import ch.tutteli.atrium.reporting.text.TextAssertionPairFormatter
import ch.tutteli.atrium.reporting.text.impl.DefaultTextObjectFormatter
import ch.tutteli.atrium.reporting.text.impl.TextFallbackAssertionFormatter
import ch.tutteli.atrium.reporting.translating.Untranslatable
import ch.tutteli.atrium.reporting.translating.UsingDefaultTranslator
import ch.tutteli.atrium.specs.AssertionVerb
import ch.tutteli.atrium.testfactories.TestFactory
import ch.tutteli.atrium.translations.DescriptionAnyExpectation.TO_EQUAL

@Suppress("FunctionName")
abstract class AbstractOnlyFailureReporterTest(
    private val testeeFactory: (AssertionFormatterFacade) -> Reporter
) {

    private val translator = UsingDefaultTranslator()
    private val objectFormatter = DefaultTextObjectFormatter(translator)

    private val facade = AssertionFormatterControllerBasedFacade(DefaultAssertionFormatterController())

    init {
        facade.register {
            TextFallbackAssertionFormatter(
                mapOf(RootAssertionGroupType::class to "[]"),
                it,
                TextAssertionPairFormatter.newSameLine(objectFormatter, translator),
                objectFormatter
            )
        }
    }

    private val testee = testeeFactory(facade)

    @TestFactory
    fun format() = testFactory {
        val sb = StringBuilder()
        val assertion = object : Assertion {
            override fun holds() = true
        }
        val basicAssertion = assertionBuilder.descriptive
            .holding
            .withDescriptionAndRepresentation(TO_EQUAL, 0)
            .build()

        val basicAssertionAnonymous = object : DescriptiveAssertion {
            override val representation = 1
            override val description = AssertionVerb.VERB
            override fun holds() = true
        }

        val assertionGroupAnonymous = object : AssertionGroup {
            override val type = RootAssertionGroupType
            override val description = AssertionVerb.VERB
            override val representation = 0
            override val assertions = listOf(assertion, basicAssertion, basicAssertionAnonymous)
        }
        val assertionGroup = assertionBuilder.root
            .withDescriptionAndRepresentation(AssertionVerb.VERB, 1)
            .withAssertions(listOf(assertion, basicAssertion, basicAssertionAnonymous, assertionGroupAnonymous))
            .build()

        describe(testee::format.name) {
            mapOf(
                "object: ${Assertion::class.simpleName}" to assertion,
                "object: ${DescriptiveAssertion::class.simpleName}" to basicAssertionAnonymous,
                "${basicAssertion::class.simpleName}" to basicAssertion,
                "object: ${AssertionGroup::class.simpleName}" to assertionGroupAnonymous,
                "${assertionGroup::class.simpleName}" to assertionGroup
            ).forEach { (typeRepresentation, assertion) ->
                it("does not append anything if $typeRepresentation holds") {
                    testee.format(assertion, sb)
                    expect(sb).toBeEmpty()
                }
            }

            it("does not append the explanatory group of a holding invisible group which has a failing sibling") {
                // resembles the structure `because` creates (invisible group with a holding assertion and an
                // explanatory group) nested in another invisible group together with a failing sibling,
                // i.e. the structure a failing expect-block produces
                val explanatoryGroup = assertionBuilder.explanatoryGroup
                    .withInformationType(withIndent = false)
                    .withAssertion(
                        assertionBuilder.descriptive
                            .failing
                            .withDescriptionAndRepresentation(Untranslatable("because"), Text("should not show up"))
                            .build()
                    )
                    .build()
                val holdingInvisibleGroup = assertionBuilder.invisibleGroup
                    .withAssertions(
                        assertionBuilder.descriptive
                            .holding
                            .withDescriptionAndRepresentation(TO_EQUAL, 1)
                            .build(),
                        explanatoryGroup
                    )
                    .build()
                val failingSibling = assertionBuilder.descriptive
                    .failing
                    .withDescriptionAndRepresentation(TO_EQUAL, 2)
                    .build()
                val outerInvisibleGroup = assertionBuilder.invisibleGroup
                    .withAssertions(holdingInvisibleGroup, failingSibling)
                    .build()
                val root = assertionBuilder.root
                    .withDescriptionAndRepresentation(AssertionVerb.VERB, 1)
                    .withAssertions(listOf(outerInvisibleGroup))
                    .build()

                testee.format(root, sb)
                expect(sb).toContain("to equal: 2")
                expect(sb).notToContain("should not show up")
            }

            describe("dependencies") {
                val assertionFormatterFacade = RecordingAssertionFormatterFacade()
                val testeeWithMockedFacade = testeeFactory(assertionFormatterFacade)

                it("delegates to ${AssertionFormatterFacade::class.simpleName}") {
                    testeeWithMockedFacade.format(basicAssertion, sb)
                    expect(assertionFormatterFacade.formatted).toContain(basicAssertion)
                }
            }
        }
    }
}

private class RecordingAssertionFormatterFacade : AssertionFormatterFacade {

    val formatted = mutableListOf<Assertion>()

    override fun format(
        assertion: Assertion,
        sb: StringBuilder,
        assertionFilter: (Assertion) -> Boolean
    ) {
        formatted.add(assertion)
    }

    override fun register(assertionFormatterFactory: (AssertionFormatterController) -> AssertionFormatter) {
        throw UnsupportedOperationException("not required in ${RecordingAssertionFormatterFacade::class.simpleName}")
    }
}
