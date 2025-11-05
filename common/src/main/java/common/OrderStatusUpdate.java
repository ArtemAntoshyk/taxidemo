package common;

import java.io.Serializable;

public class OrderStatusUpdate implements Serializable {
    private Long orderId;
    private OrderStatus status;

    public OrderStatusUpdate() {}

    public OrderStatusUpdate(Long orderId, OrderStatus status) {
        this.orderId = orderId;
        this.status = status;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "OrderStatusUpdate{" +
                "orderId=" + orderId +
                ", status=" + status +
                '}';
    }
}

