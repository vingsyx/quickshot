package com.quietframe.data

import java.util.UUID

data class PhotoRecord(
    val fileName: String,
    val createdAtMillis: Long,
    val expiresAtMillis: Long,
) {
    val isVideo: Boolean get() = fileName.endsWith(".mp4", ignoreCase = true)
    val remainingMillis: Long get() = (expiresAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)

    companion object {
        fun create(createdAtMillis: Long, retentionMillis: Long, video: Boolean = false): PhotoRecord {
            val expiresAt = Math.addExact(createdAtMillis, retentionMillis)
            val extension = if (video) "mp4" else "jpg"
            return PhotoRecord("$createdAtMillis-$expiresAt-${UUID.randomUUID()}.$extension", createdAtMillis, expiresAt)
        }

        fun fromFileName(name: String): PhotoRecord? {
            val match = Regex("^(\\d+)-(\\d+)-([0-9a-fA-F-]{36})\\.(jpg|mp4)$", RegexOption.IGNORE_CASE).matchEntire(name) ?: return null
            val created = match.groupValues[1].toLongOrNull() ?: return null
            val expires = match.groupValues[2].toLongOrNull() ?: return null
            if (expires <= created) return null
            return PhotoRecord(name, created, expires)
        }
    }
}

enum class Retention(val millis: Long) {
    ONE_MINUTE(60_000), FIVE_MINUTES(5 * 60_000), FIFTEEN_MINUTES(15 * 60_000),
    THIRTY_MINUTES(30 * 60_000), ONE_HOUR(60 * 60_000), SIX_HOURS(6 * 60 * 60_000),
    TWELVE_HOURS(12 * 60 * 60_000), ONE_DAY(24 * 60 * 60_000),
    THREE_DAYS(3 * 24 * 60 * 60_000L), SEVEN_DAYS(7 * 24 * 60 * 60_000L),
    THIRTY_DAYS(30 * 24 * 60 * 60_000L);

    companion object {
        fun fromName(name: String?): Retention = entries.firstOrNull { it.name == name } ?: ONE_DAY
    }
}
