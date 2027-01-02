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
   - If using MAMP (Mac):
     $username = 'root';
     $password = 'root';

USAGE
-----

1. Access the Web Interface:
   Open your browser and go to:
   http://localhost/hazard_tracker/index.php
   
   - Use the form to submit a few hazard reports.
   - Verify that they appear in the HTML table below the form.

2. Access the JSON API:
   Open your browser and go to:
   http://localhost/hazard_tracker/api.php

   - This will display raw data in JSON format.
   - Note: It only displays hazards reported in the last 36 hours.

FILE STRUCTURE EXPLAINED
------------------------
- hazards.sql  : The blueprint for the database structure.
- config.php   : Contains the database credentials. Included by other files.
- index.php    : The "View". Contains HTML and Form logic for humans.
- api.php      : The "Endpoint". Contains logic to output machine-readable data.