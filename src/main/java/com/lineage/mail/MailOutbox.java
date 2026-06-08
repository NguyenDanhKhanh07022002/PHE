package com.lineage.mail;

import com.lineage.config.LineageProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MailOutbox {

    private final JavaMailSender mailSender;
    private final LineageProperties props;

    public void send(String to, String subject, String body) {
        try {
            var msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception e) {
            log.warn("Mail send failed (dev OK): {} — {}", subject, e.getMessage());
            log.debug("Mail body to {}: {}", to, body);
        }
    }

    public void sendVerification(String to, String token) {
        var link = props.getApp().getBaseUrl() + "/api/public/verify-email?token=" + token;
        send(to, "Xác minh email Gia Phả Số", "Mở liên kết để xác minh:\n" + link);
    }

    public void sendPasswordReset(String to, String token) {
        var link = props.getApp().getBaseUrl() + "/reset-password?token=" + token;
        send(to, "Đặt lại mật khẩu Gia Phả Số", "Mở liên kết:\n" + link);
    }

    public void sendInvite(String to, String rawToken) {
        var link = "lineage://invite/" + rawToken;
        send(to, "Lời mời xem gia phả", "Tham gia: " + link);
    }
}
