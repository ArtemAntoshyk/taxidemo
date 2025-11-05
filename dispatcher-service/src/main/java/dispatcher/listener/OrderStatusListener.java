package dispatcher.listener;

import common.OrderStatus;
import common.OrderStatusUpdate;
import dispatcher.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class OrderStatusListener {

    @Autowired
    private OrderService orderService;

    @JmsListener(destination = "${app.jms.callback-queue}")
    public void receiveOrderStatusUpdate(OrderStatusUpdate update) {
        System.out.println("Received status update: " + update);
        orderService.updateOrderStatus(update.getOrderId(), update.getStatus());
    }
}

