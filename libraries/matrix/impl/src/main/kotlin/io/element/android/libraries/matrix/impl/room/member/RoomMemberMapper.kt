/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2024, 2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.matrix.impl.room.member

import io.element.android.libraries.matrix.api.core.UserId
import io.element.android.libraries.matrix.api.room.RoomMember
import io.element.android.libraries.matrix.api.room.RoomMembershipState
import io.element.android.libraries.matrix.api.user.DisplayedStatus
import io.element.android.libraries.matrix.impl.room.powerlevels.into
import io.element.android.libraries.matrix.impl.user.from
import uniffi.matrix_sdk.RoomMemberRole
import org.matrix.rustcomponents.sdk.MembershipState as RustMembershipState
import org.matrix.rustcomponents.sdk.RoomMember as RustRoomMember

object RoomMemberMapper {
    fun map(roomMember: RustRoomMember, privilegedCreators: Set<UserId> = emptySet()): RoomMember {
        val userId = UserId(roomMember.userId)
        val creatorRole = RoomMember.Role.Owner(isCreator = true).takeIf { userId in privilegedCreators }
        val powerLevel = creatorRole?.powerLevel ?: roomMember.powerLevel.into()
        return RoomMember(
            userId = userId,
            displayName = roomMember.displayName,
            avatarUrl = roomMember.avatarUrl,
            membership = mapMembership(roomMember.membership),
            isNameAmbiguous = roomMember.isNameAmbiguous,
            powerLevel = powerLevel,
            isIgnored = roomMember.isIgnored,
            role = creatorRole ?: mapRole(roomMember.suggestedRoleForPowerLevel, powerLevel),
            membershipChangeReason = roomMember.membershipChangeReason,
            isServiceMember = roomMember.isServiceMember,
            displayedStatus = DisplayedStatus.from(roomMember.status, roomMember.call),
        )
    }

    fun mapRole(role: RoomMemberRole, powerLevel: Long?): RoomMember.Role =
        when (role) {
            RoomMemberRole.CREATOR -> RoomMember.Role.Owner(isCreator = true)
            RoomMemberRole.ADMINISTRATOR -> {
                val superAdmin = RoomMember.Role.Owner(isCreator = false)
                val powerLevelOrDefault = powerLevel ?: 0L
                if (powerLevelOrDefault >= superAdmin.powerLevel) {
                    superAdmin
                } else {
                    RoomMember.Role.Admin
                }
            }
            RoomMemberRole.MODERATOR -> RoomMember.Role.Moderator
            RoomMemberRole.USER -> RoomMember.Role.User
        }

    fun mapMembership(membershipState: RustMembershipState): RoomMembershipState =
        when (membershipState) {
            RustMembershipState.Ban -> RoomMembershipState.BAN
            RustMembershipState.Invite -> RoomMembershipState.INVITE
            RustMembershipState.Join -> RoomMembershipState.JOIN
            RustMembershipState.Knock -> RoomMembershipState.KNOCK
            RustMembershipState.Leave -> RoomMembershipState.LEAVE
            is RustMembershipState.Custom -> TODO()
        }
}
