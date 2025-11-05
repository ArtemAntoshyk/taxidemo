package common;


import java.io.Serializable;


public class OrderMessage implements Serializable {
    private Long orderId;
    private String clientName;
    private String fromLocation;
    private String toLocation;


    public OrderMessage() {}


    public OrderMessage(Long orderId, String clientName, String fromLocation, String toLocation) {
        this.orderId = orderId;
        this.clientName = clientName;
        this.fromLocation = fromLocation;
        this.toLocation = toLocation;
    }


    // getters / setters
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public String getFromLocation() { return fromLocation; }
    public void setFromLocation(String fromLocation) { this.fromLocation = fromLocation; }
    public String getToLocation() { return toLocation; }
    public void setToLocation(String toLocation) { this.toLocation = toLocation; }


    @Override
    public String toString() {
        return "OrderMessage{" + "orderId=" + orderId + ", clientName='" + clientName + '\'' +
                ", from='" + fromLocation + '\'' + ", to='" + toLocation + '\'' + '}';
    }
}
