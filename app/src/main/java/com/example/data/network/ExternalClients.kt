package com.example.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class KaliSystemStatus(
    val connected: Boolean,
    val hostname: String = "",
    val osInfo: String = "",
    val cpuUsage: String = "",
    val memoryUsage: String = "",
    val diskUsage: String = "",
    val uptime: String = "",
    val error: String? = null
)

data class KaliExecResult(
    val success: Boolean,
    val stdout: String,
    val stderr: String,
    val exitCode: Int
)

data class GitHubRepo(
    val name: String,
    val fullName: String,
    val description: String,
    val language: String,
    val stars: Int,
    val defaultBranch: String,
    val htmlUrl: String
)

class ExternalClients {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private fun normalizedUrl(raw: String): String =
        raw.trim().removeSuffix("/").let { if (it.startsWith("http://") || it.startsWith("https://")) it else "http://$it" }

    suspend fun fetchKaliStatus(baseUrl: String, token: String): KaliSystemStatus = withContext(Dispatchers.IO) {
        try {
            val url = "${normalizedUrl(baseUrl)}/status"
            val builder = Request.Builder().url(url).get()
            if (token.isNotBlank()) builder.addHeader("Authorization", "Bearer $token")
            client.newCall(builder.build()).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext KaliSystemStatus(
                        connected = false,
                        error = "HTTP ${resp.code}: ${body.take(140).ifBlank { resp.message }}"
                    )
                }
                val json = runCatching { JSONObject(body) }.getOrNull()
                KaliSystemStatus(
                    connected = true,
                    hostname = json?.optString("hostname", "kali-node") ?: "kali-node",
                    osInfo = json?.optString("os", "Kali GNU/Linux") ?: "Kali GNU/Linux",
                    cpuUsage = json?.optString("cpu", "--") ?: "--",
                    memoryUsage = json?.optString("memory", "--") ?: "--",
                    diskUsage = json?.optString("disk", "--") ?: "--",
                    uptime = json?.optString("uptime", "--") ?: "--"
                )
            }
        } catch (e: Exception) {
            KaliSystemStatus(
                connected = false,
                error = e.localizedMessage ?: "Connection failed. Verify Kali FastAPI bridge is reachable."
            )
        }
    }

    suspend fun executeKaliCommand(baseUrl: String, token: String, command: String): KaliExecResult =
        withContext(Dispatchers.IO) {
            try {
                val url = "${normalizedUrl(baseUrl)}/exec"
                val payload = JSONObject().put("command", command).toString()
                val reqBody = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
                val builder = Request.Builder().url(url).post(reqBody)
                if (token.isNotBlank()) builder.addHeader("Authorization", "Bearer $token")
                client.newCall(builder.build()).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext KaliExecResult(
                            success = false,
                            stdout = "",
                            stderr = "HTTP ${resp.code}: ${body.ifBlank { resp.message }}",
                            exitCode = resp.code
                        )
                    }
                    val json = runCatching { JSONObject(body) }.getOrNull()
                    KaliExecResult(
                        success = true,
                        stdout = json?.optString("stdout", body) ?: body,
                        stderr = json?.optString("stderr", "") ?: "",
                        exitCode = json?.optInt("exit_code", 0) ?: 0
                    )
                }
            } catch (e: Exception) {
                KaliExecResult(
                    success = false,
                    stdout = "",
                    stderr = e.localizedMessage ?: "Failed to reach Kali bridge.",
                    exitCode = -1
                )
            }
        }

    suspend fun uploadFileToKali(baseUrl: String, token: String, fileName: String, bytes: ByteArray): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val url = "${normalizedUrl(baseUrl)}/upload"
                val multipart = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "file",
                        fileName,
                        bytes.toRequestBody("application/octet-stream".toMediaType())
                    )
                    .build()
                val builder = Request.Builder().url(url).post(multipart)
                if (token.isNotBlank()) builder.addHeader("Authorization", "Bearer $token")
                client.newCall(builder.build()).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (resp.isSuccessful) Result.success(body.ifBlank { "Uploaded $fileName (${bytes.size} bytes)" })
                    else Result.failure(IllegalStateException("HTTP ${resp.code}: ${body.ifBlank { resp.message }}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun fetchGitHubRepos(username: String, token: String): Result<List<GitHubRepo>> =
        withContext(Dispatchers.IO) {
            try {
                val cleanUser = username.trim()
                if (cleanUser.isBlank()) return@withContext Result.failure(IllegalArgumentException("Enter a GitHub username"))
                val url = "https://api.github.com/users/$cleanUser/repos?sort=updated&per_page=15"
                val builder = Request.Builder()
                    .url(url)
                    .addHeader("Accept", "application/vnd.github+json")
                    .addHeader("User-Agent", "NexusAI-Android")
                if (token.isNotBlank()) builder.addHeader("Authorization", "Bearer ${token.trim()}")
                client.newCall(builder.build()).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext Result.failure(
                            IllegalStateException("GitHub API HTTP ${resp.code}: ${body.take(140)}")
                        )
                    }
                    val arr = JSONArray(body)
                    val repos = (0 until arr.length()).map { i ->
                        val obj = arr.getJSONObject(i)
                        GitHubRepo(
                            name = obj.optString("name", ""),
                            fullName = obj.optString("full_name", ""),
                            description = obj.optString("description", "").takeIf { it != "null" }.orEmpty(),
                            language = obj.optString("language", "Code").takeIf { it != "null" && it.isNotBlank() } ?: "Code",
                            stars = obj.optInt("stargazers_count", 0),
                            defaultBranch = obj.optString("default_branch", "main"),
                            htmlUrl = obj.optString("html_url", "")
                        )
                    }
                    Result.success(repos)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
