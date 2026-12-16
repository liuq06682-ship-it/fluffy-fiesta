package com.lumen.mobile

import android.app.Activity
import android.os.Bundle
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.Signature
import java.util.UUID
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Lumen Mobile 0.3: local task node with an explicit HTTPS connectivity check.
 * Tasks are a small allow-listed set; no arbitrary code execution or network access.
 */
class MainActivity : Activity() {
    private val alias = "lumen.device.identity.v1"
    private val prefs by lazy { getSharedPreferences("lumen_node", Context.MODE_PRIVATE) }
    private lateinit var status: TextView
    private lateinit var taskView: TextView
    private val worker: ExecutorService = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = TextView(this).apply {
            text = "LOVE GPT · Lumen"
            textSize = 26f
            gravity = Gravity.CENTER
        }
        val intro = TextView(this).apply {
            text = "手机节点 · 第二阶段\n\n本版本保留本机身份密钥和本地任务队列。新增手动 HTTPS 网络连通性检测；不会上传本地任务，也不申请麦克风、摄像头或定位权限。"
            textSize = 16f
            setPadding(0, 20, 0, 20)
        }
        val identityButton = Button(this).apply {
            text = "检查本机身份与签名"
            setOnClickListener { checkIdentity() }
        }
        val networkButton = Button(this).apply {
            text = "测试互联网 HTTPS 连接"
            setOnClickListener { testInternetConnection() }
        }
        val addTaskButton = Button(this).apply {
            text = "添加一个本地演示任务"
            setOnClickListener { addDemoTask() }
        }
        val runTaskButton = Button(this).apply {
            text = "执行待处理任务"
            setOnClickListener { runPendingTasks() }
        }
        status = TextView(this).apply {
            textSize = 15f
            setPadding(0, 16, 0, 12)
        }
        taskView = TextView(this).apply {
            textSize = 14f
            setPadding(0, 12, 0, 12)
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            addView(title)
            addView(intro)
            addView(identityButton)
            addView(networkButton)
            addView(addTaskButton)
            addView(runTaskButton)
            addView(status)
            addView(taskView)
        }
        setContentView(ScrollView(this).apply { addView(layout) })
        refreshUi()
    }

    private fun testInternetConnection() {
        status.text = "正在通过 HTTPS 检查互联网连接……"
        worker.execute {
            var connection: HttpsURLConnection? = null
            val message = try {
                connection = (URL("https://www.cloudflare.com/cdn-cgi/trace").openConnection() as HttpsURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                    instanceFollowRedirects = false
                    setRequestProperty("Accept", "text/plain")
                    setRequestProperty("Cache-Control", "no-cache")
                }
                val code = connection.responseCode
                if (code == HttpsURLConnection.HTTP_OK) {
                    "HTTPS 连接成功。手机已能访问互联网检测服务。\n这不是 AI 服务连接，也没有上传本地任务或设备私钥。"
                } else {
                    "检测服务返回 HTTP $code。网络可能可用，但本次连通性检测未通过。"
                }
            } catch (error: Exception) {
                "HTTPS 检测失败：${error.javaClass.simpleName}。请检查网络、VPN 或 DNS 后重试。"
            } finally {
                connection?.disconnect()
            }
            runOnUiThread { status.text = message }
        }
    }

    private fun ensureIdentityKey() {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (keyStore.containsAlias(alias)) return

        val generator = KeyPairGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_EC,
            "AndroidKeyStore"
        )
        val spec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
        )
            .setAlgorithmParameterSpec(java.security.spec.ECGenParameterSpec("secp256r1"))
            .setDigests(KeyProperties.DIGEST_SHA256)
            .setUserAuthenticationRequired(false)
            .build()
        generator.initialize(spec)
        generator.generateKeyPair()
    }

    private fun signText(value: String): ByteArray {
        ensureIdentityKey()
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val privateKey = keyStore.getKey(alias, null) as java.security.PrivateKey
        return Signature.getInstance("SHA256withECDSA").run {
            initSign(privateKey)
            update(value.toByteArray(Charsets.UTF_8))
            sign()
        }
    }

    private fun checkIdentity() {
        try {
            ensureIdentityKey()
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val certificate = keyStore.getCertificate(alias)
            val challenge = ByteArray(32).also { SecureRandom().nextBytes(it) }
            val signer = Signature.getInstance("SHA256withECDSA")
            signer.initSign(keyStore.getKey(alias, null) as java.security.PrivateKey)
            signer.update(challenge)
            val signed = signer.sign()
            val verifier = Signature.getInstance("SHA256withECDSA")
            verifier.initVerify(certificate.publicKey)
            verifier.update(challenge)
            val valid = verifier.verify(signed)
            val fingerprint = MessageDigest.getInstance("SHA-256")
                .digest(certificate.publicKey.encoded)
                .take(12)
                .joinToString(":") { "%02X".format(it) }
            status.text = if (valid) {
                "身份状态：已就绪\n本地随机挑战签名：成功\n设备公钥指纹：\n$fingerprint\n私钥由 Android Keystore 管理。"
            } else {
                "身份验证失败，请停止使用并检查设备。"
            }
        } catch (error: Exception) {
            status.text = "身份检查失败：${error.javaClass.simpleName}：${error.message ?: "无详细信息"}"
        }
    }

    private fun addDemoTask() {
        val id = UUID.randomUUID().toString()
        val created = System.currentTimeMillis()
        val payload = "Lumen local node ready"
        val canonical = "LOCAL_STATUS|$id|$created|$payload"
        try {
            val signature = signText(canonical)
            val record = JSONObject().apply {
                put("id", id)
                put("type", "LOCAL_STATUS")
                put("payload", payload)
                put("createdAt", created)
                put("status", "PENDING")
                put("signature", signature.joinToString("") { "%02x".format(it) })
            }
            val tasks = readTasks()
            tasks.put(record)
            saveTasks(tasks)
            status.text = "已添加任务：${id.take(8)}\n任务签名已由本机身份密钥生成。"
            refreshUi()
        } catch (error: Exception) {
            status.text = "添加任务失败：${error.javaClass.simpleName}：${error.message ?: "无详细信息"}"
        }
    }

    private fun verifyTaskSignature(task: JSONObject): Boolean {
        return try {
            val id = task.getString("id")
            val type = task.getString("type")
            val createdAt = task.getLong("createdAt")
            val payload = task.getString("payload")
            val signatureHex = task.getString("signature")
            if (type != "LOCAL_STATUS" || signatureHex.isBlank() ||
                signatureHex.length % 2 != 0 || signatureHex.any { it !in "0123456789abcdefABCDEF" }
            ) return false

            val signatureBytes = signatureHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            val canonical = "$type|$id|$createdAt|$payload"
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val publicKey = keyStore.getCertificate(alias)?.publicKey ?: return false
            Signature.getInstance("SHA256withECDSA").run {
                initVerify(publicKey)
                update(canonical.toByteArray(Charsets.UTF_8))
                verify(signatureBytes)
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun runPendingTasks() {
        val snapshot = readTasks()
        val pending = (0 until snapshot.length()).mapNotNull { index ->
            snapshot.optJSONObject(index)?.takeIf { it.optString("status") == "PENDING" }
        }
        if (pending.isEmpty()) {
            status.text = "目前没有待处理任务。"
            refreshUi()
            return
        }

        status.text = "正在验证并执行 ${pending.size} 个本地任务……"
        worker.execute {
            var completed = 0
            var rejected = 0
            pending.forEach { task ->
                val id = task.optString("id")
                if (!verifyTaskSignature(task)) {
                    updateTaskStatus(id, "REJECTED", "签名验证失败或任务内容已改变，已拒绝执行。")
                    rejected++
                } else {
                    updateTaskStatus(id, "RUNNING", "")
                    val result = try {
                        // Strict allow-list: this prototype never evaluates user-supplied code.
                        when (task.optString("type")) {
                            "LOCAL_STATUS" -> "本机节点正常；签名验证通过；本地任务引擎可用。"
                            else -> "拒绝执行：未知任务类型。"
                        }
                    } catch (error: Exception) {
                        "任务失败：${error.javaClass.simpleName}"
                    }
                    updateTaskStatus(id, "DONE", result)
                    completed++
                }
            }
            runOnUiThread {
                status.text = "本地任务处理完成：成功 ${completed} 个，拒绝 ${rejected} 个。任务没有离开这台手机。"
                refreshUi()
            }
        }
    }

    private fun updateTaskStatus(id: String, newStatus: String, result: String) {
        val tasks = readTasks()
        for (index in 0 until tasks.length()) {
            val task = tasks.optJSONObject(index) ?: continue
            if (task.optString("id") == id) {
                task.put("status", newStatus)
                if (result.isNotEmpty()) task.put("result", result)
                break
            }
        }
        saveTasks(tasks)
    }

    private fun readTasks(): JSONArray = try {
        JSONArray(prefs.getString("tasks", "[]") ?: "[]")
    } catch (_: Exception) {
        JSONArray()
    }

    private fun saveTasks(tasks: JSONArray) {
        // Keep the latest 50 records to bound local storage.
        val bounded = JSONArray()
        val start = (tasks.length() - 50).coerceAtLeast(0)
        for (index in start until tasks.length()) bounded.put(tasks.get(index))
        prefs.edit().putString("tasks", bounded.toString()).apply()
    }

    private fun refreshUi() {
        val tasks = readTasks()
        val lines = (0 until tasks.length()).mapNotNull { index ->
            val task = tasks.optJSONObject(index) ?: return@mapNotNull null
            val id = task.optString("id").take(8)
            val result = task.optString("result")
            "${task.optString("status")} · $id" + if (result.isNotBlank()) "\n  $result" else ""
        }
        taskView.text = "本地任务记录（最多保留 50 条）\n" +
            if (lines.isEmpty()) "暂无任务" else lines.reversed().joinToString("\n\n")
    }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
