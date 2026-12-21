
package com.example.deliveryapp;

public class Food {

    private int id;
    private String name;
    private int price;
    private int imageResId;

    public Food(int id, String name, int price, int imageResId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageResId = imageResId;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getImageResId() {
        return imageResId;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Food)) return false;
        Food food = (Food) obj;
        return id == food.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
