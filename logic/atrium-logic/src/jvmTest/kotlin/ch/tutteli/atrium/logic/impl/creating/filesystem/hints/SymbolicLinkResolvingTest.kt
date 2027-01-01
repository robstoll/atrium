package ch.tutteli.atrium.logic.impl.creating.filesystem.hints

import ch.tutteli.atrium.api.fluent.en_GB.*
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.api.verbs.internal.testFactory
import ch.tutteli.atrium.api.verbs.internal.testfactories.ExpectTestExecutableForTests
import ch.tutteli.atrium.assertions.Assertion
import ch.tutteli.atrium.assertions.AssertionGroup
import ch.tutteli.atrium.assertions.ExplanatoryAssertion
import ch.tutteli.atrium.assertions.WarningAssertionGroupType
import ch.tutteli.atrium.assertions.builders.assertionBuilder
import ch.tutteli.atrium.creating.Expect
import ch.tutteli.atrium.logic.creating.filesystem.hints.explainForResolvedLink
import ch.tutteli.atrium.reporting.translating.TranslatableWithArgs
import ch.tutteli.atrium.reporting.translating.Untranslatable
import ch.tutteli.atrium.specs.fileSystemSupportsCreatingSymlinks
import ch.tutteli.atrium.testfactories.TestFactory
import ch.tutteli.atrium.testfactories.TestFactoryBuilder
import ch.tutteli.atrium.translations.DescriptionPathAssertion.FAILURE_DUE_TO_LINK_LOOP
import ch.tutteli.atrium.translations.DescriptionPathAssertion.HINT_FOLLOWED_SYMBOLIC_LINK
import ch.tutteli.niok.createDirectory
import ch.tutteli.niok.createFile
import ch.tutteli.niok.createSymbolicLink
import ch.tutteli.niok.newDirectory
import ch.tutteli.niok.newFile
import com.nhaarman.mockitokotlin2.*
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.test.Test

/**
 * Throughout this suite, we have to make sure that all paths we use are already completely resolved. Otherwise, we
 * might get additional, unexpected messages because the path to the temporary folder contains a symlink.
 */
class SymbolicLinkResolvingTest {

    @TempDir
    lateinit var rootTempFolder: Path

    // Windows with neither symlink nor admin privilege
    private val supportsSymlinks = fileSystemSupportsCreatingSymlinks()

    private val testAssertion = assertionBuilder.createDescriptive(Untranslatable("testAssertion"), null) { true }

    private fun TestFactoryBuilder<ExpectTestExecutableForTests>.itWithTempFolder(
        description: String,
        body: (tempFolder: Path, resolvedPathConsumer: (Path) -> Assertion) -> Unit
    ) = it(description) {
        assumeTrue(supportsSymlinks, "creating symbolic links is not supported on this file system")
        val resolvedPathConsumer = mock<(Path) -> Assertion> {
            on { this(any()) } doReturn testAssertion
        }
        body(Files.createTempDirectory(rootTempFolder, "test"), resolvedPathConsumer)
    }

    private fun TestFactoryBuilder<ExpectTestExecutableForTests>.itWithoutFurtherInteractions(
        description: String,
        body: (tempFolder: Path, resolvedPathConsumer: (Path) -> Assertion) -> Unit
    ) = itWithTempFolder(description) { tempFolder, resolvedPathConsumer ->
        body(tempFolder, resolvedPathConsumer)
        verifyNoMoreInteractions(resolvedPathConsumer)
    }

    @Test
    fun trigger_run_gutter() = Unit

    @TestFactory
    fun explainForResolvedLink() = testFactory {
        describe("resolves correctly") {
            itWithoutFurtherInteractions("resolves an existing file to itself") { tempFolder, resolvedPathConsumer ->
                val file = tempFolder.newFile("testFile").toRealPath()

                explainForResolvedLink(file, resolvedPathConsumer)
                verify(resolvedPathConsumer)(file)
            }

            itWithoutFurtherInteractions("resolves an existing directory to itself") { tempFolder, resolvedPathConsumer ->
                val folder = tempFolder.newFile("testDir").toRealPath()

                explainForResolvedLink(folder, resolvedPathConsumer)
                verify(resolvedPathConsumer)(folder)
            }

            itWithoutFurtherInteractions("resolves a non-existent path to itself") { tempFolder, resolvedPathConsumer ->
                val notExisting = tempFolder.toRealPath().resolve("notExisting")

                explainForResolvedLink(notExisting, resolvedPathConsumer)
                verify(resolvedPathConsumer)(notExisting)
            }

            itWithoutFurtherInteractions("resolves a relative path to its absolute target") { _, resolvedPathConsumer ->
                val relativePath = Paths.get(".")

                explainForResolvedLink(relativePath, resolvedPathConsumer)
                verify(resolvedPathConsumer)(relativePath.toRealPath())
            }

            itWithoutFurtherInteractions("resolves a symbolic link to its target") { tempFolder, resolvedPathConsumer ->
                val testDir = tempFolder.newDirectory("symbolic-to-target").toRealPath()
                val target = testDir.resolve("notExisting")
                val link = target.createSymbolicLink(testDir.resolve("link"))

                explainForResolvedLink(link, resolvedPathConsumer)
                verify(resolvedPathConsumer)(target)
            }

            itWithoutFurtherInteractions("a relative symbolic link to its absolute target") { tempFolder, resolvedPathConsumer ->
                val testDir = tempFolder.newDirectory("relative-symbolic-to-target").toRealPath()
                val target = testDir.resolve("testFile").createFile()
                val folder = testDir.resolve("testFolder").createDirectory()
                val relativeLink =
                    Paths.get("..").resolve(target.fileName).createSymbolicLink(folder.resolve("testLink"))

                explainForResolvedLink(relativeLink, resolvedPathConsumer)
                verify(resolvedPathConsumer)(target)
            }

            itWithoutFurtherInteractions("resolves a symbolic link chain as far as possible") { tempFolder, resolvedPathConsumer ->
                val testDir = tempFolder.newDirectory("chain").toRealPath()
                val nowhere = testDir.resolve("dont-exist")
                val toNowhere = nowhere.createSymbolicLink(testDir.resolve("link-to-nowhere"))
                val start = toNowhere.createSymbolicLink(tempFolder.resolve("start"))

                explainForResolvedLink(start, resolvedPathConsumer)
                verify(resolvedPathConsumer)(nowhere)
            }

            itWithoutFurtherInteractions("resolves multiple symbolic links to their target") { tempFolder, resolvedPathConsumer ->
                val testDir = tempFolder.newDirectory("multi-links").toRealPath()
                val target = testDir.resolve("notExisting")
                val grandparent = testDir.resolve("__linksgrandparent").createDirectory()
                val parent = grandparent.resolve("step").createDirectory()
                val grandparentLink = grandparent.createSymbolicLink(testDir.resolve("__linkTo_grandparent"))
                val innerLink = target.createSymbolicLink(parent.resolve("__linkTo_${target.fileName}"))
                val innerLinkInGrandparentLink = grandparentLink.resolve(parent.fileName).resolve(innerLink.fileName)
                val linkToInnerLink = innerLinkInGrandparentLink.createSymbolicLink(
                    tempFolder.resolve("__transitive_linkTo_${target.fileName}")
                )

                explainForResolvedLink(linkToInnerLink, resolvedPathConsumer)
                verify(resolvedPathConsumer)(target)
            }
        }

        describe("explains correctly") {
            itWithTempFolder("returns the original assertion if no link is involved") { tempFolder, resolvedPathConsumer ->
                val file = tempFolder.newFile("testFile").toRealPath()

                val resultAssertion = explainForResolvedLink(file, resolvedPathConsumer)
                expect(resultAssertion).toBeTheInstance(testAssertion)
            }

            itWithTempFolder("adds an explanation for one symbolic link") { tempFolder, resolvedPathConsumer ->
                val testDir = tempFolder.newDirectory("link").toRealPath()
                val target = testDir.resolve("notExisting")
                val link = target.createSymbolicLink(testDir.resolve("link"))

                val resultAssertion = explainForResolvedLink(link, resolvedPathConsumer)
                expect(resultAssertion).toBeAnInstanceOf<AssertionGroup>()
                    .feature { p(it::assertions) }.toContainExactly(
                        { describesLink(link, target) },
                        { toBeTheInstance(testAssertion) }
                    )
            }

            itWithTempFolder("adds explanations for a symbolic link chain as far as possible") { tempFolder, resolvedPathConsumer ->
                val testDir = tempFolder.newDirectory("chain").toRealPath()
                val nowhere = testDir.resolve("dont-exist")
                val toNowhere = nowhere.createSymbolicLink(testDir.resolve("link-to-nowhere"))
                val start = toNowhere.createSymbolicLink(testDir.resolve("start"))

                val resultAssertion = explainForResolvedLink(start, resolvedPathConsumer)
                expect(resultAssertion).toBeAnInstanceOf<AssertionGroup>()
                    .feature { p(it::assertions) }.toContainExactly(
                        { describesLink(start, toNowhere) },
                        { describesLink(toNowhere, nowhere) },
                        { toBeTheInstance(testAssertion) }
                    )
            }

            itWithTempFolder("adds explanations for multiple symbolic links") { tempFolder, resolvedPathConsumer ->
                val testDir = tempFolder.newDirectory("multi-links").toRealPath()
                val target = testDir.resolve("notExisting")
                val grandparent = testDir.resolve("__linksgrandparent").createDirectory()
                val parent = grandparent.resolve("step").createDirectory()
                val grandparentLink = grandparent.createSymbolicLink(testDir.resolve("__linkTo_grandparent"))
                val innerLink = target.createSymbolicLink(parent.resolve("__linkTo_${target.fileName}"))
                val innerLinkInGrandparentLink =
                    grandparentLink.resolve(parent.fileName).resolve(innerLink.fileName)
                val linkToInnerLink = innerLinkInGrandparentLink.createSymbolicLink(
                    testDir.resolve("__transitive_linkTo_${target.fileName}")
                )

                val resultAssertion = explainForResolvedLink(linkToInnerLink, resolvedPathConsumer)
                expect(resultAssertion).toBeAnInstanceOf<AssertionGroup>()
                    .feature { p(it::assertions) }.toContainExactly(
                        { describesLink(linkToInnerLink, innerLinkInGrandparentLink) },
                        { describesLink(grandparentLink, grandparent) },
                        { describesLink(innerLink, target) },
                        { toBeTheInstance(testAssertion) }
                    )
            }

            itWithTempFolder("does not assume a link loop even if the same link appears multiple times") { tempFolder, resolvedPathConsumer ->
                val testDir = tempFolder.newDirectory("multi-non-loop").toRealPath()
                val barLink = testDir.createSymbolicLink(testDir.resolve("bar"))
                val target = testDir.resolve("target").createFile()
                val testLink = barLink.resolve(barLink.fileName).resolve(barLink.fileName).resolve(target.fileName)

                val resultAssertion = explainForResolvedLink(testLink, resolvedPathConsumer)
                expect(resultAssertion).toBeAnInstanceOf<AssertionGroup>()
                    .feature { p(it::assertions) }.toContainExactly(
                        { describesLink(barLink, testDir) },
                        { describesLink(barLink, testDir) },
                        { describesLink(barLink, testDir) },
                        { toBeTheInstance(testAssertion) }
                    )
            }
        }

        itWithTempFolder("adds an explanation for link loops") { tempFolder, resolvedPathConsumer ->
            val testDir = tempFolder.newDirectory("link-loop").toRealPath()
            val a = testDir.resolve("linkA")
            val b = a.createSymbolicLink(testDir.resolve("linkB"))
            b.createSymbolicLink(a)

            val resultAssertion = explainForResolvedLink(a, resolvedPathConsumer)
            expect(resultAssertion).toBeAnInstanceOf<AssertionGroup>()
                .feature { p(it::assertions) }.toContainExactly(
                    { describesLink(a, b) },
                    { describesLink(b, a) },
                    { describesLinkLoop(a, b, a) },
                    { toBeTheInstance(testAssertion) }
                )
        }

        itWithTempFolder("adds an explanation for more subtle link loops") { tempFolder, resolvedPathConsumer ->
            val testDir = tempFolder.newDirectory("sneaky-loop").toRealPath()
            val foo = testDir.resolve("foo").createDirectory()
            val fooLink = foo.createSymbolicLink(testDir.resolve("bar"))
            val link = fooLink.resolve("link").createSymbolicLink(foo.resolve("link"))

            val resultAssertion = explainForResolvedLink(link, resolvedPathConsumer)
            expect(resultAssertion).toBeAnInstanceOf<AssertionGroup>()
                .feature { p(it::assertions) }.toContainExactly(
                    { describesLink(link, fooLink.resolve("link")) },
                    { describesLink(fooLink, foo) },
                    { describesLinkLoop(link, link) },
                    { toBeTheInstance(testAssertion) }
                )
        }

        itWithTempFolder("keeps explanations for links that are not part of the loop") { tempFolder, resolvedPathConsumer ->
            val testDir = tempFolder.newDirectory("link-loop").toRealPath()
            val a = testDir.resolve("linkA")
            val c = a.createSymbolicLink(testDir.resolve("linkC"))
            val b = c.createSymbolicLink(testDir.resolve("linkB"))
            b.createSymbolicLink(a)
            val grandparent = testDir.resolve("__linksgrandparent").createDirectory()
            val parent = grandparent.resolve("step").createDirectory()
            val grandparentLink = grandparent.createSymbolicLink(testDir.resolve("__linkTo_grandparent"))
            val innerLink = a.createSymbolicLink(parent.resolve("__linkTo_${a.fileName}"))
            val innerLinkInGrandparentLink = grandparentLink.resolve(parent.fileName).resolve(innerLink.fileName)
            val linkToInnerLink =
                innerLinkInGrandparentLink.createSymbolicLink(testDir.resolve("__transitive_linkTo_${a.fileName}"))

            val resultAssertion = explainForResolvedLink(linkToInnerLink, resolvedPathConsumer)
            expect(resultAssertion).toBeAnInstanceOf<AssertionGroup>()
                .feature { p(it::assertions) }.toContainExactly(
                    { describesLink(linkToInnerLink, innerLinkInGrandparentLink) },
                    { describesLink(grandparentLink, grandparent) },
                    { describesLink(innerLink, a) },
                    { describesLink(a, b) },
                    { describesLink(b, c) },
                    { describesLink(c, a) },
                    { describesLinkLoop(a, b, c, a) },
                    { toBeTheInstance(testAssertion) }
                )
        }
    }
}

fun <T : Assertion> Expect<T>.describesLink(link: Path, target: Path) {
    toBeAnInstanceOf<ExplanatoryAssertion> {
        feature { p(it::explanation) }.toEqual(
            TranslatableWithArgs(HINT_FOLLOWED_SYMBOLIC_LINK, link, target)
        )
    }
}

fun <T : Assertion> Expect<T>.describesLinkLoop(vararg loop: Path) {
    toBeAnInstanceOf<AssertionGroup> {
        feature { p(it::assertions) }.toContainExactly {
            toBeAnInstanceOf<ExplanatoryAssertion> {
                val expectedExplanation = TranslatableWithArgs(FAILURE_DUE_TO_LINK_LOOP, loop.joinToString(" -> "))
                feature { p(it::explanation) }.toEqual(expectedExplanation)
            }
        }
        feature { p(it::type) }.toEqual(WarningAssertionGroupType)
    }
}
