/*
 * Copyright (c) 2025 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.matrix.impl.room.powerlevels

import io.element.android.libraries.matrix.api.core.UserId
import io.element.android.libraries.matrix.api.room.MessageEventType
import io.element.android.libraries.matrix.api.room.StateEventType
import io.element.android.libraries.matrix.api.room.powerlevels.RoomPermissions
import io.element.android.libraries.matrix.impl.room.map
import org.matrix.rustcomponents.sdk.RoomPowerLevels

/**
 * [privilegedCreators] have every permission; the SDK doesn't know this for room versions it has no rules for.
 */
class RustRoomPermissions(
    private val inner: RoomPowerLevels,
    private val ownUserId: UserId,
    private val privilegedCreators: Set<UserId>,
) : RoomPermissions {
    override fun canOwnUserBan(): Boolean {
        return ownUserId in privilegedCreators || inner.canOwnUserBan()
    }

    override fun canOwnUserInvite(): Boolean {
        return ownUserId in privilegedCreators || inner.canOwnUserInvite()
    }

    override fun canOwnUserKick(): Boolean {
        return ownUserId in privilegedCreators || inner.canOwnUserKick()
    }

    override fun canOwnUserPinUnpin(): Boolean {
        return ownUserId in privilegedCreators || inner.canOwnUserPinUnpin()
    }

    override fun canOwnUserRedactOther(): Boolean {
        return ownUserId in privilegedCreators || inner.canOwnUserRedactOther()
    }

    override fun canOwnUserRedactOwn(): Boolean {
        return ownUserId in privilegedCreators || inner.canOwnUserRedactOwn()
    }

    override fun canOwnUserSendMessage(message: MessageEventType): Boolean {
        return ownUserId in privilegedCreators || inner.canOwnUserSendMessage(message.map())
    }

    override fun canOwnUserSendState(stateEvent: StateEventType): Boolean {
        return ownUserId in privilegedCreators || inner.canOwnUserSendState(stateEvent.map())
    }

    override fun canOwnUserTriggerRoomNotification(): Boolean {
        return ownUserId in privilegedCreators || inner.canOwnUserTriggerRoomNotification()
    }

    override fun canUserBan(userId: UserId): Boolean {
        return userId in privilegedCreators || inner.canUserBan(userId.value)
    }

    override fun canUserInvite(userId: UserId): Boolean {
        return userId in privilegedCreators || inner.canUserInvite(userId.value)
    }

    override fun canUserKick(userId: UserId): Boolean {
        return userId in privilegedCreators || inner.canUserKick(userId.value)
    }

    override fun canUserPinUnpin(userId: UserId): Boolean {
        return userId in privilegedCreators || inner.canUserPinUnpin(userId.value)
    }

    override fun canUserRedactOther(userId: UserId): Boolean {
        return userId in privilegedCreators || inner.canUserRedactOther(userId.value)
    }

    override fun canUserRedactOwn(userId: UserId): Boolean {
        return userId in privilegedCreators || inner.canUserRedactOwn(userId.value)
    }

    override fun canUserSendMessage(userId: UserId, message: MessageEventType): Boolean {
        return userId in privilegedCreators || inner.canUserSendMessage(userId.value, message.map())
    }

    override fun canUserSendState(userId: UserId, stateEvent: StateEventType): Boolean {
        return userId in privilegedCreators || inner.canUserSendState(userId.value, stateEvent.map())
    }

    override fun canUserTriggerRoomNotification(userId: UserId): Boolean {
        return userId in privilegedCreators || inner.canUserTriggerRoomNotification(userId.value)
    }

    override fun close() {
        inner.close()
    }
}
