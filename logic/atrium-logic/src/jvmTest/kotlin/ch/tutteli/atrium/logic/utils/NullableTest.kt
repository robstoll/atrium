package ch.tutteli.atrium.logic.utils

import ch.tutteli.atrium.api.fluent.en_GB.*
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.specs.toEqualDescr
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.test.Test
import kotlin.reflect.KFunction1

class NullableTest {
    //TODO use function reference directly once https://youtrack.jetbrains.com/issue/KT-24606 is fixed
    private val t: (Int) -> Int? = ::nullable
    private val nullableFun: KFunction1<Int, Int?> = t as KFunction1<Int, Int?>
    private val t2: (Iterable<Int>) -> Iterable<Int?> = ::nullableContainer
    private val nullableContainerFun: KFunction1<Iterable<Int>, Iterable<Int?>> =
        t2 as KFunction1<Iterable<Int>, Iterable<Int?>>
    private val t3: (Map<Int, String>) -> Map<Int, String?> = ::nullableValueMap
    private val nullableValueMapFun: KFunction1<Map<Int, String>, Map<Int, String?>> =
        t3 as KFunction1<Map<Int, String>, Map<Int, String?>>
    private val t4: (Map<out Int, String>) -> Map<out Int?, String> = ::nullableKeyMap
    private val nullableKeyMapFun: KFunction1<Map<out Int, String>, Map<out Int?, String>> =
        t4 as KFunction1<Map<out Int, String>, Map<out Int?, String>>
    private val t5: (Map<out Int, String>) -> Map<out Int?, String?> = ::nullableKeyValueMap
    private val nullableKeyValueMapFun: KFunction1<Map<out Int, String>, Map<out Int?, String?>> =
        t5 as KFunction1<Map<out Int, String>, Map<out Int?, String?>>

    private val testee = ch.tutteli.atrium.logic.Test()

    @Test
    fun trigger_run_gutter() = Unit

    @TestFactory
    fun nullable() = testFactory {
        describe("fun `${nullableFun.name}`") {
            it("can be applied to String!") {
                expect(nullable(testee.string)).toEqual(null)
            }

            describe("can be usd in feature assertions") {
                it("for a method with 0 arguments") {
                    expect(testee) {
                        feature { f(nullable(it::arg0)) }.toEqual(0)
                    }
                }
                it("for a method with 1 arguments") {
                    expect(testee) {
                        feature { f(nullable(testee::arg1), 1) }.toEqual(1)
                    }
                }
                it("for a method with 2 arguments") {
                    expect(testee) {
                        feature { f(nullable(testee::arg2), 1, 2) }.toEqual(2)
                    }
                }
                it("for a method with 3 arguments") {
                    expect(testee) {
                        feature { f(nullable(testee::arg3), 1, 2, 3) }.toEqual(3)
                    }
                }
                it("for a method with 4 arguments") {
                    expect(testee) {
                        feature { f(nullable(testee::arg4), 1, 2, 3, 4) }.toEqual(4)
                    }
                }
                it("for a method with 5 arguments") {
                    expect(testee) {
                        feature { f(nullable(testee::arg5), 1, 2, 3, 4, 5) }.toEqual(5)
                    }
                }
            }
        }
    }

    @TestFactory
    fun nullableContainer() = testFactory {
        describe("fun `${nullableContainerFun.name}`") {
            describe("(Mutable)List<String!>!") {
                it("can be applied to it") {
                    expect(nullableContainer(testee.strings)).toContain(null)
                }
                it("can be combined with ${nullableFun.name}") {
                    expect(nullable(nullableContainer(testee.strings))).notToEqualNull {
                        toContain(null, "hello")
                    }
                }
            }

            describe("Array<out String!>!") {
                it("can be applied to it") {
                    expect(nullableContainer(testee.stringArray)).asList().toContain(null)
                }
                it("can be combined with ${nullableFun.name}") {
                    expect(nullable(nullableContainer(testee.stringArray))).notToEqualNull {
                        asList().toContain(null, "hello")
                    }
                }
            }
        }
    }

    @TestFactory
    fun nullableKeyMap() = testFactory {
        describe("fun `${nullableKeyMapFun.name}`") {
            it("can be applied to a (Mutable)Map<Int!, String!>!") {
                expect(nullableKeyMap(testee.numbersWithString)).getExisting(2) {
                    toEqual("hello")
                }
            }
            it("throws if the value was actually null") {
                expect {
                    expect(nullableKeyMap(testee.numbersWithString)).getExisting(1).toEqual("a")
                }.toThrow<AssertionError> { messageToContain("get(1): null", "$toEqualDescr: \"a\"") }
            }
            it("can pass `null` as key") {
                expect(nullableKeyMap(testee.numbersWithString)[null]).toEqual("tada")
            }

            it("can be combined with ${nullableFun.name}") {
                expect(nullable(nullableKeyMap(testee.numbersWithString))).notToEqualNull {
                    feature { f<Int, String?>(it::get, 0) }.toEqual(null)
                }
            }
        }
    }

    @TestFactory
    fun nullableValueMap() = testFactory {
        describe("fun `${nullableValueMapFun.name}`") {
            it("can be applied to a (Mutable)Map<Int!, String!>!") {
                expect(nullableValueMap(testee.numbersWithString)).getExisting(1).toEqual(null)
                expect {
                    expect(nullableValueMap(testee.numbersWithString)).getExisting(1).toEqual("test")
                }.toThrow<AssertionError> {
                    messageToContain(
                        "get(1): null",
                        "$toEqualDescr: \"test\""
                    )
                }

            }
            it("can be combined with ${nullableFun.name}") {
                expect(nullable(nullableValueMap(testee.numbersWithString))).notToEqualNull {
                    feature { f(it::get, 0) }.toEqual(null)
                }
            }
        }
    }

    @TestFactory
    fun nullableKeyValueMap() = testFactory {
        describe("fun `${nullableKeyValueMapFun.name}`") {
            it("can be applied to a (Mutable)Map<Int!, String!>!") {
                expect(nullableKeyValueMap(testee.numbersWithString)).getExisting(1).toEqual(null)
                expect {
                    expect(nullableKeyValueMap(testee.numbersWithString)).getExisting(1).toEqual("hello")
                }.toThrow<AssertionError> {
                    messageToContain(
                        "get(1): null",
                        "$toEqualDescr: \"hello\""
                    )
                }
            }

            it("can pass `null` as key") {
                expect(nullableKeyMap(testee.numbersWithString)).getExisting(null).toEqual("tada")
            }

            it("can be combined with ${nullableFun.name}") {
                expect(nullable(nullableKeyValueMap(testee.numbersWithString))).notToEqualNull {
                    feature { f<Int?, String?>(it::get, 0) }.toEqual(null)
                }
            }
        }
    }
}
