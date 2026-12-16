package ch.tutteli.atrium.reporting.text

import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.reporting.text.impl.DefaultTextObjectFormatter
import ch.tutteli.atrium.reporting.text.impl.TextObjectFormatterCommon.Companion.INDENT
import ch.tutteli.atrium.reporting.translating.UsingDefaultTranslator
import ch.tutteli.atrium.specs.reporting.ObjectFormatterTest
import kotlin.test.Test

class TextObjectFormatterTest : ObjectFormatterTest(::DefaultTextObjectFormatter) {

    val testee = DefaultTextObjectFormatter(UsingDefaultTranslator())

    @Test
    fun a_Char__returns_the_Char_in_apostrophes() {
        expect(testee.format('a')).toEqual("'a'")
    }

    @Test
    fun a_Boolean__returns_the_toString_representation_of_the_Boolean() {
        expect(testee.format(true)).toEqual("true")
        expect(testee.format(false)).toEqual("false")
    }

    @Test
    fun a_String__returns_two_quotes_including_identity_hash_if_empty_String() {
        val string = ""
        val result = testee.format(string)
        expect(result).toEqual("\"\"" + INDENT + "<${System.identityHashCode(string)}>")
    }

    @Test
    fun a_String__returns_the_String_in_quotes_including_identity_hash() {
        val string = "atrium"
        val result = testee.format(string)
        expect(result).toEqual("\"$string\"" + INDENT + "<${System.identityHashCode(string)}>")
    }

    @Test
    fun a_String__returns_line_breaks_does_not_escape() {
        val string = "atrium\nAn assertion framework for Kotlin"
        val result = testee.format(string)
        expect(result).toEqual("\"$string\"" + INDENT + "<${System.identityHashCode(string)}>")
    }

    @Test
    fun a_CharSequence_besides_String__returns_two_quotes_including_type_name_and_identity_hash_if_empty_CharSequence() {
        val value = StringBuilder("")
        val result = testee.format(value)
        expect(result).toEqual(
            "\"\"" + INDENT +
                "(${value::class.qualifiedName} <${System.identityHashCode(value)}>)"
        )
    }

    @Test
    fun a_CharSequence_besides_String__returns_CharSequence_in_quotes_including_type_name_and_identity_hash() {
        val value = StringBuilder("atrium")
        val result = testee.format(value)
        expect(result).toEqual(
            "\"$value\"" + INDENT +
                "(${value::class.qualifiedName} <${System.identityHashCode(value)}>)"
        )
    }

    @Test
    fun an_enum__returns_its_toString_representation_together_with_its_Class_name_but_without_System_identityHash() {
        val enum = Color.Red
        val result = testee.format(Color.Red)
        expect(result).toEqual("Red" + INDENT + "(${enum::class.java.name})")
    }

    @Test
    fun a_Throwable__returns_only_its_Class_name() {
        val result = testee.format(AssertionError("blablabla"))
        expect(result).toEqual(AssertionError::class.java.name)
    }

    @Test
    fun a_Class__returns_its_simpleName_and_name_in_parenthesis() {
        val clazz = TextObjectFormatterTest::class.java
        val result = testee.format(clazz)
        expect(result).toEqual("${clazz.simpleName} (${clazz.name})")
    }

    @Test
    fun on_a_KClass__java_Class_is_the_same__returns_the_simpleName_and_qualified_in_parenthesis() {
        val clazz = TextObjectFormatterTest::class
        val result = testee.format(clazz)
        expect(result).toEqual("${clazz.java.simpleName} (${clazz.java.name})")
        expect(result).toEqual("${clazz.simpleName} (${clazz.qualifiedName})")
    }

    @Test
    fun on_a_KClass__a_primitive_Kotlin_wrapper_class__returns_the_simpleName_and_qualified_in_parenthesis_including_java_s_simpleName() {
        val clazz = Int::class
        val result = testee.format(clazz)
        expect(result).toEqual("${clazz.simpleName} (${clazz.qualifiedName}) -- Class: ${clazz.java.simpleName}")
    }

    @Test
    fun on_a_KClass__a_non_primitive_Kotlin_class__returns_the_simpleName_and_qualified_in_parenthesis_including_java_s_name() {
        val clazz = CharSequence::class
        val result = testee.format(clazz)
        expect(result).toEqual("${clazz.simpleName} (${clazz.qualifiedName}) -- Class: ${clazz.java.name}")
    }

    @Test
    fun output_type_information__type_information_is_still_given_in_the_output_if_no_textual_limiting_occurs() {
        val numbers = mutableListOf<Int>()
        repeat(10) { numbers += it }
        val result = testee.format(numbers)
        val expected = "[${numbers.joinToString(", ")}]$INDENT(${numbers::class.qualifiedName} <${
            System.identityHashCode(numbers)
        }>)"
        expect(result).toEqual(expected)
    }

    @Test
    fun output_type_information__type_information_is_still_given_in_the_output_if_the_textual_representation_is_too_long() {
        val numbers = mutableListOf<Int>()
        repeat(5000) { numbers += it }
        val result = testee.format(numbers)
        val expected =
            "${
                numbers
                    .joinToString(prefix = "[", separator = ", ")
                    .substring(0, 10000)
            }...$INDENT(${numbers::class.qualifiedName} <${System.identityHashCode(numbers)}>)"
        expect(result).toEqual(expected)
    }

    @Test
    fun a_Byte__returns_subject_s_toString_including_type_name_and_identity_hash() {
        val value: Any = 1.toByte()
        val result = testee.format(value)
        expect(result).toEqual(
            value.toString() + INDENT +
                "(${value::class.qualifiedName} <${System.identityHashCode(value)}>)"
        )
    }

    @Test
    fun a_Short__returns_subject_s_toString_including_type_name_and_identity_hash() {
        val value: Any = 1.toShort()
        val result = testee.format(value)
        expect(result).toEqual(
            value.toString() + INDENT +
                "(${value::class.qualifiedName} <${System.identityHashCode(value)}>)"
        )
    }

    @Test
    fun an_Integer__returns_subject_s_toString_including_type_name_and_identity_hash() {
        val value: Any = 1
        val result = testee.format(value)
        expect(result).toEqual(
            value.toString() + INDENT +
                "(${value::class.qualifiedName} <${System.identityHashCode(value)}>)"
        )
    }

    @Test
    fun a_Long__returns_subject_s_toString_including_type_name_and_identity_hash() {
        val value: Any = 1L
        val result = testee.format(value)
        expect(result).toEqual(
            value.toString() + INDENT +
                "(${value::class.qualifiedName} <${System.identityHashCode(value)}>)"
        )
    }

    @Test
    fun a_Float__returns_subject_s_toString_including_type_name_and_identity_hash() {
        val value: Any = 1.0f
        val result = testee.format(value)
        expect(result).toEqual(
            value.toString() + INDENT +
                "(${value::class.qualifiedName} <${System.identityHashCode(value)}>)"
        )
    }

    @Test
    fun a_Double__returns_subject_s_toString_including_type_name_and_identity_hash() {
        val value: Any = 1.0
        val result = testee.format(value)
        expect(result).toEqual(
            value.toString() + INDENT +
                "(${value::class.qualifiedName} <${System.identityHashCode(value)}>)"
        )
    }

    @Test
    fun an_anonymous_class__returns_subject_s_toString_including_type_name_and_identity_hash() {
        val anonymous = object : Any() {
            override fun toString(): String = "anonymous type"
        }
        val result = testee.format(anonymous)
        expect(result).toEqual(
            anonymous.toString() + INDENT
                + "(${anonymous::class.java.name} <${System.identityHashCode(anonymous)}>)"
        )
    }

    @Test
    fun trigger_run_gutter() = Unit
}

private enum class Color {
    Red //, Blue, Green
}
