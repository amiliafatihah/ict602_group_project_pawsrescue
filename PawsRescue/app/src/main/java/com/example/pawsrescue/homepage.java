
package com.example.pawsrescue;

import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

public class homepage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Set Homepage Layout
        setContentView(R.layout.homepage);

        // Set Status Bar Colour
        getWindow().setStatusBarColor(
                Color.parseColor("#347A27")
        );

        // =================================
        // TOOLBAR
        // =================================

        Toolbar toolbar = findViewById(R.id.toolbar);

        // Display Homepage Menu
        toolbar.inflateMenu(R.menu.menu_homepage);

        toolbar.setOnMenuItemClickListener(item -> {

            int id = item.getItemId();

            // ABOUT MENU
            if (id == R.id.menu_about) {

                openAboutPage();

                return true;
            }

            // EXIT MENU
            else if (id == R.id.menu_exit) {

                showExitConfirmation();

                return true;
            }

            return false;
        });


        // =================================
        // HOMEPAGE BUTTONS
        // =================================

        Button btnMaps = findViewById(R.id.btnMaps);
        Button btnReport = findViewById(R.id.btnReport);
        Button btnAbt = findViewById(R.id.btnAbt);


        // MAPS BUTTON
        btnMaps.setOnClickListener(v -> {

            Intent intent = new Intent(
                    homepage.this,
                    maps.class
            );

            startActivity(intent);

        });


        // REPORT FORM BUTTON
        btnReport.setOnClickListener(v -> {

            Intent intent = new Intent(
                    homepage.this,
                    reportform.class
            );

            startActivity(intent);

        });


        // ABOUT BUTTON
        btnAbt.setOnClickListener(v -> {

            openAboutPage();

        });

    }


    // =================================
    // OPEN ABOUT PAGE
    // =================================

    private void openAboutPage() {

        Intent intent = new Intent(
                homepage.this,
                about.class
        );

        startActivity(intent);
    }


    // =================================
    // EXIT CONFIRMATION
    // =================================

    private void showExitConfirmation() {

        new AlertDialog.Builder(homepage.this)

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
