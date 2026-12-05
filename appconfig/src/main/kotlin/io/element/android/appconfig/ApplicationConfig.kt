/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2023-2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.appconfig

object ApplicationConfig {
    /**
     * Application name used in the UI for string. If empty, the value is taken from the resources `R.string.app_name`.
     * Note that this value is not used for the launcher icon.
     * For Ta3ala Eshrab Shay, the value is empty, and so read from `R.string.app_name`, which depends on the build variant:
     * - "Ta3ala Eshrab Shay" for release builds;
     * - "Ta3ala Eshrab Shay dbg" for debug builds.
     */
    const val APPLICATION_NAME: String = ""

    /**
     * Used in the strings to reference this chat client.
     * Cannot be empty.
     */
    const val PRODUCTION_APPLICATION_NAME: String = "Ta3ala Eshrab Shay"

    /**
     * Used in the strings to reference the desktop client.
     * Cannot be empty.
     */
    const val DESKTOP_APPLICATION_NAME: String = "Ta3ala Eshrab Shay"
}
