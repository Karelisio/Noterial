package io.karelisio.noterial.backup

import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Base64

/** Dépôt GitHub en mémoire : la partie de la Git Data API dont se sert la synchro. */
class FakeGitHub(var name: String = "moi/textes") : GitHub("jeton") {
    val files = sortedMapOf<String, String>() // chemin → sha
    private val blobs = HashMap<String, ByteArray>()
    private val trees = HashMap<String, Map<String, String>>()
    private val commits = HashMap<String, String>()
    private var head = "c0"
    var private = true
    var commitCount = 0
    var failNextPush = false

    init { commits[head] = "t0" }

    fun write(path: String, bytes: ByteArray) {
        val sha = gitBlobSha(bytes)
        blobs[sha] = bytes
        files[path] = sha
    }
    fun write(path: String, text: String) = write(path, text.toByteArray())
    fun read(path: String) = String(blobs.getValue(files.getValue(path)))
    val texts get() = files.keys.filter { it.endsWith(".md") }
    val memos get() = files.keys.filter { it.endsWith(".m4a") }

    override fun call(method: String, path: String, body: JSONObject?): Any {
        val repo = "/repos/$name"
        // GitHub redirige les lectures d'un dépôt renommé, pas les écritures.
        if (!path.startsWith(repo) && method != "GET") throw GitHubError(404, "Introuvable")
        val rest = path.split('/').drop(4).joinToString("/")
        return when {
            rest.isEmpty() -> JSONObject().put("full_name", name).put("private", private).put("default_branch", "main")
            method == "GET" && rest.startsWith("git/ref") -> JSONObject().put("object", JSONObject().put("sha", head))
            method == "GET" && rest.startsWith("git/commits/") -> JSONObject().put("tree", JSONObject().put("sha", commits.getValue(rest.substringAfterLast('/'))))
            method == "GET" && rest.startsWith("git/trees/") -> JSONObject().put("tree", JSONArray(files.map { (p, s) -> JSONObject().put("path", p).put("sha", s).put("type", "blob") }))
            method == "GET" && rest.startsWith("git/blobs/") -> {
                val bytes = blobs[rest.substringAfterLast('/')] ?: throw GitHubError(404, "Introuvable")
                JSONObject().put("content", Base64.getMimeEncoder().encodeToString(bytes))
            }
            rest == "git/blobs" -> {
                val bytes = Base64.getDecoder().decode(body!!.getString("content"))
                gitBlobSha(bytes).let { blobs[it] = bytes; JSONObject().put("sha", it) }
            }
            rest == "git/trees" -> {
                val next = HashMap(files)
                val entries = body!!.getJSONArray("tree")
                (0 until entries.length()).map(entries::getJSONObject).forEach { e ->
                    val p = e.getString("path")
                    when {
                        e.has("content") -> e.getString("content").toByteArray().let { val s = gitBlobSha(it); blobs[s] = it; next[p] = s }
                        e.isNull("sha") -> next.remove(p) ?: throw GitHubError(422, "Chemin absent : $p")
                        else -> next[p] = e.getString("sha")
                    }
                }
                val sha = "t${trees.size + 1}"
                trees[sha] = next
                JSONObject().put("sha", sha)
            }
            rest == "git/commits" -> "c${commits.size}".let { commits[it] = body!!.getString("tree"); JSONObject().put("sha", it) }
            method == "PATCH" -> {
                if (failNextPush) { failNextPush = false; throw IOException("coupure") }
                head = body!!.getString("sha")
                files.clear()
                files.putAll(trees.getValue(commits.getValue(head)))
                commitCount++
                JSONObject()
            }
            else -> throw GitHubError(500, "$method $path")
        }
    }
}
