package com.example.pawsrescue;

import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class maps extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Set Maps Layout
        setContentView(R.layout.maps);

        // Set Status Bar Colour
        getWindow().setStatusBarColor(
                Color.parseColor("#347A27")
        );

        // TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);

        // Display Maps Menu
        toolbar.inflateMenu(R.menu.menu_maps);

        toolbar.setOnMenuItemClickListener(item -> {

            int id = item.getItemId();

            // HOME MENU
            if (id == R.id.menu_home) {

                // Back to Homepage
                Intent intent = new Intent(
                        maps.this,
                        homepage.class
                );

                intent.addFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);

                return true;
            }

            // REPORT FORM MENU
            else if (id == R.id.menu_report) {

                // Open Report Form
                Intent intent = new Intent(
                        maps.this,
                        reportform.class
                );

                startActivity(intent);

                return true;
            }

            return false;
        });

    }
}
