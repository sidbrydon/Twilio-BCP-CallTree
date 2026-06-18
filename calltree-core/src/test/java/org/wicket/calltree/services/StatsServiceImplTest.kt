package org.wicket.calltree.services

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Sort
import org.springframework.test.context.junit.jupiter.SpringExtension
import org.wicket.calltree.dto.BcpEventDto
import org.wicket.calltree.dto.BcpMessageDto
import org.wicket.calltree.dto.TwilioNumberDto
import org.wicket.calltree.enums.SmsStatus
import org.wicket.calltree.models.BcpEvent
import org.wicket.calltree.models.BcpMessage
import org.wicket.calltree.models.TwilioNumber
import java.time.ZonedDateTime
import kotlin.test.assertEquals

@ExtendWith(SpringExtension::class)
class StatsServiceImplTest {

    @Mock
    private lateinit var bcpMessageService: BcpMessageService

    @Mock
    private lateinit var bcpEventService: BcpEventService

    @InjectMocks
    private lateinit var statsService: StatsServiceImpl

    private lateinit var eventDto: BcpEventDto
    private val eventTimestamp = "2020-04-15T10:00:00+01:00"

    @BeforeEach
    fun setUp() {
        val twilioNumberDto = TwilioNumberDto()
        twilioNumberDto.id = 1L
        twilioNumberDto.twilioNumber = "+441234567890"

        eventDto = BcpEventDto()
        eventDto.id = 1L
        eventDto.eventName = "Test Event"
        eventDto.timestamp = eventTimestamp
        eventDto.twilioNumber = twilioNumberDto
    }

    @Test
    fun calculateStats_withReceivedMessages_returnsCorrectStats() {
        val message1 = BcpMessageDto()
        message1.id = 1L
        message1.recipientTimestamp = "2020-04-15T10:10:00+01:00"
        message1.smsStatus = SmsStatus.RECEIVED

        val message2 = BcpMessageDto()
        message2.id = 2L
        message2.recipientTimestamp = "2020-04-15T10:20:00+01:00"
        message2.smsStatus = SmsStatus.RECEIVED

        `when`(bcpEventService.getEventById(1L)).thenReturn(eventDto)
        `when`(bcpMessageService.findMessagesByBcpEvent(1L)).thenReturn(listOf(message1, message2))

        val stats = statsService.calculateStats(1L, 30L)

        assertEquals(2, stats.messagesSent)
        assertEquals(2, stats.messagesReceived)
        assertEquals(15.0, stats.totalAverage)
        assertEquals(100.0, stats.replyPercentageWithinXMinutes)
    }

    @Test
    fun calculateStats_withNoReplies_returnsZeroReceived() {
        val message = BcpMessageDto()
        message.id = 1L
        message.recipientTimestamp = null
        message.smsStatus = SmsStatus.SENT

        `when`(bcpEventService.getEventById(1L)).thenReturn(eventDto)
        `when`(bcpMessageService.findMessagesByBcpEvent(1L)).thenReturn(listOf(message))

        val stats = statsService.calculateStats(1L, 30L)

        assertEquals(1, stats.messagesSent)
        assertEquals(0, stats.messagesReceived)
    }

    @Test
    fun calculateStats_withLateReply_countsCorrectPercentage() {
        val earlyReply = BcpMessageDto()
        earlyReply.id = 1L
        earlyReply.recipientTimestamp = "2020-04-15T10:05:00+01:00"
        earlyReply.smsStatus = SmsStatus.RECEIVED

        val lateReply = BcpMessageDto()
        lateReply.id = 2L
        lateReply.recipientTimestamp = "2020-04-15T11:30:00+01:00"
        lateReply.smsStatus = SmsStatus.RECEIVED

        `when`(bcpEventService.getEventById(1L)).thenReturn(eventDto)
        `when`(bcpMessageService.findMessagesByBcpEvent(1L)).thenReturn(listOf(earlyReply, lateReply))

        val stats = statsService.calculateStats(1L, 10L)

        assertEquals(2, stats.messagesSent)
        assertEquals(1, stats.messagesReceived)
        assertEquals(50.0, stats.replyPercentageWithinXMinutes)
    }

    @Test
    fun contactStats_returnsWrappedStats() {
        val twilioNumber = TwilioNumber()
        twilioNumber.id = 1L
        twilioNumber.twilioNumber = "+441234567890"

        val bcpEvent = BcpEvent()
        bcpEvent.id = 1L
        bcpEvent.eventName = "Test Event"
        bcpEvent.twilioNumber = twilioNumber

        val bcpMessage = BcpMessage()
        bcpMessage.id = 1L
        bcpMessage.bcpEvent = bcpEvent
        bcpMessage.outboundMessage = "Hello"
        bcpMessage.dateCreated = "2020-04-15T10:00:00+01:00"
        bcpMessage.recipientNumber = "+449876543210"
        bcpMessage.recipientTimestamp = "2020-04-15T10:10:00+01:00"
        bcpMessage.recipientMessage = "OK"

        val page = PageImpl(listOf(bcpMessage))
        `when`(bcpMessageService.getAllPageMessage(1L, "id", Sort.Direction.ASC, 0, 10)).thenReturn(page)

        val result = statsService.contactStats(1L, "id", Sort.Direction.ASC, 0, 10)

        assertEquals(1, result.totalElements)
        assertEquals(1, result.statsList.size)
        assertEquals("+441234567890", result.statsList[0].fromTwilioNumber)
        assertEquals("+449876543210", result.statsList[0].toContact)
    }
}
