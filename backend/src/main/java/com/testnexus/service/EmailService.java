package com.testnexus.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends the "your account has been created" email (username + default password)
 * when the Head Admin registers a Faculty or Student, individually or via bulk
 * upload — mirrors TestNexus's old frontend-only services/emailService.js.
 *
 * When app.mail.enabled=false (the default — no SMTP setup required for local
 * dev), sends are simulated: logged only, never actually dispatched. Flip the
 * flag and fill in spring.mail.* in application.properties to send for real.
 */
@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private final JavaMailSender mailSender;
    @Value("${app.mail.enabled:false}") private boolean mailEnabled;
    @Value("${app.mail.from:TestNexus <no-reply@testnexus.local>}") private String from;

    public EmailService(JavaMailSender mailSender) { this.mailSender = mailSender; }

    public void sendCredentialsEmail(String name, String email, String password, String roleLabel) {
        String subject = "Your TestNexus " + roleLabel + " account has been created";
        String body = "Hi " + name + ",\n\n" +
                "A " + roleLabel + " account has been created for you on TestNexus.\n\n" +
                "Username (email): " + email + "\n" +
                "Default password: " + password + "\n\n" +
                "Please sign in and change your password from Profile -> Change Password.\n\n" +
                "- TestNexus";

        if (!mailEnabled) {
            log.info("[EmailService] SIMULATED send -> to={} subject=\"{}\"", email, subject);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from); message.setTo(email); message.setSubject(subject); message.setText(body);
            mailSender.send(message);
            log.info("[EmailService] Sent credentials email to {}", email);
        } catch (Exception e) {
            // Never let a mail failure block account creation — log and move on.
            log.error("[EmailService] Failed to send credentials email to {}: {}", email, e.getMessage());
        }
    }
}
