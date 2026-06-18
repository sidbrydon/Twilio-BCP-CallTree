package org.wicket.calltree.services.utils.helper

import com.twilio.type.PhoneNumber
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class MapperHelperTest {

    private val mapperHelper = MapperHelper()

    @Test
    fun asString_returnsPhoneNumberEndpoint() {
        val phoneNumber = PhoneNumber("+441234567890")

        val result = mapperHelper.asString(phoneNumber)

        assertEquals("+441234567890", result)
    }

    @Test
    fun asString_withUSNumber_returnsEndpoint() {
        val phoneNumber = PhoneNumber("+12025551234")

        val result = mapperHelper.asString(phoneNumber)

        assertEquals("+12025551234", result)
    }
}
