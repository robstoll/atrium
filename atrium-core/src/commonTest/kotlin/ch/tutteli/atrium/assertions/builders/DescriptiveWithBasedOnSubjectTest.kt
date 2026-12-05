package ch.tutteli.atrium.assertions.builders

import ch.tutteli.atrium.assertions.Assertion
import ch.tutteli.atrium.creating.Expect
import ch.tutteli.atrium.logic._logic
import ch.tutteli.atrium.logic.utils.expectLambda
import ch.tutteli.atrium.specs.integration.ExpectationFunctionBaseTest
import ch.tutteli.atrium.specs.integration.utils.SubjectLessTestData
import ch.tutteli.atrium.testfactories.TestFactory

@Suppress("FunctionName")
class DescriptiveWithBasedOnSubjectTest : ExpectationFunctionBaseTest() {

    private fun addDescriptive(f: (Expect<Int>, Descriptive.HoldsOption) -> Assertion) =
        expectLambda<Int> {
            _logic.append(f(this, assertionBuilder.descriptive))
        }

    @TestFactory
    fun subjectLessTest() = subjectLessTestFactory(
        SubjectLessTestData(
            "withTest" to addDescriptive { expect, builder ->
                builder.withTest(expect) { it < 3 }
                    .withDescriptionAndRepresentation("what ever", 1)
                    .build()
            }
        ),
        SubjectLessTestData(
            "withHelpOnFailureBasedOnDefinedSubject" to addDescriptive { expect, builder ->
                builder.failing
                    .withHelpOnFailureBasedOnDefinedSubject(expect) {
                        assertionBuilder.explanatory.withExplanation("asdf").build()
                    }
                    .withDescriptionAndRepresentation("what ever", 1)
                    .build()
            }
        ),
        SubjectLessTestData(
            "withHelpOnFailureBasedOnSubject" to addDescriptive { expect, builder ->
                builder.failing
                    .withHelpOnFailureBasedOnSubject(expect) {
                        ifDefined {
                            assertionBuilder.explanatory.withExplanation("asdf").build()
                        } ifAbsent {
                            assertionBuilder.explanatory.withExplanation("asdf").build()
                        }
                    }
                    .showForAnyFailure
                    .withDescriptionAndRepresentation("what ever", 1)
                    .build()
            }
        ),
        SubjectLessTestData(
            "showOnlyIf" to addDescriptive { expect, builder ->
                builder.failing
                    .withHelpOnFailureBasedOnDefinedSubject(
                        expect,
                        showOnlyIf = { it < 3 }
                    ) {
                        assertionBuilder.explanatory.withExplanation("any hint").build()
                    }
                    .withDescriptionAndRepresentation("what ever", 1)
                    .build()
            }
        ),
        SubjectLessTestData(
            "showOnlyIfSubjectDefined" to addDescriptive { expect, builder ->
                builder.failing
                    .withHelpOnFailure {
                        assertionBuilder.explanatory.withExplanation("any hint").build()
                    }
                    .showOnlyIfSubjectDefined(expect)
                    .withDescriptionAndRepresentation("what ever", 1)
                    .build()
            }
        ),
        SubjectLessTestData(
            "showBasedOnDefinedSubjectOnlyIf" to addDescriptive { expect, builder ->
                builder.failing
                    .withHelpOnFailure {
                        assertionBuilder.explanatory.withExplanation("any hint").build()
                    }
                    .showBasedOnDefinedSubjectOnlyIf(expect) { it < 3 }
                    .withDescriptionAndRepresentation("what ever", 1)
                    .build()
            }
        )
    )
}
