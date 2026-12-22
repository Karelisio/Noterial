package io.karelisio.noterial.backup

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Erreur HTTP de l'API GitHub ; [message] est déjà en français pour l'écran. Le jeton n'y figure jamais. */
class GitHubError(val code: Int, message: String) : IOException(message)

/** Appels REST GitHub, minimaux (HttpURLConnection). */
open class GitHub(private val token: String) {

    fun get(path: String): Any = call("GET", path, null)
    fun post(path: String, body: JSONObject) = call("POST", path, body) as JSONObject
    fun patch(path: String, body: JSONObject) = call("PATCH", path, body) as JSONObject
    fun put(path: String, body: JSONObject) = call("PUT", path, body) as JSONObject

    fun repos(): List<JSONObject> {
        val list = get("/user/repos?per_page=100&sort=updated") as JSONArray
        return (0 until list.length()).map(list::getJSONObject)
    }

    /** Contenu d'un blob (base64 côté API). */
    fun blob(repo: String, sha: String): ByteArray =
        Base64.decode((get("/repos/$repo/git/blobs/$sha") as JSONObject).getString("content"), Base64.DEFAULT)

    protected open fun call(method: String, path: String, body: JSONObject?): Any {
        val c = URL("https://api.github.com$path").openConnection() as HttpURLConnection
        try {
            c.requestMethod = method // l'implémentation Android (OkHttp) accepte PATCH, contrairement à celle du JDK
            c.connectTimeout = 15_000
            c.readTimeout = 30_000
            c.setRequestProperty("Authorization", "Bearer $token")
            c.setRequestProperty("Accept", "application/vnd.github+json")
            c.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            c.setRequestProperty("User-Agent", "Noterial")
            if (body != null) {
                c.doOutput = true
                c.setRequestProperty("Content-Type", "application/json")
                c.outputStream.use { it.write(body.toString().toByteArray()) }
            }
            val code = c.responseCode
            val text = (if (code < 400) c.inputStream else c.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code >= 400) throw GitHubError(code, describe(code, text))
            return if (text.trimStart().startsWith("[")) JSONArray(text) else JSONObject(text.ifBlank { "{}" })
        } finally {
            c.disconnect()
        }
    }

    private fun describe(code: Int, body: String): String {
        val msg = runCatching { JSONObject(body).optString("message") }.getOrDefault("")
        return when (code) {
            401 -> "Jeton refusé : il est invalide ou a expiré. Crée-en un nouveau."
            403 -> if ("rate limit" in msg.lowercase()) "GitHub limite les envois pour l'instant : nouvel essai plus tard."
            else "Le jeton n'a pas le droit d'écrire dans ce dépôt (Contents › Read and write)."
            404 -> "Dépôt introuvable, ou le jeton n'y a pas accès."
            409 -> "Le dépôt est vide."
            // GitHub recopie parfois tout le contenu envoyé dans son message : première ligne, tronquée.
            else -> "GitHub a répondu $code${if (msg.isNotEmpty()) " : ${msg.lineSequence().first().take(120)}" else ""}."
        }
    }

    companion object {
        /** Liens préremplis (doc GitHub : name, description, expires_in, <permission>=write ; le choix du dépôt n'est pas préremplissable). */
        val NEW_REPO_URL = "https://github.com/new?name=noterial-textes&visibility=private&description=" +
            enc("Mes textes Noterial (sauvegarde)")
        val NEW_TOKEN_URL = "https://github.com/settings/personal-access-tokens/new?name=Noterial&description=" +
            enc("Sauvegarde des textes Noterial") + "&expires_in=366&contents=write"

        /** Entrée d'arbre Git Data : contenu, blob existant, ou suppression (sha null). */
        fun treeEntry(path: String, sha: String?, content: String?): JSONObject =
            JSONObject().put("path", path).put("mode", "100644").put("type", "blob")
                .put(if (content != null) "content" else "sha", content ?: sha ?: JSONObject.NULL)

        private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
    }
}

/** Jeton chiffré en AES/GCM par une clé de l'AndroidKeyStore (jamais exportable, jamais sauvegardée). */
object TokenCipher {
    private const val ALIAS = "noterial-github"

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(
                KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build(),
            )
        }.generateKey()
    }

    fun encrypt(plain: String): String {
        val c = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, key()) }
        return Base64.encodeToString(c.iv + c.doFinal(plain.toByteArray()), Base64.NO_WRAP)
    }

    fun decrypt(stored: String): String? = runCatching {
        val bytes = Base64.decode(stored, Base64.NO_WRAP)
        val c = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes, 0, 12)) }
        String(c.doFinal(bytes, 12, bytes.size - 12))
    }.getOrNull()
}
