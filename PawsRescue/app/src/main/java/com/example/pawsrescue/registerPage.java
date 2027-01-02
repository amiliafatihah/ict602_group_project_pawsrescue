package com.example.pawsrescue;

import android.os.Bundle;
import android.text.method.PasswordTransformationMethod;
import android.text.method.HideReturnsTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Handles new user registration and sends credentials to register.php
public class registerPage extends AppCompatActivity {

    EditText etUsername, etPassword, etConfirmPassword;
    ImageButton btnTogglePassword, btnToggleConfirmPassword;
    Button btnRegister;

    boolean passwordVisible = false;
    boolean confirmPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.registerpage);

        // Bind views from registerpage.xml
        Toolbar toolbar = findViewById(R.id.toolbar);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        btnToggleConfirmPassword = findViewById(R.id.btnToggleConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);

        // Toolbar navigation and menu actions
        toolbar.inflateMenu(R.menu.menu_register);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.menu_login) {
                finish();
                return true;
            }

            if (id == R.id.menu_about) {
                Toast.makeText(this,
                        "About PawsMap will be available soon.",
                        Toast.LENGTH_SHORT).show();
                return true;
            }

            return false;
        });

        // Toggle visibility for password field
        btnTogglePassword.setOnClickListener(v -> {
            if (passwordVisible) {
                etPassword.setTransformationMethod(
                        PasswordTransformationMethod.getInstance());
                btnTogglePassword.setImageResource(R.drawable.ic_eye_off);
                passwordVisible = false;
            } else {
                etPassword.setTransformationMethod(
                        HideReturnsTransformationMethod.getInstance());
                btnTogglePassword.setImageResource(R.drawable.ic_eye);
                passwordVisible = true;
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        // Toggle visibility for confirm password field
        btnToggleConfirmPassword.setOnClickListener(v -> {
            if (confirmPasswordVisible) {
                etConfirmPassword.setTransformationMethod(
                        PasswordTransformationMethod.getInstance());
                btnToggleConfirmPassword.setImageResource(
                        R.drawable.ic_eye_off);
                confirmPasswordVisible = false;
            } else {
                etConfirmPassword.setTransformationMethod(
                        HideReturnsTransformationMethod.getInstance());
                btnToggleConfirmPassword.setImageResource(
                        R.drawable.ic_eye);
                confirmPasswordVisible = true;
            }
            etConfirmPassword.setSelection(
                    etConfirmPassword.getText().length());
        });

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        // Client-side form validation
        if (username.isEmpty()) {
            etUsername.setError("Please enter your username");
            etUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Please enter your password");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("Please confirm your password");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            Toast.makeText(this,
                    "Password and Confirm Password do not match",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Disable button while request is in flight
        btnRegister.setEnabled(false);

        // Register user in MySQL via Retrofit
        RetrofitClient.getApiService()
                .register(new AuthRequest(username, password))
                .enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(Call<AuthResponse> call,
                                           Response<AuthResponse> response) {
                        btnRegister.setEnabled(true);
                        AuthResponse body = response.body();

                        if (response.isSuccessful() && body != null && body.isOk()) {
                            Toast.makeText(registerPage.this,
                                    "Registration successful!",
                                    Toast.LENGTH_LONG).show();
                            finish(); // Return to MainActivity login screen
                        } else {
                            String msg = (body != null && body.getError() != null)
                                    ? body.getError()
                                    : "Registration failed (" + response.code() + ")";
                            Toast.makeText(registerPage.this,
                                    msg,
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<AuthResponse> call, Throwable t) {
                        btnRegister.setEnabled(true);
                        Toast.makeText(registerPage.this,
                                "Cannot reach server: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}