package org.wicket.calltree.queues

import org.springframework.jms.annotation.JmsListener
import org.springframework.stereotype.Component
import org.wicket.calltree.dto.BcpMessageDto
import org.wicket.calltree.enums.SmsStatus
import org.wicket.calltree.services.BcpEventService
import org.wicket.calltree.services.BcpMessageService

@Component
class EndBcpEventReceiver(private val bcpEventService: BcpEventService,
                          private val bcpMessageService: BcpMessageService) {

    @JmsListener(destination = "EndBcpEventQueue", containerFactory = "bcpEventFactory")
    fun receiveEndEventMessage(bcpMessageDto: BcpMessageDto) {
        val event = bcpMessageDto.bcpEvent
        val messages = bcpMessageService.findMessagesByBcpEvent(event.id!!)

        if (messages.stream().noneMatch { msg: BcpMessageDto -> msg.smsStatus == SmsStatus.SENT }) {
            bcpEventService.terminateEvent(event)
        }
    }
}
