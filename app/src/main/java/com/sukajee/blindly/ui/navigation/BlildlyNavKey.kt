package com.sukajee.blindly.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface BlindlyNavKey : NavKey {
    @Serializable
    data object ProjectListKey : BlindlyNavKey

    @Serializable
    data object ProjectHomeKey : BlindlyNavKey

    @Serializable
    data object ReviewKey : BlindlyNavKey

    @Serializable
    data object ProjectDetailsKey : BlindlyNavKey

    @Serializable
    data object SettingsKey : BlindlyNavKey

    @Serializable
    data class RoomsKey(
        val floorId: String
    ) : BlindlyNavKey

    @Serializable
    data class WindowsKey(
        val roomId: String
    ) : BlindlyNavKey

    @Serializable
    data class MeasurementKey(
        val windowId: String
    ) : BlindlyNavKey
}
