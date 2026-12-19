package com.bfalls.suntimealerts.alarm.domain.model

data class Coordinate(val latitude: Double, val longitude: Double)

data class SunEvent(
    val dateEpochMillis: Long,
    val type: SunEventType,
    val dateTimeEpochMillis: Long,
    val locationUsed: Coordinate
)

data class SunAlarmConfig(
    val enabled: Boolean,
    val eventType: SunEventType,
    val offsetMinutes: Int
)

enum class LocationMode {
    DEVICE,
    FIXED;
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class SkyBodySize {
    SMALL,
    MEDIUM,
    LARGE
}

enum class SkyFacingMode(val compassLetter: String, val directionName: String) {
    SOUTH_FACING("S", "south"),
    NORTH_FACING("N", "north")
}

data class UserSettings(
    val locationMode: LocationMode,
    val fixedLocation: Coordinate? = null,
    val lastResolvedDeviceLocation: Coordinate? = null,
    val sunriseConfig: SunAlarmConfig,
    val sunsetConfig: SunAlarmConfig,
    val timeFormat24h: Boolean,
    val onboardingComplete: Boolean,
    val alarms: List<SunAlarm> = emptyList(),
    val skyBodySize: SkyBodySize = SkyBodySize.SMALL,
    val showRotatingSkyInfo: Boolean = true,
    val appThemeMode: AppThemeMode = AppThemeMode.SYSTEM
)
