package com.lk.acsiapp;

public class Order {
    private String id;
    private String name;
    private String imgName;
    private float price;
    private int Quantity;

    public Order() {
    }

    public Order(String name, String imgName, float price, int quantity) {
        this.name = name;
        this.imgName = imgName;
        this.price = price;
        Quantity = quantity;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImgName() {
        return imgName;
    }

    public void setImgName(String imgName) {
        this.imgName = imgName;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public int getQuantity() {
        return Quantity;
    }

    public void setQuantity(int quantity) {
        Quantity = quantity;
    }
}
