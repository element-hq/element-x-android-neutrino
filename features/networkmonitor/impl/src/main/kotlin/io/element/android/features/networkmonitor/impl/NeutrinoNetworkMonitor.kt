/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.networkmonitor.impl

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import io.element.android.features.networkmonitor.api.NetworkMonitor
import io.element.android.features.networkmonitor.api.NetworkStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The homeserver is embedded and reached over loopback, so it is reachable whatever Android's networks are doing,
 * including when there are none. Reaching other servers is the federation medium's concern, not this.
 */
@ContributesBinding(AppScope::class, replaces = [DefaultNetworkMonitor::class])
@Inject
class NeutrinoNetworkMonitor : NetworkMonitor {
    override val connectivity: StateFlow<NetworkStatus> = MutableStateFlow(NetworkStatus.Connected).asStateFlow()

    // Doze's firewall exempts loopback.
    override val isNetworkBlocked: StateFlow<Boolean> = MutableStateFlow(false).asStateFlow()

    // Keeps background work from waiting for an internet-validated network to reach a homeserver on loopback.
    override val isInAirGappedEnvironment: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()
}
