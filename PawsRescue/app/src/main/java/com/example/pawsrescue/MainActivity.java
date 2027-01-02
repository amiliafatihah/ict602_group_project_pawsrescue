package com.example.pawsrescue;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.method.PasswordTransformationMethod;
import android.text.method.HideReturnsTransformationMethod;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.WindowCompat;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Login screen that validates credentials against MySQL via login.php
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configure status bar and layout
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        getWindow().setStatusBarColor(Color.parseColor("#347A27"));
        setContentView(R.layout.activity_main);

        // Bind login inputs and password toggle
        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        ImageButton btnTogglePassword = findViewById(R.id.btnTogglePassword);

        // Show or hide password text
        btnTogglePassword.setOnClickListener(v -> {
            if (etPassword.getTransformationMethod()
                    instanceof PasswordTransformationMethod) {
                etPassword.setTransformationMethod(
                        HideReturnsTransformationMethod.getInstance()
                );
                btnTogglePassword.setImageResource(R.drawable.ic_eye);
                btnTogglePassword.setContentDescription("Hide password");
            } else {
                etPassword.setTransformationMethod(
                        PasswordTransformationMethod.getInstance()
                );
                btnTogglePassword.setImageResource(R.drawable.ic_eye_off);
                btnTogglePassword.setContentDescription("Show password");
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        // Clear both input fields
        Button btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(v -> {
            etUsername.setText("");
            etPassword.setText("");
            etUsername.requestFocus();
            Toast.makeText(
                    MainActivity.this,
                    "Fields cleared",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Validate inputs and call login.php
        Button btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (username.isEmpty()) {
                etUsername.setError("Please enter username");
                etUsername.requestFocus();
                return;
            }

            if (password.isEmpty()) {
                etPassword.setError("Please enter password");
                etPassword.requestFocus();
                return;
            }

            btnLogin.setEnabled(false);

            RetrofitClient.getApiService()
                    .login(new AuthRequest(username, password))
                    .enqueue(new Callback<AuthResponse>() {
                        @Override
                        public void onResponse(Call<AuthResponse> call,
                                               Response<AuthResponse> response) {
                            btnLogin.setEnabled(true);
                            AuthResponse body = response.body();

                            if (response.isSuccessful() && body != null && body.isOk()) {
                                // Save logged-in user session for other screens
                                getSharedPreferences("paws_prefs", MODE_PRIVATE)
                                        .edit()
                                        .putString("username", body.getUsername())
                                        .putInt("user_id", body.getUserId())
                                        .apply();

                                Toast.makeText(
                                        MainActivity.this,
                                        "Login successful!",
                                        Toast.LENGTH_SHORT
                                ).show();

                                // Open homepage with verified username
                                Intent intent = new Intent(
                                        MainActivity.this,
                                        homepage.class
                                );
                                intent.putExtra("username", body.getUsername());
                                startActivity(intent);
                            } else {
                                String msg = (body != null && body.getError() != null)
                                        ? body.getError()
                                        : "Invalid username or password (" + response.code() + ")";
                                Toast.makeText(
                                        MainActivity.this,
                                        msg,
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<AuthResponse> call, Throwable t) {
                            btnLogin.setEnabled(true);
                            Toast.makeText(
                                    MainActivity.this,
                                    "Cannot reach server: " + t.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });
        });

        // Open registration page
        TextView txtRegisterPage = findViewById(R.id.txtRegisterPage);
        txtRegisterPage.setPaintFlags(
                txtRegisterPage.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG
        );
        txtRegisterPage.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, registerPage.class);
            startActivity(intent);
        });

        // Toolbar menu for About and Exit
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_login);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_about) {
                Intent intent = new Intent(MainActivity.this, about.class);
                startActivity(intent);
                return true;
            } else if (id == R.id.menu_exit) {
                showExitConfirmation();
                return true;
            }
            return false;
        });
    }

    // Confirm before closing the app
    private void showExitConfirmation() {
        new AlertDialog.Builder(MainActivity.this)
                .setTitle("Exit Paws Rescue")
                .setMessage("Are you sure you want to exit the application?")
                .setPositiveButton("Yes", (dialog, which) -> finishAffinity())
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .setCancelable(true)
                .show();
    }
}