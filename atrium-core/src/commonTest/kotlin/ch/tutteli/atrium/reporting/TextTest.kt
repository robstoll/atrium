package ch.tutteli.atrium.reporting

import ch.tutteli.atrium.api.fluent.en_GB.messageToContain
import ch.tutteli.atrium.api.fluent.en_GB.toThrow
import ch.tutteli.atrium.api.verbs.internal.expect
import kotlin.test.Test

class TextTest {

    @Test
    fun creating_a_Text__empty_string_throws_IllegalArgumentException() {
        expect {
            Text("")
        }.toThrow<IllegalArgumentException> {
            messageToContain("use Text.EMPTY instead")
        }
    }

    @Test
    fun creating_a_Text__blank_string_does_not_throw() {
        Text("  ")
    }
}
