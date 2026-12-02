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

        // Connect XML elements
        Toolbar toolbar = findViewById(R.id.toolbar);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        btnToggleConfirmPassword = findViewById(R.id.btnToggleConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);

        // Toolbar menu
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

        // Show and hide password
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

        // Show and hide confirm password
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

        // Register button
        btnRegister.setOnClickListener(v -> registerUser());

    }

    // Registration validation function
    private void registerUser() {

        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        // Validate username
        if (username.isEmpty()) {

            etUsername.setError("Please enter your username");
            etUsername.requestFocus();
            return;
        }

        // Validate password
        if (password.isEmpty()) {

            etPassword.setError("Please enter your password");
            etPassword.requestFocus();
            return;
        }

        // Password minimum length
        if (password.length() < 6) {

            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        // Validate confirm password
        if (confirmPassword.isEmpty()) {

            etConfirmPassword.setError("Please confirm your password");
            etConfirmPassword.requestFocus();
            return;
        }

        // Check whether passwords match
        if (!password.equals(confirmPassword)) {

            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();

            Toast.makeText(this,
                    "Password and Confirm Password do not match",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        // Registration successful (temporary)
        Toast.makeText(this,
                "Registration successful!",
                Toast.LENGTH_LONG).show();

    }
}
