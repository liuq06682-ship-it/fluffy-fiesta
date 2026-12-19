package com.lumen.mobile

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.Manifest
import java.util.Locale
import android.net.Uri
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.Signature
import java.util.UUID
import java.util.concurrent.Executors
import javax.net.ssl.HttpsURLConnection

class MainActivity : Activity() {
    private val alias = "lumen.device.identity.v1"
    private val prefs by lazy { getSharedPreferences("lumen_node", Context.MODE_PRIVATE) }
    private val worker = Executors.newSingleThreadExecutor()
    private val ink = Color.rgb(28, 39, 61)
    private val muted = Color.rgb(105, 118, 140)
    private val accent = Color.rgb(65, 100, 220)
    private val green = Color.rgb(35, 145, 105)
    private val page = Color.rgb(244, 247, 252)
    private lateinit var identityValue: TextView
    private lateinit var networkValue: TextView
    private lateinit var taskSummary: TextView
    private lateinit var taskList: LinearLayout
    private lateinit var statusText: TextView
    private lateinit var nodeList: LinearLayout
    private var pendingRestore: JSONObject? = null
    private val createBackupRequest = 701
    private val restoreBackupRequest = 702
    private val voiceRequest = 703
    private val micPermissionRequest = 704
    private lateinit var voiceResult: TextView
    private lateinit var voiceInput: EditText
    private var speech: TextToSpeech? = null
    private var speechReady = false
    private var lastReply = ""
    private var recognitionLanguage = "zh-CN"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(28))
            setBackgroundColor(page)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(22), dp(22), dp(22))
            background = rounded(Color.rgb(25, 39, 72), 24)
        }
        header.addView(label("LOVE GPT  ·  LUMEN", 12, Color.rgb(184, 201, 255), true))
        header.addView(label("你的设备控制台", 27, Color.WHITE, true).apply { setPadding(0, dp(10), 0, dp(5)) })
        header.addView(label("统一身份与连续性核心  /  3.0.0-alpha01", 13, Color.rgb(214, 222, 241), false))
        root.addView(header, matchWidth())

        root.addView(sectionTitle("运行概览", "设备与连接状态"))
        val overview = card()
        overview.addView(label("设备身份", 13, muted, true))
        identityValue = label("尚未检查", 16, ink, true).apply { setPadding(0, dp(5), 0, dp(14)) }
        overview.addView(identityValue)
        overview.addView(separator())
        overview.addView(label("网络状态", 13, muted, true).apply { setPadding(0, dp(12), 0, 0) })
        networkValue = label("正在读取网络状态…", 15, ink, true).apply { setPadding(0, dp(5), 0, 0) }
        overview.addView(networkValue)
        root.addView(overview, matchWidth())

        root.addView(sectionTitle("设备节点", "登记其他设备，为安全配对做准备"))
        val nodesCard = card()
        nodesCard.addView(label("本机是当前唯一已验证节点。其他设备登记后仍显示为未配对，直到未来版本完成真实握手。", 12, muted, false))
        nodeList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        nodesCard.addView(nodeList)
        nodesCard.addView(actionButton("登记一个设备节点", accent) { addNode() })
        root.addView(nodesCard, matchWidth())

        root.addView(sectionTitle("快捷操作", "所有操作由你主动触发"))
        val actions = card()
        actions.addView(actionButton("检查设备身份与签名", accent) { checkIdentity() })
        actions.addView(actionButton("测试互联网 HTTPS 连接", Color.rgb(45, 125, 155)) { testInternetConnection() })
        actions.addView(actionButton("添加本地演示任务", Color.rgb(75, 93, 130)) { addDemoTask() })
        actions.addView(actionButton("执行待处理任务", green) { runPendingTasks() })
        root.addView(actions, matchWidth())

        root.addView(sectionTitle("任务中心", "仅执行本机允许的任务"))
        val tasksCard = card()
        taskSummary = label("待处理 0  ·  已完成 0  ·  已拒绝 0", 14, ink, true)
        tasksCard.addView(taskSummary)
        taskList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        tasksCard.addView(taskList)
        tasksCard.addView(Button(this).apply {
            text = "清空本地任务记录"
            setOnClickListener { confirmClearHistory() }
        })
        root.addView(tasksCard, matchWidth())

        root.addView(sectionTitle("语音交流", "语音输入与自然语音播报"))
        val voiceCard = card()
        voiceCard.addView(label("点击语音输入后，系统会启动语音识别；Lumen 不会在后台持续监听。识别结果可编辑后再发送。", 12, muted, false))
        voiceResult = label("语音识别结果和 AI 回复会显示在这里。", 14, ink, false).apply { setPadding(0, dp(12), 0, dp(12)) }
        voiceCard.addView(voiceResult)
        voiceInput = EditText(this).apply { hint = "输入文字，或使用语音识别……"; minLines = 2 }
        voiceCard.addView(voiceInput, matchWidth())
        voiceCard.addView(actionButton("开始语音输入", Color.rgb(45, 125, 155)) { startVoiceInput() })
        voiceCard.addView(actionButton("朗读输入内容", green) { speakText(voiceInput.text.toString()) })
        voiceCard.addView(actionButton("配置 AI 服务并发送", accent) { configureAndSend() })
        root.addView(voiceCard, matchWidth())

        root.addView(sectionTitle("隐私与权限", "麦克风只在主动点击时使用"))
        val privacyCard = card()
        privacyCard.addView(label("本版本不启用后台唤醒、不常驻录音。AI 对话内容会发送到你配置的 HTTPS 服务。联系人、位置和相机权限均不申请。", 12, muted, false))
        privacyCard.addView(actionButton("查看麦克风权限", accent) {
            val granted = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            statusText.text = if (granted) "麦克风权限：已授权。" else "麦克风权限：未授权。点击语音输入时可申请。"
        })
        root.addView(privacyCard, matchWidth())

        root.addView(sectionTitle("数据保险箱", "备份和恢复由你手动控制"))
        val backupCard = card()
        backupCard.addView(label("备份包含设备节点和本地任务记录。设备身份私钥保存在 Android Keystore 中，不会导出；换设备恢复时，旧设备尚未执行的任务会被安全标记为拒绝，而不会绕过签名验证。", 12, muted, false))
        backupCard.addView(actionButton("导出本地备份文件", accent) { createBackupFile() })
        backupCard.addView(actionButton("从备份文件恢复", green) { chooseBackupFile() })
        root.addView(backupCard, matchWidth())

        statusText = label("准备就绪。任务与记录仅保存在本机。", 13, muted, false)
        statusText.setPadding(dp(4), dp(16), dp(4), dp(8))
        root.addView(statusText)
        root.addView(label(
            "隐私说明：不在后台监听，不访问公共摄像头，不上传本地任务。网络检测仅在点击后进行。",
            12, muted, false
        ).apply { setPadding(dp(4), dp(8), dp(4), dp(4)) })

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(page)
            addView(root)
        })
        speech = TextToSpeech(this) { result ->
            speechReady = result == TextToSpeech.SUCCESS
            if (speechReady) speech?.language = Locale.SIMPLIFIED_CHINESE
        }
        refreshDashboard()
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(Color.WHITE, 20)
        setPadding(dp(18), dp(16), dp(18), dp(16))
    }
    private fun sectionTitle(title: String, sub: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(2), dp(20), dp(2), dp(10))
        }
        box.addView(label(title, 18, ink, true))
        box.addView(label(sub, 12, muted, false).apply { setPadding(0, dp(3), 0, 0) })
        return box
    }
    private fun actionButton(caption: String, color: Int, action: () -> Unit) =
        Button(this).apply {
            text = caption
            isAllCaps = false
            textSize = 14f
            setTextColor(Color.WHITE)
            background = rounded(color, 14)
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(-1, dp(48)).apply { bottomMargin = dp(8) }
        }
    private fun label(value: String, size: Int, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
        }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }
    private fun separator() = View(this).apply {
        setBackgroundColor(Color.rgb(232, 236, 243))
        layoutParams = LinearLayout.LayoutParams(-1, dp(1))
    }
    private fun matchWidth() = LinearLayout.LayoutParams(-1, -2)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun readNodes(): JSONArray = try {
        JSONArray(prefs.getString("registered_nodes", "[]") ?: "[]")
    } catch (_: Exception) { JSONArray() }

    private fun refreshNodes() {
        if (!::nodeList.isInitialized) return
        nodeList.removeAllViews()
        val nodes = readNodes()
        if (nodes.length() == 0) {
            nodeList.addView(label("尚未登记其他设备。", 13, muted, false).apply {
                setPadding(0, dp(12), 0, dp(12))
            })
            return
        }
        for (i in 0 until nodes.length()) {
            val node = nodes.optJSONObject(i) ?: continue
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(10), 0, dp(10))
            }
            val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            info.addView(label(node.optString("name"), 14, ink, true))
            info.addView(label("未配对 · 仅本机登记", 12, muted, false).apply { setPadding(0, dp(3), 0, 0) })
            row.addView(info, LinearWeight(1f))
            row.addView(Button(this).apply {
                text = "删除"
                setOnClickListener {
                    val updated = readNodes()
                    val rebuilt = JSONArray()
                    for (j in 0 until updated.length()) {
                        val item = updated.optJSONObject(j) ?: continue
                        if (item.optString("id") != node.optString("id")) rebuilt.put(item)
                    }
                    prefs.edit().putString("registered_nodes", rebuilt.toString()).apply()
                    refreshNodes()
                    statusText.text = "已从本机节点列表移除该设备。"
                }
            })
            nodeList.addView(row)
            nodeList.addView(separator())
        }
    }

    private fun LinearWeight(weight: Float): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(0, -2, weight)

    private fun addNode() {
        val input = EditText(this).apply {
            hint = "例如：我的平板"
            setSingleLine(true)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        val wrap = LinearLayout(this).apply {
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(input, LinearLayout.LayoutParams(-1, -2))
        }
        AlertDialog.Builder(this)
            .setTitle("登记设备节点")
            .setMessage("这里只保存设备名称和本机登记记录，不会连接或控制另一台设备。")
            .setView(wrap)
            .setNegativeButton("取消", null)
            .setPositiveButton("登记") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isBlank()) {
                    statusText.text = "设备名称不能为空。"
                    return@setPositiveButton
                }
                val nodes = readNodes()
                if (nodes.length() >= 20) {
                    statusText.text = "最多登记 20 个设备节点。"
                    return@setPositiveButton
                }
                nodes.put(JSONObject().apply {
                    put("id", UUID.randomUUID().toString())
                    put("name", name.take(40))
                    put("createdAt", System.currentTimeMillis())
                    put("status", "UNPAIRED")
                })
                prefs.edit().putString("registered_nodes", nodes.toString()).apply()
                refreshNodes()
                statusText.text = "节点已登记，等待后续版本实现真实安全配对。"
            }.show()
    }

    private fun createBackupFile() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
            putExtra(Intent.EXTRA_TITLE, "Lumen-backup-${System.currentTimeMillis()}.json")
        }
        startActivityForResult(intent, createBackupRequest)
    }

    private fun chooseBackupFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
        }
        startActivityForResult(intent, restoreBackupRequest)
    }

    private fun currentIdentityFingerprint(): String {
        ensureIdentityKey()
        val cert = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.getCertificate(alias)
        return MessageDigest.getInstance("SHA-256").digest(cert.publicKey.encoded)
            .take(12).joinToString(":") { "%02X".format(it) }
    }

    private fun buildBackup(): JSONObject = JSONObject().apply {
        put("format", "LUMEN_LOCAL_BACKUP")
        put("schemaVersion", 1)
        put("appVersion", "3.0.0-alpha01")
        put("createdAt", System.currentTimeMillis())
        put("identityFingerprint", currentIdentityFingerprint())
        put("registeredNodes", readNodes())
        put("tasks", readTasks())
    }

    private fun writeBackup(uri: Uri) {
        try {
            val bytes = buildBackup().toString(2).toByteArray(Charsets.UTF_8)
            contentResolver.openOutputStream(uri, "wt")?.use { it.write(bytes) }
                ?: throw IllegalStateException("无法写入所选文件")
            statusText.text = "备份已导出。请妥善保存文件，避免分享给不可信的人。"
        } catch (e: Exception) {
            statusText.text = "备份失败：${e.javaClass.simpleName}：${e.message ?: "无法写入文件"}"
        }
    }

    private fun readBackup(uri: Uri) {
        try {
            val bytes = contentResolver.openInputStream(uri)?.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > 2 * 1024 * 1024) throw IllegalArgumentException("备份文件超过 2 MB")
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            } ?: throw IllegalStateException("无法读取所选文件")
            val backup = JSONObject(String(bytes, Charsets.UTF_8))
            require(backup.optString("format") == "LUMEN_LOCAL_BACKUP") { "文件格式不属于 Lumen 备份" }
            require(backup.optInt("schemaVersion", -1) == 1) { "暂不支持此备份版本" }
            val nodes = backup.optJSONArray("registeredNodes") ?: throw IllegalArgumentException("缺少设备节点数据")
            val tasks = backup.optJSONArray("tasks") ?: throw IllegalArgumentException("缺少任务记录")
            require(nodes.length() <= 20) { "设备节点数量超出限制" }
            require(tasks.length() <= 50) { "任务记录数量超出限制" }
            for (i in 0 until nodes.length()) {
                val node = nodes.optJSONObject(i) ?: throw IllegalArgumentException("设备节点数据无效")
                require(node.optString("id").isNotBlank() && node.optString("name").isNotBlank()) { "设备节点字段不完整" }
            }
            for (i in 0 until tasks.length()) {
                val task = tasks.optJSONObject(i) ?: throw IllegalArgumentException("任务记录数据无效")
                require(task.optString("type") == "LOCAL_STATUS" && task.optString("id").isNotBlank()) { "发现不支持的任务类型" }
                require(task.optString("status") in setOf("PENDING", "RUNNING", "DONE", "REJECTED")) { "任务状态无效" }
            }
            pendingRestore = backup
            val sameDevice = backup.optString("identityFingerprint") == currentIdentityFingerprint()
            val warning = if (sameDevice) {
                "将替换本应用当前保存的设备节点和任务记录。设备身份密钥不会改变。"
            } else {
                "该备份来自另一设备或身份密钥不同。未完成任务将被标记为拒绝，避免使用无法验证的旧设备签名。设备身份密钥不会被替换。"
            }
            AlertDialog.Builder(this)
                .setTitle("确认恢复备份？")
                .setMessage(warning + "\n\n当前任务记录和节点列表将被备份内容替换。此操作无法自动撤销。")
                .setNegativeButton("取消") { _, _ -> pendingRestore = null }
                .setPositiveButton("确认恢复") { _, _ -> applyPendingRestore() }
                .show()
        } catch (e: Exception) {
            pendingRestore = null
            statusText.text = "备份文件无效或读取失败：${e.message ?: e.javaClass.simpleName}"
        }
    }

    private fun applyPendingRestore() {
        val backup = pendingRestore ?: return
        pendingRestore = null
        try {
            val sameDevice = backup.optString("identityFingerprint") == currentIdentityFingerprint()
            val tasks = backup.getJSONArray("tasks")
            if (!sameDevice) {
                for (i in 0 until tasks.length()) {
                    val task = tasks.getJSONObject(i)
                    if (task.optString("status") == "PENDING" || task.optString("status") == "RUNNING") {
                        task.put("status", "REJECTED")
                        task.put("result", "备份恢复到不同设备，原设备签名无法验证；为安全起见未执行。")
                    }
                }
            }
            prefs.edit()
                .putString("registered_nodes", backup.getJSONArray("registeredNodes").toString())
                .putString("tasks", tasks.toString())
                .apply()
            statusText.text = if (sameDevice) "恢复完成。原设备身份密钥保持不变。" else "恢复完成。跨设备未完成任务已安全拒绝；设备身份密钥保持不变。"
            refreshDashboard()
        } catch (e: Exception) {
            statusText.text = "恢复失败：${e.message ?: e.javaClass.simpleName}"
        }
    }

    @Deprecated("Deprecated in Android, retained for compatibility with this lightweight project")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == voiceRequest) {
            if (resultCode == RESULT_OK) {
                val words = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
                voiceInput.setText(words)
                voiceResult.text = if (words.isBlank()) "没有识别到语音，请重试。" else "识别结果：\n" + words
            } else voiceResult.text = "语音输入已取消。"
            return
        }
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        when (requestCode) {
            createBackupRequest -> writeBackup(uri)
            restoreBackupRequest -> readBackup(uri)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == micPermissionRequest) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) chooseVoiceLanguage()
            else statusText.text = "未获得麦克风权限，语音输入不可用。"
        }
    }

    private fun startVoiceInput() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), micPermissionRequest)
        } else chooseVoiceLanguage()
    }

    private fun chooseVoiceLanguage() {
        AlertDialog.Builder(this).setTitle("选择语音识别语言")
            .setItems(arrayOf("中文", "English")) { _, which ->
                recognitionLanguage = if (which == 0) "zh-CN" else "en-US"
                launchRecognizer()
            }.setNegativeButton("取消", null).show()
    }

    private fun launchRecognizer() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, recognitionLanguage)
                putExtra(RecognizerIntent.EXTRA_PROMPT, if (recognitionLanguage == "zh-CN") "请开始说话" else "Please speak")
            }
            startActivityForResult(intent, voiceRequest)
        } catch (_: Exception) {
            statusText.text = "此设备没有可用的系统语音识别服务。"
        }
    }

    private fun speakText(value: String) {
        if (value.isBlank()) { statusText.text = "没有可朗读的文字。"; return }
        if (!speechReady) { statusText.text = "系统语音引擎尚未准备好。"; return }
        val language = if (value.any { it in '\u4e00'..'\u9fff' }) Locale.SIMPLIFIED_CHINESE else Locale.US
        speech?.language = language
        speech?.speak(value, TextToSpeech.QUEUE_FLUSH, null, "lumen-speech")
        statusText.text = "正在使用系统语音引擎朗读。"
    }

    private fun configureAndSend() {
        val endpoint = EditText(this).apply { hint = "HTTPS Chat Completions URL"; setSingleLine(true); setText("https://api.openai.com/v1/chat/completions") }
        val model = EditText(this).apply { hint = "模型名称"; setSingleLine(true); setText("gpt-4o-mini") }
        val key = EditText(this).apply { hint = "API Key"; setSingleLine(true); inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(endpoint); addView(model); addView(key)
        }
        AlertDialog.Builder(this).setTitle("连接 AI 服务")
            .setMessage("请填写兼容 Chat Completions 的 HTTPS 地址、模型和 API Key。密钥仅用于本次请求，不会写入仓库。")
            .setView(panel).setNegativeButton("取消", null)
            .setPositiveButton("发送") { _, _ ->
                val prompt = voiceInput.text.toString().trim()
                val url = endpoint.text.toString().trim()
                val modelName = model.text.toString().trim()
                val apiKey = key.text.toString()
                if (prompt.isBlank() || !url.startsWith("https://") || modelName.isBlank() || apiKey.isBlank()) {
                    statusText.text = "请检查输入内容、HTTPS 地址、模型和 API Key。"
                    return@setPositiveButton
                }
                voiceResult.text = "你： " + prompt + "\n\nLumen：正在思考……"
                worker.execute {
                    var conn: java.net.HttpURLConnection? = null
                    val result = try {
                        val messages = JSONArray()
                            .put(JSONObject().put("role", "system").put("content", "你是 Lumen 助手。中英文翻译时保留说话者语气、情绪、礼貌程度和上下文；表达自然，不添加原文没有的事实。"))
                            .put(JSONObject().put("role", "user").put("content", prompt))
                        val body = JSONObject().put("model", modelName).put("messages", messages)
                        conn = URL(url).openConnection() as java.net.HttpURLConnection
                        conn!!.apply {
                            requestMethod = "POST"; connectTimeout = 15000; readTimeout = 45000; doOutput = true
                            setRequestProperty("Content-Type", "application/json")
                            setRequestProperty("Authorization", "Bearer " + apiKey)
                        }
                        conn!!.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                        val code = conn!!.responseCode
                        val stream = if (code in 200..299) conn!!.inputStream else conn!!.errorStream
                        val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                        if (code !in 200..299) throw IllegalStateException("HTTP " + code + ": " + response.take(240))
                        JSONObject(response).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
                    } catch (e: Exception) { "连接失败：" + (e.message ?: e.javaClass.simpleName) }
                    finally { conn?.disconnect() }
                    runOnUiThread {
                        lastReply = result
                        voiceResult.text = "你： " + prompt + "\n\nLumen： " + result
                        statusText.text = if (result.startsWith("连接失败：")) result else "AI 回复已收到。"
                        if (!result.startsWith("连接失败：")) speakText(result)
                    }
                }
            }.show()
    }

    private fun currentNetworkDescription(): String {
        return try {
        val manager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return "未连接网络"
        val caps = manager.getNetworkCapabilities(network) ?: return "网络状态未知"
        val kind = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "移动网络"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "以太网"
            else -> "其他网络"
        }
        "$kind · " + if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
            "系统报告可访问互联网" else "未检测到互联网能力"
        } catch (_: Exception) { "无法读取网络状态" }
    }

    private fun refreshDashboard() {
        val tasks = readTasks()
        var pending = 0; var done = 0; var rejected = 0
        val records = ArrayList<JSONObject>()
        for (i in 0 until tasks.length()) {
            val item = tasks.optJSONObject(i) ?: continue
            records.add(item)
            when (item.optString("status")) {
                "PENDING", "RUNNING" -> pending++
                "DONE" -> done++
                "REJECTED" -> rejected++
            }
        }
        taskSummary.text = "待处理 $pending  ·  已完成 $done  ·  已拒绝 $rejected"
        taskList.removeAllViews()
        if (records.isEmpty()) {
            taskList.addView(label("还没有任务。点击上方按钮添加一个本地演示任务。", 13, muted, false)
                .apply { setPadding(0, dp(18), 0, dp(18)) })
        } else {
            records.asReversed().take(12).forEach { item ->
                val state = item.optString("status", "UNKNOWN")
                val color = when (state) {
                    "DONE" -> green
                    "REJECTED" -> Color.rgb(190, 70, 70)
                    "PENDING", "RUNNING" -> accent
                    else -> muted
                }
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(0, dp(12), 0, dp(12))
                }
                row.addView(label("$state  ·  ${item.optString("id").take(8)}", 14, color, true))
                val detail = item.optString("result").ifBlank { item.optString("payload", "本地任务") }
                row.addView(label(detail, 12, muted, false).apply { setPadding(0, dp(4), 0, 0) })
                taskList.addView(row)
                taskList.addView(separator())
            }
            if (records.size > 12) taskList.addView(label("仅显示最近 12 条；本地最多保留 50 条。", 11, muted, false))
        }
        networkValue.text = currentNetworkDescription()
        refreshNodes()
    }

    private fun testInternetConnection() {
        statusText.text = "正在执行 HTTPS 连通性检测…"
        worker.execute {
            var connection: HttpsURLConnection? = null
            val message = try {
                connection = (URL("https://www.cloudflare.com/cdn-cgi/trace").openConnection() as HttpsURLConnection).apply {
                    requestMethod = "GET"; connectTimeout = 8000; readTimeout = 8000
                    instanceFollowRedirects = false
                    setRequestProperty("Accept", "text/plain")
                    setRequestProperty("Cache-Control", "no-cache")
                }
                if (connection.responseCode == HttpsURLConnection.HTTP_OK)
                    "HTTPS 检测成功：手机可以访问公共检测服务。这不代表已连接 AI 服务。"
                else "检测服务返回 HTTP ${connection.responseCode}；请稍后重试。"
            } catch (e: Exception) {
                "HTTPS 检测失败：${e.javaClass.simpleName}。请检查网络、VPN 或 DNS。"
            } finally { connection?.disconnect() }
            runOnUiThread { statusText.text = message; refreshDashboard() }
        }
    }

    private fun ensureIdentityKey() {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (ks.containsAlias(alias)) return
        val generator = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY)
            .setAlgorithmParameterSpec(java.security.spec.ECGenParameterSpec("secp256r1"))
            .setDigests(KeyProperties.DIGEST_SHA256)
            .setUserAuthenticationRequired(false).build()
        generator.initialize(spec)
        generator.generateKeyPair()
    }
    private fun signText(value: String): ByteArray {
        ensureIdentityKey()
        val key = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            .getKey(alias, null) as java.security.PrivateKey
        return Signature.getInstance("SHA256withECDSA").run {
            initSign(key); update(value.toByteArray(Charsets.UTF_8)); sign()
        }
    }
    private fun checkIdentity() {
        try {
            ensureIdentityKey()
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val cert = ks.getCertificate(alias)
            val challenge = ByteArray(32).also { SecureRandom().nextBytes(it) }
            val signer = Signature.getInstance("SHA256withECDSA")
            signer.initSign(ks.getKey(alias, null) as java.security.PrivateKey)
            signer.update(challenge)
            val signed = signer.sign()
            val verifier = Signature.getInstance("SHA256withECDSA")
            verifier.initVerify(cert.publicKey); verifier.update(challenge)
            val valid = verifier.verify(signed)
            val fingerprint = MessageDigest.getInstance("SHA-256").digest(cert.publicKey.encoded)
                .take(12).joinToString(":") { "%02X".format(it) }
            identityValue.text = if (valid) "已验证 · 本机密钥正常\n指纹：$fingerprint" else "验证失败"
            statusText.text = if (valid) "设备身份检查成功。私钥由 Android Keystore 管理。" else "身份验证失败，请停止使用并检查设备。"
        } catch (e: Exception) {
            identityValue.text = "检查失败"
            statusText.text = "身份检查失败：${e.javaClass.simpleName}：${e.message ?: "无详细信息"}"
        }
    }
    private fun addDemoTask() {
        val id = UUID.randomUUID().toString()
        val created = System.currentTimeMillis()
        val payload = "Lumen local node ready"
        val canonical = "LOCAL_STATUS|$id|$created|$payload"
        try {
            val sig = signText(canonical)
            val record = JSONObject().apply {
                put("id", id); put("type", "LOCAL_STATUS"); put("payload", payload)
                put("createdAt", created); put("status", "PENDING")
                put("signature", sig.joinToString("") { "%02x".format(it) })
            }
            val tasks = readTasks(); tasks.put(record); saveTasks(tasks)
            statusText.text = "已添加本地任务；任务签名已生成。"
            refreshDashboard()
        } catch (e: Exception) {
            statusText.text = "添加任务失败：${e.javaClass.simpleName}：${e.message ?: "无详细信息"}"
        }
    }
    private fun verifyTaskSignature(task: JSONObject): Boolean {
        return try {
        val id = task.getString("id"); val type = task.getString("type")
        val created = task.getLong("createdAt"); val payload = task.getString("payload")
        val hex = task.getString("signature")
        if (type != "LOCAL_STATUS" || hex.isBlank() || hex.length % 2 != 0 ||
            hex.any { it !in "0123456789abcdefABCDEF" }) return false
        val bytes = hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val publicKey = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            .getCertificate(alias)?.publicKey ?: return false
        Signature.getInstance("SHA256withECDSA").run {
            initVerify(publicKey); update("$type|$id|$created|$payload".toByteArray(Charsets.UTF_8)); verify(bytes)
        }
        } catch (_: Exception) { false }
    }

    private fun runPendingTasks() {
        val tasks = readTasks()
        val pending = (0 until tasks.length()).mapNotNull { tasks.optJSONObject(it) }
            .filter { it.optString("status") == "PENDING" }
        if (pending.isEmpty()) { statusText.text = "目前没有待处理任务。"; refreshDashboard(); return }
        statusText.text = "正在验证任务签名并执行…"
        worker.execute {
            var completed = 0; var rejected = 0
            pending.forEach { task ->
                val id = task.optString("id")
                if (!verifyTaskSignature(task)) {
                    updateTaskStatus(id, "REJECTED", "签名验证失败或任务内容已改变，已拒绝执行。")
                    rejected++
                } else {
                    updateTaskStatus(id, "RUNNING", "")
                    updateTaskStatus(id, "DONE", "本机节点正常；签名验证通过；任务已在本机完成。")
                    completed++
                }
            }
            runOnUiThread {
                statusText.text = "任务处理完成：成功 $completed 个，拒绝 $rejected 个。"
                refreshDashboard()
            }
        }
    }
    private fun updateTaskStatus(id: String, state: String, result: String) {
        val tasks = readTasks()
        for (i in 0 until tasks.length()) {
            val item = tasks.optJSONObject(i) ?: continue
            if (item.optString("id") == id) {
                item.put("status", state)
                if (result.isNotEmpty()) item.put("result", result)
                break
            }
        }
        saveTasks(tasks)
    }
    private fun confirmClearHistory() {
        AlertDialog.Builder(this).setTitle("清空本地任务记录？")
            .setMessage("这会删除本应用保存的任务历史，不会删除设备身份密钥。")
            .setNegativeButton("取消", null)
            .setPositiveButton("清空") { _, _ ->
                prefs.edit().remove("tasks").apply()
                statusText.text = "本地任务记录已清空。设备身份密钥仍保留。"
                refreshDashboard()
            }.show()
    }
    private fun readTasks(): JSONArray = try {
        JSONArray(prefs.getString("tasks", "[]") ?: "[]")
    } catch (_: Exception) { JSONArray() }
    private fun saveTasks(tasks: JSONArray) {
        val bounded = JSONArray()
        val start = (tasks.length() - 50).coerceAtLeast(0)
        for (i in start until tasks.length()) bounded.put(tasks.get(i))
        prefs.edit().putString("tasks", bounded.toString()).apply()
    }
    override fun onDestroy() { speech?.stop(); speech?.shutdown(); worker.shutdownNow(); super.onDestroy() }
}
