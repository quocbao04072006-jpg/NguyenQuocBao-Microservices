package com.example.order_service.controller;

import com.example.order_service.service.EmailService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class AsyncDemoController {
    private final EmailService emailService;
    public AsyncDemoController(EmailService emailService) { this.emailService = emailService; }

    @PostMapping("/order")
    public String createOrder() throws InterruptedException {
        System.out.println("Bắt đầu đặt hàng");
        Thread.sleep(100);
        emailService.sendEmail("Đơn hàng mới");
        return "Đặt hàng thành công";
    }
}
