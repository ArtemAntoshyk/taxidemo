package dispatcher;

public class CreateOrderRequest {
    private String clientName;
    private String fromLocation;
    private String toLocation;


    public CreateOrderRequest() {}
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public String getFromLocation() { return fromLocation; }
    public void setFromLocation(String fromLocation) { this.fromLocation = fromLocation; }
    public String getToLocation() { return toLocation; }
    public void setToLocation(String toLocation) { this.toLocation = toLocation; }
}