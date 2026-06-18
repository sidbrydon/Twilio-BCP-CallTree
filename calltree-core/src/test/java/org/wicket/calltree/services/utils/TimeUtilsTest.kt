package org.wicket.calltree.services.utils

import org.junit.jupiter.api.Test
import java.time.temporal.ChronoUnit
import kotlin.test.assertEquals

class TimeUtilsTest {

    @Test
    fun zonedDateTimeDifference_inMinutes_returnsCorrectDifference() {
        val sent = "2020-04-15T10:00:00+01:00"
        val received = "2020-04-15T10:30:00+01:00"

        val result = zonedDateTimeDifference(sent, received, ChronoUnit.MINUTES)

        assertEquals(30L, result)
    }

    @Test
    fun zonedDateTimeDifference_inHours_returnsCorrectDifference() {
        val sent = "2020-04-15T10:00:00+01:00"
        val received = "2020-04-15T13:00:00+01:00"

        val result = zonedDateTimeDifference(sent, received, ChronoUnit.HOURS)

        assertEquals(3L, result)
    }

    @Test
    fun zonedDateTimeDifference_inSeconds_returnsCorrectDifference() {
        val sent = "2020-04-15T10:00:00+01:00"
        val received = "2020-04-15T10:00:45+01:00"

        val result = zonedDateTimeDifference(sent, received, ChronoUnit.SECONDS)

        assertEquals(45L, result)
    }

    @Test
    fun zonedDateTimeDifference_sameTime_returnsZero() {
        val time = "2020-04-15T10:00:00+01:00"

        val result = zonedDateTimeDifference(time, time, ChronoUnit.MINUTES)

        assertEquals(0L, result)
    }

    @Test
    fun zonedDateTimeDifference_differentTimeZones_returnsCorrectDifference() {
        val sent = "2020-04-15T10:00:00+01:00"
        val received = "2020-04-15T10:00:00+00:00"

        val result = zonedDateTimeDifference(sent, received, ChronoUnit.HOURS)

        assertEquals(1L, result)
    }
}
