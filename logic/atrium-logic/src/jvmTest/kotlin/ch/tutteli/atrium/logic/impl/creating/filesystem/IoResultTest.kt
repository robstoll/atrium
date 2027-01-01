package ch.tutteli.atrium.logic.impl.creating.filesystem

import ch.tutteli.atrium.api.fluent.en_GB.*
import ch.tutteli.atrium.api.verbs.internal.expect
import ch.tutteli.atrium.logic.creating.filesystem.Failure
import ch.tutteli.atrium.logic.creating.filesystem.IoResult
import ch.tutteli.atrium.logic.creating.filesystem.Success
import ch.tutteli.atrium.logic.creating.filesystem.runCatchingIo
import java.nio.file.Paths
import kotlin.test.Test

class IoResultTest {

    private val testPath = Paths.get("/test")

    @Test
    fun runCatchingIo__creates_a_Success_if_the_block_completes_normally() {
        val result = testPath.runCatchingIo { "testString" }
        expect(result).toBeAnInstanceOf<Success<String>> {
            feature(IoResult<*>::path).toEqual(testPath)
            feature(Success<*>::value).toEqual("testString")
        }
    }

    @Test
    fun runCatchingIo__creates_a_Failure_if_the_block_throws_an_IOException() {
        val testException = NoSuchFileException(testPath.toFile())
        val result = testPath.runCatchingIo { throw testException }
        expect(result).toBeAnInstanceOf<Failure> {
            feature(IoResult<*>::path).toEqual(testPath)
            feature(Failure::exception).toBeTheInstance(testException)
        }
    }

    @Test
    fun runCatchingIo__rethrows_other_exceptions() {
        expect {
            testPath.runCatchingIo { throw IllegalStateException() }
        }.toThrow<IllegalStateException>()
    }
}
