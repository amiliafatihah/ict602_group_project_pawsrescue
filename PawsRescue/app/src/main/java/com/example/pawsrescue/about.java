package com.example.pawsrescue;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.widget.TextView;


import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class about extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect About XML
        setContentView(R.layout.about);

        // Set Status Bar Colour
        getWindow().setStatusBarColor(
                android.graphics.Color.parseColor("#347A27")
        );

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);

        // Display About Menu
        toolbar.inflateMenu(R.menu.menu_about);

        toolbar.setOnMenuItemClickListener(item -> {

            int id = item.getItemId();

            if (id == R.id.menu_home) {

                // Open Homepage
                Intent intent = new Intent(
                        about.this,
                        homepage.class
                );

                startActivity(intent);
                return true;

            } else if (id == R.id.menu_login) {

                // Return to Login Page
                Intent intent = new Intent(
                        about.this,
                        MainActivity.class
                );

                intent.addFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);
                return true;

            } else if (id == R.id.menu_exit) {

                // Exit Application
                finishAffinity();
                return true;
            }

            return false;
        });

        // GitHub Link
        TextView txtGithub = findViewById(R.id.txtGithub);

        txtGithub.setOnClickListener(v -> {

            String githubUrl =
                    "https://github.com/amiliafatihah/ict602_group_project_pawsrescue";

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(githubUrl)
            );

            startActivity(intent);
        });

    }
}
