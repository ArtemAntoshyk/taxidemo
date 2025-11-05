package dispatcher.service;

import common.OrderMessage;
import common.OrderStatus;
import dispatcher.Order;
import dispatcher.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Value("${app.jms.queue}")
    private String orderQueue;

    @Value("${app.jms.callback-queue}")
    private String callbackQueue;

    @Transactional
    public Order createOrder(String clientName, String fromLocation, String toLocation) {
        Order order = new Order();
        order.setClientName(clientName);
        order.setFromLocation(fromLocation);
        order.setToLocation(toLocation);
        order.setStatus(OrderStatus.NEW);
        
        order = orderRepository.save(order);

        // Відправляємо повідомлення водію
        OrderMessage message = new OrderMessage(
                order.getId(),
                order.getClientName(),
                order.getFromLocation(),
                order.getToLocation()
        );
        jmsTemplate.convertAndSend(orderQueue, message);

        return order;
    }

    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        order.setStatus(status);
        orderRepository.save(order);
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }
}

