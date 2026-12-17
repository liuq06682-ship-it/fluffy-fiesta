package com.lumen.mobile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContinuityProtocolTest {
    private val identity = ContinuityProtocol.Identity("lumen-main", 1L)
    private val device = ContinuityProtocol.Device(
        deviceId = "android-phone",
        identityId = "lumen-main",
        publicKeyFingerprint = "0123456789ABCDEF",
        platform = ContinuityProtocol.Platform.ANDROID,
        status = ContinuityProtocol.DeviceStatus.ACTIVE,
        capabilities = setOf("chat.read", "memory.read"),
        createdAtEpochMs = 1L,
        lastSeenAtEpochMs = 2L
    )
    private val session = ContinuityProtocol.Session(
        sessionId = "session-1",
        identityId = "lumen-main",
        deviceId = "android-phone",
        issuedAtEpochMs = 10L,
        expiresAtEpochMs = 100L,
        scopes = setOf("chat.read"),
        status = ContinuityProtocol.SessionStatus.ACTIVE
    )
    private val grant = ContinuityProtocol.PermissionGrant(
        grantId = "grant-1",
        identityId = "lumen-main",
        deviceId = "android-phone",
        scope = "chat.read",
        decision = ContinuityProtocol.PermissionDecision.ALLOW,
        grantedAtEpochMs = 5L
    )

    @Test fun matchingIdentityDeviceSessionAndGrantAreAllowed() {
        assertEquals(
            ContinuityProtocol.AccessResult.Allowed,
            ContinuityProtocol.authorize(identity, device, session, grant, "chat.read", 50L)
        )
    }

    @Test fun missingGrantIsDenied() {
        val result = ContinuityProtocol.authorize(identity, device, session, null, "chat.read", 50L)
        assertEquals(
            ContinuityProtocol.AccessResult.Denied(ContinuityProtocol.AccessDenial.GRANT_MISSING_OR_REVOKED),
            result
        )
    }

    @Test fun revokedDeviceIsDenied() {
        val revoked = device.copy(status = ContinuityProtocol.DeviceStatus.REVOKED)
        val result = ContinuityProtocol.authorize(identity, revoked, session, grant, "chat.read", 50L)
        assertEquals(
            ContinuityProtocol.AccessResult.Denied(ContinuityProtocol.AccessDenial.DEVICE_NOT_ACTIVE),
            result
        )
    }

    @Test fun expiredSessionIsDenied() {
        val result = ContinuityProtocol.authorize(identity, device, session, grant, "chat.read", 100L)
        assertEquals(
            ContinuityProtocol.AccessResult.Denied(ContinuityProtocol.AccessDenial.SESSION_EXPIRED),
            result
        )
    }

    @Test fun scopeNotInSessionIsDenied() {
        val result = ContinuityProtocol.authorize(identity, device, session, grant, "memory.read", 50L)
        assertEquals(
            ContinuityProtocol.AccessResult.Denied(ContinuityProtocol.AccessDenial.SCOPE_NOT_IN_SESSION),
            result
        )
    }

    @Test fun reconnectDoesNotGrantSyncConsent() {
        assertEquals(
            ContinuityProtocol.SyncDecision.DO_NOT_SYNC,
            ContinuityProtocol.syncDecision(
                ContinuityProtocol.SyncPolicy.APPROVED_SYNC,
                ContinuityProtocol.SyncConsent.NOT_GRANTED
            )
        )
    }

    @Test fun localOnlyNeverSyncsEvenWithConsent() {
        assertEquals(
            ContinuityProtocol.SyncDecision.DO_NOT_SYNC,
            ContinuityProtocol.syncDecision(
                ContinuityProtocol.SyncPolicy.LOCAL_ONLY,
                ContinuityProtocol.SyncConsent.GRANTED
            )
        )
    }

    @Test fun askEachTimeRequiresUserDecision() {
        assertEquals(
            ContinuityProtocol.SyncDecision.ASK_USER,
            ContinuityProtocol.syncDecision(
                ContinuityProtocol.SyncPolicy.ASK_EACH_TIME,
                ContinuityProtocol.SyncConsent.GRANTED
            )
        )
    }

    @Test fun approvedSyncRequiresExplicitConsent() {
        assertEquals(
            ContinuityProtocol.SyncDecision.SYNC_ALLOWED,
            ContinuityProtocol.syncDecision(
                ContinuityProtocol.SyncPolicy.APPROVED_SYNC,
                ContinuityProtocol.SyncConsent.GRANTED
            )
        )
    }

    @Test fun concurrentVersionsAreSurfacedAsConflict() {
        assertEquals(
            ContinuityProtocol.VersionResolution.Conflict(2L, 3L),
            ContinuityProtocol.resolveVersions(2L, 3L)
        )
    }

    @Test fun sensitiveTaskCannotStartWithoutApproval() {
        val task = ContinuityProtocol.Task(
            taskId = "task-1",
            identityId = "lumen-main",
            createdByDeviceId = "android-phone",
            taskType = "message.send",
            status = ContinuityProtocol.TaskStatus.AWAITING_APPROVAL,
            idempotencyKey = "0123456789abcdef",
            requiredScopes = setOf("message.send"),
            requiresUserConfirmation = true
        )
        assertFalse(ContinuityProtocol.canStartTask(task, false, setOf("message.send")))
        assertTrue(ContinuityProtocol.canStartTask(task, true, setOf("message.send")))
        assertFalse(ContinuityProtocol.canStartTask(task, true, emptySet()))
    }
    @Test fun futureGrantIsDenied() {
        val futureGrant = grant.copy(grantedAtEpochMs = 60L)
        val result = ContinuityProtocol.authorize(identity, device, session, futureGrant, "chat.read", 50L)
        assertEquals(
            ContinuityProtocol.AccessResult.Denied(ContinuityProtocol.AccessDenial.GRANT_NOT_YET_VALID),
            result
        )
    }

    @Test fun malformedIdentityIsDenied() {
        val malformed = identity.copy(protocolVersion = 99)
        val result = ContinuityProtocol.authorize(malformed, device, session, grant, "chat.read", 50L)
        assertEquals(
            ContinuityProtocol.AccessResult.Denied(ContinuityProtocol.AccessDenial.INVALID_PROTOCOL_DATA),
            result
        )
    }

    @Test fun malformedMemoryItemIsRejected() {
        val item = ContinuityProtocol.MemoryItem(
            memoryId = "memory-1",
            identityId = "lumen-main",
            version = 0L,
            ciphertextBase64 = "ciphertext-value-123",
            syncPolicy = ContinuityProtocol.SyncPolicy.LOCAL_ONLY,
            updatedAtEpochMs = 10L
        )
        assertEquals("memory version invalid", ContinuityProtocol.validateMemoryItem(item))
    }

    @Test fun taskRequiresIdempotencyAndScopes() {
        val task = ContinuityProtocol.Task(
            taskId = "task-2",
            identityId = "lumen-main",
            createdByDeviceId = "android-phone",
            taskType = "chat.reply",
            status = ContinuityProtocol.TaskStatus.DRAFT,
            idempotencyKey = "short",
            requiredScopes = emptySet()
        )
        assertEquals("idempotency key invalid", ContinuityProtocol.validateTask(task))
    }

    @Test fun invalidSyncCursorIsRejected() {
        val cursor = ContinuityProtocol.SyncCursor(
            identityId = "lumen-main",
            deviceId = "android-phone",
            cursor = " ",
            updatedAtEpochMs = 10L,
            consent = ContinuityProtocol.SyncConsent.NOT_GRANTED
        )
        assertEquals("sync cursor value invalid", ContinuityProtocol.validateSyncCursor(cursor))
    }

}
