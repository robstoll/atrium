package ch.tutteli.atrium.specs.integration

import ch.tutteli.atrium.api.fluent.en_GB.*
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.creating.Expect
import ch.tutteli.atrium.specs.*
import ch.tutteli.atrium.specs.integration.CharSequenceToContainSpecBase.Companion.noMatchFoundDescr
import ch.tutteli.atrium.specs.integration.CharSequenceToContainSpecBase.Companion.numberOfOccurrences
import ch.tutteli.atrium.specs.integration.CharSequenceToContainSpecBase.Companion.separator
import ch.tutteli.atrium.specs.integration.CharSequenceToContainSpecBase.Companion.stringMatchingRegex
import ch.tutteli.atrium.specs.integration.CharSequenceToContainSpecBase.Companion.toContainDescr
import ch.tutteli.atrium.specs.integration.CharSequenceToContainSpecBase.Companion.toContainIgnoringCase
import ch.tutteli.atrium.testfactories.TestFactory
import ch.tutteli.atrium.translations.DescriptionCharSequenceExpectation

@Suppress("FunctionName")
abstract class AbstractCharSequenceToContainRegexExpectationsTest(
    private val toContainAtLeastPair: Pair<(String, String) -> String, Fun3<CharSequence, Int, String, Array<out String>>>,
    private val toContainAtLeastIgnoringCasePair: Pair<(String, String) -> String, Fun3<CharSequence, Int, String, Array<out String>>>,
    //TODO usually the shortcut is tested individually on a level lower and not expected as we did it here (search for ShortcutSpec or similar)
    private val toContainShortcutPair: Pair<(String, String) -> String, Fun2<CharSequence, String, Array<out String>>>,
    private val toContainAtMostPair: Pair<(String, String) -> String, Fun3<CharSequence, Int, String, Array<out String>>>,
    private val toContainAtMostIgnoringCasePair: Pair<(String, String) -> String, Fun3<CharSequence, Int, String, Array<out String>>>
) : ExpectationFunctionBaseTest() {

    val toContainAtLeastSpec = toContainAtLeastPair.second
    val toContainAtLeastIgnoringCaseSpec = toContainAtLeastIgnoringCasePair.second
    val toContainShortcutSpec = toContainShortcutPair.second
    val toContainAtMostSpec = toContainAtMostPair.second
    val toContainAtMostIgnoringCaseSpec = toContainAtMostIgnoringCasePair.second

    @TestFactory
    fun subjectLessTest() = subjectLessTestFactory(
        toContainAtLeastSpec.forSubjectLessTest(2, "a|b", arrayOf()),
        toContainAtLeastIgnoringCaseSpec.forSubjectLessTest(2, "a|b", arrayOf()),
        toContainShortcutSpec.forSubjectLessTest("a|b", arrayOf()),
        toContainAtMostSpec.forSubjectLessTest(2, "a|b", arrayOf()),
        toContainAtMostIgnoringCaseSpec.forSubjectLessTest(2, "a|b", arrayOf())
    )

    fun Expect<CharSequence>.toContainAtLeastFun(atLeast: Int, a: String, vararg aX: String) =
        toContainAtLeastSpec(this, atLeast, a, aX)

    fun Expect<CharSequence>.toContainAtLeastIgnoringCaseFun(atLeast: Int, a: String, vararg aX: String) =
        toContainAtLeastIgnoringCaseSpec(this, atLeast, a, aX)

    fun Expect<CharSequence>.toContainShortcutFun(a: String, vararg aX: String) = toContainShortcutSpec(this, a, aX)

    fun Expect<CharSequence>.toContainAtMostFun(atMost: Int, a: String, vararg aX: String) =
        toContainAtMostSpec(this, atMost, a, aX)

    fun Expect<CharSequence>.toContainAtMostIgnoringCaseFun(atMost: Int, a: String, vararg aX: String) =
        toContainAtMostIgnoringCaseSpec(this, atMost, a, aX)

    val text: CharSequence = "Hello my name is Robert"
    val hello = "[hH][ea]llo"
    val roberto = "Roberto?"

    val regexWithIndent = "$indentRootBulletPoint$listBulletPoint$stringMatchingRegex"

    @TestFactory
    fun toContainRegex__erroneous_pattern__throws_an_IllegalArgumentException() = testFactory(
        toContainAtLeastSpec,
        toContainAtLeastIgnoringCaseSpec,
        toContainShortcutSpec,
        toContainAtMostSpec,
        toContainAtMostIgnoringCaseSpec
    ) {
        it("if an erroneous pattern is passed to `${toContainAtLeastSpec.name}` as first argument") {
            expect {
                expect("a" as CharSequence).toContainAtLeastFun(1, "notA(validPattern")
            }.toThrow<IllegalArgumentException>()
        }
        it("if an erroneous pattern is passed to `${toContainAtLeastSpec.name}` as second argument") {
            expect {
                expect("a" as CharSequence).toContainAtLeastFun(1, "h(a|e)llo", "notA(validPattern")
            }.toThrow<IllegalArgumentException>()
        }
        it("if an erroneous pattern is passed to `${toContainAtLeastIgnoringCaseSpec.name}` as first argument") {
            expect {
                expect("a" as CharSequence).toContainAtLeastIgnoringCaseFun(1, "notA(validPattern")
            }.toThrow<IllegalArgumentException>()
        }
        it("if an erroneous pattern is passed to `${toContainAtLeastIgnoringCaseSpec.name}` as second argument") {
            expect {
                expect("a" as CharSequence).toContainAtLeastIgnoringCaseFun(1, "h(a|e)llo", "notA(validPattern")
            }.toThrow<IllegalArgumentException>()
        }

        it("if an erroneous pattern is passed to `${toContainShortcutSpec.name}` as first argument") {
            expect {
                expect("a" as CharSequence).toContainShortcutFun("notA(validPattern")
            }.toThrow<IllegalArgumentException>()
        }
        it("if an erroneous pattern is passed to `${toContainShortcutSpec.name}` as second argument") {
            expect {
                expect("a" as CharSequence).toContainShortcutFun("h(a|e)llo", "notA(validPattern")
            }.toThrow<IllegalArgumentException>()
        }

        it("if an erroneous pattern is passed to `${toContainAtMostSpec.name}` as first argument") {
            expect {
                expect("a" as CharSequence).toContainAtMostFun(2, "notA(validPattern")
            }.toThrow<IllegalArgumentException>()
        }
        it("if an erroneous pattern is passed to `${toContainAtMostSpec.name}` as second argument") {
            expect {
                expect("a" as CharSequence).toContainAtMostFun(2, "h(a|e)llo", "notA(validPattern")
            }.toThrow<IllegalArgumentException>()
        }

        it("if an erroneous pattern is passed to `${toContainAtMostIgnoringCaseSpec.name}` as first argument") {
            expect {
                expect("a" as CharSequence).toContainAtMostIgnoringCaseFun(2, "notA(validPattern")
            }.toThrow<IllegalArgumentException>()
        }
        it("if an erroneous pattern is passed to `${toContainAtMostIgnoringCaseSpec.name}` as second argument") {
            expect {
                expect("a" as CharSequence).toContainAtMostIgnoringCaseFun(2, "h(a|e)llo", "notA(validPattern")
            }.toThrow<IllegalArgumentException>()
        }
    }

    @TestFactory
    fun toContainRegex__text_cases() = testFactory(
        toContainAtLeastSpec,
        toContainAtLeastIgnoringCaseSpec,
        toContainShortcutSpec,
        toContainAtMostSpec,
        toContainAtMostIgnoringCaseSpec
    ) {
        val atMost = DescriptionCharSequenceExpectation.AT_MOST.getDefault()

        describe("text $text") {
            it("${toContainAtLeastPair.first("'$hello'", "once")} does not throw") {
                expect(text).toContainAtLeastFun(1, hello)
            }
            it("${toContainAtLeastPair.first("'$hello', '$hello' and '$hello'", "once")} does not throw") {
                expect(text).toContainAtLeastFun(1, hello, hello, hello)
            }
            it("${toContainAtLeastPair.first("'$hello' and '$roberto'", "once")} does not throw") {
                expect(text).toContainAtLeastFun(1, hello, roberto)
            }
            it("${toContainAtLeastPair.first("'${roberto.toLowerCase()}'", "once")} throws AssertionError") {
                expect {
                    expect(text).toContainAtLeastFun(1, roberto.toLowerCase())
                }.toThrow<AssertionError> {
                    message {
                        toContain(
                            "$rootBulletPoint$toContainDescr: $separator" +
                                "$regexWithIndent: ${roberto.toLowerCase()}",
                            noMatchFoundDescr
                        )
                    }
                }
            }
            it("${toContainAtLeastIgnoringCasePair.first("'${roberto.toLowerCase()}'", "once")} does not throw") {
                expect(text).toContainAtLeastIgnoringCaseFun(1, roberto.toLowerCase())
            }

            it("${toContainShortcutPair.first("'$hello'", "once")} does not throw") {
                expect(text).toContainShortcutFun(hello)
            }
            it("${toContainShortcutPair.first("'$hello', '$hello' and '$hello'", "once")} does not throw") {
                expect(text).toContainShortcutFun(hello, hello, hello)
            }
            it("${toContainShortcutPair.first("'$hello' and '$roberto'", "once")} does not throw") {
                expect(text).toContainShortcutFun(hello, roberto)
            }

            it("${toContainAtMostPair.first("'[a-z]'", "17 times")} does not throw") {
                expect(text).toContainAtMostFun(17, "[a-z]")
            }
            it("${toContainAtMostIgnoringCasePair.first("'[a-z]'", "19 times")} does not throw") {
                expect(text).toContainAtMostIgnoringCaseFun(19, "[a-z]")
            }
            it("${toContainAtMostIgnoringCasePair.first("'[a-z]' and '[A-Z]'", "19 times")} does not throw") {
                expect(text).toContainAtMostIgnoringCaseFun(19, "[a-z]", "[A-Z]")
            }

            it("${toContainAtMostPair.first("'[a-z]'", "16 times")} throws AssertionError") {
                expect {
                    expect(text).toContainAtMostFun(16, "[a-z]")
                }.toThrow<AssertionError> {
                    message {
                        toContain(
                            "$rootBulletPoint$toContainDescr: $separator" +
                                "$regexWithIndent: [a-z]",
                            "$numberOfOccurrences: 17",
                            "$atMost: 16"
                        )
                    }
                }
            }
            it("${toContainAtMostIgnoringCasePair.first("'[a-z]'", "18 times")} throws AssertionError") {
                expect {
                    expect(text).toContainAtMostIgnoringCaseFun(18, "[a-z]")
                }.toThrow<AssertionError> {
                    message {
                        toContain(
                            "$rootBulletPoint$toContainIgnoringCase: $separator" +
                                "$regexWithIndent: \"[a-z]\"",
                            "$numberOfOccurrences: 19",
                            "$atMost: 18"
                        )
                    }
                }
            }
        }
    }
}
