package com.chuka.srmsweb;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${mail.from:no-reply@chuka-srms.local}")
    private String from;

    public boolean isConfigured() {
        return mailSender != null;
    }

    public void sendSimple(String to, String subject, String body) throws Exception {
        if (mailSender == null)
            throw new IllegalStateException("Mail is not configured.");

        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(msg, false, "UTF-8");
        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, false);
        mailSender.send(msg);
    }

    public void sendWithAttachment(String to, String subject, String body,
                                   String attachmentName, byte[] attachmentBytes) throws Exception {
        if (mailSender == null)
            throw new IllegalStateException("Mail is not configured.");

        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, false);
        helper.addAttachment(attachmentName, new ByteArrayResource(attachmentBytes));
        mailSender.send(msg);
    }
}