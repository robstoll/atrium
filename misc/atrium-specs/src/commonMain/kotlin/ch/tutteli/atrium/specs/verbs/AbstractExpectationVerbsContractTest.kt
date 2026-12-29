package ch.tutteli.atrium.specs.verbs

import ch.tutteli.atrium.api.fluent.en_GB.message
import ch.tutteli.atrium.api.fluent.en_GB.messageToContain
import ch.tutteli.atrium.api.fluent.en_GB.toContain
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.fluent.en_GB.toThrow
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.creating.ErrorMessages
import ch.tutteli.atrium.creating.ExpectationVerbs
import ch.tutteli.atrium.specs.toEqualDescr
import ch.tutteli.atrium.testfactories.TestFactory

@Suppress("FunctionName")
abstract class AbstractExpectationVerbsContractTest(
    private val verbs: ExpectationVerbs
) {

    @TestFactory
    fun expect_subject() = testFactory {
        describe("fun `expect(subject)`") {
            it("does not throw if the expectation appended to the returned Expect holds") {
                verbs.expect(1).toEqual(1)
            }
            it("throws an AssertionError if the expectation appended to the returned Expect fails") {
                expect {
                    verbs.expect(1).toEqual(2)
                }.toThrow<AssertionError> { messageToContain("$toEqualDescr: 2") }
            }
        }
    }

    @TestFactory
    fun expect_subject_expectationCreator() = testFactory {
        describe("fun `expect(subject, expectationCreator)`") {
            it("evaluates the expectations the expectationCreator creates") {
                expect {
                    verbs.expect(1) { toEqual(2) }
                }.toThrow<AssertionError> { messageToContain(toEqualDescr) }
            }
            it("does not throw if the expectations the expectationCreator creates hold") {
                verbs.expect(1) { toEqual(1) }
            }
        }
    }

    @TestFactory
    fun expectGrouped_without_description() = testFactory {
        describe("fun `expectGrouped`") {
            it("uses defaultExpectGroupDescription as description and reports the missing expectation") {
                expect {
                    verbs.expectGrouped { }
                }.toThrow<AssertionError> {
                    message {
                        toContain(verbs.defaultExpectGroupDescription + ":")
                        toContain(ErrorMessages.AT_LEAST_ONE_EXPECTATION_DEFINED.getDefault() + ": false")
                    }
                }
            }
        }
    }

    @TestFactory
    fun expectGrouped_with_description() = testFactory {
        describe("fun `expectGrouped(description, groupingActions)`") {
            it("uses the given description for the group and reports the missing expectation") {
                expect {
                    verbs.expectGrouped("my group") { }
                }.toThrow<AssertionError> {
                    message {
                        toContain("my group:")
                        toContain(ErrorMessages.AT_LEAST_ONE_EXPECTATION_DEFINED.getDefault() + ": false")
                    }
                }
            }
            it("evaluates the expectations defined within the group") {
                verbs.expectGrouped("my group") {
                    verbs.expectInExpectGrouped(this, 1) { toEqual(1) }
                }
            }
        }
    }

    @TestFactory
    fun expectInExpectGrouped_subject() = testFactory {
        describe("fun `expectInExpectGrouped(expectGrouping, subject)`") {
            it("appends expectations for the subject to the group") {
                expect {
                    verbs.expectGrouped("my group") {
                        verbs.expectInExpectGrouped(this, 1).toEqual(2)
                    }
                }.toThrow<AssertionError> { messageToContain("$toEqualDescr: 2") }
            }
        }
    }

    @TestFactory
    fun expectInExpectGrouped_subject_expectationCreator() = testFactory {
        describe("fun `expectInExpectGrouped(expectGrouping, subject, expectationCreator)`") {
            it("evaluates the expectations the expectationCreator creates") {
                expect {
                    verbs.expectGrouped("my group") {
                        verbs.expectInExpectGrouped(this, 1) { toEqual(2) }
                    }
                }.toThrow<AssertionError> { messageToContain(toEqualDescr) }
            }
        }
    }
}
