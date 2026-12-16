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
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.Signature
import java.security.MessageDigest
import java.security.SecureRandom

class MainActivity : Activity() {
    private val alias = "lumen.device.identity.v1"
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = TextView(this).apply {
            text = "LOVE GPT · Lumen"
            textSize = 26f
            gravity = Gravity.CENTER
        }
        val intro = TextView(this).apply {
            text = "手机节点 · 第一阶段\n\n本版本只在本机创建设备身份密钥，并进行本地签名验证。不会联网，也不会申请麦克风、摄像头或定位权限。"
            textSize = 16f
            setPadding(0, 20, 0, 20)
        }
        status = TextView(this).apply {
            text = "状态：尚未创建本机身份"
            textSize = 15f
            setPadding(0, 16, 0, 16)
        }
        val createButton = Button(this).apply {
            text = "创建 / 检查本机身份"
            setOnClickListener { createOrCheckIdentity() }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            addView(title)
            addView(intro)
            addView(createButton)
            addView(status)
        }
        setContentView(ScrollView(this).apply { addView(layout) })
    }

    private fun createOrCheckIdentity() {
        try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            if (!keyStore.containsAlias(alias)) {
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

            val publicKey = keyStore.getCertificate(alias).publicKey
            val challenge = ByteArray(32).also { SecureRandom().nextBytes(it) }

            val signer = Signature.getInstance("SHA256withECDSA")
            signer.initSign(keyStore.getKey(alias, null) as java.security.PrivateKey)
            signer.update(challenge)
            val signed = signer.sign()

            val verifier = Signature.getInstance("SHA256withECDSA")
            verifier.initVerify(publicKey)
            verifier.update(challenge)
            val valid = verifier.verify(signed)

            val fingerprint = MessageDigest.getInstance("SHA-256")
                .digest(publicKey.encoded)
                .take(12)
                .joinToString(":") { "%02X".format(it) }

            status.text = if (valid) {
                "状态：本机身份密钥已就绪\n\n本地挑战签名验证：成功\n设备公钥指纹：\n$fingerprint\n\n私钥由 Android Keystore 管理，不会导出。"
            } else {
                "状态：本地签名验证失败，请勿继续使用。"
            }
        } catch (error: Exception) {
            status.text = "初始化失败：${error.javaClass.simpleName}\n${error.message ?: "无详细信息"}"
        }
    }
}
