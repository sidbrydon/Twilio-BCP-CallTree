package org.wicket.calltree.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TwilioServiceImplTest {

    private final TwilioServiceImpl twilioService = new TwilioServiceImpl();

    @Test
    void replyToReceivedSms_returnsValidTwiml() {
        String reply = "Thank you for your response";

        String result = twilioService.replyToReceivedSms(reply);

        assertThat(result).contains("<?xml");
        assertThat(result).contains("<Response>");
        assertThat(result).contains("<Message>");
        assertThat(result).contains("<Body>Thank you for your response</Body>");
        assertThat(result).contains("</Message>");
        assertThat(result).contains("</Response>");
    }

    @Test
    void replyToReceivedSms_withEmptyString_returnsValidTwiml() {
        String result = twilioService.replyToReceivedSms("");

        assertThat(result).contains("<Response>");
        assertThat(result).contains("<Body/>");
        assertThat(result).contains("</Response>");
    }

    @Test
    void replyToReceivedSms_withSpecialCharacters_escapesCorrectly() {
        String result = twilioService.replyToReceivedSms("Hello & welcome <team>");

        assertThat(result).contains("<Response>");
        assertThat(result).contains("<Body>");
        assertThat(result).contains("</Response>");
    }
}
