
package com.example.deliveryapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MenuActivity extends Activity {

    private LinearLayout foodContainer;
    private DatabaseHelper databaseHelper;
    private TextView basketInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        foodContainer = findViewById(R.id.foodContainer);
        basketInfo = findViewById(R.id.basketInfo);

        databaseHelper = new DatabaseHelper(this);

        Button orderButton = findViewById(R.id.btnGoToOrder);

        orderButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MenuActivity.this,
                    OrderActivity.class
            );
            startActivity(intent);
        });

        loadFoods();
    }

    private void loadFoods() {
        foodContainer.removeAllViews();

        ArrayList<Food> foods = databaseHelper.getAllFoods(this);

        for (Food food : foods) {
            addFoodCard(food);
        }

        updateBasketInfo();
    }

    private void addFoodCard(Food food) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(115)
                );

        cardParams.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(cardParams);

        ImageView image = new ImageView(this);
        image.setLayoutParams(new LinearLayout.LayoutParams(
                dp(85), dp(85)
        ));
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);

        if (food.getImageResId() != 0) {
            image.setImageResource(food.getImageResId());
        } else {
            image.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        card.addView(image);

        LinearLayout information = new LinearLayout(this);
        information.setOrientation(LinearLayout.VERTICAL);
        information.setPadding(dp(12), 0, 0, 0);

        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        information.setLayoutParams(infoParams);

        TextView name = new TextView(this);
        name.setText(food.getName());
        name.setTextSize(17);
        name.setTextColor(Color.BLACK);
        name.setTypeface(null, android.graphics.Typeface.BOLD);

        information.addView(name);

        TextView price = new TextView(this);
        price.setText(food.getPrice() + " руб.");
        price.setTextSize(15);
        price.setTextColor(Color.DKGRAY);

        information.addView(price);

        Button addButton = new Button(this);
        addButton.setText("Добавить");
        addButton.setTextSize(12);

        addButton.setOnClickListener(v -> {
            Basket.getInstance().addFood(food);
            updateBasketInfo();

            Toast.makeText(
                    this,
                    food.getName() + " добавлено в заказ",
                    Toast.LENGTH_SHORT
            ).show();
        });

        information.addView(addButton);
        card.addView(information);

        foodContainer.addView(card);
    }

    private void updateBasketInfo() {
        int count = 0;

        for (Integer quantity : Basket.getInstance()
                .getItems().values()) {
            count += quantity;
        }

        basketInfo.setText("В корзине: " + count + " шт.");
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (basketInfo != null) {
            updateBasketInfo();
        }
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }
}
