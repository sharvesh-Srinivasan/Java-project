package com.canteen.ui;

import java.io.Serializable;
import java.util.List;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    public String orderId;
    public String userLabel;
    public List<String> items;
    public int total;
    public String paymentMethod;
    public String otp;
    public long timestamp;

    public Order(String orderId, String userLabel, List<String> items, int total, String paymentMethod, String otp, long timestamp) {
        this.orderId = orderId;
        this.userLabel = userLabel;
        this.items = items;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.otp = otp;
        this.timestamp = timestamp;
    }
}
