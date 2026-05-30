package com.campusops.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.lang.Nullable;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String baseUrl;

    public MailService(@Nullable JavaMailSender mailSender,
                       @Value("${spring.mail.username:}") String fromAddress,
                       @Value("${app.base-url:http://localhost:5173}") String baseUrl) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.baseUrl = baseUrl;
    }

    public void sendInviteEmail(String to, String role, String collegeName, String rawToken) {
        try {
            String template = loadTemplate("templates/invite-email.html");
            String inviteLink = baseUrl + "/invites/accept?token=" + URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
            String body = template
                    .replace("{{role}}", escape(role))
                    .replace("{{collegeName}}", escape(collegeName))
                    .replace("{{inviteLink}}", inviteLink);

            if (fromAddress == null || fromAddress.isBlank() || mailSender == null) {
                log.info("Mail sender not configured; invite email to {}:\n{}", to, body);
                return;
            }

            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setTo(to);
            helper.setFrom(fromAddress);
            helper.setSubject("CampusOps invitation to join");
            helper.setText(body, true);
            mailSender.send(msg);
            log.info("Sent invite email to {}", to);
        } catch (MailException e) {
            log.warn("Failed to send invite email to {}: {}", to, e.getMessage());
        } catch (Exception e) {
            log.warn("Error preparing invite email: {}", e.getMessage());
        }
    }

    private String loadTemplate(String path) {
        try (InputStream in = new ClassPathResource(path).getInputStream(); Scanner s = new Scanner(in, StandardCharsets.UTF_8)) {
            s.useDelimiter("\\A");
            return s.hasNext() ? s.next() : "";
        } catch (Exception e) {
            log.warn("Could not load email template {}: {}", path, e.getMessage());
            return "";
        }
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("<", "&lt;").replace(">", "&gt;");
    }
}
