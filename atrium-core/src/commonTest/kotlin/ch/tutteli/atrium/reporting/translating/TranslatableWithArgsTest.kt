package ch.tutteli.atrium.reporting.translating

import ch.tutteli.atrium.api.fluent.en_GB.messageToContain
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.fluent.en_GB.toThrow
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.reporting.translating.Translations.*
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.test.Test

class TranslatableWithArgsTest {

    @TestFactory
    fun creating_a_TranslatableWithArgs() = testFactory {
        describe("for a translatable without args") {
            it("no arguments given; throws") {
                expect {
                    TranslatableWithArgs(HELLO, emptyList())
                }.toThrow<IllegalArgumentException> {
                    messageToContain("No arguments specified")
                }
            }
            it("one argument given; throws") {
                expect {
                    TranslatableWithArgs(HELLO, "one")
                }.toThrow<IllegalArgumentException> {
                    messageToContain(
                        "The number of given arguments does not match the number of placeholders in",
                        "number of arguments = 1",
                        "placeholders = 0"
                    )
                }
            }
        }
        describe("for a translatable with 1 arg") {
            it("no arguments given; throws") {
                expect {
                    TranslatableWithArgs(WITH_1_ARG, emptyList())
                }.toThrow<IllegalArgumentException> {
                    messageToContain("No arguments specified")
                }
            }
            it("one argument given; OK") {
                expect(TranslatableWithArgs(WITH_1_ARG, "hello").getDefault()).toEqual("a) hello")
                expect(TranslatableWithArgs(WITH_1_ARG, listOf("hello")).getDefault()).toEqual("a) hello")
            }
            it("two arguments given; throws") {
                expect {
                    TranslatableWithArgs(WITH_1_ARG, "one", "two")
                }.toThrow<IllegalArgumentException> {
                    messageToContain(
                        "The number of given arguments does not match the number of placeholders in",
                        "number of arguments = 2",
                        "placeholders = 1"
                    )
                }
            }
        }
        describe("for a translatable with 2 args") {
            it("no arguments given; throws") {
                expect {
                    TranslatableWithArgs(WITH_2_ARGS, emptyList())
                }.toThrow<IllegalArgumentException> {
                    messageToContain("No arguments specified")
                }
            }
            it("one argument given; throws") {
                expect {
                    TranslatableWithArgs(WITH_2_ARGS, "one")
                }.toThrow<IllegalArgumentException> {
                    messageToContain(
                        "The number of given arguments does not match the number of placeholders in",
                        "number of arguments = 1",
                        "placeholders = 2"
                    )
                }
            }
            it("two arguments given; OK") {
                expect(TranslatableWithArgs(WITH_2_ARGS, "hello", "world").getDefault()).toEqual("a) hello b) world")
                expect(
                    TranslatableWithArgs(WITH_2_ARGS, listOf("hello", "world")).getDefault()
                ).toEqual("a) hello b) world")
            }
        }
    }

    @Test
    fun trigger_run_gutter() = Unit
}

private enum class Translations(override val value: String) : StringBasedTranslatable {
    HELLO("hello"),
    WITH_1_ARG("a) %s"),
    WITH_2_ARGS("a) %s b) %s"),

}
