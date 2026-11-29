package ch.tutteli.atrium.api.fluent.en_GB

import ch.tutteli.atrium.creating.Expect
import ch.tutteli.atrium.specs.integration.AbstractCharSequenceToContainRegexExpectationsTest
import kotlin.test.Test

class CharSequenceToContainRegexMatchForExpectationsTest : AbstractCharSequenceToContainRegexExpectationsTest(
    getAtLeastTripleRegex(),
    getAtLeastIgnoringCaseTripleString(),
    getShortcutTripleRegex(),
    getAtMostTripleRegex(),
    getAtMostIgnoringCaseTripleString()
) {
    @Test
    fun trigger_run_gutter() = Unit

    companion object : CharSequenceToContainSpecBase() {

        private fun getAtLeastTripleRegex() =
            { what: String, times: String -> "$toContain $what $atLeast $times" } to
                ("$toContain.$atLeast.$regex" to ::toContainAtLeastRegex)

        private fun toContainAtLeastRegex(expect: Expect<CharSequence>, atLeast: Int, a: String, aX: Array<out String>) =
            expect.toContain.atLeast(atLeast).matchFor(a.toRegex(), *aX.map { it.toRegex() }.toTypedArray())

        private fun getAtLeastIgnoringCaseTripleString() =
            { what: String, times: String -> "$toContain $ignoringCase $what $atLeast $times" } to
                ("$toContain.$atLeast.$ignoringCase.$regex" to ::toContainAtLeastIgnoringCase)

        private fun toContainAtLeastIgnoringCase(
            expect: Expect<CharSequence>,
            atLeast: Int,
            a: String,
            aX: Array<out String>
        ) = if (atLeast == 1) expect.toContain.ignoringCase.regex(a, *aX)
        else expect.toContain.ignoringCase.atLeast(atLeast).regex(a, *aX)

        private fun getShortcutTripleRegex() =
            { what: String, times: String -> "$toContain $what $atLeast $times" } to
                (toContainRegex to ::toContainShortcutRegex)

        private fun toContainShortcutRegex(expect: Expect<CharSequence>, a: String, aX: Array<out String>) =
            expect.toContainRegex(a.toRegex(), *aX.map { it.toRegex() }.toTypedArray())

        private fun getAtMostTripleRegex() =
            { what: String, times: String -> "$toContain $what $atMost $times" } to
                ("$toContain.$atMost.$regex" to ::toContainAtMostRegex)

        private fun toContainAtMostRegex(expect: Expect<CharSequence>, atMost: Int, a: String, aX: Array<out String>) =
            expect.toContain.atMost(atMost).matchFor(a.toRegex(), *aX.map { it.toRegex() }.toTypedArray())

        private fun getAtMostIgnoringCaseTripleString() =
            { what: String, times: String -> "$toContain $ignoringCase $what $atMost $times" } to
                ("$toContain.$ignoringCase.$atMost.$regex" to ::toContainAtMostIgnoringCase)

        private fun toContainAtMostIgnoringCase(
            expect: Expect<CharSequence>,
            atMost: Int,
            a: String,
            aX: Array<out String>
        ) = expect.toContain.ignoringCase.atMost(atMost).regex(a, *aX)
    }
}
