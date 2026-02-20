package lk.ijse.woodceylon.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderDTO {

    private int order_ID;
    private int customer_ID;
    private LocalDate order_Date;
    private List<OrderItemDTO> orderItems = new ArrayList<>();  // <-- Cart items

    public OrderDTO() {
    }

    public OrderDTO(int customer_ID, LocalDate order_Date) {
        this.customer_ID = customer_ID;
        this.order_Date = order_Date;
    }

    public OrderDTO(int customer_ID, LocalDate order_Date, List<OrderItemDTO> orderItems) {
        this.customer_ID = customer_ID;
        this.order_Date = order_Date;
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
    }

    public OrderDTO(int order_ID, int customer_ID, LocalDate order_Date) {
        this.order_ID = order_ID;
        this.customer_ID = customer_ID;
        this.order_Date = order_Date;
    }

    // Getters and Setters
    public int getOrder_ID() {
        return order_ID;
    }

    public void setOrder_ID(int order_ID) {
        this.order_ID = order_ID;
    }

    public int getCustomer_ID() {
        return customer_ID;
    }

    public void setCustomer_ID(int customer_ID) {
        this.customer_ID = customer_ID;
    }

    public LocalDate getOrder_Date() {
        return order_Date;
    }

    public void setOrder_Date(LocalDate order_Date) {
        this.order_Date = order_Date;
    }

    public List<OrderItemDTO> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItemDTO> orderItems) {
        this.orderItems = orderItems;
    }

    @Override
    public String toString() {
        return "OrderDTO{"
                + "order_ID=" + order_ID
                + ", customer_ID=" + customer_ID
                + ", order_Date=" + order_Date
                + ", orderItems=" + orderItems
                + '}';
    }
}
