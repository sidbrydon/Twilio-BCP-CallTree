package org.wicket.calltree.queues

import org.slf4j.LoggerFactory
import org.springframework.jms.annotation.JmsListener
import org.springframework.stereotype.Component
import org.wicket.calltree.dto.BcpEventDto
import org.wicket.calltree.dto.BcpMessageDto
import org.wicket.calltree.enums.SmsStatus
import org.wicket.calltree.services.BcpEventService
import org.wicket.calltree.services.BcpMessageService
import org.wicket.calltree.services.TwilioNumberService

@Component
class EndBcpEventReceiver(private val twilioNumberService: TwilioNumberService,
                          private val bcpEventService: BcpEventService,
                          private val bcpMessageService: BcpMessageService) {

    private val log = LoggerFactory.getLogger(EndBcpEventReceiver::class.java)

    @JmsListener(destination = "EndBcpEventQueue", containerFactory = "bcpEventFactory")
    fun receiveEndEventMessage(bcpMessageDto: BcpMessageDto) {
        try {
            val event: BcpEventDto = bcpMessageDto.bcpEvent
            val eventId = event.id
            if (eventId == null) {
                log.error("Received BCP message with null event ID, skipping end-event processing")
                return
            }

            val messages: List<BcpMessageDto> = bcpMessageService.findMessagesByBcpEvent(eventId)

            if (messages.stream().noneMatch { msg: BcpMessageDto -> msg.smsStatus == SmsStatus.SENT }) {
                event.isActive = false
                bcpEventService.saveEvent(event)

                val twilioNumber = event.twilioNumber
                twilioNumber.isAvailable = true
                twilioNumberService.saveNumber(twilioNumber)
            }
        } catch (e: Exception) {
            log.error("Failed to process end-event message for BCP event: {}", e.message, e)
        }
    }
}