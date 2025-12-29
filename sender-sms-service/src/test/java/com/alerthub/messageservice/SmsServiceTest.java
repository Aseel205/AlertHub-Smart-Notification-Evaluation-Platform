package com.alerthub.messageservice;

import com.alerthub.messageservice.dto.SmsRequest;
import com.alerthub.messageservice.kafka.LogKafkaProducer;
import com.alerthub.messageservice.service.SmsService;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.rest.api.v2010.account.MessageCreator;
import com.twilio.type.PhoneNumber;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmsServiceTest {

    @Mock
    private LogKafkaProducer logKafkaProducer;

    @InjectMocks
    private SmsService smsService;

    @Test
    void sendSms_success() {

        // inject @Value field
        ReflectionTestUtils.setField(smsService, "fromNumber", "+123456789");

        SmsRequest request = new SmsRequest();
        request.setPhone("+972500000000");
        request.setMessage("Hello");

        MessageCreator creatorMock = mock(MessageCreator.class);

        try (MockedStatic<Message> mocked = mockStatic(Message.class)) {

            mocked.when(() -> Message.creator(
                    any(PhoneNumber.class),
                    any(PhoneNumber.class),
                    any(String.class)
            )).thenReturn(creatorMock);

            when(creatorMock.create()).thenReturn(null);

            boolean result = smsService.sendSms(request);

            assert result;
            verify(logKafkaProducer).sendLog(contains("INFO"));
        }
    }

    @Test
    void sendSms_failure() {

        ReflectionTestUtils.setField(smsService, "fromNumber", "+123456789");

        SmsRequest request = new SmsRequest();
        request.setPhone("+972500000000");
        request.setMessage("Hello");

        try (MockedStatic<Message> mocked = mockStatic(Message.class)) {

            mocked.when(() -> Message.creator(
                    any(PhoneNumber.class),
                    any(PhoneNumber.class),
                    any(String.class)
            )).thenThrow(new RuntimeException("Twilio error"));

            boolean result = smsService.sendSms(request);

            assert !result;
            verify(logKafkaProducer).sendLog(contains("ERROR"));
        }
    }
}
