package ch.tutteli.atrium.reporting.translating

/**
 * Represents a [Translatable] which is not translatable but has only a fixed [name] which serves as [getDefault].
 *
 * Use this class to represent identifiers (method/property names etc.) and the like.
 *
 * @param representation A representation which is not intended to be translated.
 */
//TODO 2.0.0 deprecate
class Untranslatable(private val representation: String) : Translatable {
    override fun getDefault() = representation

    override fun toString(): String = "$representation (Untranslatable)"

    companion object {
        /**
         * An empty string as [Untranslatable].
         */
        val EMPTY = Untranslatable("")
    }
}
