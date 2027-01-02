INSTALLATION STEPS

STEP 1: PLACE FILES
   - Copy the project folder into your server's root directory.
     ('C:\xampp\htdocs\pet_tracker').

STEP 2: DATABASE SETUP
   - Open phpMyAdmin (usually at http://localhost/phpmyadmin).
   - Click "New" to create a database.
   - Name the database: pet_tracker
   - Click the "Import" tab.
   - Select the file 'pet_tracker.sql' from this project folder and click "Go".
   
   *Note: This will create the table automatically.*

STEP 3: CONFIGURE CONNECTION
   - Open 'config.php' in a text editor (Notepad, VS Code, etc.).
   - Check the $username and $password variables.
   - If using default XAMPP:
     $username = 'root';
     $password = ''; 

USAGE
-----

1. Access the Web Interface:
   Open your browser and go to:
   http://localhost/pet_tracker/index.php
   
   - Use the form to submit a few hazard reports.
   - Verify that they appear in the HTML table below the form.

2. Access the JSON API:
   Open your browser and go to:
   http://localhost/pet_tracker/api.php

   - This will display raw data in JSON format.
   - Note: It only displays pet issues reported.

FILE STRUCTURE EXPLAINED
------------------------
- pet_tracker.sql : Database export containing the schema and data for `users` and `pet_reports`.
- config.php      : Database connection settings and timezone configuration, included by other PHP files.
- index.php       : Web view with an HTML report form and map displaying existing pet reports.
- api.php         : REST-style JSON endpoint (GET/POST) used by the Android app and map views to read/submit reports.
- login.php       : Authenticates user credentials against `users` using password verification.
- register.php    : Registers new users into `users` with password hashing.
- README.txt      : Setup and usage notes for the `pet_tracker` backend.
