package ch.tutteli.atrium.reporting.erroradjusters

import ch.tutteli.atrium.api.fluent.en_GB.*
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.core.ExperimentalNewExpectTypes
import ch.tutteli.atrium.core.polyfills.stackBacktrace
import ch.tutteli.atrium.creating.ComponentFactoryContainer
import ch.tutteli.atrium.creating.Expect
import ch.tutteli.atrium.creating.ExperimentalComponentFactoryContainer
import ch.tutteli.atrium.creating.build
import ch.tutteli.atrium.logic._logic
import ch.tutteli.atrium.logic.creating.RootExpectBuilder
import ch.tutteli.atrium.logic.utils.expectLambda
import ch.tutteli.atrium.reporting.AtriumErrorAdjuster
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.test.Test

@OptIn(ExperimentalWithOptions::class)
@ExperimentalNewExpectTypes
@ExperimentalComponentFactoryContainer
class AdjustStackTest {

    private fun <T> expectWithNoOpErrorAdjuster(subject: T) =
        expect(subject).withOptions {
            withComponent(AtriumErrorAdjuster::class) { _ -> NoOpAtriumErrorAdjuster }
        }

    private fun <T> expectWithNoOpErrorAdjuster(subject: T, assertionCreator: Expect<T>.() -> Unit): Expect<T> =
        expectWithNoOpErrorAdjuster(subject)._logic.appendAsGroup(assertionCreator)

    @Test
    fun noOp_containsJUnitAndAtrium() {
        expectWithNoOpErrorAdjuster {
            assertNoOp(1).toEqual(2)
        }.toThrow<AssertionError> {
            feature { f(it::stackBacktrace) }.toContain(
                { toStartWith("org.junit") },
                { toStartWith("ch.tutteli.atrium.creating") },
                { toStartWith("ch.tutteli.atrium.reporting") }
            )
        }
    }

    private fun <T : Any> assertNoOp(subject: T) =
        createExpect(subject) { _ -> NoOpAtriumErrorAdjuster }

    private fun mapStartsWith(list: List<String>): Pair<Expect<String>.() -> Unit, Array<out Expect<String>.() -> Unit>> {
        val asserts = list.map { c -> expectLambda<String> { toStartWith(c) } }
        return asserts.first() to asserts.drop(1).toTypedArray()
    }

    @TestFactory
    fun singleAdjusters() = testFactory {
        mapOf<String, Triple<(ComponentFactoryContainer) -> AtriumErrorAdjuster, List<String>, List<String>>>(
            "remove test runner adjuster" to Triple(
                { c -> c.build<RemoveRunnerFromAtriumError>() },
                listOf("org.junit"),
                listOf("ch.tutteli.atrium")
            ),
            "remove atrium adjuster" to Triple(
                { c -> c.build<RemoveAtriumFromAtriumError>() },
                listOf("ch.tutteli.atrium"),
                listOf("org.junit")
            )
        ).forEach { (description, triple) ->
            val (factory, containsNot, contains) = triple
            val (containsNotFirst, containsNotRest) = mapStartsWith(containsNot)
            val (containsFirst, containsRest) = mapStartsWith(contains)
            describe(description) {
                it("does not contain $containsNot in stackBacktrace but $contains") {
                    expectWithNoOpErrorAdjuster {
                        createExpect(1, factory).toEqual(2)
                    }.toThrow<AssertionError> {
                        feature({ f(it::stackBacktrace) }) {
                            notToContain.entries(containsNotFirst, *containsNotRest)
                            toContain(containsFirst, *containsRest)
                        }
                    }
                }


                it("does not contain $containsNot in stackBacktrace of cause, but $contains") {
                    val throwable = IllegalArgumentException("hello", UnsupportedOperationException("world"))
                    val adjuster = createExpect(1, factory)._logic.components.build<AtriumErrorAdjuster>()
                    adjuster.adjust(throwable)
                    expectWithNoOpErrorAdjuster(throwable.cause!!.stackBacktrace) {
                        notToContain.entries(containsNotFirst, *containsNotRest)
                        toContain(containsFirst, *containsRest)
                    }
                }

                it("does not contain $containsNot in stackBacktrace of cause of cause, but $contains") {
                    val throwable = IllegalArgumentException(
                        "hello",
                        UnsupportedOperationException("world", IllegalStateException("and good night"))
                    )
                    val adjuster = createExpect(1, factory)._logic.components.build<AtriumErrorAdjuster>()
                    adjuster.adjust(throwable)
                    expectWithNoOpErrorAdjuster(throwable.cause!!.cause!!.stackBacktrace) {
                        notToContain.entries(containsNotFirst, *containsNotRest)
                        toContain(containsFirst, *containsRest)
                    }
                }

                it("does not contain $containsNot in stackBacktrace of suppressed exception, but $contains") {
                    val throwable1 = IllegalArgumentException("hello", UnsupportedOperationException("world"))
                    val throwable2 = IllegalArgumentException("hello", UnsupportedOperationException("world"))
                    val throwable = IllegalStateException("with suppressed")
                    throwable.addSuppressed(throwable1)
                    throwable.addSuppressed(throwable2)
                    val adjuster = createExpect(1, factory)._logic.components.build<AtriumErrorAdjuster>()
                    adjuster.adjust(throwable)
                    expectWithNoOpErrorAdjuster(throwable.suppressed).asList().toHaveElementsAndAll {
                        feature({ f(it::stackBacktrace) }) {
                            notToContain.entries(containsNotFirst, *containsNotRest)
                            toContain(containsFirst, *containsRest)
                        }
                    }
                }

                it("does not contain $containsNot in stackBacktrace of cause of suppressed exception, but $contains") {
                    val throwable1 = IllegalArgumentException("hello", UnsupportedOperationException("world"))
                    val throwable2 = IllegalArgumentException("hello", UnsupportedOperationException("world"))
                    val throwable = IllegalStateException("with suppressed")
                    throwable.addSuppressed(throwable1)
                    throwable.addSuppressed(throwable2)
                    val adjuster = createExpect(1, factory)._logic.components.build<AtriumErrorAdjuster>()
                    adjuster.adjust(throwable)
                    expectWithNoOpErrorAdjuster(throwable.suppressed).asList()
                        .toHaveElementsAndAll(fun Expect<Throwable>.() {
                            cause<UnsupportedOperationException> {
                                feature { f(it::stackBacktrace) } and {
                                    notToContain.entries(containsNotFirst, *containsNotRest)
                                    toContain(containsFirst, *containsRest)
                                }
                            }
                        })
                }
            }
        }
    }

    @TestFactory
    fun combinedAdjusters() = testFactory {
        mapOf<String, (ComponentFactoryContainer) -> AtriumErrorAdjuster>(
            "combine remove runner adjuster and remove atrium adjuster" to
                { c ->
                    MultiAtriumErrorAdjuster(
                        c.build<RemoveRunnerFromAtriumError>(),
                        c.build<RemoveAtriumFromAtriumError>(),
                        emptyList()
                    )
                },
            "combine remove atrium adjuster and remove runner adjuster" to
                { c ->
                    MultiAtriumErrorAdjuster(
                        c.build<RemoveAtriumFromAtriumError>(),
                        c.build<RemoveRunnerFromAtriumError>(),
                        emptyList()
                    )
                },
            "combine noop adjust, remove atrium adjuster and remove runner adjuster" to
                { c ->
                    MultiAtriumErrorAdjuster(
                        NoOpAtriumErrorAdjuster,
                        c.build<RemoveAtriumFromAtriumError>(),
                        listOf(c.build<RemoveRunnerFromAtriumError>())
                    )
                },
            "combine remove atrium adjuster, remove runner adjuster and noop adjuster several times" to
                { c ->
                    MultiAtriumErrorAdjuster(
                        c.build<RemoveAtriumFromAtriumError>(),
                        c.build<RemoveRunnerFromAtriumError>(),
                        listOf(
                            NoOpAtriumErrorAdjuster,
                            c.build<RemoveRunnerFromAtriumError>(),
                            NoOpAtriumErrorAdjuster
                        )
                    )
                }
        ).forEach { (description, factory) ->
            describe(description) {
                it("stackBacktrace is empty as we filter out everything") {
                    expectWithNoOpErrorAdjuster {
                        createExpect(1, factory).toEqual(2)
                    }.toThrow<AssertionError> {
                        feature { f(it::stackBacktrace) }.toBeEmpty()
                    }
                }

                it("stackBacktrace of cause is empty as we filter out everything") {
                    val throwable = IllegalArgumentException("hello", UnsupportedOperationException("world"))
                    val adjuster = createExpect(1, factory)._logic.components.build<AtriumErrorAdjuster>()
                    adjuster.adjust(throwable)
                    expectWithNoOpErrorAdjuster(throwable.cause!!.stackBacktrace).toBeEmpty()
                }

                it("stackBacktrace of suppressed is empty as we filter out everything") {
                    val throwable1 = IllegalArgumentException("hello", UnsupportedOperationException("world"))
                    val throwable2 = IllegalArgumentException("hello", UnsupportedOperationException("world"))
                    val throwable = IllegalStateException("with suppressed")
                    throwable.addSuppressed(throwable1)
                    throwable.addSuppressed(throwable2)
                    val adjuster = createExpect(1, factory)._logic.components.build<AtriumErrorAdjuster>()
                    adjuster.adjust(throwable)
                    expectWithNoOpErrorAdjuster(throwable.suppressed).asList().toHaveElementsAndAll {
                        feature { f(it::stackBacktrace) }.toBeEmpty()
                    }
                }
            }
        }
    }

    @ExperimentalNewExpectTypes
    @ExperimentalComponentFactoryContainer
    private fun <T : Any> createExpect(subject: T, factory: (ComponentFactoryContainer) -> AtriumErrorAdjuster) =
        RootExpectBuilder.forSubject(subject)
            .withVerb("I expected subject")
            .withOptions {
                withComponent(AtriumErrorAdjuster::class, factory)
            }
            .build()
}
