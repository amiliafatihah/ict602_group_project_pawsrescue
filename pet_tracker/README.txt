PAWS RESCUE - BACKEND SETUP

1. Import database
   - Start Apache and MySQL in XAMPP.
   - Open http://localhost/phpmyadmin.
   - Import pet_tracker.sql into the pet_tracker database.

2. Copy backend files
   - Copy this folder to C:\xampp\htdocs\pet_tracker\

3. Configure Android app
   - In RetrofitClient.java, replace YOUR_PC_IP with your PC's Wi-Fi IPv4 address (from ipconfig):
     http://<YOUR_PC_IP>/pet_tracker/

4. Check endpoints
   - Web view: http://localhost/pet_tracker/index.php
   - JSON API: http://localhost/pet_tracker/api.php

FILES
- pet_tracker.sql : Database export (users, pet_reports)
- config.php      : DB connection and timezone
- index.php       : Web form and map view
- api.php         : JSON API for reports
- login.php       : User login
- register.php    : User registration
