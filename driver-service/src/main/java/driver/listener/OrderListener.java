package driver.listener;

import common.OrderMessage;
import common.OrderStatus;
import driver.service.OrderProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class OrderListener {

    @Autowired
    private OrderProcessingService orderProcessingService;

    @JmsListener(destination = "${app.jms.order-queue}")
    public void receiveOrder(OrderMessage orderMessage) {
        System.out.println("Driver received order: " + orderMessage);
        
        // Симуляція обробки замовлення водієм
        // Можна прийняти або відхилити замовлення
        OrderStatus responseStatus = orderProcessingService.processOrder(orderMessage);
        
        // Відправляємо callback на диспетчера
        orderProcessingService.sendStatusUpdate(orderMessage.getOrderId(), responseStatus);
    }
}

