package ch.tutteli.atrium.logic.assertions

import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.assertions.builders.assertionBuilder
import ch.tutteli.atrium.logic.assertions.impl.LazyThreadUnsafeAssertionGroup
import kotlin.test.Test

class LazyThreadUnsafeAssertionGroupTest {

    private var callingCount = 0

    private val assertion = assertionBuilder.descriptive
        .failing
        .withDescriptionAndRepresentation("b", 3)
        .build()

    private val testee = LazyThreadUnsafeAssertionGroup {
        ++callingCount
        assertionBuilder.feature
            .withDescriptionAndRepresentation("a", 2)
            .withAssertion(assertion)
            .build()
    }

    @Test
    fun creation_doesNotEvaluateAnything() {
        expect(callingCount).toEqual(0)
    }

    @Test
    fun addingItToAList_doesNotEvaluateAnything() {
        listOf(testee)

        expect(callingCount).toEqual(0)
    }

    @Test
    fun holds_evaluatesIt() {
        testee.holds()

        expect(callingCount).toEqual(1)
    }

    @Test
    fun holds_returnsHoldsOfTheUnderlyingAssertionGroup() {
        expect(testee.holds()).toEqual(false)
    }

    @Test
    fun holdsTwice_evaluatesItOnlyOnce() {
        testee.holds()
        testee.holds()

        expect(callingCount).toEqual(1)
    }

    @Test
    fun holdsTwice_returnsHoldsOfTheUnderlyingAssertionGroup() {
        testee.holds()

        expect(testee.holds()).toEqual(false)
    }

    @Test
    fun holdsAndThenAssertions_evaluatesItOnlyOnce() {
        testee.holds()
        testee.assertions

        expect(callingCount).toEqual(1)
    }

    @Test
    fun holdsAndThenAssertions_returnsTheAssertionsOfTheUnderlyingAssertionGroup() {
        testee.holds()

        expect(testee.assertions).toContainExactly(assertion)
    }
}
