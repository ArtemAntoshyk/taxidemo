package driver.service;

import common.OrderStatus;
import common.OrderStatusUpdate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class OrderProcessingService {

    @Autowired
    private JmsTemplate jmsTemplate;

    @Value("${app.jms.callback-queue}")
    private String callbackQueue;

    private final Random random = new Random();

    public OrderStatus processOrder(common.OrderMessage orderMessage) {
        // Симуляція обробки замовлення
        // В реальному застосунку тут була б логіка перевірки доступності водія,
        // відстані, тощо
        
        try {
            // Симуляція затримки обробки
            Thread.sleep(1000 + random.nextInt(2000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // В 80% випадків приймаємо замовлення, в 20% - відхиляємо
        if (random.nextInt(10) < 8) {
            System.out.println("Order " + orderMessage.getOrderId() + " accepted by driver");
            return OrderStatus.CONFIRMED;
        } else {
            System.out.println("Order " + orderMessage.getOrderId() + " rejected by driver");
            return OrderStatus.REJECTED;
        }
    }

    public void sendStatusUpdate(Long orderId, OrderStatus status) {
        OrderStatusUpdate statusUpdate = new OrderStatusUpdate(orderId, status);
        jmsTemplate.convertAndSend(callbackQueue, statusUpdate);
        System.out.println("Sent status update for order " + orderId + ": " + status);
    }
}

