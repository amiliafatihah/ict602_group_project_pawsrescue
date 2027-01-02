-- phpMyAdmin SQL Dump
-- version 5.1.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jan 02, 2027 at 06:59 AM
-- Server version: 10.4.24-MariaDB
-- PHP Version: 8.1.5

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

--
-- Database: `pet_tracker`
--
CREATE DATABASE IF NOT EXISTS `pet_tracker` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `pet_tracker`;

-- --------------------------------------------------------

--
-- Table structure for table `pet_reports`
--

CREATE TABLE `pet_reports` (
  `id` int(11) NOT NULL,
  `username` varchar(100) NOT NULL,
  `category` enum('Needs Help','Feeding Spot','Up for Adoption') NOT NULL,
  `description` text NOT NULL,
  `latitude` decimal(10,8) NOT NULL,
  `longitude` decimal(11,8) NOT NULL,
  `user_agent` varchar(255) NOT NULL,
  `report_date` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `pet_reports`
--

INSERT INTO `pet_reports` (`id`, `username`, `category`, `description`, `latitude`, `longitude`, `user_agent`, `report_date`) VALUES
(1, 'ain', 'Up for Adoption', 'dog, white, contact 0123456789', '6.38120200', '100.31324000', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', '2026-12-21 13:08:09'),
(2, 'muthu', 'Needs Help', 'cat , black , broken leg', '6.36115000', '100.29231700', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', '2026-12-21 13:13:31'),
(3, 'amilia', 'Feeding Spot', 'white cat with black and brown dot, thin, hungry', '6.39391500', '100.28489900', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', '2027-01-01 08:08:15'),
(4, 'ain', 'Needs Help', 'Conditions: Injured, Sick, Very young animal that needs a rescuer, Vet urgently', '6.38203084', '100.28297681', 'PawsRescue-Android/16 (LLY-NX1)', '2027-01-02 13:17:22'),
(5, 'ain', 'Up for Adoption', 'old brown cat, female | Contact: Ainin (0194563182)', '6.40812894', '100.17066233', 'PawsRescue-Android/16 (LLY-NX1)', '2027-01-02 13:21:13'),
(6, 'zati', 'Feeding Spot', 'Food: Food for cat, Food for dog', '6.39731875', '100.26145879', 'PawsRescue-Android/16 (LLY-NX1)', '2027-01-02 13:26:42');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password_hash`, `created_at`) VALUES
(1, 'ain', '$2y$10$kre9.XhOVZLf.wVlb6Yode.VJdhdxDE/S.Hzy7HH4.QHmS5m824dO', '2027-01-02 11:49:58'),
(2, 'zati', '$2y$10$GGZx3hVK.C7CGHK2lXsI..knzNEPu/57EY6Qb12qy/v/PijSmDtte', '2027-01-02 11:52:04');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `pet_reports`
--
ALTER TABLE `pet_reports`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `pet_reports`
--
ALTER TABLE `pet_reports`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;
COMMIT;
