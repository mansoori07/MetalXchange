package com.example.security.services;

import com.example.security.configs.AppConfig;
import com.example.security.models.Order;
import com.example.security.repositories.OrderRepository;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;
    private final OrderRepository orderRepository;
    private final AppConfig appConfig;

    public void sendHTMLEmail(Order order){
        MimeMessage message = javaMailSender.createMimeMessage();
        try{
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(appConfig.getAdmin());
            helper.setSubject("Order is placed by Customer");
            String generateHTMLMail = generateHTML(order);
            helper.setText(generateHTMLMail, true);
            javaMailSender.send(message);
            log.info("Email Sent to the ADMIN.");
        } catch (Exception e) {
            log.error("Email not sent to the ADMIN.");
            log.error(String.valueOf(e));
            throw new RuntimeException(e);
        }
    }

    private String generateHTML(Order order) {
        Context context = new Context();
        context.setVariable("user", order.getUser());
        context.setVariable("orderItems", order.getOrderItems());
        context.setVariable("totalAmount", order.getTotalAmount());

        return templateEngine.process("order-summary", context);
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "America/New_York") // Every day at 12:00 AM
    public String sendDailyReport(){
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDateTime start = yesterday.atStartOfDay();// 00:00:00
        LocalDateTime end = yesterday.plusDays(1).atStartOfDay(); // next day 00:00:00 (exclusive)

        log.info("{} <==> {}", start, end);

        List<Order> orders = orderRepository.findOrdersPlacedBetween(start, end);
        MimeMessage message = javaMailSender.createMimeMessage();
        try{
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(appConfig.getAdmin());
            helper.setSubject("Order Summary of date : "+dateFormat(LocalDateTime.now().minusDays(1)));
            if(!orders.isEmpty()) {
                String generateHTMLMail = generateHTMLOrderSummary(orders);
                ByteArrayOutputStream pdfStream = generatePdfFromHtml(generateHTMLMail);
                helper.setText("Please find the order summary in the attached pdf.");
                helper.addAttachment("Order_Summary_" + dateFormat(LocalDateTime.now().minusDays(1)).replace("-", "_") + ".pdf",
                        new ByteArrayResource(pdfStream.toByteArray()));
            }else{
                helper.setText("Sorry no Order today.");
            }
            javaMailSender.send(message);
            log.info("Email Sent to the ADMIN with scheduling.");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return "SUCCESS";
    }

    private String generateHTMLOrderSummary(List<Order> orders) {
        Context context = new Context();
        BigDecimal grandTotal = orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        context.setVariable("orders", orders);
        context.setVariable("grandTotal", grandTotal);
        return templateEngine.process("daily-order-summary", context);
    }

    private String dateFormat(LocalDateTime localDateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        return localDateTime.format(formatter);
    }

    public ByteArrayOutputStream generatePdfFromHtml(String htmlContent) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfRendererBuilder builder = new PdfRendererBuilder();
        builder.useFastMode();
        builder.withHtmlContent(htmlContent, null);
        builder.toStream(outputStream);
        builder.run();
        return outputStream;
    }

}
