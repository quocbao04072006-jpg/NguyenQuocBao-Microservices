package com.example.order_service.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    @Async
    public void sendEmail(String emailContext) throws InterruptedException {
        System.out.println("Bắt đầu gửi mail: " + emailContext);
        System.out.println("Email Thread: " + Thread.currentThread().getName());
        Thread.sleep(500);
        System.out.println("Gửi Email thành công");
    }
}
