package ch.tutteli.atrium.specs.integration

import ch.tutteli.atrium.api.fluent.en_GB.*
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.api.verbs.internal.testfactories.ExpectTestExecutableForTests
import ch.tutteli.atrium.creating.ErrorMessages
import ch.tutteli.atrium.creating.Expect
import ch.tutteli.atrium.logic.utils.expectLambda
import ch.tutteli.atrium.specs.*
import ch.tutteli.atrium.testfactories.TestFactory
import ch.tutteli.atrium.testfactories.TestFactoryBuilder

@Suppress("UNUSED_PARAMETER")
data class TestData(val nonNullValue: String, val nullableValue: Int?) {
    fun return0() = nonNullValue
    fun return1(arg1: String) = nonNullValue
    fun return2(arg1: String, arg2: Int?) = nonNullValue
    fun return3(arg1: String, arg2: Int?, arg3: Boolean) = nonNullValue
    fun return4(arg1: String, arg2: Int?, arg3: Boolean, arg4: Double) = nonNullValue
    fun return5(arg1: String, arg2: Int?, arg3: Boolean, arg4: Double, arg5: Char) = nonNullValue
    fun returnNullable0() = nullableValue
    fun returnNullable1(arg1: String) = nullableValue
    fun returnNullable2(arg1: String, arg2: Int?) = nullableValue
    fun returnNullable3(arg1: String, arg2: Int?, arg3: Boolean) = nullableValue
    fun returnNullable4(arg1: String, arg2: Int?, arg3: Boolean, arg4: Double) = nullableValue
    fun returnNullable5(arg1: String, arg2: Int?, arg3: Boolean, arg4: Double, arg5: Char) = nullableValue
}
typealias F = Expect<TestData>.() -> Unit

@Suppress("FunctionName")
abstract class AbstractFeatureExpectationsTest(

    private val propertyImmediate: F,
    private val propertyLazy: F,
    private val f0Immediate: F,
    private val f1Immediate: F,
    private val f2Immediate: F,
    private val f3Immediate: F,
    private val f4Immediate: F,
    private val f5Immediate: F,
    private val f0Lazy: F,
    private val f1Lazy: F,
    private val f2Lazy: F,
    private val f3Lazy: F,
    private val f4Lazy: F,
    private val f5Lazy: F,

    private val propertyNullableDoesNotHold: F,
    private val f0NullableDoesNotHold: F,
    private val f1NullableDoesNotHold: F,
    private val f2NullableDoesNotHold: F,
    private val f3NullableDoesNotHold: F,
    private val f4NullableDoesNotHold: F,
    private val f5NullableDoesNotHold: F,

    private val propertyNullableHolds: F,
    private val f0NullableHolds: F,
    private val f1NullableHolds: F,
    private val f2NullableHolds: F,
    private val f3NullableHolds: F,
    private val f4NullableHolds: F,
    private val f5NullableHolds: F,

    private val itsLazyWithNestedImmediate: F,
    private val itsLazyWithNestedLazy: F,

    private val propertyEmptyAssertionCreator: F,
    private val f0EmptyAssertionCreator: F,
    private val f1EmptyAssertionCreator: F,
    private val f2EmptyAssertionCreator: F,
    private val f3EmptyAssertionCreator: F,
    private val f4EmptyAssertionCreator: F,
    private val f5EmptyAssertionCreator: F,

    private val isAbleToEvaluateDescription: Boolean,
    private val additionalContentInException: String? = null,
    private val return0ImmediateFeatureInfo: String = "${TestData::return0.name}()",
    private val return1ImmediateFeatureInfo: String = "${TestData::return1.name}(\"a\")",
    private val return2ImmediateFeatureInfo: String = "${TestData::return2.name}(\"a\", 1)",
    private val return3ImmediateFeatureInfo: String = "${TestData::return3.name}(\"a\", 1, true)",
    private val return4ImmediateFeatureInfo: String = "${TestData::return4.name}(\"a\", 1, true, 1.2)",
    private val return5ImmediateFeatureInfo: String = "${TestData::return5.name}(\"a\", 1, true, 1.2, 'b')",
    private val return0LazyFeatureInfo: String = "${TestData::return0.name}()",
    private val return1LazyFeatureInfo: String = "${TestData::return1.name}(\"a\")",
    private val return2LazyFeatureInfo: String = "${TestData::return2.name}(\"a\", 1)",
    private val return3LazyFeatureInfo: String = "${TestData::return3.name}(\"a\", 1, true)",
    private val return4LazyFeatureInfo: String = "${TestData::return4.name}(\"a\", 1, true, 1.2)",
    private val return5LazyFeatureInfo: String = "${TestData::return5.name}(\"a\", 1, true, 1.2, 'b')",

    private val return0NullableFeatureInfo: String = "${TestData::returnNullable0.name}()",
    private val return1NullableFeatureInfo: String = "${TestData::returnNullable1.name}(\"a\")",
    private val return2NullableFeatureInfo: String = "${TestData::returnNullable2.name}(\"a\", 1)",
    private val return3NullableFeatureInfo: String = "${TestData::returnNullable3.name}(\"a\", 1, true)",
    private val return4NullableFeatureInfo: String = "${TestData::returnNullable4.name}(\"a\", 1, true, 1.2)",
    private val return5NullableFeatureInfo: String = "${TestData::returnNullable5.name}(\"a\", 1, true, 1.2, 'b')",

    private val lazyWithNestedImmediateFeatureInfo: String = "length",
    private val lazyWithNestedLazyFeatureInfo: String = "length"
) : ExpectationFunctionBaseTest() {

    //@formatter:off
    private val functions = arrayOf(
        Triple("property immediate", propertyImmediate, TestData::nonNullValue.name),
        Triple("property lazy", propertyLazy, TestData::nonNullValue.name),
        Triple("fun without arguments and immediate", f0Immediate, return0ImmediateFeatureInfo),
        Triple("fun with 1 argument and immediate", f1Immediate, return1ImmediateFeatureInfo),
        Triple("fun with 2 arguments and immediate", f2Immediate, return2ImmediateFeatureInfo),
        Triple("fun with 3 arguments and immediate", f3Immediate, return3ImmediateFeatureInfo),
        Triple("fun with 4 arguments and immediate", f4Immediate, return4ImmediateFeatureInfo),
        Triple("fun with 5 arguments and immediate", f5Immediate, return5ImmediateFeatureInfo),
        Triple("fun without arguments and lazy", f0Lazy, return0LazyFeatureInfo),
        Triple("fun with 1 argument and lazy", f1Lazy, return1LazyFeatureInfo),
        Triple("fun with 2 arguments and lazy", f2Lazy, return2LazyFeatureInfo),
        Triple("fun with 3 arguments and lazy", f3Lazy, return3LazyFeatureInfo),
        Triple("fun with 4 arguments and lazy", f4Lazy, return4LazyFeatureInfo),
        Triple("fun with 5 arguments and lazy", f5Lazy, return5LazyFeatureInfo)
    )
    private val nullableFailingFunctions = arrayOf(
        Triple("property toBe(null)", propertyNullableDoesNotHold, TestData::nullableValue.name),
        Triple("fun without argument and toBe(null)", f0NullableDoesNotHold, return0NullableFeatureInfo),
        Triple("fun with 1 argument and toBe(null)", f1NullableDoesNotHold, return1NullableFeatureInfo),
        Triple("fun with 2 arguments and toBe(null)", f2NullableDoesNotHold, return2NullableFeatureInfo),
        Triple("fun with 3 arguments and toBe(null)", f3NullableDoesNotHold, return3NullableFeatureInfo),
        Triple("fun with 4 arguments and toBe(null)", f4NullableDoesNotHold, return4NullableFeatureInfo),
        Triple("fun with 5 arguments and toBe(null)", f5NullableDoesNotHold, return5NullableFeatureInfo)
    )
    private val nullableHoldsFunctions = arrayOf(
        "property notToBeNull" to propertyNullableHolds,
        "fun with 1 argument and notToBeNull" to f1NullableHolds,
        "fun without argument and notToBeNull" to f0NullableHolds,
        "fun with 2 arguments and notToBeNull" to f2NullableHolds,
        "fun with 3 arguments and notToBeNull" to f3NullableHolds,
        "fun with 4 arguments and notToBeNull" to f4NullableHolds,
        "fun with 5 arguments and notToBeNull" to f5NullableHolds
    )
    //@formatter:on

    @TestFactory
    fun subjectLessTest() = subjectLessTestFactory(
        "property immediate" to expectLambda(propertyImmediate),
        *functions.drop(1).map { (description, lambda, _) -> description to expectLambda(lambda) }.toTypedArray(),
        *nullableFailingFunctions.map { (description, lambda, _) -> description to expectLambda(lambda) }.toTypedArray(),
        *nullableHoldsFunctions.map { (description, lambda) -> description to expectLambda(lambda) }.toTypedArray()
    )

    @TestFactory
    fun differentFeatureAssertionFunctions() = testFactory {
        checkGenericNarrowingAssertionWithExceptionMessage(
            "it throws an AssertionError if the assertion does not hold",
            { andWithCheck ->

                expect(TestData("what ever", 1)).andWithCheck()
            },
            *functions, *nullableFailingFunctions
        )

        checkSubjectNotDefinedExceptionMessage(
            "it throws an AssertionError if the subject is not defined but shows everything in reporting",
            { andWithCheck ->

                expect(listOf(TestData("what ever", 1))).get(100) {
                    andWithCheck()
                }

            },
            *functions, *nullableFailingFunctions
        )

        val holdingFunctions = functions.map { it.first to it.second } + nullableHoldsFunctions
        describe("it does not throw an exception if the assertion holds") {
            holdingFunctions.forEach { (checkMethod, assertion) ->
                it("in case of $checkMethod evaluation") {
                    expect(TestData("hello robert", 1)).assertion()
                }
            }
        }
    }

    @TestFactory
    fun assertionContainerWhichChecksImmediately() = testFactory {
        describe("... immediate feature property") {
            it("it does not throw an exception if the assertion holds") {
                expect(TestData("hello robert", 1)).itsLazyWithNestedImmediate()
            }
            it("throws AssertionError if sub-assertion fails") {
                expect {
                    expect(TestData("hello robert and some additional text", 1)).itsLazyWithNestedImmediate()
                }.toThrow<AssertionError> {
                    messageToContainFeatureInfo("$lazyWithNestedImmediateFeatureInfo: 37")
                    messageToContain("$toEqualDescr: 12")
                }
            }
        }
        describe("... lazy feature property") {
            it("it does not throw an exception if the assertion holds") {
                expect(TestData("hello robert", 1)).itsLazyWithNestedLazy()
            }
            it("throws AssertionError if sub-assertion fails") {
                expect {
                    expect(TestData("hello robert and some additional text", 1)).itsLazyWithNestedLazy()
                }.toThrow<AssertionError> {
                    messageToContainFeatureInfo("$lazyWithNestedLazyFeatureInfo: 37")
                    messageToContain("$toEqualDescr: 12")
                }
            }
        }
    }

    @TestFactory
    fun emptyAssertionCreatorLambdaThrowsIllegalArgumentException() = testFactory {
        mapOf(
            "property" to propertyEmptyAssertionCreator,
            "fun without argument" to f0EmptyAssertionCreator,
            "fun with 1 argument" to f1EmptyAssertionCreator,
            "fun with 2 arguments" to f2EmptyAssertionCreator,
            "fun with 3 arguments" to f3EmptyAssertionCreator,
            "fun with 4 arguments" to f4EmptyAssertionCreator,
            "fun with 5 arguments" to f5EmptyAssertionCreator
        ).forEach { (description, lambda) ->

            describe(description) {
                it("throws an IllegalStateException") {
                    expect {
                        expect(TestData("hello robert", 1)).lambda()
                    }.toThrow<AssertionError> {
                        messageToContain(
                            ErrorMessages.AT_LEAST_ONE_EXPECTATION_DEFINED.getDefault() + ": false",
                            ErrorMessages.FORGOT_DO_DEFINE_EXPECTATION.getDefault(),
                            ErrorMessages.HINT_AT_LEAST_ONE_EXPECTATION_DEFINED.getDefault()
                        )
                    }
                }
            }
        }
    }

    /**
     * The source info of a callable is rendered as `file:line` on JVM but as `file:line:column` on JS.
     * Hence, in case the given [featureInfo] is based on `definedIn(...)`, we expect an optional `:column`
     * before the closing paren and use a regex accordingly; everything is escaped so that the rest matches literally.
     */
    private fun Expect<AssertionError>.messageToContainFeatureInfo(featureInfo: String) {
        message {
            toContainRegex(featureInfo.toLiteralRegexWithOptionalColumn())
        }
    }

    /**
     * Turns this string into a regex which matches it literally, except that a `definedIn(file:line)` part
     * gets an optional `:column` before its closing paren:
     * the source info of a callable is rendered as `file:line` on JVM but as `file:line:column` on JS.
     */
    private fun String.toLiteralRegexWithOptionalColumn(): String {
        val escape: (String) -> String = { s -> s.replace(Regex("([\\\\.()\\[\\]{}$^+?*|])")) { m -> "\\" + m.value } }
        val start = indexOf("definedIn(")
        if (start < 0) return escape(this)
        val lineStart = start + "definedIn(".length
        val close = indexOf(')', lineStart)
        if (close < 0) return escape(this)
        return escape(substring(0, lineStart)) +
            escape(substring(lineStart, close)) +
            "(?::\\d+)?\\)" +
            escape(substring(close + 1))
    }

    private fun <T> TestFactoryBuilder<ExpectTestExecutableForTests>.checkGenericNarrowingAssertionWithExceptionMessage(
        description: String,
        act: (T.() -> Unit) -> Unit,
        vararg methods: Triple<String, (T.() -> Unit), String>
    ) {
        describe(description) {
            methods.forEach { (checkMethod, assertion, stringInExceptionMessage) ->
                it("in case of $checkMethod evaluation") {
                    expect {
                        act(assertion)
                    }.toThrow<AssertionError> {
                        messageToContainFeatureInfo(stringInExceptionMessage)
                        if (additionalContentInException != null) {
                            messageToContain(additionalContentInException)
                        }
                    }
                }
            }
        }
    }

    private fun <T> TestFactoryBuilder<ExpectTestExecutableForTests>.checkSubjectNotDefinedExceptionMessage(
        description: String,
        act: (T.() -> Unit) -> Unit,
        vararg methods: Triple<String, (T.() -> Unit), String>
    ) {
        describe(description) {
            methods.forEach { (checkMethod, assertion, stringInExceptionMessage) ->
                it("in case of $checkMethod evaluation") {
                    expect {
                        act(assertion)
                    }.toThrow<AssertionError> {
                        if (isAbleToEvaluateDescription) {
                            messageToContainFeatureInfo(stringInExceptionMessage)
                        } else {
                            messageToContain(ch.tutteli.atrium.translations.ErrorMessages.DESCRIPTION_BASED_ON_SUBJECT.getDefault())
                        }
                    }
                }
            }
        }
    }
}
