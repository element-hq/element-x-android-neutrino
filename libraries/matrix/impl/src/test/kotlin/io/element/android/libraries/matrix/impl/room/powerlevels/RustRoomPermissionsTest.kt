/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.matrix.impl.room.powerlevels

import com.google.common.truth.Truth.assertThat
import io.element.android.libraries.matrix.test.A_USER_ID
import io.element.android.libraries.matrix.test.A_USER_ID_2
import org.junit.Test
import org.matrix.rustcomponents.sdk.NoHandle
import org.matrix.rustcomponents.sdk.RoomPowerLevels

class RustRoomPermissionsTest {
    private val sdkDeniesKick = object : RoomPowerLevels(NoHandle) {
        override fun canOwnUserKick() = false
        override fun canUserKick(userId: String) = false
    }

    @Test
    fun `privileged creators can kick even if the SDK says they cannot`() {
        val permissions = RustRoomPermissions(sdkDeniesKick, ownUserId = A_USER_ID, privilegedCreators = setOf(A_USER_ID))
        assertThat(permissions.canOwnUserKick()).isTrue()
        assertThat(permissions.canUserKick(A_USER_ID)).isTrue()
        assertThat(permissions.canUserKick(A_USER_ID_2)).isFalse()
    }

    @Test
    fun `other users get the SDK answer`() {
        val permissions = RustRoomPermissions(sdkDeniesKick, ownUserId = A_USER_ID, privilegedCreators = setOf(A_USER_ID_2))
        assertThat(permissions.canOwnUserKick()).isFalse()
        assertThat(permissions.canUserKick(A_USER_ID)).isFalse()
        assertThat(permissions.canUserKick(A_USER_ID_2)).isTrue()
    }
}
