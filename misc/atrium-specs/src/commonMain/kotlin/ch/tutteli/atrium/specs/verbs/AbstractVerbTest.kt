package ch.tutteli.atrium.specs.verbs

import ch.tutteli.atrium.api.fluent.en_GB.*
import ch.tutteli.atrium.api.verbs.internal.testfactories.ExpectTestExecutableForTests
import ch.tutteli.atrium.core.polyfills.fullName
import ch.tutteli.atrium.creating.ErrorMessages
import ch.tutteli.atrium.creating.Expect
import ch.tutteli.atrium.creating.ExpectGrouping
import ch.tutteli.atrium.logic._logic
import ch.tutteli.atrium.logic.changeSubject
import ch.tutteli.atrium.logic.creating.RootExpectBuilder
import ch.tutteli.atrium.specs.*
import ch.tutteli.atrium.specs.AssertionVerb
import ch.tutteli.atrium.specs.integration.ExpectationFunctionBaseTest
import ch.tutteli.atrium.testfactories.TestFactory
import ch.tutteli.atrium.testfactories.TestFactoryBuilder
import ch.tutteli.atrium.translations.DescriptionAnyExpectation.TO_BE_AN_INSTANCE_OF
import ch.tutteli.atrium.translations.DescriptionComparableExpectation
import ch.tutteli.atrium.translations.DescriptionComparableExpectation.TO_BE_GREATER_THAN
import ch.tutteli.atrium.translations.DescriptionComparableExpectation.TO_BE_LESS_THAN

@Suppress("FunctionName")
abstract class AbstractVerbTest(
    private val forNonNullableSpec: Pair<String, (subject: Int) -> Expect<Int>>,
    private val forNonNullableCreatorSpec: Pair<String, (subject: Int, assertionCreator: Expect<Int>.() -> Unit) -> Expect<Int>>,
    private val forNullableSpec: Pair<String, (subject: Int?) -> Expect<Int?>>,
    private val forThrowableSpec: Pair<String, (act: () -> Any?) -> Expect<() -> Any?>>,
    private val forGroupingSpec: Pair<String, (description: String, groupingActions: ExpectGrouping.() -> Unit) -> ExpectGrouping>,
    private val createSubGroupSpec: Pair<String, ExpectGrouping.(description: String, groupingActions: ExpectGrouping.() -> Unit) -> ExpectGrouping>,
    private val createSubExpectSpec: Pair<String, ExpectGrouping.(subject: Int) -> Expect<Int>>
) : ExpectationFunctionBaseTest() {

    @TestFactory
    fun assertionVerb_which_immediately_evaluates_assertions() = testFactory(forNonNullableSpec) { assertionVerb ->
        testNonNullableSubject { assertionVerb(it) }
    }

    @TestFactory
    fun assertionVerb_which_lazily_evaluates_assertions() = testFactory(forNonNullableCreatorSpec) { assertionVerb ->

        describe("the assertions hold") {
            it("does not throw an exception") {
                assertionVerb(1) { toEqual(1) }
            }
            describe("a subsequent assertion holds") {
                it("does not throw an exception") {
                    assertionVerb(1) { toEqual(1) }.toBeLessThan(2)
                }
            }
            describe("a subsequent group of assertions hold") {
                it("does not throw an exception") {
                    assertionVerb(1) { toEqual(1) }.and { toBeLessThan(2) }
                }
            }
            describe("a subsequent assertion fails") {
                it("throws an AssertionError") {
                    assert {
                        assertionVerb(1) { toEqual(1) }.toBeLessThan(1)
                    }.toThrow<AssertionError> {
                        message {
                            toContain("${TO_BE_LESS_THAN.getDefault()}: 1")
                            notToContain(toEqualDescr)
                        }
                    }
                }
            }

            describe("multiple assertions of a subsequent group of assertion fails") {
                it("evaluates all assertions and then throws an AssertionError, reporting only failing") {
                    assert {
                        assertionVerb(1) { toEqual(1) }.and { toBeLessThan(0); toEqual(1); toBeGreaterThan(2) }
                    }.toThrow<AssertionError> {
                        message {
                            toContain(
                                ": 1",
                                "${TO_BE_LESS_THAN.getDefault()}: 0",
                                "${TO_BE_GREATER_THAN.getDefault()}: 2"
                            )
                            notToContain(toEqualDescr)
                        }
                    }
                }
            }
        }

        describe("one assertion fails") {
            it("evaluates all assertions and then throws an AssertionError") {
                assert {
                    assertionVerb(1) {
                        toBeLessThan(0)
                        toBeGreaterThan(2)
                    }
                }.toThrow<AssertionError> {
                    message {
                        toContain(": 1")
                        toContain("${TO_BE_LESS_THAN.getDefault()}: 0")
                        toContain("${TO_BE_GREATER_THAN.getDefault()}: 2")
                    }
                }
            }
        }
    }

    @TestFactory
    fun assertionVerb_which_supports_nullable_subjects() = testFactory(forNullableSpec) { assertionVerb ->

        describe("subject is null") {
            it("does not throw an exception when calling $toEqualDescr(`null`)") {
                assertionVerb(null).toEqual(null)
            }
            it("throws an AssertionError when calling notToEqualNull") {
                assert {
                    assertionVerb(null).notToEqualNull { toEqual(1) }
                }.toThrow<AssertionError> {
                    messageToContain(
                        notToEqualNullButToBeInstanceOfDescr,
                        "Int", "$toEqualDescr: 1"
                    )
                }
            }
        }
        describe("subject is not null") {
            testNonNullableSubject { subject -> assertionVerb(subject)._logic.changeSubject.unreported { it!! } }
        }
    }

    @TestFactory
    fun assertionVerb_which_deals_with_exceptions() = testFactory(forThrowableSpec) { assertionVerb ->

        describe("an IllegalArgumentException occurs") {
            it("does not throw an exception expecting an IllegalArgumentException") {
                assertionVerb {
                    throw IllegalArgumentException("hello")
                }.toThrow<IllegalArgumentException> {
                    message.toEqual("hello")
                }
            }
            it("throws an AssertionError when expecting an UnsupportedOperationException") {
                assert {
                    assertionVerb {
                        throw IllegalArgumentException()
                    }.toThrow<UnsupportedOperationException> {}
                }.toThrow<AssertionError> {
                    messageToContain(
                        TO_BE_AN_INSTANCE_OF.getDefault(),
                        IllegalArgumentException::class.fullName,
                        UnsupportedOperationException::class.fullName
                    )
                }
            }
        }
    }

    @TestFactory
    fun assertionVerb_which_creates_an_ExpectGrouping() =
        testFactory(forGroupingSpec, createSubGroupSpec, createSubExpectSpec) {
            val assertionVerb = forGroupingSpec.lambda
            val group = createSubGroupSpec.lambda
            val expect = createSubExpectSpec.lambda
            describe("no expect defined via ${createSubExpectSpec.name}") {
                it("nothing defined throws and reports missing expect") {
                    assert {
                        assertionVerb("group description") {}
                    }.toThrow<AssertionError> {
                        message {
                            toContain(
                                "group description:",
                                ErrorMessages.AT_LEAST_ONE_EXPECTATION_DEFINED.getDefault() + ": false",
                                ErrorMessages.FORGOT_DO_DEFINE_EXPECTATION.getDefault(),
                                ErrorMessages.HINT_AT_LEAST_ONE_EXPECTATION_DEFINED.getDefault()
                            )
                        }
                    }

                }
                it("only groups defined throws and reports each group with a missing expect") {
                    assert {
                        assertionVerb("group description") {
                            group("without expect") {}

                            group("with expect") {
                                expect(2).toEqual(2)
                            }

                            group("another without") {}
                        }
                    }.toThrow<AssertionError> {
                        message {
                            toContain(
                                "without expect",
                                "another without"
                            )
                            toContain.exactly(2).values(
                                ErrorMessages.AT_LEAST_ONE_EXPECTATION_DEFINED.getDefault() + ": false",
                                ErrorMessages.FORGOT_DO_DEFINE_EXPECTATION.getDefault(),
                                ErrorMessages.HINT_AT_LEAST_ONE_EXPECTATION_DEFINED.getDefault()
                            )
                            notToContain("with expect")
                        }
                    }
                }
            }

            describe("the first expect holds") {
                it("does not throw an exception") {
                    assertionVerb("my lovely expectations") {
                        expect(1).toEqual(1)
                    }
                }
                describe("a subsequent expect holds") {
                    it("does not throw an exception") {
                        assertionVerb("my lovely expectations") {
                            expect(1).toEqual(1)
                            expect(0).toBeLessThan(2)
                        }
                    }
                }
                describe("a subsequent group of expect hold") {
                    it("does not throw an exception") {
                        assertionVerb("my lovely expectations") {
                            expect(1).toEqual(1)
                            group("some group") {
                                expect(1).toBeLessThan(2)
                            }
                        }
                    }
                }
                describe("a subsequent expect fails") {
                    it("throws an AssertionError") {
                        assert {
                            assertionVerb("my lovely expectations") {
                                expect(1).toEqual(1)
                                expect(1).toBeLessThan(1)
                            }
                        }.toThrow<AssertionError> {
                            message {
                                toContain("${TO_BE_LESS_THAN.getDefault()}: 1")
                                notToContain(toEqualDescr)
                            }
                        }
                    }
                }

                describe("multiple subsequent expect/group fail") {
                    it("evaluates all and then throws an AssertionError, reporting only failing") {
                        assert {
                            assertionVerb("my lovely expectations") {
                                expect(1).toEqual(1) // holds
                                expect(2).toEqual(3)
                                group("verifying Xy") {
                                    expect(4).toBeLessThan(0)
                                    expect(5).toEqual(6)
                                    expect(7).toBeGreaterThan(1) // holds
                                }
                                expect(8).toEqual(9)
                            }
                        }.toThrow<AssertionError> {
                            message {
                                toContain(
                                    ": 2",
                                    "$toEqualDescr: 3",
                                    "# verifying Xy",
                                    ": 4",
                                    "${TO_BE_LESS_THAN.getDefault()}: 0",
                                    ": 5",
                                    "$toEqualDescr: 6",

                                    ": 8",
                                    "$toEqualDescr: 9",
                                )
                                notToContain(
                                    ": 1",
                                    "$toEqualDescr: 1",
                                    ": 7",
                                    "${TO_BE_GREATER_THAN.getDefault()}: 1",
                                )
                            }
                        }
                    }
                }
            }
        }

}

private fun TestFactoryBuilder<ExpectTestExecutableForTests>.testNonNullableSubject(assertionVerb: (Int) -> Expect<Int>) {
    it("does not throw an exception in case the assertion holds") {
        assertionVerb(1).toEqual(1)
    }
    it("throws an AssertionError as soon as one assertion fails") {
        assert {
            assertionVerb(1).toBeLessThanOrEqualTo(10).and.toBeLessThanOrEqualTo(0).and.toBeGreaterThanOrEqualTo(2)
        }.toThrow<AssertionError> {
            message {
                toContain(": 1")
                toContain("${DescriptionComparableExpectation.TO_BE_LESS_THAN_OR_EQUAL_TO.getDefault()}: 0")
                notToContain("${DescriptionComparableExpectation.TO_BE_GREATER_THAN_OR_EQUAL_TO.getDefault()}: 2")
            }
        }
    }
}


// does not make sense to test the verbs with the verbs themselves. Thus, we create our own assertion verb here
private fun <R> assert(act: () -> R): Expect<() -> R> =
    RootExpectBuilder.forSubject(act)
        .withVerb(AssertionVerb.EXPECT_THROWN)
        .withoutOptions()
        .build()
