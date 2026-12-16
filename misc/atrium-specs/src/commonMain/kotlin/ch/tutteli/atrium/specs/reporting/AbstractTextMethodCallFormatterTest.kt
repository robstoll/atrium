package ch.tutteli.atrium.specs.reporting

import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.reporting.MethodCallFormatter
import ch.tutteli.atrium.testfactories.TestFactory

@Suppress("FunctionName")
abstract class AbstractTextMethodCallFormatterTest(
    private val testeeFactory: () -> MethodCallFormatter
) {
    private val testee = testeeFactory()

    @TestFactory
    fun formatCall() = testFactory {
        describe(testee::formatCall.name) {

            describe("a method call without arguments") {
                it("returns the name of the method with parentheses") {
                    val result = testee.formatCall("withoutArg", arrayOf())
                    expect(result).toEqual("withoutArg()")
                }
            }

            describe("a method call with arguments") {

                describe("one argument of type Int") {
                    it("returns the name of the method with its argument in parentheses") {
                        val result = testee.formatCall("withArg1", arrayOf(1))
                        expect(result).toEqual("withArg1(1)")
                    }
                }

                describe("two arguments of type Int and Float") {
                    it("returns the name of the method, followed by the first and second argument in parentheses and separated by a comma") {
                        val result = testee.formatCall("withArg2", arrayOf(1, 1.2))
                        expect(result).toEqual("withArg2(1, 1.2)")
                    }
                }

                describe("an argument of type Char") {
                    it("returns the name of the method with its argument in parentheses whereas the argument is wrapped in apostrophes") {
                        val result = testee.formatCall("withArg1", arrayOf('a'))
                        expect(result).toEqual("withArg1('a')")
                    }
                }

                describe("`null`") {
                    it("returns the name of the method with its argument in parentheses whereas the argument is wrapped in apostrophes") {
                        val result = testee.formatCall("withArg1", arrayOf<Int?>(null))
                        expect(result).toEqual("withArg1(null)")
                    }
                }

                describe("an argument of type String") {

                    describe("without line breaks") {
                        it("returns the name of the method with its argument in parentheses whereas the argument is wrapped in quotes") {
                            val result = testee.formatCall("withArg1", arrayOf("a"))
                            expect(result).toEqual("withArg1(\"a\")")
                        }
                    }

                    listOf(
                        Triple("\r", "\\r", "\\\\r"),
                        Triple("\n", "\\n", "\\\\n"),
                        Triple("\r\n", "\\r\\n", "\\\\r\\\\n")
                    ).forEach { (char, escapedChar, doubleEscapedChar) ->

                        describe("with $escapedChar as line break") {
                            it("returns the argument on one line and $escapedChar is escaped with $doubleEscapedChar") {
                                val result = testee.formatCall("withArg1", arrayOf("a${char}b"))
                                expect(result).toEqual("withArg1(\"a${escapedChar}b\")")
                            }
                        }

                        describe("with multiple $escapedChar as line break") {
                            it("returns the argument on one line and $escapedChar is escaped with $doubleEscapedChar") {
                                val result = testee.formatCall("withArg1", arrayOf("a${char}b${char}c${char}d"))
                                expect(result).toEqual("withArg1(\"a${escapedChar}b${escapedChar}c${escapedChar}d\")")
                            }
                        }
                    }
                }
            }
        }
    }
}
