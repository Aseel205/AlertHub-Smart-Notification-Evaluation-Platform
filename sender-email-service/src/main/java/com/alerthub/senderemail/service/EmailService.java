package com.alerthub.senderemail.service;

import com.alerthub.senderemail.dto.EmailRequest;
import com.alerthub.senderemail.kafka.LogKafkaProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final LogKafkaProducer logKafkaProducer;

    public EmailService(JavaMailSender mailSender,
                        LogKafkaProducer logKafkaProducer) {
        this.mailSender = mailSender;
        this.logKafkaProducer = logKafkaProducer;
    }

    @Async
    public void sendEmail(EmailRequest request) {

        log.info("Async email send started for {}", request.getTo());

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("alerthub33@gmail.com");
            message.setTo(request.getTo());
            message.setSubject(request.getSubject());
            message.setText(request.getMessage());

            mailSender.send(message);

            logKafkaProducer.sendLog(
                    "email-service | INFO | Email sent to " + request.getTo()
            );

        } catch (Exception e) {

            logKafkaProducer.sendLog(
                    "email-service | ERROR | Failed to send email to "
                            + request.getTo() + " : " + e.getMessage()
            );
        }
    }
}
