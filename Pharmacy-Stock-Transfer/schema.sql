-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 13, 2026 at 08:25 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `pharmacy_stock_transfer`
--

-- --------------------------------------------------------

--
-- Table structure for table `pharmacy_stock`
--

CREATE TABLE `pharmacy_stock` (
  `stock_id` int(11) NOT NULL,
  `pharmacy_id` int(11) NOT NULL,
  `medicine_id` int(11) NOT NULL,
  `batch_number` varchar(50) DEFAULT NULL,
  `total_quantity` int(11) NOT NULL,
  `reserved_quantity` int(11) DEFAULT 0,
  `expiry_date` date DEFAULT NULL,
  `available_for_sharing` tinyint(1) DEFAULT 1,
  `active` tinyint(1) NOT NULL DEFAULT 1
) ;

--
-- Dumping data for table `pharmacy_stock`
--

INSERT INTO `pharmacy_stock` (`stock_id`, `pharmacy_id`, `medicine_id`, `batch_number`, `total_quantity`, `reserved_quantity`, `expiry_date`, `available_for_sharing`, `active`) VALUES
(2, 1, 101, '	BATCH001', 28, 5, '2027-12-31', 1, 1),
(3, 2, 101, '	BATCH001', 3, 0, '2027-12-31', 1, 1),
(4, 1, 101, 'BATCH002', 11, 0, '2027-06-30', 1, 1),
(5, 2, 101, 'BATCH002', 9, 0, '2027-06-30', 1, 1),
(6, 1, 1, 'MED-BATCH-2026-001', 120, 0, '2027-12-31', 0, 0),
(9, 1, 1, 'TEST001', 25, 0, '2027-12-31', 0, 0);

-- --------------------------------------------------------

--
-- Table structure for table `stock_transaction`
--

CREATE TABLE `stock_transaction` (
  `transaction_id` int(11) NOT NULL,
  `pharmacy_id` int(11) NOT NULL,
  `medicine_id` int(11) NOT NULL,
  `transfer_id` int(11) DEFAULT NULL,
  `stock_id` int(11) NOT NULL,
  `transaction_type` varchar(10) NOT NULL,
  `quantity` int(11) NOT NULL,
  `transaction_date` datetime DEFAULT current_timestamp()
) ;

--
-- Dumping data for table `stock_transaction`
--

INSERT INTO `stock_transaction` (`transaction_id`, `pharmacy_id`, `medicine_id`, `transfer_id`, `stock_id`, `transaction_type`, `quantity`, `transaction_date`) VALUES
(1, 1, 101, NULL, 2, 'OUT', 2, '2026-12-10 22:13:07'),
(2, 1, 101, NULL, 2, 'IN', 2, '2026-12-10 22:14:40'),
(3, 1, 101, NULL, 2, 'OUT', 2, '2026-12-10 22:17:00'),
(4, 1, 101, 6, 2, 'OUT', 2, '2026-12-10 22:19:36'),
(5, 1, 101, NULL, 2, 'OUT', 3, '2026-12-10 22:59:00'),
(6, 1, 101, 7, 2, 'OUT', 3, '2026-12-10 23:00:24'),
(7, 2, 101, 7, 3, 'IN', 3, '2026-12-10 23:00:24'),
(8, 1, 101, NULL, 2, 'OUT', 2, '2026-12-10 23:03:30'),
(9, 1, 101, NULL, 2, 'IN', 2, '2026-12-10 23:04:08'),
(10, 1, 101, NULL, 4, 'IN', 20, '2026-12-10 23:13:22'),
(11, 1, 101, NULL, 4, 'OUT', 5, '2026-12-10 23:15:51'),
(12, 1, 101, 8, 4, 'OUT', 5, '2026-12-10 23:17:27'),
(13, 2, 101, 8, 5, 'IN', 5, '2026-12-10 23:17:27'),
(14, 1, 1, NULL, 6, 'IN', 100, '2026-12-12 19:08:13'),
(15, 1, 101, NULL, 4, 'OUT', 2, '2026-12-12 19:52:56'),
(16, 1, 101, NULL, 4, 'OUT', 2, '2026-12-12 20:19:32'),
(17, 1, 101, NULL, 4, 'IN', 2, '2026-12-12 20:34:51'),
(20, 1, 101, 11, 4, 'OUT', 2, '2026-12-12 21:49:04'),
(21, 2, 101, 11, 5, 'IN', 2, '2026-12-12 21:49:04'),
(22, 1, 1, NULL, 9, 'IN', 20, '2026-12-13 11:32:00'),
(23, 1, 101, NULL, 4, 'OUT', 2, '2026-12-13 11:51:47'),
(24, 1, 101, 12, 4, 'OUT', 2, '2026-12-13 11:53:12'),
(25, 2, 101, 12, 5, 'IN', 2, '2026-12-13 11:53:12');

-- --------------------------------------------------------

--
-- Table structure for table `stock_transfer`
--

CREATE TABLE `stock_transfer` (
  `transfer_id` int(11) NOT NULL,
  `request_id` int(11) NOT NULL,
  `batch_number` varchar(50) NOT NULL,
  `transfer_quantity` int(11) NOT NULL,
  `dispatch_date` datetime DEFAULT NULL,
  `received_date` datetime DEFAULT NULL,
  `status` varchar(20) DEFAULT 'APPROVED'
) ;

--
-- Dumping data for table `stock_transfer`
--

INSERT INTO `stock_transfer` (`transfer_id`, `request_id`, `batch_number`, `transfer_quantity`, `dispatch_date`, `received_date`, `status`) VALUES
(1, 3, '	BATCH001', 10, '2026-12-09 20:28:37', '2026-12-09 20:28:37', 'COMPLETED'),
(4, 4, '	BATCH001', 5, '2026-12-09 22:34:13', '2026-12-09 22:34:13', 'COMPLETED'),
(5, 5, '	BATCH001', 2, '2026-12-09 22:50:05', '2026-12-09 22:50:05', 'COMPLETED'),
(6, 8, '	BATCH001', 2, '2026-12-10 22:19:36', '2026-12-10 22:19:36', 'COMPLETED'),
(7, 9, '	BATCH001', 3, '2026-12-10 23:00:24', '2026-12-10 23:00:24', 'COMPLETED'),
(8, 12, 'BATCH002', 5, '2026-12-10 23:17:27', '2026-12-10 23:17:27', 'COMPLETED'),
(11, 15, 'BATCH002', 2, '2026-12-12 21:49:03', '2026-12-12 21:49:03', 'COMPLETED'),
(12, 17, 'BATCH002', 2, '2026-12-13 11:53:12', '2026-12-13 11:53:12', 'COMPLETED');

-- --------------------------------------------------------

--
-- Table structure for table `transfer_request`
--

CREATE TABLE `transfer_request` (
  `request_id` int(11) NOT NULL,
  `requesting_pharmacy_id` int(11) NOT NULL,
  `supplying_pharmacy_id` int(11) NOT NULL,
  `medicine_id` int(11) NOT NULL,
  `requested_quantity` int(11) NOT NULL,
  `request_date` datetime DEFAULT current_timestamp(),
  `status` varchar(20) DEFAULT 'PENDING',
  `rejection_reason` varchar(255) DEFAULT NULL,
  `reserved_stock_id` int(11) DEFAULT NULL
) ;

--
-- Dumping data for table `transfer_request`
--

INSERT INTO `transfer_request` (`request_id`, `requesting_pharmacy_id`, `supplying_pharmacy_id`, `medicine_id`, `requested_quantity`, `request_date`, `status`, `rejection_reason`, `reserved_stock_id`) VALUES
(2, 1, 2, 101, 20, '2026-12-08 19:35:19', 'REJECTED', 'Insufficient stock', NULL),
(3, 2, 1, 101, 10, '2026-12-09 19:55:18', 'APPROVED', NULL, NULL),
(4, 2, 1, 101, 5, '2026-12-09 20:42:34', 'APPROVED', NULL, NULL),
(5, 2, 1, 101, 2, '2026-12-09 22:40:01', 'APPROVED', NULL, NULL),
(6, 2, 1, 101, 3, '2026-12-10 20:51:44', 'CANCELLED', NULL, NULL),
(7, 2, 1, 101, 2, '2026-12-10 22:01:08', 'CANCELLED', NULL, NULL),
(8, 2, 1, 101, 2, '2026-12-10 22:16:13', 'APPROVED', NULL, NULL),
(9, 2, 1, 101, 3, '2026-12-10 22:58:10', 'COMPLETED', NULL, 2),
(10, 2, 1, 101, 2, '2026-12-10 23:03:00', 'CANCELLED', NULL, 2),
(11, 2, 1, 101, 100, '2026-12-10 23:06:55', 'REJECTED', 'Insufficient available stock at supplying pharmacy.', NULL),
(12, 2, 1, 101, 5, '2026-12-10 23:15:14', 'COMPLETED', NULL, 4),
(13, 2, 1, 101, 2, '2026-12-10 23:20:05', 'REJECTED', 'Supplier cannot fulfil this request', NULL),
(15, 2, 1, 101, 2, '2026-12-12 19:52:06', 'COMPLETED', NULL, 4),
(16, 2, 1, 101, 2, '2026-12-12 20:19:24', 'CANCELLED', NULL, 4),
(17, 2, 1, 101, 2, '2026-12-13 11:49:40', 'COMPLETED', NULL, 4);

-- --------------------------------------------------------

--
-- Table structure for table `transfer_status_history`
--

CREATE TABLE `transfer_status_history` (
  `history_id` int(11) NOT NULL,
  `transfer_id` int(11) NOT NULL,
  `previous_status` varchar(20) DEFAULT NULL,
  `new_status` varchar(20) NOT NULL,
  `changed_at` datetime DEFAULT current_timestamp(),
  `changed_by` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transfer_status_history`
--

INSERT INTO `transfer_status_history` (`history_id`, `transfer_id`, `previous_status`, `new_status`, `changed_at`, `changed_by`) VALUES
(1, 4, 'APPROVED', 'COMPLETED', '2026-12-09 22:34:13', 1),
(4, 5, 'APPROVED', 'COMPLETED', '2026-12-09 22:50:05', 1),
(5, 6, 'APPROVED', 'COMPLETED', '2026-12-10 22:19:36', 1),
(6, 7, 'APPROVED', 'COMPLETED', '2026-12-10 23:00:24', 1),
(7, 8, 'APPROVED', 'COMPLETED', '2026-12-10 23:17:27', 1),
(8, 11, 'APPROVED', 'COMPLETED', '2026-12-12 21:49:04', 1),
(9, 12, 'APPROVED', 'COMPLETED', '2026-12-13 11:53:12', 1);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `pharmacy_stock`
--
ALTER TABLE `pharmacy_stock`
  ADD PRIMARY KEY (`stock_id`),
  ADD UNIQUE KEY `pharmacy_id` (`pharmacy_id`,`medicine_id`,`batch_number`);

--
-- Indexes for table `stock_transaction`
--
ALTER TABLE `stock_transaction`
  ADD PRIMARY KEY (`transaction_id`),
  ADD KEY `fk_transaction_transfer` (`transfer_id`),
  ADD KEY `fk_transaction_stock` (`stock_id`);

--
-- Indexes for table `stock_transfer`
--
ALTER TABLE `stock_transfer`
  ADD PRIMARY KEY (`transfer_id`),
  ADD KEY `fk_transfer_request` (`request_id`);

--
-- Indexes for table `transfer_request`
--
ALTER TABLE `transfer_request`
  ADD PRIMARY KEY (`request_id`);

--
-- Indexes for table `transfer_status_history`
--
ALTER TABLE `transfer_status_history`
  ADD PRIMARY KEY (`history_id`),
  ADD KEY `fk_history_transfer` (`transfer_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `pharmacy_stock`
--
ALTER TABLE `pharmacy_stock`
  MODIFY `stock_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `stock_transaction`
--
ALTER TABLE `stock_transaction`
  MODIFY `transaction_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `stock_transfer`
--
ALTER TABLE `stock_transfer`
  MODIFY `transfer_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `transfer_request`
--
ALTER TABLE `transfer_request`
  MODIFY `request_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `transfer_status_history`
--
ALTER TABLE `transfer_status_history`
  MODIFY `history_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `stock_transaction`
--
ALTER TABLE `stock_transaction`
  ADD CONSTRAINT `fk_transaction_stock` FOREIGN KEY (`stock_id`) REFERENCES `pharmacy_stock` (`stock_id`),
  ADD CONSTRAINT `fk_transaction_transfer` FOREIGN KEY (`transfer_id`) REFERENCES `stock_transfer` (`transfer_id`);

--
-- Constraints for table `stock_transfer`
--
ALTER TABLE `stock_transfer`
  ADD CONSTRAINT `fk_transfer_request` FOREIGN KEY (`request_id`) REFERENCES `transfer_request` (`request_id`);

--
-- Constraints for table `transfer_status_history`
--
ALTER TABLE `transfer_status_history`
  ADD CONSTRAINT `fk_history_transfer` FOREIGN KEY (`transfer_id`) REFERENCES `stock_transfer` (`transfer_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
