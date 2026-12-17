package com.lumen.mobile

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.PrivateKey
import java.security.PublicKey
import java.security.Signature
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Safe, signed device-enrollment invitation primitives.
 *
 * This is a local protocol foundation only. It does not discover, enroll, or connect
 * remote devices; a future gateway must validate and consume invitations server-side.
 */
internal object NodeProtocol {
    const val VERSION = 1
    const val INVITE_TTL_MS = 5 * 60 * 1000L
    const val MAX_CLOCK_SKEW_MS = 60 * 1000L
    const val MAX_INVITE_BYTES = 16 * 1024

    enum class Capability(val wireValue: String) {
        CHAT_RELAY("chat_relay"),
        LOCAL_INFERENCE("local_inference"),
        VOICE_INPUT("voice_input"),
        VOICE_OUTPUT("voice_output"),
        FILE_PICKER("file_picker"),
        COMPUTE_TASKS("compute_tasks"),
        DISPLAY_OUTPUT("display_output");

        companion object {
            fun fromWire(value: String): Capability? =
                values().firstOrNull { it.wireValue == value }
        }
    }

    data class Invitation(
        val protocolVersion: Int,
        val nodeId: String,
        val displayName: String,
        val publicKeyBase64: String,
        val fingerprint: String,
        val capabilities: List<Capability>,
        val nonce: String,
        val issuedAtMs: Long,
        val expiresAtMs: Long,
        val signatureBase64: String
    ) {
        fun canonicalPayload(): ByteArray = JSONObject()
            .put("protocolVersion", protocolVersion)
            .put("nodeId", nodeId)
            .put("displayName", displayName)
            .put("publicKeyBase64", publicKeyBase64)
            .put("fingerprint", fingerprint)
            .put("capabilities", JSONArray(capabilities.map { it.wireValue }.sorted()))
            .put("nonce", nonce)
            .put("issuedAtMs", issuedAtMs)
            .put("expiresAtMs", expiresAtMs)
            .toString()
            .toByteArray(Charsets.UTF_8)

        fun toJson(): JSONObject = JSONObject(String(canonicalPayload(), Charsets.UTF_8))
            .put("signatureBase64", signatureBase64)

        fun validate(nowMs: Long = System.currentTimeMillis()): String? {
            if (protocolVersion != VERSION) return "不支持的配对协议版本"
            if (nodeId.isBlank() || nodeId.length > 80) return "设备标识无效"
            if (displayName.isBlank() || displayName.length > 40) return "设备名称无效"
            if (nonce.length !in 32..128) return "随机挑战值长度无效"
            if (issuedAtMs > nowMs + MAX_CLOCK_SKEW_MS) return "邀请时间来自未来"
            if (expiresAtMs <= nowMs || expiresAtMs <= issuedAtMs) return "邀请已过期"
            if (expiresAtMs - issuedAtMs > INVITE_TTL_MS) return "邀请有效期超过限制"
            if (capabilities.isEmpty() || capabilities.size > Capability.values().size) return "设备能力清单无效"
            if (capabilities.distinct().size != capabilities.size) return "设备能力清单存在重复项"
            val publicKey = try { Base64.decode(publicKeyBase64, Base64.NO_WRAP) }
                catch (_: Exception) { return "公钥编码无效" }
            if (publicKey.isEmpty() || publicKey.size > 2048) return "公钥长度无效"
            if (fingerprint != fingerprint(publicKey)) return "公钥指纹不匹配"
            val signature = try { Base64.decode(signatureBase64, Base64.NO_WRAP) }
                catch (_: Exception) { return "签名编码无效" }
            if (signature.isEmpty() || signature.size > 1024) return "签名长度无效"
            if (toJson().toString().toByteArray(Charsets.UTF_8).size > MAX_INVITE_BYTES) return "邀请数据过大"
            return null
        }

        fun verifySignature(publicKey: PublicKey): Boolean {
            return try {
                val verifier = Signature.getInstance("SHA256withECDSA")
                verifier.initVerify(publicKey)
                verifier.update(canonicalPayload())
                verifier.verify(Base64.decode(signatureBase64, Base64.NO_WRAP))
            } catch (_: Exception) { false }
        }
    }

    fun createInvitation(
        nodeId: String,
        displayName: String,
        publicKey: PublicKey,
        privateKey: PrivateKey,
        capabilities: Set<Capability>,
        nowMs: Long = System.currentTimeMillis()
    ): Invitation {
        require(nodeId.isNotBlank() && nodeId.length <= 80) { "设备标识无效" }
        require(displayName.isNotBlank() && displayName.length <= 40) { "设备名称无效" }
        require(capabilities.isNotEmpty()) { "至少选择一项设备能力" }
        require(capabilities.size <= Capability.values().size) { "设备能力数量超出限制" }

        val keyBytes = publicKey.encoded
        val keyBase64 = Base64.encodeToString(keyBytes, Base64.NO_WRAP)
        val nonceBytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val unsigned = Invitation(
            protocolVersion = VERSION,
            nodeId = nodeId,
            displayName = displayName,
            publicKeyBase64 = keyBase64,
            fingerprint = fingerprint(keyBytes),
            capabilities = capabilities.sortedBy { it.wireValue },
            nonce = Base64.encodeToString(nonceBytes, Base64.NO_WRAP),
            issuedAtMs = nowMs,
            expiresAtMs = nowMs + INVITE_TTL_MS,
            signatureBase64 = ""
        )
        val signer = Signature.getInstance("SHA256withECDSA")
        signer.initSign(privateKey)
        signer.update(unsigned.canonicalPayload())
        return unsigned.copy(signatureBase64 = Base64.encodeToString(signer.sign(), Base64.NO_WRAP))
    }

    fun fingerprint(encodedPublicKey: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(encodedPublicKey)
            .take(12).joinToString(":") { "%02X".format(it) }
}
