
package com.example.deliveryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "delivery.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Создание таблиц
    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE foods (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "price INTEGER NOT NULL, " +
                "image TEXT NOT NULL)");

        db.execSQL("CREATE TABLE orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "total_price INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE order_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id INTEGER NOT NULL, " +
                "food_id INTEGER NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "FOREIGN KEY(order_id) REFERENCES orders(id), " +
                "FOREIGN KEY(food_id) REFERENCES foods(id))");

        // Добавляем начальные блюда
        addFood(db, "Пицца Пепперони", 550, "pizza");
        addFood(db, "Бургер", 350, "burger");
        addFood(db, "Суши", 600, "sushi");
        addFood(db, "Картофель фри", 200, "fries");
        addFood(db, "Кола", 150, "cola");
    }

    // Добавление блюда в базу
    private void addFood(SQLiteDatabase db, String name,
                         int price, String image) {

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("price", price);
        values.put("image", image);

        db.insert("foods", null, values);
    }

    // Получение списка блюд
    public ArrayList<Food> getAllFoods(Context context) {

        ArrayList<Food> foods = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM foods", null);

        try {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow("name"));

                int price = cursor.getInt(
                        cursor.getColumnIndexOrThrow("price"));

                String image = cursor.getString(
                        cursor.getColumnIndexOrThrow("image"));

                int imageResId = context.getResources()
                        .getIdentifier(image, "drawable",
                                context.getPackageName());

                foods.add(new Food(id, name, price, imageResId));
            }
        } finally {
            cursor.close();
        }

        return foods;
    }

    // Сохранение оформленного заказа
    public long saveOrder(Basket basket) {

        SQLiteDatabase db = getWritableDatabase();
        long orderId = -1;

        db.beginTransaction();

        try {
            ContentValues orderValues = new ContentValues();
            orderValues.put("total_price", basket.getTotalPrice());

            orderId = db.insert("orders", null, orderValues);

            if (orderId == -1) {
                throw new RuntimeException("Не удалось сохранить заказ");
            }

            Map<Food, Integer> items = basket.getItems();

            for (Map.Entry<Food, Integer> entry : items.entrySet()) {

                ContentValues itemValues = new ContentValues();

                itemValues.put("order_id", orderId);
                itemValues.put("food_id", entry.getKey().getId());
                itemValues.put("quantity", entry.getValue());

                db.insertOrThrow("order_items", null, itemValues);
            }

            db.setTransactionSuccessful();

        } finally {
            db.endTransaction();
        }

        return orderId;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS order_items");
        db.execSQL("DROP TABLE IF EXISTS orders");
        db.execSQL("DROP TABLE IF EXISTS foods");

        onCreate(db);
    }
}
