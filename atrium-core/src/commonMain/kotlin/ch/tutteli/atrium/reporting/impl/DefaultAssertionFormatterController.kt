package ch.tutteli.atrium.reporting.impl

import ch.tutteli.atrium.assertions.Assertion
import ch.tutteli.atrium.assertions.AssertionGroup
import ch.tutteli.atrium.assertions.InvisibleAssertionGroupType
import ch.tutteli.atrium.reporting.AssertionFormatter
import ch.tutteli.atrium.reporting.AssertionFormatterController
import ch.tutteli.atrium.reporting.AssertionFormatterParameterObject

/**
 * Represents an [AssertionFormatterController] which does nothing special in addition
 * but just the job of the controller :)
 *
 * @see AssertionFormatterController
 */
class DefaultAssertionFormatterController : AssertionFormatterController {
    private val assertionFormatters = mutableListOf<AssertionFormatter>()

    override fun format(assertion: Assertion, parameterObject: AssertionFormatterParameterObject) {
        if (noNeedToFormat(assertion, parameterObject)) return

        val assertionFormatter = assertionFormatters
            .firstOrNull { it.canFormat(assertion) }
            ?: AssertionFormatterController.noSuitableAssertionFormatterFound(assertion)

        when (assertion) {
            is AssertionGroup -> formatGroup(assertion, assertionFormatter, parameterObject)
            else -> assertionFormatter.format(assertion, parameterObject)
        }
    }

    private fun noNeedToFormat(assertion: Assertion, parameterObject: AssertionFormatterParameterObject): Boolean {
        //assertionFilter only applies if:
        // - we are not in an expectation-group which should not be filtered (e.g. explanatory or summary group) and
        // - if the given assertion is not an explanatory expectation-group either.
        return parameterObject.isNotInDoNotFilterGroup()
            && !isExplanatoryAssertionGroup(assertion)
            && !parameterObject.assertionFilter(assertion)
    }

    private fun formatGroup(
        assertionGroup: AssertionGroup,
        assertionFormatter: AssertionFormatter,
        parameterObject: AssertionFormatterParameterObject
    ) {
        assertionFormatter.formatGroup(
            assertionGroup,
            parameterObject
        ) { childParameterObject, formatAssertionInGroup ->
            assertionGroup.assertions
                .filter { !noNeedToFormat(it, childParameterObject) }
                .forEach { formatChild(it, childParameterObject, formatAssertionInGroup) }
        }
    }

    private fun formatChild(
        it: Assertion,
        parameterObject: AssertionFormatterParameterObject,
        formatAssertionInGroup: (Assertion) -> Unit
    ) {
        if (it is AssertionGroup && it.type is InvisibleAssertionGroupType) {
            // an invisible group is transparent regarding the formatting but not regarding filtering;
            // if it holds, its children hold as well and shall not be formatted -- otherwise an explanatory
            // group would be formatted because it is exempt from filtering (see noNeedToFormat)
            if (noNeedToFormat(it, parameterObject)) return
            it.assertions.forEach { formatChild(it, parameterObject, formatAssertionInGroup) }
        } else {
            formatAssertionInGroup(it)
        }
    }

    override fun register(assertionFormatter: AssertionFormatter) {
        assertionFormatters.add(assertionFormatter)
    }
}
