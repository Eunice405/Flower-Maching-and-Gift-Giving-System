package com.flowergift.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Gift {
    private int id;
    private String name;
    private int recipientId;
    private List<GiftItem> items;
    private String occasion;
    private String message;

    public Gift() {
        this.items = new ArrayList<>();
    }

    public Gift(int id, String name, int recipientId, List<GiftItem> items, String occasion, String message) {
        this.id = id;
        this.name = name;
        this.recipientId = recipientId;
        this.items = items == null ? new ArrayList<>() : items;
        this.occasion = occasion;
        this.message = message;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getRecipientId() { return recipientId; }
    public void setRecipientId(int recipientId) { this.recipientId = recipientId; }
    public List<GiftItem> getItems() { return items; }
    public void setItems(List<GiftItem> items) { this.items = items; }
    public String getOccasion() { return occasion; }
    public void setOccasion(String occasion) { this.occasion = occasion; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public double totalCost(List<Flower> flowers) {
        double sum = 0;
        for (GiftItem gi : items) {
            for (Flower f : flowers) {
                if (f.getId() == gi.getFlowerId()) {
                    sum += f.getPrice() * gi.getQuantity();
                    break;
                }
            }
        }
        return sum;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Gift)) return false;
        Gift gift = (Gift) o;
        return id == gift.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id + " " + name + " " + recipientId;
    }
}

