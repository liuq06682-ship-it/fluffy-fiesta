package com.lumen.mobile

/**
 * Lumen 3.0 continuity-domain primitives.
 *
 * These types define local policy decisions only. They are not a cloud identity service,
 * do not authenticate users, and must not be treated as proof of remote authorization.
 * A future server must independently enforce every permission and revocation decision.
 */
internal object ContinuityProtocol {
    const val VERSION = 1

    enum class Platform { ANDROID, IOS, WINDOWS, MACOS, LINUX, WEB, TV, OTHER }
    enum class DeviceStatus { PENDING, ACTIVE, PAUSED, REVOKED }
    enum class SessionStatus { ACTIVE, EXPIRED, REVOKED }
    enum class SyncPolicy { LOCAL_ONLY, ASK_EACH_TIME, APPROVED_SYNC }
    enum class SyncConsent { NOT_GRANTED, GRANTED, PAUSED }
    enum class PermissionDecision { ALLOW, DENY }
    enum class TaskStatus {
        DRAFT, AWAITING_APPROVAL, QUEUED_LOCAL, RUNNING, SUCCEEDED, FAILED, CANCELLED
    }

    data class Identity(
        val identityId: String,
        val createdAtEpochMs: Long,
        val displayLabel: String? = null,
        val protocolVersion: Int = VERSION
    )

    data class Device(
        val deviceId: String,
        val identityId: String,
        val publicKeyFingerprint: String,
        val platform: Platform,
        val status: DeviceStatus,
        val capabilities: Set<String>,
        val createdAtEpochMs: Long,
        val lastSeenAtEpochMs: Long
    )

    data class Session(
        val sessionId: String,
        val identityId: String,
        val deviceId: String,
        val issuedAtEpochMs: Long,
        val expiresAtEpochMs: Long,
        val scopes: Set<String>,
        val status: SessionStatus
    )

    data class PermissionGrant(
        val grantId: String,
        val identityId: String,
        val deviceId: String,
        val scope: String,
        val decision: PermissionDecision,
        val grantedAtEpochMs: Long,
        val expiresAtEpochMs: Long? = null,
        val revokedAtEpochMs: Long? = null,
        val requiresPerActionConfirmation: Boolean = true
    )

    data class MemoryItem(
        val memoryId: String,
        val identityId: String,
        val version: Long,
        val ciphertextBase64: String,
        val syncPolicy: SyncPolicy,
        val updatedAtEpochMs: Long,
        val tombstone: Boolean = false
    )

    data class Task(
        val taskId: String,
        val identityId: String,
        val createdByDeviceId: String,
        val taskType: String,
        val status: TaskStatus,
        val idempotencyKey: String,
        val requiredScopes: Set<String>,
        val requiresUserConfirmation: Boolean = true
    )

    data class SyncCursor(
        val identityId: String,
        val deviceId: String,
        val cursor: String,
        val updatedAtEpochMs: Long,
        val consent: SyncConsent
    )

    enum class AccessDenial {
        INVALID_PROTOCOL_DATA, IDENTITY_MISMATCH, DEVICE_MISMATCH, DEVICE_NOT_ACTIVE,
        SESSION_NOT_ACTIVE, SESSION_EXPIRED, SCOPE_NOT_IN_SESSION,
        GRANT_MISSING_OR_REVOKED, GRANT_NOT_YET_VALID, GRANT_EXPIRED, GRANT_DENIED
    }

    sealed class AccessResult {
        object Allowed : AccessResult()
        data class Denied(val reason: AccessDenial) : AccessResult()
    }

    enum class SyncDecision { DO_NOT_SYNC, ASK_USER, SYNC_ALLOWED }

    sealed class VersionResolution {
        data class Same(val version: Long) : VersionResolution()
        data class Conflict(val localVersion: Long, val remoteVersion: Long) : VersionResolution()
    }

    fun validateIdentity(identity: Identity): String? {
        if (!validId(identity.identityId)) return "identityId invalid"
        if (identity.protocolVersion != VERSION) return "unsupported protocol version"
        if (identity.createdAtEpochMs <= 0L) return "createdAt invalid"
        if (identity.displayLabel != null && identity.displayLabel.length > 80) return "displayLabel too long"
        return null
    }

    fun validateDevice(device: Device): String? {
        if (!validId(device.deviceId) || !validId(device.identityId)) return "device or identity id invalid"
        if (device.publicKeyFingerprint.length !in 16..128) return "public key fingerprint invalid"
        if (device.capabilities.size > 32 || device.capabilities.any { !validScope(it) }) return "capabilities invalid"
        if (device.createdAtEpochMs <= 0L || device.lastSeenAtEpochMs < device.createdAtEpochMs) return "device timestamps invalid"
        return null
    }

    fun validateSession(session: Session): String? {
        if (!validId(session.sessionId) || !validId(session.identityId) || !validId(session.deviceId)) return "session identifiers invalid"
        if (session.issuedAtEpochMs <= 0L || session.expiresAtEpochMs <= session.issuedAtEpochMs) return "session expiry invalid"
        if (session.scopes.isEmpty() || session.scopes.size > 64 || session.scopes.any { !validScope(it) }) return "session scopes invalid"
        return null
    }

    fun validateGrant(grant: PermissionGrant): String? {
        if (!validId(grant.grantId) || !validId(grant.identityId) || !validId(grant.deviceId)) return "grant identifiers invalid"
        if (!validScope(grant.scope)) return "grant scope invalid"
        if (grant.grantedAtEpochMs <= 0L) return "grant timestamp invalid"
        if (grant.expiresAtEpochMs != null && grant.expiresAtEpochMs <= grant.grantedAtEpochMs) return "grant expiry invalid"
        if (grant.revokedAtEpochMs != null && grant.revokedAtEpochMs < grant.grantedAtEpochMs) return "grant revocation timestamp invalid"
        return null
    }

    fun validateMemoryItem(item: MemoryItem): String? {
        if (!validId(item.memoryId) || !validId(item.identityId)) return "memory identifiers invalid"
        if (item.version <= 0L) return "memory version invalid"
        if (item.ciphertextBase64.length !in 16..1_048_576) return "memory ciphertext invalid"
        if (item.updatedAtEpochMs <= 0L) return "memory timestamp invalid"
        return null
    }

    fun validateTask(task: Task): String? {
        if (!validId(task.taskId) || !validId(task.identityId) || !validId(task.createdByDeviceId)) {
            return "task identifiers invalid"
        }
        if (!validScope(task.taskType)) return "task type invalid"
        if (task.idempotencyKey.length !in 16..128) return "idempotency key invalid"
        if (task.requiredScopes.isEmpty() || task.requiredScopes.size > 32 ||
            task.requiredScopes.any { !validScope(it) }) return "task scopes invalid"
        return null
    }

    fun validateSyncCursor(cursor: SyncCursor): String? {
        if (!validId(cursor.identityId) || !validId(cursor.deviceId)) return "sync cursor identifiers invalid"
        if (cursor.cursor.isBlank() || cursor.cursor.length > 512) return "sync cursor value invalid"
        if (cursor.updatedAtEpochMs <= 0L) return "sync cursor timestamp invalid"
        return null
    }

    fun authorize(
        identity: Identity,
        device: Device,
        session: Session,
        grant: PermissionGrant?,
        requestedScope: String,
        nowEpochMs: Long
    ): AccessResult {
        if (grant == null) return AccessResult.Denied(AccessDenial.GRANT_MISSING_OR_REVOKED)
        if (validateIdentity(identity) != null || validateDevice(device) != null ||
            validateSession(session) != null || validateGrant(grant) != null) {
            return AccessResult.Denied(AccessDenial.INVALID_PROTOCOL_DATA)
        }
        if (identity.identityId != device.identityId || identity.identityId != session.identityId ||
            identity.identityId != grant.identityId) return AccessResult.Denied(AccessDenial.IDENTITY_MISMATCH)
        if (device.deviceId != session.deviceId || device.deviceId != grant.deviceId) {
            return AccessResult.Denied(AccessDenial.DEVICE_MISMATCH)
        }
        if (device.status != DeviceStatus.ACTIVE) return AccessResult.Denied(AccessDenial.DEVICE_NOT_ACTIVE)
        if (session.status != SessionStatus.ACTIVE) return AccessResult.Denied(AccessDenial.SESSION_NOT_ACTIVE)
        if (nowEpochMs < session.issuedAtEpochMs || nowEpochMs >= session.expiresAtEpochMs) {
            return AccessResult.Denied(AccessDenial.SESSION_EXPIRED)
        }
        if (requestedScope !in session.scopes) return AccessResult.Denied(AccessDenial.SCOPE_NOT_IN_SESSION)
        if (grant.revokedAtEpochMs != null) {
            return AccessResult.Denied(AccessDenial.GRANT_MISSING_OR_REVOKED)
        }
        if (nowEpochMs < grant.grantedAtEpochMs) return AccessResult.Denied(AccessDenial.GRANT_NOT_YET_VALID)
        if (grant.expiresAtEpochMs != null && nowEpochMs >= grant.expiresAtEpochMs) {
            return AccessResult.Denied(AccessDenial.GRANT_EXPIRED)
        }
        if (grant.decision != PermissionDecision.ALLOW || grant.scope != requestedScope) {
            return AccessResult.Denied(AccessDenial.GRANT_DENIED)
        }
        return AccessResult.Allowed
    }

    /** Reconnection is not consent. Only an explicit approved policy may sync automatically. */
    fun syncDecision(policy: SyncPolicy, consent: SyncConsent): SyncDecision = when {
        policy == SyncPolicy.LOCAL_ONLY -> SyncDecision.DO_NOT_SYNC
        policy == SyncPolicy.ASK_EACH_TIME -> SyncDecision.ASK_USER
        consent != SyncConsent.GRANTED -> SyncDecision.DO_NOT_SYNC
        else -> SyncDecision.SYNC_ALLOWED
    }

    /** Never silently resolve concurrent edits by last-write-wins. */
    fun resolveVersions(localVersion: Long, remoteVersion: Long): VersionResolution {
        require(localVersion > 0L && remoteVersion > 0L) { "versions must be positive" }
        return if (localVersion == remoteVersion) VersionResolution.Same(localVersion)
        else VersionResolution.Conflict(localVersion, remoteVersion)
    }

    fun canStartTask(task: Task, approvedByUser: Boolean, grantedScopes: Set<String>): Boolean {
        if (task.status != TaskStatus.AWAITING_APPROVAL && task.status != TaskStatus.QUEUED_LOCAL &&
            task.status != TaskStatus.DRAFT) return false
        if (task.requiresUserConfirmation && !approvedByUser) return false
        return task.requiredScopes.all { it in grantedScopes }
    }

    private fun validId(value: String): Boolean =
        value.length in 1..128 && value.all {
            it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' || it in "._:-"
        }

    private fun validScope(value: String): Boolean =
        value.length in 2..96 && value[0] in 'a'..'z' &&
            value.all { it in 'a'..'z' || it in '0'..'9' || it in "_.:-" }
}
