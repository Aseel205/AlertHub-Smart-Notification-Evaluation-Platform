package com.alerthub.senderemailservice;

import com.alerthub.senderemail.dto.EmailRequest;
import com.alerthub.senderemail.kafka.LogKafkaProducer;
import com.alerthub.senderemail.service.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private LogKafkaProducer logKafkaProducer;

    @InjectMocks
    private EmailService emailService;

    @Test
    void sendEmail_success() {

        EmailRequest request = new EmailRequest();
        request.setTo("test@gmail.com");
        request.setSubject("Test Subject");
        request.setMessage("Test Message");

        emailService.sendEmail(request);

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
        verify(logKafkaProducer, times(1))
                .sendLog(contains("INFO"));
    }

    @Test
    void sendEmail_failure() {

        doThrow(new RuntimeException("SMTP error"))
                .when(mailSender)
                .send(any(SimpleMailMessage.class));

        EmailRequest request = new EmailRequest();
        request.setTo("fail@gmail.com");
        request.setSubject("fail Subject");
        request.setMessage("fail Message");
        emailService.sendEmail(request);

        verify(logKafkaProducer, times(1))
                .sendLog(contains("ERROR"));
    }
}
