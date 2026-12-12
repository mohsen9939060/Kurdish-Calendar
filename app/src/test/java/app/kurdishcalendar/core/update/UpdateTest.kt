package app.kurdishcalendar.core.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class SemVerTest {
    @Test
    fun parsesValidVersions() {
        assertEquals(SemVer(1, 2, 3), SemVer.parse("1.2.3"))
        assertEquals(SemVer(1, 2, 3), SemVer.parse("v1.2.3"))
        assertEquals(SemVer(0, 11, 0, "beta.1"), SemVer.parse(" V0.11.0-beta.1+build5 "))
    }

    @Test
    fun rejectsInvalidVersions() {
        listOf("", "1", "1.2", "1.2.3.4", "a.b.c", "1.2.x", "v", "1.2.3-", "-1.2.3", "1.2.3 beta").forEach {
            assertEquals("should reject '$it'", null, SemVer.parse(it))
        }
    }

    @Test
    fun ordersLikeSemanticVersioning() {
        fun v(s: String) = SemVer.parse(s)!!
        assertTrue(v("1.0.0") > v("0.99.99"))
        assertTrue(v("0.11.0") > v("0.10.9"))
        assertTrue(v("0.10.0") > v("0.9.0")) // numeric, not text order
        assertTrue(v("1.0.0") > v("1.0.0-rc.1"))
        assertTrue(v("1.0.0-rc.1") > v("1.0.0-beta.11"))
        assertTrue(v("1.0.0-beta.11") > v("1.0.0-beta.2"))
        assertTrue(v("1.0.0-beta") > v("1.0.0-alpha.9"))
        assertTrue(v("1.0.0-alpha.1") > v("1.0.0-alpha"))
        assertTrue(v("1.0.0-1") < v("1.0.0-alpha"))
        assertEquals(0, v("2.0.0").compareTo(v("v2.0.0")))
    }
}

class UpdateCheckTest {
    private val repo = "someone/Kurdish-Calendar"

    private fun release(tag: String, url: String = "https://github.com/$repo/releases/tag/$tag") =
        """{"tag_name":"$tag","html_url":"$url","prerelease":false,"draft":false,"name":"x"}"""

    private fun fails(problem: UpdateProblem, block: () -> Unit) {
        try {
            block()
            fail("should throw")
        } catch (e: UpdateException) {
            assertEquals(e.message.orEmpty(), problem, e.problem)
        }
    }

    @Test
    fun detectsNewerVersion() {
        val r = UpdateCheck.evaluate("0.10.0", release("v0.11.0"), repo)
        assertEquals(UpdateResult.Available("0.11.0", "https://github.com/$repo/releases/tag/v0.11.0"), r)
    }

    @Test
    fun sameOrOlderIsUpToDate() {
        assertEquals(UpdateResult.UpToDate("0.11.0"), UpdateCheck.evaluate("0.11.0", release("v0.11.0"), repo))
        assertEquals(UpdateResult.UpToDate("0.9.0"), UpdateCheck.evaluate("0.10.0", release("v0.9.0"), repo))
    }

    @Test
    fun prereleaseIsNotNewerThanItsRelease() {
        assertEquals(UpdateResult.UpToDate("1.0.0-rc.1"), UpdateCheck.evaluate("1.0.0", release("v1.0.0-rc.1"), repo))
    }

    @Test
    fun rejectsBadAnswers() {
        fails(UpdateProblem.BAD_RESPONSE) { UpdateCheck.evaluate("0.10.0", "not json", repo) }
        fails(UpdateProblem.BAD_RESPONSE) { UpdateCheck.evaluate("0.10.0", "[]", repo) }
        fails(UpdateProblem.BAD_RESPONSE) { UpdateCheck.evaluate("0.10.0", """{"html_url":"https://github.com/$repo/x"}""", repo) }
        fails(UpdateProblem.BAD_RESPONSE) { UpdateCheck.evaluate("0.10.0", release("latest"), repo) }
        fails(UpdateProblem.BAD_RESPONSE) { UpdateCheck.evaluate("broken", release("v1.0.0"), repo) }
    }

    @Test
    fun refusesLinksOutsideTheRepository() {
        fails(UpdateProblem.BAD_RESPONSE) { UpdateCheck.evaluate("0.10.0", release("v1.0.0", "https://evil.example/download"), repo) }
        fails(UpdateProblem.BAD_RESPONSE) { UpdateCheck.evaluate("0.10.0", release("v1.0.0", "https://github.com/other/repo/releases/1"), repo) }
        fails(UpdateProblem.BAD_RESPONSE) { UpdateCheck.evaluate("0.10.0", release("v1.0.0", "http://github.com/$repo/releases/1"), repo) }
    }

    @Test
    fun validatesRepositoryName() {
        assertEquals("https://api.github.com/repos/$repo/releases/latest", UpdateCheck.apiUrl(repo))
        listOf("", "name", "a/b/c", "a b/c", "../x/y", "a/b?x=1").forEach {
            assertEquals("should reject '$it'", false, UpdateCheck.isValidRepo(it))
        }
    }
}
