package com.ProManage.ProManage.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Override
    public void sendInviteMail(String email, String joinLink, Long workspaceId) {
        if (mailUsername == null || mailUsername.isBlank()) {
            System.out.println("MAIL_USERNAME not configured. Invite link for " + email + ": " + joinLink);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Invitation to Workspace #" + workspaceId);
        message.setText(
                "Hello!\n\n" +
                        "You have been invited to collaborate on a workspace in ProManage.\n" +
                        "Click the link below to accept the invitation and join the team:\n\n" +
                        joinLink + "\n\n" +
                        "If you don't have an account yet, please sign up first using this email address."
        );

        mailSender.send(message);
    }

    @Override
    public void sendPasswordResetMail(String email, String resetLink) {
        if (mailUsername == null || mailUsername.isBlank()) {
            System.out.println("MAIL_USERNAME not configured. Password reset link for " + email + ": " + resetLink);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Reset your ProManage password");
        message.setText(
                "Hello!\n\n" +
                        "We received a request to reset your ProManage password (or set one for your account).\n" +
                        "Click the link below to choose a new password (valid for 30 minutes):\n\n" +
                        resetLink + "\n\n" +
                        "If you did not request this, you can safely ignore this email."
        );

        mailSender.send(message);
    }
}
