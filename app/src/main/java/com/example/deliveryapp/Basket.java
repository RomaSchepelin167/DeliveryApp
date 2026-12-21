
package com.example.deliveryapp;

import java.util.LinkedHashMap;
import java.util.Map;

public class Basket {

    private static Basket instance;

    private final Map<Food, Integer> items = new LinkedHashMap<>();

    // Закрытый конструктор
    private Basket() {
    }

    // Получение общего объекта корзины
    public static Basket getInstance() {
        if (instance == null) {
            instance = new Basket();
        }
        return instance;
    }

    // Добавление блюда
    public void addFood(Food food) {
        int count = 0;

        if (items.containsKey(food)) {
            count = items.get(food);
        }

        items.put(food, count + 1);
    }

    // Удаление одного блюда
    public void removeFood(Food food) {
        if (items.containsKey(food)) {
            int count = items.get(food);

            if (count > 1) {
                items.put(food, count - 1);
            } else {
                items.remove(food);
            }
        }
    }

    // Получение всех товаров корзины
    public Map<Food, Integer> getItems() {
        return new LinkedHashMap<>(items);
    }

    // Подсчёт общей стоимости
    public int getTotalPrice() {
        int total = 0;

        for (Map.Entry<Food, Integer> entry : items.entrySet()) {
            Food food = entry.getKey();
            int count = entry.getValue();

            total += food.getPrice() * count;
        }

        return total;
    }

    // Очистка корзины
    public void clear() {
        items.clear();
    }
}
