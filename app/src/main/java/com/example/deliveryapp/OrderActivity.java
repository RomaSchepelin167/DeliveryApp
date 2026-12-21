
package com.example.deliveryapp;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Map;

public class OrderActivity extends Activity {

    private LinearLayout orderContainer;
    private TextView totalText;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        orderContainer = findViewById(R.id.orderContainer);
        totalText = findViewById(R.id.totalText);

        databaseHelper = new DatabaseHelper(this);

        Button backButton = findViewById(R.id.btnBack);
        Button checkoutButton = findViewById(R.id.btnCheckout);

        backButton.setOnClickListener(v -> finish());

        checkoutButton.setOnClickListener(v -> checkout());

        showOrder();
    }

    // Отображение содержимого корзины
    private void showOrder() {

        orderContainer.removeAllViews();

        Map<Food, Integer> items =
                Basket.getInstance().getItems();

        if (items.isEmpty()) {

            TextView emptyText = new TextView(this);
            emptyText.setText(R.string.order_empty);
            emptyText.setTextSize(18);
            emptyText.setTextColor(Color.GRAY);
            emptyText.setGravity(Gravity.CENTER);
            emptyText.setPadding(0, dp(30), 0, dp(30));

            orderContainer.addView(emptyText);

        } else {

            for (Map.Entry<Food, Integer> entry : items.entrySet()) {
                addOrderItem(entry.getKey(), entry.getValue());
            }
        }

        totalText.setText(getString(
                R.string.order_total,
                Basket.getInstance().getTotalPrice()
        ));
    }

    // Добавление позиции в список заказа
    private void addOrderItem(Food food, int quantity) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setPadding(dp(12), dp(12), dp(12), dp(12));
        item.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(12));
        item.setLayoutParams(params);

        TextView name = new TextView(this);
        name.setText(food.getName());
        name.setTextSize(18);
        name.setTextColor(Color.BLACK);
        name.setTypeface(null, android.graphics.Typeface.BOLD);

        item.addView(name);

        TextView price = new TextView(this);
        price.setText(
                food.getPrice() + " руб. × " + quantity +
                        " = " + (food.getPrice() * quantity) + " руб."
        );
        price.setTextSize(15);
        price.setTextColor(Color.DKGRAY);

        item.addView(price);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER_VERTICAL);

        Button minusButton = new Button(this);
        minusButton.setText("−");

        minusButton.setOnClickListener(v -> {
            Basket.getInstance().removeFood(food);
            showOrder();
        });

        Button plusButton = new Button(this);
        plusButton.setText("+");

        plusButton.setOnClickListener(v -> {
            Basket.getInstance().addFood(food);
            showOrder();
        });

        buttons.addView(minusButton);
        buttons.addView(plusButton);

        item.addView(buttons);

        orderContainer.addView(item);
    }

    // Оформление заказа
    private void checkout() {

        Basket basket = Basket.getInstance();

        if (basket.getItems().isEmpty()) {
            Toast.makeText(
                    this,
                    R.string.empty_basket_message,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int total = basket.getTotalPrice();

        try {

            long orderId = databaseHelper.saveOrder(basket);

            if (orderId == -1) {
                Toast.makeText(
                        this,
                        R.string.order_error,
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Toast.makeText(
                    this,
                    getString(R.string.order_success, total),
                    Toast.LENGTH_LONG
            ).show();

            basket.clear();

            finish();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    R.string.order_error,
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Перевод dp в пиксели
    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }
}
