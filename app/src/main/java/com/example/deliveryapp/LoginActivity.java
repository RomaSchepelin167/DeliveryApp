
package com.example.deliveryapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LoginActivity extends Activity {

    private EditText editLogin;
    private EditText editPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editLogin = findViewById(R.id.editLogin);
        editPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> checkLogin());
    }

    private void checkLogin() {

        String login = editLogin.getText().toString().trim();
        String password = editPassword.getText().toString();

        if (login.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    R.string.empty_fields,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 5) {
            Toast.makeText(this,
                    R.string.short_password,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this,
                R.string.login_success,
                Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(
                LoginActivity.this,
                MenuActivity.class
        );

        intent.putExtra("user_login", login);
        startActivity(intent);
    }
}
