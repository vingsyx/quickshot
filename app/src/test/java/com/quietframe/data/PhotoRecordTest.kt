package com.quietframe.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoRecordTest {
    @Test fun expiryUsesTheChosenRetentionFromCaptureTime() {
        val record = PhotoRecord.create(1_000L, Retention.FIVE_MINUTES.millis)
        assertEquals(1_000L, record.createdAtMillis)
        assertEquals(301_000L, record.expiresAtMillis)
    }

    @Test fun fileNameRoundTripsMetadata() {
        val original = PhotoRecord.create(10L, Retention.ONE_DAY.millis)
        assertEquals(original, PhotoRecord.fromFileName(original.fileName))
    }

    @Test fun invalidOrPathTraversalNamesAreRejected() {
        assertNull(PhotoRecord.fromFileName("../photo.jpg"))
        assertNull(PhotoRecord.fromFileName("123-456-not-a-uuid.jpg"))
        assertTrue(Retention.fromName("unknown") == Retention.ONE_DAY)
    }
}
