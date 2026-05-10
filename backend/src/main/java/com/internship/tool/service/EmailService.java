package com.internship.tool.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    public EmailService(JavaMailSender mailSender,
                        TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    // ================= SEND EMAIL =================
    public void sendPolicyCreatedEmail(String to, String title) {

        try {
            Context context = new Context();
            context.setVariable("title", title);

            String htmlContent = templateEngine.process("policy-email", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom("noreply@policytool.com"); // IMPORTANT
            helper.setTo(to);
            helper.setSubject("Policy Notification");
            helper.setText(htmlContent, true);

            mailSender.send(message);

            System.out.println("✅ Email sent successfully to: " + to);

        } catch (Exception e) {
            System.out.println("❌ Email sending failed");
            e.printStackTrace();
        }
    }
}