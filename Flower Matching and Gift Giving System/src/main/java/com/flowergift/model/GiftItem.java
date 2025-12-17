package com.flowergift.model;

public class GiftItem {
    private int flowerId;
    private int quantity;

    public GiftItem() {}

    public GiftItem(int flowerId, int quantity) {
        this.flowerId = flowerId;
        this.quantity = quantity;
    }

    public int getFlowerId() { return flowerId; }
    public void setFlowerId(int flowerId) { this.flowerId = flowerId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}

