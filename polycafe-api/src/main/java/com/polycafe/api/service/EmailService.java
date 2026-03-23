package com.polycafe.api.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendOtpEmail(String toEmail, String otpCode) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Hiển thị tên thương hiệu thay vì địa chỉ Gmail
            helper.setFrom(new InternetAddress(fromEmail, "POLY CAFE ☕"));
            helper.setTo(toEmail);
            helper.setSubject("☕ POLY CAFE | Mã xác thực OTP của bạn");

            // Template HTML cùng tone Đen - Cam với Website
            String htmlContent =
                "<!DOCTYPE html>" +
                "<html lang='vi'><head><meta charset='UTF-8'>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1.0'></head>" +
                "<body style='margin:0;padding:0;background-color:#111111;font-family:Arial,sans-serif;'>" +
                "<table width='100%' cellpadding='0' cellspacing='0' style='background-color:#111111;padding:40px 20px;'>" +
                "  <tr><td align='center'>" +
                "    <table width='520' cellpadding='0' cellspacing='0' style='background-color:#1a1a1a;border-radius:16px;border:1px solid #2a2a2a;overflow:hidden;'>" +

                // Header
                "      <tr><td style='padding:32px 40px 24px;text-align:center;border-bottom:1px solid #2a2a2a;'>" +
                "        <span style='font-size:28px;font-weight:900;letter-spacing:4px;color:#ffffff;text-transform:uppercase;'>" +
                "          POLY <span style='color:#ff8c00;'>CAFE</span>" +
                "        </span>" +
                "        <br><span style='font-size:12px;color:#555555;letter-spacing:2px;text-transform:uppercase;'>Hương vị đích thực</span>" +
                "      </td></tr>" +

                // Body
                "      <tr><td style='padding:36px 40px;text-align:center;'>" +
                "        <p style='color:#cccccc;font-size:15px;margin:0 0 8px 0;'>Xin chào! 👋</p>" +
                "        <p style='color:#888888;font-size:14px;margin:0 0 28px 0;'>Đây là mã xác thực OTP được gửi từ hệ thống <strong style='color:#ff8c00;'>POLY CAFE</strong>.</p>" +

                // OTP Box
                "        <div style='background:#0d0d0d;border:2px dashed #ff8c00;border-radius:14px;display:inline-block;padding:20px 48px;margin-bottom:24px;'>" +
                "          <p style='margin:0 0 4px 0;font-size:11px;color:#666;letter-spacing:2px;text-transform:uppercase;'>MÃ XÁC THỰC</p>" +
                "          <p style='margin:0;font-size:40px;font-weight:bold;color:#ff8c00;letter-spacing:12px;font-family:monospace;'>" + otpCode + "</p>" +
                "        </div>" +

                "        <p style='color:#888888;font-size:13px;margin:0 0 6px 0;'>⏱ Mã có hiệu lực trong <strong style='color:#ffffff;'>5 phút</strong>.</p>" +
                "        <p style='color:#555555;font-size:12px;margin:0;'>Nếu bạn không thực hiện yêu cầu này, hãy bỏ qua email này.</p>" +
                "      </td></tr>" +

                // Footer
                "      <tr><td style='padding:20px 40px;text-align:center;border-top:1px solid #2a2a2a;'>" +
                "        <p style='margin:0;font-size:11px;color:#444;'>⚠️ Tuyệt đối <strong style='color:#666;'>KHÔNG chia sẻ</strong> mã này cho bất kỳ ai.</p>" +
                "        <p style='margin:8px 0 0 0;font-size:11px;color:#333;'>© 2025 POLY CAFE. All rights reserved.</p>" +
                "      </td></tr>" +
                "    </table>" +
                "  </td></tr>" +
                "</table>" +
                "</body></html>";

            helper.setText(htmlContent, true);
            javaMailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Lỗi gửi Email OTP: " + e.getMessage(), e);
        }
    }
}
