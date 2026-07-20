package com.toeic.platform.modules.rabbitmq.service.impl;

import com.toeic.platform.modules.rabbitmq.dto.request.InvoiceEmailRequest;
import com.toeic.platform.modules.rabbitmq.service.InvoiceEmailDeliveryService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceEmailDeliveryServiceImpl implements InvoiceEmailDeliveryService {

    private static final Locale VIETNAM_LOCALE = Locale.of("vi", "VN");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendInvoiceEmail(InvoiceEmailRequest request) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(request.getStudentEmail());
            helper.setReplyTo(request.getTeacherEmail());
            helper.setSubject("[TOEIC Hero] Hóa đơn thanh toán " + request.getCourseTitle());
            helper.setText(buildInvoiceHtml(request), true);

            mailSender.send(message);
            log.info("Sent invoice email transactionId={} to={}", request.getTransactionId(), request.getStudentEmail());
        } catch (MessagingException | RuntimeException exception) {
            log.error("Failed to send invoice email transactionId={} to={}",
                    request.getTransactionId(), request.getStudentEmail(), exception);
            throw new IllegalStateException("Failed to send invoice email.", exception);
        }
    }

    private String buildInvoiceHtml(InvoiceEmailRequest request) {
        String studentName = escape(request.getStudentName());
        String courseTitle = escape(request.getCourseTitle());
        String teacherName = escape(request.getTeacherName());
        String teacherEmail = escape(request.getTeacherEmail());
        String transactionId = escape(request.getTransactionId());
        String price = formatCurrency(request.getPrice());
        String issuedAt = LocalDateTime.now().format(DATE_FORMATTER);

        return """
                <!doctype html>
                <html lang="vi">
                <body style="margin:0;padding:0;background:#f4f7fb;font-family:Arial,Helvetica,sans-serif;color:#172033;">
                  <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background:#f4f7fb;padding:28px 12px;">
                    <tr>
                      <td align="center">
                        <table role="presentation" width="640" cellspacing="0" cellpadding="0" style="max-width:640px;background:#ffffff;border:1px solid #e3e8f0;border-radius:8px;overflow:hidden;">
                          <tr>
                            <td style="background:#0f766e;color:#ffffff;padding:24px 28px;">
                              <div style="font-size:13px;letter-spacing:.4px;text-transform:uppercase;">TOEIC Hero</div>
                              <h1 style="margin:8px 0 0;font-size:24px;line-height:1.3;">Hóa đơn thanh toán</h1>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:28px;">
                              <p style="margin:0 0 18px;font-size:15px;line-height:1.6;">Xin chào <strong>%s</strong>,</p>
                              <p style="margin:0 0 24px;font-size:15px;line-height:1.6;">TOEIC Hero đã ghi nhận thanh toán thành công cho khóa học của bạn.</p>
                              <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="border-collapse:collapse;border:1px solid #e6edf5;">
                                %s
                                %s
                                %s
                                %s
                                %s
                                %s
                              </table>
                              <p style="margin:24px 0 0;font-size:14px;line-height:1.6;color:#526070;">Bạn có thể phản hồi email này nếu cần liên hệ giảng viên về khóa học.</p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(
                studentName,
                invoiceRow("Mã giao dịch", transactionId),
                invoiceRow("Khóa học", courseTitle),
                invoiceRow("Số tiền", price),
                invoiceRow("Giảng viên", teacherName),
                invoiceRow("Email giảng viên", teacherEmail),
                invoiceRow("Thời gian xác nhận", issuedAt)
        );
    }

    private String invoiceRow(String label, String value) {
        return """
                <tr>
                  <td style="width:38%%;padding:12px 14px;border-bottom:1px solid #e6edf5;background:#f8fafc;color:#526070;font-size:14px;">%s</td>
                  <td style="padding:12px 14px;border-bottom:1px solid #e6edf5;font-size:14px;font-weight:600;color:#172033;">%s</td>
                </tr>
                """.formatted(label, value);
    }

    private String formatCurrency(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(VIETNAM_LOCALE).format(value);
    }

    private String escape(String value) {
        return HtmlUtils.htmlEscape(value == null ? "" : value);
    }
}
