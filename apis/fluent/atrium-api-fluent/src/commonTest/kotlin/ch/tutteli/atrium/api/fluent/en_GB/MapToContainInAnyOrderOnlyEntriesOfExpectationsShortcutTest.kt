package ch.tutteli.atrium.api.fluent.en_GB

import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.creating.Expect
import ch.tutteli.atrium.specs.integration.AbstractMapToContainInAnyOrderOnlyKeyValuePairsExpectationsTest
import ch.tutteli.atrium.specs.integration.mfun2
import ch.tutteli.atrium.specs.integration.utils.mapLikeToIterablePairTestFactory
import ch.tutteli.atrium.specs.withNullableSuffix
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.jvm.JvmName
import kotlin.test.Test

class MapToContainInAnyOrderOnlyEntriesOfExpectationsShortcutTest :
    AbstractMapToContainInAnyOrderOnlyKeyValuePairsExpectationsTest(
        mfun2<String, Int, Int>(Companion::toContainInAnyOrderOnlyEntriesOf),
        mfun2<String?, Int?, Int?>(Companion::toContainInAnyOrderOnlyEntriesOf).withNullableSuffix()
    ) {

    @TestFactory
    fun mapLikeToIterablePairTest() = mapLikeToIterablePairTestFactory<Map<String, Int>>(
        mapOf("a" to 1),
        shortcutDescription to { input -> toContainOnlyEntriesOf(input) }
    )

    companion object {
        private val shortcutDescription = Expect<Map<*, *>>::toContainOnlyEntriesOf.name

        private fun toContainInAnyOrderOnlyEntriesOf(
            expect: Expect<Map<out String, Int>>,
            a: Pair<String, Int>,
            aX: Array<out Pair<String, Int>>
        ): Expect<Map<out String, Int>> =
            expect.toContainOnlyEntriesOf(sequenceOf(a, *aX))

        @JvmName("toContainInAnyOrderOnlyEntriesOfNullable")
        private fun toContainInAnyOrderOnlyEntriesOf(
            expect: Expect<Map<out String?, Int?>>,
            a: Pair<String?, Int?>,
            aX: Array<out Pair<String?, Int?>>
        ): Expect<Map<out String?, Int?>> =
            expect.toContainOnlyEntriesOf(arrayOf(a, *aX))
    }

    @Suppress("AssignedValueIsNeverRead", "UNUSED_VARIABLE", "UNUSED_VALUE")
    @Test
    fun ambiguityTest() {
        var map: Expect<Map<Number, CharSequence>> = expect(mapOf<Number, CharSequence>(1 to "a"))
        var subMap: Expect<LinkedHashMap<out Number, String>> = expect(linkedMapOf<Number, String>(1 to "a"))
        var nKeyMap: Expect<Map<Number?, CharSequence>> = expect(mapOf<Number?, CharSequence>(1 to "a"))
        var nValueMap: Expect<Map<Number, CharSequence?>> = expect(mapOf<Number, CharSequence?>(1 to "a"))
        var nKeyValueMap: Expect<Map<Number?, CharSequence?>> = expect(mapOf<Number?, CharSequence?>(1 to "a"))
        var ronKeyValueMap: Expect<Map<out Number?, CharSequence?>> = expect(mapOf<Number?, CharSequence?>(1 to "a"))
        var starMap: Expect<Map<*, *>> = expect(mapOf<Number, CharSequence?>(1 to "a"))

        map = map.toContainOnlyEntriesOf(listOf(1 to "a"))
        subMap = subMap.toContainOnlyEntriesOf(listOf(1 to "a"))
        nKeyMap = nKeyMap.toContainOnlyEntriesOf(listOf(1 to "a"))
        nValueMap = nValueMap.toContainOnlyEntriesOf(listOf(1 to "a"))
        nKeyValueMap = nKeyValueMap.toContainOnlyEntriesOf(listOf(1 to "a"))
        ronKeyValueMap = ronKeyValueMap.toContainOnlyEntriesOf(listOf(1 to "a"))
        starMap = starMap.toContainOnlyEntriesOf(listOf(1 to "a"))
    }
}
