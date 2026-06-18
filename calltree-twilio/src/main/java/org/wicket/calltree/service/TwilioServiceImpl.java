package org.wicket.calltree.service;

import com.twilio.Twilio;
import com.twilio.exception.ApiException;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.twiml.MessagingResponse;
import com.twilio.twiml.messaging.Body;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.wicket.calltree.model.Recipient;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TwilioServiceImpl implements TwilioService {

    private static final Logger log = LoggerFactory.getLogger(TwilioServiceImpl.class);

    @Value("${account.sid}")
    private String accountSid;

    @Value("${auth.token}")
    private String authToken;

    @Override
    public List<Message> sendSms(List<Recipient> recipients) {
        Twilio.init(accountSid, authToken);
        List<Message> messages = new ArrayList<>();
        for (Recipient recipient : recipients) {
            try {
                Message message = Message.creator(
                        recipient.getReceiver(),
                        recipient.getSender(),
                        recipient.getMessage()
                ).create();
                messages.add(message);
            } catch (ApiException e) {
                log.error("Failed to send SMS to {}: {}", recipient.getReceiver(), e.getMessage());
            }
        }
        if (messages.isEmpty() && !recipients.isEmpty()) {
            throw new RuntimeException("Failed to send any SMS messages");
        }
        return messages;
    }

    @Override
    public String replyToReceivedSms(String reply) {
        Body body = new Body
                .Builder(reply)
                .build();
        com.twilio.twiml.messaging.Message sms = new com.twilio.twiml.messaging.Message.Builder()
                .body(body)
                .build();
        MessagingResponse twiml = new MessagingResponse.Builder()
                .message(sms)
                .build();
        return twiml.toXml();
    }
}
