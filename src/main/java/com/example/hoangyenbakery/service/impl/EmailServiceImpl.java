package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Override
    public ServiceResult<?> sendEmailCommon(String toEmail, String subject, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject(subject);
            //html can be used for context
            helper.setText(content,true);

            mailSender.send(message);
            return ServiceResult.success(message,"Send mail success");
        } catch (MessagingException e) {
            e.printStackTrace();
            return ServiceResult.fail(null,e.getMessage());
        }
    }
}
