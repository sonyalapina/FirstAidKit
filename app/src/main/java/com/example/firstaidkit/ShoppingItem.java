package com.example.firstaidkit;

public class ShoppingItem {
    private String name;
    private String quantity;
    private boolean bought;

    public ShoppingItem(String name, String quantity, boolean bought) {
        this.name = name;
        this.quantity = quantity;
        this.bought = bought;
    }

    public String getName() {
        return name;
    }

    public String getQuantity() {
        return quantity;
    }

    public boolean isBought() {
        return bought;
    }

    public void setBought(boolean bought) {
        this.bought = bought;
    }
}