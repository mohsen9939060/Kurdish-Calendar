package app.kurdishcalendar.core.update

import app.kurdishcalendar.core.json.JsonException
import app.kurdishcalendar.core.json.MiniJson

enum class UpdateProblem { NETWORK, NO_RELEASE, RATE_LIMIT, BAD_RESPONSE }

class UpdateException(val problem: UpdateProblem, message: String) : Exception(message)

sealed interface UpdateResult {
    data class UpToDate(val latest: String) : UpdateResult

    /** [url] is the release page on github.com for this repository. */
    data class Available(val version: String, val url: String) : UpdateResult
}

/** Reads the answer of the GitHub "latest release" API and decides whether a newer version exists. */
object UpdateCheck {
    private val repoPattern = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

    fun isValidRepo(repo: String): Boolean = repoPattern.matches(repo)

    /** API address for [repo] ("owner/name"). Throws [IllegalArgumentException] for anything else. */
    fun apiUrl(repo: String): String {
        require(isValidRepo(repo)) { "Invalid repository: $repo" }
        return "https://api.github.com/repos/$repo/releases/latest"
    }

    fun evaluate(currentVersion: String, json: String, repo: String): UpdateResult {
        val current = SemVer.parse(currentVersion) ?: throw UpdateException(UpdateProblem.BAD_RESPONSE, "Bad current version")
        val root = try {
            MiniJson.parse(json)
        } catch (e: JsonException) {
            throw UpdateException(UpdateProblem.BAD_RESPONSE, "Not valid JSON: ${e.message}")
        }
        val obj = root as? Map<*, *> ?: throw UpdateException(UpdateProblem.BAD_RESPONSE, "Root is not an object")
        val tag = obj["tag_name"] as? String ?: throw UpdateException(UpdateProblem.BAD_RESPONSE, "No tag_name")
        val latest = SemVer.parse(tag) ?: throw UpdateException(UpdateProblem.BAD_RESPONSE, "Tag is not a version: $tag")
        val url = obj["html_url"] as? String ?: throw UpdateException(UpdateProblem.BAD_RESPONSE, "No html_url")
        // Only ever offer links that stay on this repository's GitHub pages.
        if (!url.startsWith("https://github.com/$repo/")) {
            throw UpdateException(UpdateProblem.BAD_RESPONSE, "Unexpected release link")
        }
        val shown = tag.trimStart('v', 'V')
        return if (latest > current) UpdateResult.Available(shown, url) else UpdateResult.UpToDate(shown)
    }
}
