package ch.tutteli.atrium.specs.integration

import ch.tutteli.atrium.api.fluent.en_GB.*
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.api.verbs.internal.testfactories.ExpectTestExecutableForTests
import ch.tutteli.atrium.assertions.DescriptiveAssertion
import ch.tutteli.atrium.core.polyfills.format
import ch.tutteli.atrium.core.polyfills.fullName
import ch.tutteli.atrium.creating.Expect
import ch.tutteli.atrium.logic.utils.expectLambda
import ch.tutteli.atrium.reporting.Text
import ch.tutteli.atrium.specs.*
import ch.tutteli.atrium.specs.integration.MapLikeToContainSpecBase.Companion.separator
import ch.tutteli.atrium.specs.integration.utils.ExpectationCreatorTestData
import ch.tutteli.atrium.specs.integration.utils.ExpectationCreatorTriple
import ch.tutteli.atrium.specs.integration.utils.SubjectLessTestData
import ch.tutteli.atrium.testfactories.TestFactory
import ch.tutteli.atrium.testfactories.TestFactoryBuilder
import ch.tutteli.atrium.translations.DescriptionAnyExpectation.*
import ch.tutteli.atrium.translations.DescriptionComparableExpectation.TO_BE_GREATER_THAN
import ch.tutteli.atrium.translations.DescriptionComparableExpectation.TO_BE_LESS_THAN
import kotlin.reflect.KClass

@Suppress("FunctionName")
abstract class AbstractAnyExpectationsTest(
    private val toEqualIntSpec: Fun1<Int, Int>,
    private val toEqualDataClassSpec: Fun1<DataClass, DataClass>,
    private val toEqualNullableIntSpec: Fun1<Int?, Int?>,
    private val toEqualNullableDataClassSpec: Fun1<DataClass?, DataClass?>,
    private val notToEqualIntSpec: Fun1<Int, Int>,
    private val notToEqualDataClassSpec: Fun1<DataClass, DataClass>,
    private val notToEqualNullableIntSpec: Fun1<Int?, Int?>,
    private val notToEqualNullableDataClassSpec: Fun1<DataClass?, DataClass?>,
    private val toBeTheInstanceIntSpec: Fun1<Int, Int>,
    private val toBeTheInstanceDataClassSpec: Fun1<DataClass, DataClass>,
    private val toBeTheInstanceNullableIntSpec: Fun1<Int?, Int?>,
    private val toBeTheInstanceNullableDataClassSpec: Fun1<DataClass?, DataClass?>,
    private val notToBeTheInstanceIntSpec: Fun1<Int, Int>,
    private val notToBeTheInstanceDataClassSpec: Fun1<DataClass, DataClass>,
    private val notToBeTheInstanceNullableIntSpec: Fun1<Int?, Int?>,
    private val notToBeTheInstanceNullableDataClassSpec: Fun1<DataClass?, DataClass?>,
    private val notToEqualOneOfIntSpec: Fun2<Int, Int, Array<out Int>>,
    private val notToEqualOneOfDataClassSpec: Fun2<DataClass, DataClass, Array<out DataClass>>,
    private val notToEqualOneOfNullableIntSpec: Fun2<Int?, Int?, Array<out Int?>>,
    private val notToEqualOneOfNullableDataClassSpec: Fun2<DataClass?, DataClass?, Array<out DataClass?>>,
    private val notToEqualOneInIntSpec: Fun1<Int, Iterable<Int>>,
    private val notToEqualOneInDataClassSpec: Fun1<DataClass, Iterable<DataClass>>,
    private val notToBeNullableIntSpec: Fun1<Int?, Iterable<Int?>>,
    private val notToEqualOneInNullableDataClassSpec: Fun1<DataClass?, Iterable<DataClass?>>,
    private val becauseSpec: Fun2<String, String, Expect<String>.() -> Unit>,
    private val becauseIntSpec: Fun2<Int, String, Expect<Int>.() -> Unit>,

    private val toBeNullSpec: Fun0<Int?>,
    private val toBeNullIfNullGivenElseSpec: Fun1<Int?, (Expect<Int>.() -> Unit)?>,

    private val toBeAnInstanceOfIntFeatureSpec: Feature0<out Any?, Int>,
    private val toBeAnInstanceOfIntSpec: Feature1<out Any?, Expect<Int>.() -> Unit, Int>,

    private val toBeAnInstanceOfSuperTypeFeatureSpec: Feature0<out Any?, SuperType>,
    private val toBeAnInstanceOfSuperTypeSpec: Feature1<out Any?, Expect<SuperType>.() -> Unit, SuperType>,
    private val toBeAnInstanceOfSubTypeFeatureSpec: Feature0<out Any?, SubType>,
    private val toBeAnInstanceOfSubTypeSpec: Feature1<out Any?, Expect<SubType>.() -> Unit, SubType>,
    private val notToBeInstanceOfSuperTypeSpec: Feature0<Any, out Any?>,
    private val notToBeInstanceOfKClassSpec: Feature1<Any, KClass<*>, Any>,
    private val notToBeInstanceOfKClassesSpec: Feature2<Any, KClass<*>, Array<out KClass<*>>, Any>,

    private val notToEqualNullFeatureSpec: Feature0<Int?, Int>,
    private val notToEqualNullSpec: Feature1<Int?, Expect<Int>.() -> Unit, Int>,

    private val andPairSpec: Fun0<Int>,
    private val andLazyPairSpec: Fun1<Int, Expect<Int>.() -> Unit>
) : ExpectationFunctionBaseTest() {

    @TestFactory
    fun subjectLessTest() = subjectLessTestFactory(
        SubjectLessTestData(
            toEqualIntSpec.forSubjectLessTest(1),
            notToEqualIntSpec.forSubjectLessTest(1),
            toBeTheInstanceIntSpec.forSubjectLessTest(1),
            notToBeTheInstanceIntSpec.forSubjectLessTest(1),
            notToEqualOneOfIntSpec.forSubjectLessTest(1, emptyArray()),
            notToEqualOneInIntSpec.forSubjectLessTest(listOf(1)),
            andPairSpec.forSubjectLessTest(),
            andLazyPairSpec.forSubjectLessTest { toEqual(1) }
        ),
        SubjectLessTestData(
            toEqualNullableIntSpec.forSubjectLessTest(1),
            notToEqualNullableIntSpec.forSubjectLessTest(1),
            toBeTheInstanceNullableIntSpec.forSubjectLessTest(1),
            notToBeTheInstanceNullableIntSpec.forSubjectLessTest(1),
            notToEqualOneOfNullableIntSpec.forSubjectLessTest(1, emptyArray()),
            notToBeNullableIntSpec.forSubjectLessTest(listOf(1)),
            toBeNullSpec.forSubjectLessTest(),
            toBeAnInstanceOfIntFeatureSpec.forSubjectLessTest(),
            toBeAnInstanceOfIntSpec.forSubjectLessTest { toEqual(1) },
            notToEqualNullFeatureSpec.forSubjectLessTest(),
            notToEqualNullSpec.forSubjectLessTest { toEqual(1) },
            groupPrefix = "[nullable]"
        ),
        SubjectLessTestData(
            notToBeInstanceOfSuperTypeSpec.let {
                it.name to expectLambda<Any> { it.lambda.invoke(this) }
            },
            notToBeInstanceOfKClassSpec.let {
                it.name to expectLambda<Any> { it.lambda.invoke(this, Int::class) }
            },
            notToBeInstanceOfKClassesSpec.let {
                it.name to expectLambda<Any> { it.lambda.invoke(this, Int::class, arrayOf(Long::class, String::class)) }
            },
            groupPrefix = "[Any]"
        )
    )

    @TestFactory
    fun expectationCreatorTest() = expectationCreatorTestFactory(
        ExpectationCreatorTestData(
            1,
            andLazyPairSpec.forExpectationCreatorTest("$toEqualDescr: 1") { toEqual(1) }
        ),
        ExpectationCreatorTestData(
            1 as Int?,
            toBeNullIfNullGivenElseSpec.forExpectationCreatorTest("$toEqualDescr: 1") { toEqual(1) },
            ExpectationCreatorTriple(
                toBeAnInstanceOfIntSpec.name,
                "$toEqualDescr: 1",
                { apply { toBeAnInstanceOfIntSpec.invoke(this) { toEqual(1) } } },
                { apply { toBeAnInstanceOfIntSpec.invoke(this) {} } }),
            ExpectationCreatorTriple(
                notToEqualNullSpec.name,
                "$toEqualDescr: 1",
                { apply { notToEqualNullSpec.invoke(this) { toEqual(1) } } },
                { apply { notToEqualNullSpec.invoke(this) {} } }),
            groupPrefix = "[nullable Element]"
        )
    )

    val toBeGreaterThanDescr = TO_BE_GREATER_THAN.getDefault()
    val toBeLessThanDescr = TO_BE_LESS_THAN.getDefault()

    val indentRootBulletPoint = " ".repeat(rootBulletPoint.length)

    private fun <T : Int?> TestFactoryBuilder<ExpectTestExecutableForTests>.checkInt(
        description: String,
        expectSubject: Expect<T>,
        toEqualSpec: Fun1<T, Int>,
        notToEqualSpec: Fun1<T, Int>,
        toBeTheInstanceSpec: Fun1<T, Int>,
        notToBeTheInstanceSpec: Fun1<T, Int>,
        notToEqualOneOfSpec: Fun2<T, Int, Array<Int>>,
        notToEqualOneInSpec: Fun1<T, Iterable<Int>>
    ) {
        describe(description) {
            val toEqualFun = toEqualSpec.lambda
            val notToEqualFun = notToEqualSpec.lambda
            val toBeTheInstanceFun = toBeTheInstanceSpec.lambda
            val notToBeTheInstanceFun = notToBeTheInstanceSpec.lambda
            val notToEqualOneOfFun = notToEqualOneOfSpec.lambda
            val notToEqualOneInFun = notToEqualOneInSpec.lambda

            describe("one equals the other") {
                it("${toEqualSpec.name} does not throw") {
                    expectSubject.toEqualFun(1)
                }
                it("${toBeTheInstanceSpec.name} does not throw") {
                    expectSubject.toBeTheInstanceFun(1)
                }
                it("${notToEqualSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualFun(1)
                    }.toThrow<AssertionError> { messageToContain(NOT_TO_EQUAL.getDefault()) }
                }
                it("${notToBeTheInstanceSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToBeTheInstanceFun(1)
                    }.toThrow<AssertionError> { messageToContain(NOT_TO_BE_THE_INSTANCE.getDefault()) }
                }
            }
            describe("one does not equal the other") {
                it("${toEqualSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.toEqualFun(2)
                    }.toThrow<AssertionError> { messageToContain(TO_EQUAL.getDefault()) }
                }
                it("${notToEqualSpec.name} does not throw") {
                    expectSubject.notToEqualFun(2)
                }
                it("${toBeTheInstanceSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.toBeTheInstanceFun(2)
                    }.toThrow<AssertionError> { messageToContain(TO_BE_THE_INSTANCE.getDefault()) }
                }
                it("${notToBeTheInstanceSpec.name} does not throw") {
                    expectSubject.notToBeTheInstanceFun(2)
                }
            }
            describe("one equals only one of the others") {
                it("${notToEqualOneOfSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualOneOfFun(1, arrayOf(2))
                    }.toThrow<AssertionError> {
                        message {
                            toContainRegex(
                                "\\Q$rootBulletPoint${NOT_TO_EQUAL_ONE_IN.getDefault()}\\E:.*$separator" +
                                    "$indentRootBulletPoint${listBulletPoint}1"
                            )
                            notToContain("$listBulletPoint 2")
                        }
                    }
                }
                it("${notToEqualOneInSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualOneInFun(listOf(1, 2))
                    }.toThrow<AssertionError> {
                        message {
                            toContain(NOT_TO_EQUAL_ONE_IN.getDefault(), "${listBulletPoint}1")
                            notToContain("$listBulletPoint 2")
                        }
                    }
                }
            }
            describe("one does not equal to any of the others") {
                it("${notToEqualOneOfSpec.name} does not throw") {
                    expectSubject.notToEqualOneOfFun(2, arrayOf(3))
                }
                it("${notToEqualOneInSpec.name} does not throw") {
                    expectSubject.notToEqualOneInFun(listOf(2, 3))
                }
            }
        }
    }

    private fun <T : DataClass?> TestFactoryBuilder<ExpectTestExecutableForTests>.checkDataClass(
        description: String,
        expectSubject: Expect<T>,
        toEqualSpec: Fun1<T, DataClass>,
        notToEqualSpec: Fun1<T, DataClass>,
        toBeTheInstanceSpec: Fun1<T, DataClass>,
        notToBeTheInstanceSpec: Fun1<T, DataClass>,
        notToEqualOneOfSpec: Fun2<T, DataClass, Array<DataClass>>,
        notToEqualOneInSpec: Fun1<T, Iterable<DataClass>>,
        test: DataClass
    ) {
        val toEqualFun = toEqualSpec.lambda
        val notToEqualFun = notToEqualSpec.lambda
        val toBeTheInstanceFun = toBeTheInstanceSpec.lambda
        val notToBeTheInstanceFun = notToBeTheInstanceSpec.lambda
        val notToEqualOneOfFun = notToEqualOneOfSpec.lambda
        val notToEqualOneInFun = notToEqualOneInSpec.lambda

        describe(description) {
            describe("same") {
                it("${toEqualSpec.name} does not throw") {
                    expectSubject.toEqualFun(test)
                }
                it("${notToEqualSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualFun(test)
                    }.toThrow<AssertionError>()
                }
                it("${toBeTheInstanceSpec.name} does not throw") {
                    expectSubject.toBeTheInstanceFun(test)
                }
                it("${notToBeTheInstanceSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToBeTheInstanceFun(test)
                    }.toThrow<AssertionError>()
                }
                it("${notToEqualOneOfSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualOneOfFun(test, emptyArray())
                    }.toThrow<AssertionError> { messageToContain(NOT_TO_EQUAL_ONE_IN.getDefault()) }
                }
                it("${notToEqualOneInSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualOneInFun(listOf(test))
                    }.toThrow<AssertionError> { messageToContain(NOT_TO_EQUAL_ONE_IN.getDefault()) }
                }
            }
            describe("not same but one equals the other") {
                val other = DataClass(true)
                it("${toEqualSpec.name} does not throw") {
                    expectSubject.toEqualFun(other)
                }
                it("${notToEqualSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualFun(other)
                    }.toThrow<AssertionError>()
                }
                it("${toBeTheInstanceSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.toBeTheInstanceFun(other)
                    }.toThrow<AssertionError>()
                }
                it("${notToBeTheInstanceSpec.name} does not throw") {
                    expectSubject.notToBeTheInstanceFun(other)
                }
                it("${notToEqualOneOfSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualOneOfFun(other, emptyArray())
                    }.toThrow<AssertionError> { messageToContain(NOT_TO_EQUAL_ONE_IN.getDefault()) }
                }
                it("${notToEqualOneInSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualOneInFun(listOf(other))
                    }.toThrow<AssertionError> { messageToContain(NOT_TO_EQUAL_ONE_IN.getDefault()) }
                }
            }
            describe("one does not equal the other") {
                val other = DataClass(false)
                it("${toEqualSpec.name} does not throw") {
                    expect {
                        expectSubject.toEqualFun(other)
                    }.toThrow<AssertionError>()
                }
                it("${notToEqualSpec.name} throws AssertionError") {
                    expectSubject.notToEqualFun(other)
                }
                it("${toBeTheInstanceSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.toBeTheInstanceFun(other)
                    }.toThrow<AssertionError>()
                }
                it("${notToBeTheInstanceSpec.name} does not throw") {
                    expectSubject.notToBeTheInstanceFun(other)
                }
                it("${notToEqualOneOfSpec.name} does not throw") {
                    expectSubject.notToEqualOneOfFun(other, emptyArray())
                }
                it("${notToEqualOneInSpec.name} does not throw") {
                    expectSubject.notToEqualOneInFun(listOf(other))
                }
            }
        }
    }

    private fun <T : Any> TestFactoryBuilder<ExpectTestExecutableForTests>.checkNull(
        description: String,
        toEqualSpec: Fun1<T?, T?>,
        notToEqualSpec: Fun1<T?, T?>,
        toBeTheInstanceSpec: Fun1<T?, T?>,
        notToBeTheInstanceSpec: Fun1<T?, T?>,
        notToEqualOneOfSpec: Fun2<T?, T?, Array<T?>>,
        notToEqualOneInSpec: Fun1<T?, Iterable<T?>>,
        value: T,
        emptyArray: Array<T?>
    ) {

        val toEqualFun = toEqualSpec.lambda
        val notToEqualFun = notToEqualSpec.lambda
        val toBeTheInstanceFun = toBeTheInstanceSpec.lambda
        val notToBeTheInstanceFun = notToBeTheInstanceSpec.lambda
        val notToEqualOneOfFun = notToEqualOneOfSpec.lambda
        val notToEqualOneInFun = notToEqualOneInSpec.lambda
        val expectSubject = expect(null as T?)

        describe(description) {
            describe("one equals the other") {
                it("${toEqualSpec.name} does not throw") {
                    expectSubject.toEqualFun(null)
                }
                it("${toBeTheInstanceSpec.name} does not throw") {
                    expectSubject.toBeTheInstanceFun(null)
                }
                it("${notToEqualSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualFun(null)
                    }.toThrow<AssertionError> { messageToContain(NOT_TO_EQUAL.getDefault()) }
                }
                it("${notToBeTheInstanceSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToBeTheInstanceFun(null)
                    }.toThrow<AssertionError> { messageToContain(NOT_TO_BE_THE_INSTANCE.getDefault()) }
                }
                it("${notToEqualOneOfSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualOneOfFun(null, emptyArray)
                    }.toThrow<AssertionError> { messageToContain(NOT_TO_EQUAL_ONE_IN.getDefault()) }
                }
                it("${notToEqualOneInSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.notToEqualOneInFun(listOf(null))
                    }.toThrow<AssertionError> { messageToContain(NOT_TO_EQUAL_ONE_IN.getDefault()) }
                }
            }
            describe("one does not equal the other") {
                it("${toEqualSpec.name} throws AssertionError") {
                    expect {
                        expect(null as T?).toEqualFun(value)
                    }.toThrow<AssertionError> {
                        messageToContain(TO_EQUAL.getDefault())
                    }
                }
                it("${notToEqualSpec.name} does not throw") {
                    expectSubject.notToEqualFun(value)
                }
                it("${toBeTheInstanceSpec.name} throws AssertionError") {
                    expect {
                        expectSubject.toBeTheInstanceFun(value)
                    }.toThrow<AssertionError> { messageToContain(TO_BE_THE_INSTANCE.getDefault()) }
                }
                it("${notToBeTheInstanceSpec.name} does not throw") {
                    expectSubject.notToBeTheInstanceFun(value)
                }
                it("${notToEqualOneOfSpec.name} does not throw") {
                    expectSubject.notToEqualOneOfFun(value, emptyArray)
                }
                it("${notToEqualOneInSpec.name} does not throw") {
                    expectSubject.notToEqualOneInFun(listOf(value))
                }
            }
        }
    }

    @TestFactory
    fun toEqual_notToEqual_toBeTheInstance_notToBeTheInstance_notToEqualOneOf_notToEqualOneIn() = testFactory(
        toEqualIntSpec,
        notToEqualIntSpec,
        toBeTheInstanceIntSpec,
        notToBeTheInstanceIntSpec,
        notToEqualOneOfIntSpec,
        notToEqualOneInIntSpec
    ) {
        checkInt(
            "primitive",
            expect(1),
            toEqualIntSpec,
            notToEqualIntSpec,
            toBeTheInstanceIntSpec,
            notToBeTheInstanceIntSpec,
            notToEqualOneOfIntSpec,
            notToEqualOneInIntSpec
        )
        checkInt(
            "nullable primitive",
            expect(1 as Int?),
            toEqualNullableIntSpec,
            notToEqualNullableIntSpec,
            toBeTheInstanceNullableIntSpec,
            notToBeTheInstanceNullableIntSpec,
            notToEqualOneOfNullableIntSpec,
            notToBeNullableIntSpec
        )

        val subject = DataClass(true)
        checkDataClass(
            "class",
            expect(subject),
            toEqualDataClassSpec,
            notToEqualDataClassSpec,
            toBeTheInstanceDataClassSpec,
            notToBeTheInstanceDataClassSpec,
            notToEqualOneOfDataClassSpec,
            notToEqualOneInDataClassSpec,
            subject
        )
        checkDataClass(
            "nullable class",
            expect(subject as DataClass?),
            toEqualNullableDataClassSpec,
            notToEqualNullableDataClassSpec,
            toBeTheInstanceNullableDataClassSpec,
            notToBeTheInstanceNullableDataClassSpec,
            notToEqualOneOfNullableDataClassSpec,
            notToEqualOneInNullableDataClassSpec,
            subject
        )

        checkNull(
            "null as Int?",
            toEqualNullableIntSpec,
            notToEqualNullableIntSpec,
            toBeTheInstanceNullableIntSpec,
            notToBeTheInstanceNullableIntSpec,
            notToEqualOneOfNullableIntSpec,
            notToBeNullableIntSpec,
            2,
            emptyArray<Int?>()
        )
        checkNull(
            "null as DataClass?",
            toEqualNullableDataClassSpec,
            notToEqualNullableDataClassSpec,
            toBeTheInstanceNullableDataClassSpec,
            notToBeTheInstanceNullableDataClassSpec,
            notToEqualOneOfNullableDataClassSpec,
            notToEqualOneInNullableDataClassSpec,
            subject,
            emptyArray<DataClass?>()
        )
    }

    @TestFactory
    fun toBeNull() = testFactory(toBeNullSpec) { toBeNullFun ->

        describe("subject is null") {
            val subject: Int? = null
            it("does not throw an Exception") {
                expect(subject).toBeNullFun()
            }
        }

        describe("subject is not null") {
            val subject: Int? = 1
            val testee = expect(1 as Int?)
            val expectFun = expect {
                testee.toBeNullFun()
            }
            describe("throws an AssertionError and exception message") {
                it("contains the subject") {
                    expectFun.toThrow<AssertionError> { messageToContain(subject.toString()) }
                }
                it("contains the '${DescriptiveAssertion::description.name}' of the assertion-message - which should be '${toEqualDescr}'") {
                    expectFun.toThrow<AssertionError> { messageToContain(toEqualDescr) }
                }
                it("contains the '${DescriptiveAssertion::representation.name}' of the assertion-message") {
                    expectFun.toThrow<AssertionError> { messageToContain(Text.NULL.string) }
                }
            }
        }
    }

    @TestFactory
    fun toEqualNullableInt() = testFactory(toEqualNullableIntSpec) { toEqualFun ->

        describe("subject is null") {
            val subject: Int? = null
            it("does not throw if null is passed") {
                expect(subject).toEqualFun(null)
            }
            it("throws an AssertionError if not null is passed") {
                expect {
                    expect(subject).toEqualFun(1)
                }.toThrow<AssertionError> {
                    messageToContain(": null", "$toEqualDescr: 1")
                }
            }
        }

        describe("subject is not null") {
            val subject: Int? = 1
            it("does not throw if expected is subject") {
                expect(subject).toEqualFun(subject)
            }
            it("throws an AssertionError if null is passed") {
                expect {
                    expect(subject).toEqualFun(null)
                }.toThrow<AssertionError> {
                    messageToContain(": 1", "$toEqualDescr: null")
                }
            }
            it("throws an AssertionError if expected does not equal subject") {
                expect {
                    expect(subject).toEqualFun(2)
                }.toThrow<AssertionError> {
                    messageToContain(": 1", "$toEqualDescr: 2")
                }
            }
        }
    }

    @TestFactory
    fun toBeNullIfNullGivenElse() = testFactory(toBeNullIfNullGivenElseSpec) { toBeNullIfNullElseFun ->
        describe("subject is null") {
            val subject: Int? = null
            it("does not throw if null is passed") {
                expect(subject).toBeNullIfNullElseFun(null)
            }
            it("throws an AssertionError if not null is passed") {
                expect {
                    expect(subject).toBeNullIfNullElseFun { toEqual(1) }
                }.toThrow<AssertionError> {
                    messageToContain(": null", "$toEqualDescr: 1")
                }
            }
        }

        describe("subject is not null") {
            val subject: Int? = 1
            it("does not throw if sub assertion holds") {
                expect(subject).toBeNullIfNullElseFun { toBeLessThan(2) }
            }
            it("throws an AssertionError if sub assertion does not hold") {
                expect {
                    expect(subject).toBeNullIfNullElseFun { toBeGreaterThan(1) }
                }.toThrow<AssertionError> {
                    messageToContain(": 1", "$toBeGreaterThanDescr: 1")
                }
            }
            it("throws an AssertionError if null is passed") {
                expect {
                    expect(subject).toBeNullIfNullElseFun(null)
                }.toThrow<AssertionError> {
                    messageToContain(": 1", "$toEqualDescr: null")
                }
            }

        }
    }


    @TestFactory
    fun notToEqualNull() = testFactoryForFeatureNonFeature(
        notToEqualNullFeatureSpec, notToEqualNullSpec
    ) { name, notToEqualNullFun, hasExtraHint ->

        describe("subject is null") {
            it("$name - throws an AssertionError" + showsSubExpectationIf(hasExtraHint)) {
                expect {
                    expect(null as Int?).notToEqualNullFun { toEqual(1) }
                }.toThrow<AssertionError> {
                    messageToContain("$notToEqualNullButToBeInstanceOfDescr: ${Int::class.simpleName}")
                    if (hasExtraHint) messageToContain("$toEqualDescr: 1")
                }
            }
        }

        describe("subject is not null") {

            describe("it allows to define an assertion for the subject") {
                it("$name - does not throw if the assertion holds") {
                    expect(1 as Int?).notToEqualNullFun { toBeLessThan(2) }
                }

                it("$name - throws an AssertionError if the assertion does not hold") {
                    expect {
                        expect(1 as Int?).notToEqualNullFun { toBeLessThan(0) }
                    }.toThrow<AssertionError> {
                        messageToContain("$toBeLessThanDescr: 0")
                    }
                }
            }
            describe("it allows to define multiple assertions for the subject") {
                it("$name - does not throw if the assertions hold") {
                    expect(1 as Int?).notToEqualNullFun { toBeGreaterThan(0); toBeLessThan(2) }
                }

                it("$name - throws an AssertionError if one assertion does not hold") {
                    expect {
                        val i: Int? = 1
                        expect(i).notToEqualNullFun { toBeGreaterThan(2); toBeLessThan(5) }
                    }.toThrow<AssertionError> {
                        message {
                            toContain(toBeGreaterThanDescr)
                            notToContain(toBeLessThanDescr)
                        }
                    }
                }

                it("$name - throws an AssertionError if both assertions do not hold " + (if (hasExtraHint) "and contains both messages" else "and contains only first message")) {
                    expect {
                        val i: Int? = 1
                        expect(i).notToEqualNullFun { toBeGreaterThan(2); toBeLessThan(0) }
                    }.toThrow<AssertionError> {
                        messageToContain(toBeGreaterThanDescr)
                        if (hasExtraHint) messageToContain(toBeLessThanDescr)
                    }
                }
            }
        }

        describe("in a feature assertion and subject is null") {
            it("$name - throws an AssertionError" + showsSubExpectationIf(hasExtraHint)) {
                class A(val i: Int? = null)
                expect {
                    expect(A()).feature(A::i).notToEqualNullFun { toEqual(1) }
                }.toThrow<AssertionError> {
                    messageToContain(
                        A::class.simpleName!!,
                        "$notToEqualNullButToBeInstanceOfDescr: ${Int::class.simpleName}"
                    )
                    if (hasExtraHint) messageToContain("$toEqualDescr: 1")
                }
            }

            it("$name - throws an AssertionError which contains subsequent expectations") {
                class A(val i: Int? = null)
                expect {
                    expect(A()).feature(A::i).notToEqualNull { toBeLessThan(1) }
                }.toThrow<AssertionError> {
                    messageToContain(
                        A::class.simpleName!!,
                        "$notToEqualNullButToBeInstanceOfDescr: ${Int::class.simpleName}",
                        //TODO 2.1.0 check if kotlin bug is fixed by now and use $toBeLessThanDescr
                        // see https://youtrack.jetbrains.com/issue/KT-63052
                        "${TO_BE_LESS_THAN.getDefault()}: 1"
                    )
                }
            }
        }
    }

    @TestFactory
    fun toBeAnInstanceOfInt() = testFactoryForFeatureNonFeature<Any?, Int>(
        toBeAnInstanceOfIntFeatureSpec, toBeAnInstanceOfIntSpec
    ) { name, toBeAnInstanceOfIntFun, hasExtraHint ->

        describe("subject is not in type hierarchy") {
            it("$name - throws an AssertionError" + showsSubExpectationIf(hasExtraHint)) {
                expect {
                    expect("hello" as Any?).toBeAnInstanceOfIntFun { toEqual(1) }
                }.toThrow<AssertionError> {
                    messageToContain("$toBeAnInstanceOfDescr: ${Int::class.simpleName}")
                    if (hasExtraHint) messageToContain("$toEqualDescr: 1")
                }
            }
        }


        describe("subject is the same type") {
            describe("it allows to perform sub assertions") {
                it("$name - does not throw if it holds") {
                    expect(1 as Any?).toBeAnInstanceOfIntFun { toBeLessThan(2) }
                }

                val expectedLessThan = 2
                val actualValue: Any? = 5
                it("$name - throws if it does not hold") {
                    expect {
                        expect(actualValue).toBeAnInstanceOfIntFun { toBeLessThan(expectedLessThan) }
                    }.toThrow<AssertionError> {
                        messageToContain(actualValue as Any, toBeLessThanDescr, expectedLessThan)
                    }
                }
            }
        }
    }

    @TestFactory
    fun toBeAnInstanceOfSuperType() = testFactoryForFeatureNonFeature<Any?, SuperType>(
        toBeAnInstanceOfSuperTypeFeatureSpec, toBeAnInstanceOfSuperTypeSpec
    ) { name, toBeAnInstanceOfSuperTypeFun, _ ->

        describe("subject is a subtype") {
            describe("it allows to perform sub assertions") {
                it("$name - does not throw if it holds") {
                    val subject = SubType()
                    expect(subject as Any?).toBeAnInstanceOfSuperTypeFun { toBeTheInstance(subject) }
                }

                it("$name - throws if it does not hold") {
                    val subject = SubType()
                    val otherSubType = SubType()
                    expect {
                        expect(subject as Any?).toBeAnInstanceOfSuperTypeFun { toBeTheInstance(otherSubType) }
                    }.toThrow<AssertionError> {
                        messageToContain(
                            subject.toString(),
                            TO_BE_THE_INSTANCE.getDefault(),
                            otherSubType.toString()
                        )
                    }
                }
            }
        }
    }

    @TestFactory
    fun toBeAnInstanceOfSubType() = testFactoryForFeatureNonFeature<Any?, SubType>(
        toBeAnInstanceOfSubTypeFeatureSpec, toBeAnInstanceOfSubTypeSpec
    ) { name, toBeAnInstanceOfSubTypeFun, hasExtraHint ->

        describe("subject is a supertype") {
            it("$name - throws an AssertionError" + showsSubExpectationIf(hasExtraHint)) {

                expect {
                    expect(SuperType() as Any?).toBeAnInstanceOfSubTypeFun { toBeTheInstance(SubType()) }
                }.toThrow<AssertionError> {
                    messageToContain(
                        SuperType::class.fullName,
                        TO_BE_AN_INSTANCE_OF.getDefault(), SubType::class.fullName
                    )
                    if (hasExtraHint) messageToContain(TO_BE_THE_INSTANCE.getDefault())
                }
            }
        }
    }

    @TestFactory
    fun notToBeInstanceOf() = testFactory(
        notToBeInstanceOfSuperTypeSpec, notToBeInstanceOfKClassSpec, notToBeInstanceOfKClassesSpec
    ) {
        val notToBeInstanceOfSuperTypeFun = notToBeInstanceOfSuperTypeSpec.lambda
        val notToBeInstanceOfKClassFun = notToBeInstanceOfKClassSpec.lambda
        val notToBeInstanceOfKClassesFun = notToBeInstanceOfKClassesSpec.lambda
        describe("subject is not in type hierarchy") {
            it("${notToBeInstanceOfSuperTypeSpec.name} -- does not throw") {
                expect(1 as Any).notToBeInstanceOfSuperTypeFun()
            }
            it("${notToBeInstanceOfKClassSpec.name} -- does not throw") {
                expect(1 as Any).notToBeInstanceOfKClassFun(String::class)
            }
            it("${notToBeInstanceOfKClassesSpec.name} -- does not throw") {
                // on JS every Int is also an instance of Double (both are Number at runtime), hence use a String subject
                expect("hello" as Any).notToBeInstanceOfKClassesFun(Int::class, arrayOf(Long::class, Double::class))
            }
        }

        describe("subject is the same type") {
            it("${notToBeInstanceOfSuperTypeSpec.name} -- throws") {
                expect {
                    expect(SuperType() as Any).notToBeInstanceOfSuperTypeFun()
                }.toThrow<AssertionError> {
                    message {
                        toContain(NOT_TO_BE_AN_INSTANCE_OF.getDefault())
                        toContain(SuperType::class.simpleName!!)
                    }
                }
            }
            it("${notToBeInstanceOfKClassSpec.name} -- throws") {
                expect {
                    expect(SuperType() as Any).notToBeInstanceOfKClassFun(SuperType::class)
                }.toThrow<AssertionError> {
                    message {
                        toContain(NOT_TO_BE_AN_INSTANCE_OF.getDefault())
                        toContain(SuperType::class.simpleName!!)
                    }
                }
            }
            it("${notToBeInstanceOfKClassesSpec.name} -- throws if first type is SuperType") {
                expect {
                    expect(SuperType() as Any).notToBeInstanceOfKClassesFun(
                        SuperType::class,
                        arrayOf(Long::class, Double::class)
                    )
                }.toThrow<AssertionError> {
                    message {
                        toContain(NOT_TO_BE_AN_INSTANCE_OF.getDefault())
                        toContain(SuperType::class.simpleName!!)
                        notToContain(Long::class.simpleName!!)
                        notToContain(Double::class.simpleName!!)
                    }
                }
            }
            it("${notToBeInstanceOfKClassesSpec.name} -- throws if one of the other types is SuperType") {
                expect {
                    expect(SuperType() as Any).notToBeInstanceOfKClassesFun(
                        Int::class,
                        arrayOf(Long::class, SuperType::class)
                    )
                }.toThrow<AssertionError> {
                    message {
                        toContain(NOT_TO_BE_AN_INSTANCE_OF.getDefault())
                        toContain(SuperType::class.simpleName!!)
                        notToContain(Int::class.simpleName!!)
                        notToContain(Long::class.simpleName!!)
                    }
                }
            }
        }

        describe("subject is a subtype") {
            it("${notToBeInstanceOfSuperTypeSpec.name} -- throws") {
                expect {
                    expect(SubType() as Any).notToBeInstanceOfSuperTypeFun()
                }.toThrow<AssertionError> {
                    message {
                        toContain(NOT_TO_BE_AN_INSTANCE_OF.getDefault())
                        toContain(SuperType::class.simpleName!!)
                    }
                }
            }
            it("${notToBeInstanceOfKClassSpec.name} -- throws") {
                expect {
                    expect(SubType() as Any).notToBeInstanceOfKClassFun(SuperType::class)
                }.toThrow<AssertionError> {
                    message {
                        toContain(NOT_TO_BE_AN_INSTANCE_OF.getDefault())
                        toContain(SuperType::class.simpleName!!)
                    }
                }
            }
            it("${notToBeInstanceOfKClassesSpec.name} -- throws if first type is a subtype") {
                expect {
                    expect(SubType() as Any).notToBeInstanceOfKClassesFun(
                        SuperType::class,
                        arrayOf(Long::class, Double::class)
                    )
                }.toThrow<AssertionError> {
                    message {
                        toContain(NOT_TO_BE_AN_INSTANCE_OF.getDefault())
                        toContain(SuperType::class.simpleName!!)
                        notToContain(Long::class.simpleName!!)
                        notToContain(Double::class.simpleName!!)
                    }
                }
            }
            it("${notToBeInstanceOfKClassesSpec.name} -- throws if one of the other types is a subtype ") {
                expect {
                    expect(SubType() as Any).notToBeInstanceOfKClassesFun(
                        Int::class,
                        arrayOf(SuperType::class, Double::class)
                    )
                }.toThrow<AssertionError> {
                    message {
                        toContain(NOT_TO_BE_AN_INSTANCE_OF.getDefault())
                        toContain(SuperType::class.simpleName!!)
                        notToContain(Int::class.simpleName!!)
                        notToContain(Long::class.simpleName!!)
                    }
                }
            }

            it("${notToBeInstanceOfKClassesSpec.name} -- throws and lists all types which violates the expectation") {
                expect {
                    expect(SubType() as Any).notToBeInstanceOfKClassesFun(
                        SuperInterface::class,
                        arrayOf(Double::class, SuperType::class, SubType::class, Long::class)
                    )
                }.toThrow<AssertionError> {
                    message {
                        toContain(NOT_TO_BE_AN_INSTANCE_OF.getDefault())
                        toContain(SuperInterface::class.simpleName!!)
                        toContain(SuperType::class.simpleName!!)
                        toContain(SubType::class.simpleName!!)
                        notToContain(Double::class.simpleName!!)
                        notToContain(Long::class.simpleName!!)
                    }
                }
            }
        }

        describe("subject is a supertype") {
            it("${notToBeInstanceOfSuperTypeSpec.name} -- does not throw") {
                expect(object : SuperInterface {} as Any).notToBeInstanceOfSuperTypeFun()
            }
            it("${notToBeInstanceOfKClassSpec.name} -- does not throw") {
                expect(object : SuperInterface {} as Any).notToBeInstanceOfKClassFun(SuperType::class)
            }
            it("${notToBeInstanceOfKClassesSpec.name} -- does not throw") {
                expect(object : SuperInterface {} as Any).notToBeInstanceOfKClassesFun(
                    SubType::class,
                    arrayOf(Long::class, Double::class)
                )
            }
        }
    }

    @TestFactory
    fun propertyAnd() = testFactory(andPairSpec) { andFun ->
        it("returns the same container") {
            val container = expect(1)
            expect(container.andFun()).toEqual(container)
        }
    }

    @TestFactory
    fun andLazyGroup() = testFactory(andLazyPairSpec) { andLazyFun ->
        it("returns the same container") {
            val container = expect(1)
            expect(container.andLazyFun { toEqual(1) }).toEqual(container)
        }
    }

    @TestFactory
    fun because() = testFactory(becauseSpec, becauseIntSpec) {
        val becauseFun = becauseSpec.lambda
        val becauseIntFun = becauseIntSpec.lambda

        fun Expect<String>.containsBecause(reason: String) =
            toContain.exactly(1).value("$separator${informationBulletPoint}${BECAUSE.getDefault().format(reason)}")

        it("the test on the supplied subject is not throwing an assertion error") {
            expect("filename")
                .becauseFun("? is not allowed in file names on Windows") {
                    notToContain("?")
                }
        }

        it("provoke the failing of one assertion") {
            expect {
                expect("filename?")
                    .becauseFun("? is not allowed in file names on Windows") {
                        notToContain("?")
                        toStartWith("f")
                    }
            }.toThrow<AssertionError> {
                message {
                    containsBecause("? is not allowed in file names on Windows")
                }
            }
        }

        it("provoke the failing of two assertions") {
            expect {
                expect(21)
                    .becauseIntFun("we use the definition that teens are between 12 and 18 years old") {
                        toBeGreaterThanOrEqualTo(12)
                        toBeLessThan(18)
                        notToEqualOneOf(21)
                    }
            }.toThrow<AssertionError> {
                message {
                    containsBecause("we use the definition that teens are between 12 and 18 years old")
                }
            }
        }
    }
}

data class DataClass(val isWhatever: Boolean)
interface SuperInterface
open class SuperType : SuperInterface
class SubType : SuperType()
