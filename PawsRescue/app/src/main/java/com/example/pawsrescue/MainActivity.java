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

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Disable Edge-to-Edge
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        // Set Status Bar Colour
        getWindow().setStatusBarColor(
                Color.parseColor("#347A27")
        );

        // Set Layout
        setContentView(R.layout.activity_main);

        // Username and Password fields
        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);

        // Password Eye Button
        ImageButton btnTogglePassword =
                findViewById(R.id.btnTogglePassword);

        // Show / Hide Password
        btnTogglePassword.setOnClickListener(v -> {

            if (etPassword.getTransformationMethod()
                    instanceof PasswordTransformationMethod) {

                // Show password
                etPassword.setTransformationMethod(
                        HideReturnsTransformationMethod.getInstance()
                );

                btnTogglePassword.setImageResource(R.drawable.ic_eye);
                btnTogglePassword.setContentDescription("Hide password");

            } else {

                // Hide password
                etPassword.setTransformationMethod(
                        PasswordTransformationMethod.getInstance()
                );

                btnTogglePassword.setImageResource(R.drawable.ic_eye_off);
                btnTogglePassword.setContentDescription("Show password");
            }

            // Keep cursor at the end of the text
            etPassword.setSelection(etPassword.getText().length());
        });

        // Buttons
        Button btnClear = findViewById(R.id.btnClear);
        Button btnLogin = findViewById(R.id.btnLogin);

        // CLEAR Button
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

        // LOGIN Button
        btnLogin.setOnClickListener(v -> {

            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString();

            // Validate Username
            if (username.isEmpty()) {

                etUsername.setError("Please enter username");
                etUsername.requestFocus();
                return;
            }

            // Validate Password
            if (password.isEmpty()) {

                etPassword.setError("Please enter password");
                etPassword.requestFocus();
                return;
            }

            // Temporary Login (Database not connected yet)
            Toast.makeText(
                    MainActivity.this,
                    "Login successful!",
                    Toast.LENGTH_SHORT
            ).show();

            // Navigate to Homepage
            Intent intent = new Intent(
                    MainActivity.this,
                    homepage.class
            );

            // Pass username to Homepage
            intent.putExtra("username", username);

            startActivity(intent);
        });

        // REGISTER Link
        TextView txtRegisterPage =
                findViewById(R.id.txtRegisterPage);

        // Add underline
        txtRegisterPage.setPaintFlags(
                txtRegisterPage.getPaintFlags()
                        | Paint.UNDERLINE_TEXT_FLAG
        );

        // Open Register Page
        txtRegisterPage.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    registerPage.class
            );

            startActivity(intent);
        });

        // TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);

        // Display Login Menu
        toolbar.inflateMenu(R.menu.menu_login);

        toolbar.setOnMenuItemClickListener(item -> {

            int id = item.getItemId();

            if (id == R.id.menu_about) {

                // Open About Page
                Intent intent = new Intent(
                        MainActivity.this,
                        about.class
                );

                startActivity(intent);

                return true;

            } else if (id == R.id.menu_exit) {

                // Show Exit Confirmation Dialog
                showExitConfirmation();

                return true;
            }

            return false;
        });
    }

    // EXIT CONFIRMATION METHOD
    private void showExitConfirmation() {

        new AlertDialog.Builder(MainActivity.this)
                .setTitle("Exit Paws Rescue")
                .setMessage(
                        "Are you sure you want to exit the application?"
                )
                .setPositiveButton("Yes", (dialog, which) -> {

                    // Close Application
                    finishAffinity();

                })
                .setNegativeButton("No", (dialog, which) -> {

                    // Close Dialog Only
                    dialog.dismiss();

                })
                .setCancelable(true)
                .show();
    }
}
