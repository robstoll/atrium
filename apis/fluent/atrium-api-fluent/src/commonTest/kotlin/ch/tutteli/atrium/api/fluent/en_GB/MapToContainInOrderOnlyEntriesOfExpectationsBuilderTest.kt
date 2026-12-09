package ch.tutteli.atrium.api.fluent.en_GB

import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.creating.Expect
import ch.tutteli.atrium.logic.creating.iterablelike.contains.reporting.InOrderOnlyReportingOptions
import ch.tutteli.atrium.logic.creating.typeutils.MapLike
import ch.tutteli.atrium.specs.integration.AbstractMapToContainInOrderOnlyKeyValuePairsExpectationsTest
import ch.tutteli.atrium.specs.integration.MapLikeToContainFormatSpecBase.Companion.emptyInOrderOnlyReportOptions
import ch.tutteli.atrium.specs.integration.utils.mapLikeToIterablePairTestFactory
import ch.tutteli.atrium.specs.withNullableSuffix
import ch.tutteli.atrium.testfactories.TestFactory
import kotlin.test.Test

class MapToContainInOrderOnlyEntriesOfExpectationsBuilderTest :
    AbstractMapToContainInOrderOnlyKeyValuePairsExpectationsTest(
        functionDescription to Companion::toContainKeyValuePairs,
        (functionDescription to Companion::toContainKeyValuePairsNullable).withNullableSuffix()
    ) {

    @TestFactory
    fun mapLikeToIterablePairTest() = mapLikeToIterablePairTestFactory<Map<String, Int>>(
        mapOf("a" to 1),
        functionDescription to { input -> toContain.inOrder.only.entriesOf(input) }
    )

    companion object : MapToContainSpecBase() {
        val functionDescription = "$toContain.$inOrder.$only.$entriesOf"

        private fun toContainKeyValuePairs(
            expect: Expect<Map<out String, Int>>,
            a: Pair<String, Int>,
            aX: Array<out Pair<String, Int>>,
            report: InOrderOnlyReportingOptions.() -> Unit
        ): Expect<Map<out String, Int>> {
            val mapLike: MapLike = if (aX.distinct().size != aX.size || aX.contains(a)) {
                sequenceOf(a, *aX).asIterable()
            } else {
                mapOf(a, *aX)
            }
            return if (report == emptyInOrderOnlyReportOptions) {
                expect.toContain.inOrder.only.entriesOf(mapLike)
            } else expect.toContain.inOrder.only.entriesOf(mapLike, report = report)
        }

        private fun toContainKeyValuePairsNullable(
            expect: Expect<Map<out String?, Int?>>,
            a: Pair<String?, Int?>,
            aX: Array<out Pair<String?, Int?>>,
            report: InOrderOnlyReportingOptions.() -> Unit
        ): Expect<Map<out String?, Int?>> =
            if (report == emptyInOrderOnlyReportOptions) {
                expect.toContain.inOrder.only.entriesOf(arrayOf(a, *aX))
            } else expect.toContain.inOrder.only.entriesOf(arrayOf(a, *aX), report = report)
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

        map = map.toContain.inOrder.only.entriesOf(listOf(1 to "a"))
        subMap = subMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"))
        nKeyMap = nKeyMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"))
        nValueMap = nValueMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"))
        nKeyValueMap = nKeyValueMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"))
        ronKeyValueMap = ronKeyValueMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"))
        starMap = starMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"))

        map = map.toContain.inOrder.only.entriesOf(listOf(1 to "a"), report = {})
        subMap = subMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"), report = {})
        nKeyMap = nKeyMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"), report = {})
        nValueMap = nValueMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"), report = {})
        nKeyValueMap = nKeyValueMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"), report = {})
        ronKeyValueMap = ronKeyValueMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"), report = {})
        starMap = starMap.toContain.inOrder.only.entriesOf(listOf(1 to "a"), report = {})
    }
}
