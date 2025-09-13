-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: May 05, 2025 at 06:41 AM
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
-- Database: `shopea`
--
CREATE DATABASE IF NOT EXISTS `shopea` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `shopea`;

-- --------------------------------------------------------

--
-- Table structure for table `bank`
--

DROP TABLE IF EXISTS `bank`;
CREATE TABLE `bank` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `account_number` varchar(16) NOT NULL,
  `pin_code` char(6) NOT NULL,
  `is_closed` tinyint(1) NOT NULL,
  `is_blocked` tinyint(1) NOT NULL,
  `balance` double(11,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `bank`
--

INSERT INTO `bank` (`id`, `name`, `account_number`, `pin_code`, `is_closed`, `is_blocked`, `balance`) VALUES
(1, 'Maybank', '0123456789012345', '123456', 0, 0, 105.20),
(2, 'Maybank', '1111222233334444', '123456', 0, 0, 99999.00),
(3, 'CIMB Bank', '5555666677778888', '123456', 1, 0, 10.00),
(4, 'CIMB Bank', '999000011112222', '123456', 0, 1, 99999.00),
(5, 'CIMB Bank', '3333444455556666', '123456', 0, 0, 0.00);

-- --------------------------------------------------------

--
-- Table structure for table `card`
--

DROP TABLE IF EXISTS `card`;
CREATE TABLE `card` (
  `card_number` varchar(19) NOT NULL,
  `cvv` varchar(4) NOT NULL,
  `expiry_date` char(5) NOT NULL,
  `is_blocked` tinyint(1) NOT NULL,
  `balance` double(11,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `card`
--

INSERT INTO `card` (`card_number`, `cvv`, `expiry_date`, `is_blocked`, `balance`) VALUES
('4000000000000119', '123', '12/30', 1, 9999.00),
('4000000000009995', '123', '12/30', 0, 0.00),
('4242424242424242', '123', '12/30', 0, 9891.70);

-- --------------------------------------------------------

--
-- Table structure for table `cart`
--

DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart` (
  `customer_id` int(11) NOT NULL,
  `variant_id` int(11) NOT NULL,
  `quantity` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `category`
--

DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` int(11) NOT NULL,
  `name` varchar(60) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `category`
--

INSERT INTO `category` (`id`, `name`) VALUES
(1, 'Others'),
(2, 'Phones & Accessories'),
(3, 'Computers & Laptops'),
(4, 'Cameras'),
(5, 'Smart Home Devices'),
(6, 'Clothing'),
(7, 'Shoes'),
(8, 'Watches'),
(9, 'Jewelry'),
(10, 'Hats'),
(11, 'Bags'),
(12, 'Skincare'),
(13, 'Makeup'),
(14, 'Personal Care'),
(15, 'Supplements'),
(16, 'Furniture'),
(17, 'Kitchenware'),
(18, 'Decor'),
(19, 'Lighting'),
(20, 'Bedding'),
(21, 'Snacks'),
(22, 'Beverages'),
(23, 'Frozen Food'),
(24, 'Books'),
(25, 'Office Supplies'),
(26, 'School Supplies'),
(27, 'Board Games'),
(28, 'Toys'),
(29, 'Fitness Equipment'),
(30, 'Car Accessories'),
(31, 'Motorbike Gear'),
(32, 'For Pets');

-- --------------------------------------------------------

--
-- Table structure for table `custom_wallet`
--

DROP TABLE IF EXISTS `custom_wallet`;
CREATE TABLE `custom_wallet` (
  `id` int(11) NOT NULL,
  `balance` double(11,2) NOT NULL,
  `user_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `custom_wallet`
--

INSERT INTO `custom_wallet` (`id`, `balance`, `user_id`) VALUES
(1, 0.00, 2),
(2, 50.10, 3),
(3, 0.00, 4),
(4, 0.00, 5);

-- --------------------------------------------------------

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` int(11) NOT NULL,
  `shipping_fee` double(11,2) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `payment_id` int(11) DEFAULT NULL,
  `customer_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `orders`
--

INSERT INTO `orders` (`id`, `shipping_fee`, `created_at`, `payment_id`, `customer_id`) VALUES
(1, 5.00, '2025-05-05 01:56:40', 2, 2),
(2, 5.00, '2025-05-05 11:48:48', 6, 2);

-- --------------------------------------------------------

--
-- Table structure for table `order_item`
--

DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item` (
  `order_id` int(11) NOT NULL,
  `variant_id` int(11) NOT NULL,
  `product_id` int(11) DEFAULT NULL,
  `store_id` int(11) DEFAULT NULL,
  `variant_name` varchar(30) NOT NULL,
  `product_name` varchar(60) NOT NULL,
  `price` double(11,2) NOT NULL,
  `quantity` int(11) NOT NULL,
  `shipping_id` int(11) NOT NULL,
  `is_payout_done` tinyint(1) NOT NULL DEFAULT 0,
  `is_refunded` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `order_item`
--

INSERT INTO `order_item` (`order_id`, `variant_id`, `product_id`, `store_id`, `variant_name`, `product_name`, `price`, `quantity`, `shipping_id`, `is_payout_done`, `is_refunded`) VALUES
(1, 3, 1, 1, 'Black L', 'AIRism Cotton T-shirt', 50.10, 1, 1, 1, 0),
(2, 3, 1, 1, 'Black L', 'AIRism Cotton T-shirt', 50.10, 2, 2, 0, 0);

-- --------------------------------------------------------

--
-- Table structure for table `payment`
--

DROP TABLE IF EXISTS `payment`;
CREATE TABLE `payment` (
  `id` int(11) NOT NULL,
  `amount` int(11) NOT NULL,
  `bank_id` int(11) DEFAULT NULL,
  `card_number` varchar(19) DEFAULT NULL,
  `custom_wallet_id` int(11) DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `processed_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `payment`
--

INSERT INTO `payment` (`id`, `amount`, `bank_id`, `card_number`, `custom_wallet_id`, `status`, `created_at`, `processed_at`) VALUES
(1, 55, NULL, NULL, 1, 'Failed', '2025-05-05 01:56:43', '2025-05-05 01:56:43'),
(2, 55, 2, NULL, NULL, 'Completed', '2025-05-05 01:57:12', '2025-05-05 01:57:12'),
(4, 105, NULL, '4242424242424242', NULL, 'Failed', '2025-05-05 11:52:23', '2025-05-05 11:52:23'),
(5, 105, NULL, '4242424242424242', NULL, 'Failed', '2025-05-05 11:54:02', '2025-05-05 11:54:02'),
(6, 105, NULL, '4242424242424242', NULL, 'Completed', '2025-05-05 11:55:07', '2025-05-05 11:55:07');

-- --------------------------------------------------------

--
-- Table structure for table `product`
--

DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
  `id` int(11) NOT NULL,
  `name` varchar(60) NOT NULL,
  `description` varchar(1000) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `category_id` int(11) DEFAULT NULL,
  `store_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `product`
--

INSERT INTO `product` (`id`, `name`, `description`, `created_at`, `category_id`, `store_id`) VALUES
(1, 'AIRism Cotton T-shirt', 'Crisp fabric creates a sleek silhouette. Machine wash cold, Do not Dry Clean, Do not tumble dry. 53% Cotton, 47% Polyester ( 30% Uses Recycled Polyester Fiber )', '2025-05-04 11:49:10', 6, 1),
(2, 'Dry Colour Crew Neck T-shirt', 'Versatile fabric with a cotton exterior and polyester lining plus DRY technology. Great for a variety of situations from active sports to vacation wear. Basic design styles alone or layered.', '2025-05-04 12:04:37', 6, 1),
(3, 'DRY-EX UV Protection Half-Zip T-shirt', 'A versatile style for both active and casual wear. 100% Polyester ( 39% Uses Recycled Polyester Fiber )', '2025-05-04 12:04:48', 6, 1),
(4, 'Nike Air Max 90 Z', 'The ultimate high-performance shoe for the ultimate athlete. The Nike Air Max 90 Z is a lightweight, responsive shoe that delivers incredible performance and support. With its innovative design and advanced technology, the Nike Air Max 90 Z is the perfect choice for anyone looking to take their running game to the next level.', '2025-05-04 12:06:03', 7, 2),
(5, 'Nike React', 'The Nike React is a versatile shoe that can be worn for both running and everyday activities. With its responsive design and advanced technology, the Nike React is the perfect choice for anyone looking to take their running game to the next level.', '2025-05-04 12:06:17', 7, 2),
(6, 'Nike Free 5.0', 'The Nike Free 5.0 is a lightweight, responsive shoe that delivers incredible performance and support. With its innovative design and advanced technology, the Nike Free 5.0 is the perfect choice for anyone looking to take their running game to the next level.', '2025-05-04 12:06:24', 7, 2),
(7, 'Nike Zoom Fly 3', 'The Nike Zoom Fly 3 is a versatile shoe that can be worn for both running and everyday activities. With its responsive design and advanced technology, the Nike Zoom Fly 3 is the perfect choice for anyone looking to take their running game to the next level.', '2025-05-04 12:06:31', 7, 2),
(8, 'Nike Air Zoom Pegasus 38', 'The Nike Air Zoom Pegasus 38 is a versatile shoe that can be worn for both running and everyday activities. With its responsive design and advanced technology, the Nike Air Zoom Pegasus 38 is the perfect choice for anyone looking to take their running game to the next level.', '2025-05-04 12:06:39', 7, 2),
(9, 'Toy Story', 'The Toy Story is a classic toy that has been enjoyed by children and adults alike for decades. With its colorful characters and engaging story, the Toy Story is a beloved toy that brings joy and imagination to children of all ages.', '2025-05-04 12:06:46', 28, 3),
(10, 'Barbie Doll', 'The Barbie Doll is a beloved toy that has been enjoyed by children and adults alike for decades. With its colorful characters and engaging story, the Barbie Doll is a beloved toy that brings joy and imagination to children of all ages.', '2025-05-04 12:06:55', 28, 3),
(11, 'Super Mario Bros.', 'The Super Mario Bros. is a classic toy that has been enjoyed by children and adults alike for decades. With its colorful characters and engaging story, the Super Mario Bros. is a beloved toy that brings joy and imagination to children of all ages.', '2025-05-04 12:07:01', 28, 3),
(12, 'Sonic the Hedgehog', 'The Sonic the Hedgehog is a beloved toy that has been enjoyed by children and adults alike for decades. With its colorful characters and engaging story, the Sonic the Hedgehog is a beloved toy that brings joy and imagination to children of all ages.', '2025-05-04 12:07:08', 28, 3),
(13, 'Mario Kart', 'The Mario Kart is a beloved toy that has been enjoyed by children and adults alike for decades. With its colorful characters and engaging story, the Mario Kart is a beloved toy that brings joy and imagination to children of all ages.', '2025-05-04 12:07:13', 28, 3),
(14, 'Lego Ninjago', 'The Lego Ninjago is a beloved toy that has been enjoyed by children and adults alike for decades. With its colorful characters and engaging story, the Lego Ninjago is a beloved toy that brings joy and imagination to children of all ages.', '2025-05-04 12:07:19', 28, 3),
(15, 'Pokemon', 'The Pokemon is a beloved toy that has been enjoyed by children and adults alike for decades. With its colorful characters and engaging story, the Pokemon is a beloved toy that brings joy and imagination to children of all ages.', '2025-05-04 12:07:25', 28, 3),
(16, 'Mario Party', 'The Mario Party is a beloved toy that has been enjoyed by children and adults alike for decades. With its colorful characters and engaging story, the Mario Party is a beloved toy that brings joy and imagination to children of all ages.', '2025-05-04 12:07:30', 28, 3),
(17, 'Sonic the Hedgehog', 'The Sonic the Hedgehog is a beloved toy that has been enjoyed by children and adults alike for decades. With its colorful characters and engaging story, the Sonic the Hedgehog is a beloved toy that brings joy and imagination to children of all ages.', '2025-05-04 12:07:36', 28, 3),
(18, 'Milo', 'Milo is a chocolate and malt drink, popular for its rich taste and energy-boosting qualities. It’s often enjoyed hot or cold and is especially loved by students and athletes for its blend of vitamins, minerals, and carbohydrates that help support an active lifestyle.', '2025-05-04 12:07:42', 22, 4),
(19, 'KitKat', 'KitKat is a popular chocolate-covered wafer bar', '2025-05-04 12:07:47', 21, 4),
(20, 'Nescafe', 'Nescafé is a brand of instant coffee made. It\'s one of the most well-known coffee brands worldwide.', '2025-05-04 12:07:53', 22, 4),
(21, 'Maggi Mee', '2-minute instant noodles. It\'s a popular instant noodles brand in Malaysia.', '2025-05-04 12:07:58', 21, 4);

-- --------------------------------------------------------

--
-- Table structure for table `shipping`
--

DROP TABLE IF EXISTS `shipping`;
CREATE TABLE `shipping` (
  `id` int(11) NOT NULL,
  `recipient_name` varchar(50) NOT NULL,
  `contact_number` varchar(21) NOT NULL,
  `street` varchar(500) NOT NULL,
  `city` varchar(100) NOT NULL,
  `state` varchar(100) NOT NULL,
  `postal_code` varchar(10) NOT NULL,
  `country` varchar(100) NOT NULL,
  `status` varchar(20) NOT NULL,
  `tracking_id` varchar(30) DEFAULT NULL,
  `delivery_vendor_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `shipping`
--

INSERT INTO `shipping` (`id`, `recipient_name`, `contact_number`, `street`, `city`, `state`, `postal_code`, `country`, `status`, `tracking_id`, `delivery_vendor_id`) VALUES
(1, 'abc', '+183 138293', 'fkjwa', 'fkjwal', 'fjwak', 'fkwa', 'fwlkja', 'Delivered', 'T1238 192389', 8),
(2, 'abc', '+132 819382913', 'fwalkje', 'lkjfewa', 'kjfwale', 'fwakel', 'fkjwa', 'Preparing', NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `store`
--

DROP TABLE IF EXISTS `store`;
CREATE TABLE `store` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` varchar(1000) NOT NULL,
  `seller_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `store`
--

INSERT INTO `store` (`id`, `name`, `description`, `seller_id`) VALUES
(1, 'Uniqlo', 'Uniqlo is a Japanese clothing retailer that sells clothing and accessories online and in stores.', 3),
(2, 'Nike', 'Nike is a world-renowned brand known for its innovative and stylish sportswear, including shoes, clothing, and accessories. Designed for athletes and everyday wearers alike, Nike products combine comfort, performance, and cutting-edge design. From running shoes to lifestyle sneakers, Nike helps you move better and look good doing it.', 3),
(3, 'Toys R Us', 'Toys R Us is a beloved toy and baby products retailer known for offering a wide variety of toys, games, and entertainment products for children of all ages. From classic board games to the latest action figures and educational toys, Toys R Us brings joy and imagination to kids and families around the world.', 4),
(4, 'Nestle', 'Nestle is one of the world\'s largest food and beverage companies, offering a wide range of trusted products including coffee, cereals, dairy, chocolate, bottled water, and baby food. Nestle focuses on nutrition, health, and wellness for families around the globe.', 5);

-- --------------------------------------------------------

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` int(11) NOT NULL,
  `username` varchar(30) NOT NULL,
  `password_hash` varchar(100) NOT NULL,
  `gender` char(1) NOT NULL,
  `ban_expiry` datetime DEFAULT NULL,
  `ban_reason` varchar(200) DEFAULT NULL,
  `company_name` varchar(100) DEFAULT NULL,
  `user_type` char(3) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `user`
--

INSERT INTO `user` (`id`, `username`, `password_hash`, `gender`, `ban_expiry`, `ban_reason`, `company_name`, `user_type`) VALUES
(1, 'admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '-', NULL, NULL, NULL, 'adm'),
(2, 'cus', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'M', NULL, NULL, NULL, 'cus'),
(3, 'seller1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'M', NULL, NULL, NULL, 'sel'),
(4, 'seller2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'M', NULL, NULL, NULL, 'sel'),
(5, 'seller3', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'F', NULL, NULL, NULL, 'sel'),
(6, 'flashexpress', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '-', NULL, NULL, 'Flash Express', 'del'),
(7, 'jandt', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '-', NULL, NULL, 'J&T Express', 'del'),
(8, 'dhl', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '-', NULL, NULL, 'DHL', 'del');

-- --------------------------------------------------------

--
-- Table structure for table `variant`
--

DROP TABLE IF EXISTS `variant`;
CREATE TABLE `variant` (
  `id` int(11) NOT NULL,
  `name` varchar(30) NOT NULL,
  `price` double(9,2) NOT NULL,
  `stock` int(11) NOT NULL,
  `product_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `variant`
--

INSERT INTO `variant` (`id`, `name`, `price`, `stock`, `product_id`) VALUES
(1, 'Black S', 49.90, 100, 1),
(2, 'Black M', 49.99, 195, 1),
(3, 'Black L', 50.10, 67, 1),
(4, 'Black XL', 50.20, 2, 1),
(5, 'White S', 49.90, 0, 1),
(6, 'White M', 49.99, 38, 1),
(7, 'White L', 50.10, 52, 1),
(8, 'White XL', 50.20, 123, 1),
(9, 'Olive XS', 76.90, 178, 2),
(10, 'Olive S', 76.90, 147, 2),
(11, 'Olive M', 76.99, 79, 2),
(12, 'Olive L', 77.10, 72, 2),
(13, 'Olive XL', 77.20, 169, 2),
(14, 'Black XS', 76.90, 62, 2),
(15, 'Black S', 76.90, 85, 2),
(16, 'Black M', 76.99, 19, 2),
(17, 'Black L', 77.10, 22, 2),
(18, 'Black XL', 77.20, 2, 2),
(19, 'White XS', 76.90, 4, 2),
(20, 'White S', 76.90, 170, 2),
(21, 'White M', 76.99, 27, 2),
(22, 'White L', 77.10, 19, 2),
(23, 'White XL', 77.20, 1, 2),
(24, 'Gray S', 89.65, 0, 3),
(25, 'Gray M', 89.65, 100, 3),
(26, 'Gray L', 89.65, 195, 3),
(27, 'Gray XL', 89.65, 70, 3),
(28, 'Gray XXL', 89.65, 2, 3),
(29, 'Black S', 89.65, 94, 3),
(30, 'Black M', 89.65, 32, 3),
(31, 'Black L', 89.65, 35, 3),
(32, 'Black XL', 89.65, 8, 3),
(33, 'Black XXL', 89.65, 2, 3),
(34, 'Black 7', 399.90, 25, 4),
(35, 'Black 8', 399.90, 30, 4),
(36, 'Black 9', 399.90, 20, 4),
(37, 'Black 10', 399.90, 15, 4),
(38, 'White 7', 399.90, 10, 4),
(39, 'White 8', 399.90, 5, 4),
(40, 'White 9', 399.90, 8, 4),
(41, 'White 10', 399.90, 3, 4),
(42, 'Red 7', 409.90, 12, 4),
(43, 'Red 8', 409.90, 7, 4),
(44, 'Red 9', 409.90, 2, 4),
(45, 'Red 10', 409.90, 0, 4),
(46, 'Black 7', 359.90, 20, 5),
(47, 'Black 8', 359.90, 25, 5),
(48, 'Black 9', 359.90, 18, 5),
(49, 'Black 10', 359.90, 9, 5),
(50, 'Blue 7', 369.90, 13, 5),
(51, 'Blue 8', 369.90, 15, 5),
(52, 'Blue 9', 369.90, 6, 5),
(53, 'Blue 10', 369.90, 4, 5),
(54, 'Gray 7', 319.90, 30, 6),
(55, 'Gray 8', 319.90, 21, 6),
(56, 'Gray 9', 319.90, 15, 6),
(57, 'Gray 10', 319.90, 7, 6),
(58, 'White 7', 329.90, 10, 6),
(59, 'White 8', 329.90, 8, 6),
(60, 'White 9', 329.90, 4, 6),
(61, 'White 10', 329.90, 2, 6),
(62, 'Black 7', 489.90, 12, 7),
(63, 'Black 8', 489.90, 20, 7),
(64, 'Black 9', 489.90, 11, 7),
(65, 'Black 10', 489.90, 5, 7),
(66, 'Green 7', 499.90, 9, 7),
(67, 'Green 8', 499.90, 6, 7),
(68, 'Green 9', 499.90, 3, 7),
(69, 'Green 10', 499.90, 1, 7),
(70, 'Blue 7', 429.90, 22, 8),
(71, 'Blue 8', 429.90, 28, 8),
(72, 'Blue 9', 429.90, 17, 8),
(73, 'Blue 10', 429.90, 8, 8),
(74, 'Red 7', 439.90, 10, 8),
(75, 'Red 8', 439.90, 5, 8),
(76, 'Red 9', 439.90, 4, 8),
(77, 'Red 10', 439.90, 2, 8),
(78, 'Standard Edition', 59.90, 30, 9),
(79, 'Deluxe Edition', 79.90, 15, 9),
(80, 'Collector\'s Edition', 99.90, 5, 9),
(81, 'Fashion Barbie', 49.90, 40, 10),
(82, 'Mermaid Barbie', 59.90, 25, 10),
(83, 'Doctor Barbie', 69.90, 10, 10),
(84, 'Action Figure', 45.90, 20, 11),
(85, 'Collector Set', 89.90, 8, 11),
(86, 'Standard Figure', 39.90, 18, 12),
(87, 'Special Edition', 64.90, 5, 12),
(88, 'Standard Kart', 54.90, 23, 13),
(89, 'Racing Set', 89.90, 7, 13),
(90, 'Mini Set', 69.90, 12, 14),
(91, 'Battle Set', 109.90, 6, 14),
(92, 'Ultimate Set', 149.90, 3, 14),
(93, 'Card Booster Pack', 19.90, 100, 15),
(94, 'Action Figure', 39.90, 40, 15),
(95, 'Collector\'s Tin', 79.90, 10, 15),
(96, 'Board Game', 99.90, 8, 16),
(97, 'Deluxe Edition', 129.90, 3, 16),
(98, 'Classic Edition', 39.90, 10, 17),
(99, 'Movie Edition', 59.90, 4, 17),
(100, '200g Pack', 7.50, 50, 18),
(101, '1kg Pack', 22.90, 30, 18),
(102, 'Drink Box (6x200ml)', 9.90, 70, 18),
(103, '2-Finger Bar', 1.80, 100, 19),
(104, '4-Finger Bar', 3.50, 85, 19),
(105, 'Share Bag', 9.90, 40, 19),
(106, 'Classic 100g', 13.90, 60, 20),
(107, '3-in-1 Original (25 sticks)', 15.90, 50, 20),
(108, 'Gold Blend 200g', 29.90, 25, 20),
(109, 'Curry (5-pack)', 4.90, 100, 21),
(110, 'Chicken (5-pack)', 4.90, 80, 21),
(111, 'Tom Yam (5-pack)', 5.30, 70, 21);

-- --------------------------------------------------------

--
-- Table structure for table `wishlist`
--

DROP TABLE IF EXISTS `wishlist`;
CREATE TABLE `wishlist` (
  `customer_id` int(11) NOT NULL,
  `product_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `bank`
--
ALTER TABLE `bank`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `card`
--
ALTER TABLE `card`
  ADD PRIMARY KEY (`card_number`);

--
-- Indexes for table `cart`
--
ALTER TABLE `cart`
  ADD PRIMARY KEY (`customer_id`,`variant_id`),
  ADD KEY `variant_id` (`variant_id`);

--
-- Indexes for table `category`
--
ALTER TABLE `category`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `custom_wallet`
--
ALTER TABLE `custom_wallet`
  ADD PRIMARY KEY (`id`),
  ADD KEY `customer_id` (`user_id`);

--
-- Indexes for table `orders`
--
ALTER TABLE `orders`
  ADD PRIMARY KEY (`id`),
  ADD KEY `payment_id` (`payment_id`),
  ADD KEY `customer_id` (`customer_id`);

--
-- Indexes for table `order_item`
--
ALTER TABLE `order_item`
  ADD PRIMARY KEY (`order_id`,`variant_id`),
  ADD KEY `product_id` (`product_id`),
  ADD KEY `shipping_id` (`shipping_id`),
  ADD KEY `store_id` (`store_id`);

--
-- Indexes for table `payment`
--
ALTER TABLE `payment`
  ADD PRIMARY KEY (`id`),
  ADD KEY `bank_id` (`bank_id`),
  ADD KEY `card_number` (`card_number`),
  ADD KEY `payment_ibfk_3` (`custom_wallet_id`);

--
-- Indexes for table `product`
--
ALTER TABLE `product`
  ADD PRIMARY KEY (`id`),
  ADD KEY `store_id` (`store_id`),
  ADD KEY `category_id` (`category_id`);

--
-- Indexes for table `shipping`
--
ALTER TABLE `shipping`
  ADD PRIMARY KEY (`id`),
  ADD KEY `delivery_company_id` (`delivery_vendor_id`);

--
-- Indexes for table `store`
--
ALTER TABLE `store`
  ADD PRIMARY KEY (`id`),
  ADD KEY `seller_id` (`seller_id`);

--
-- Indexes for table `user`
--
ALTER TABLE `user`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `variant`
--
ALTER TABLE `variant`
  ADD PRIMARY KEY (`id`),
  ADD KEY `product_id` (`product_id`);

--
-- Indexes for table `wishlist`
--
ALTER TABLE `wishlist`
  ADD PRIMARY KEY (`customer_id`,`product_id`),
  ADD KEY `product_id` (`product_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `bank`
--
ALTER TABLE `bank`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `category`
--
ALTER TABLE `category`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT for table `custom_wallet`
--
ALTER TABLE `custom_wallet`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `orders`
--
ALTER TABLE `orders`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `payment`
--
ALTER TABLE `payment`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `product`
--
ALTER TABLE `product`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- AUTO_INCREMENT for table `shipping`
--
ALTER TABLE `shipping`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `store`
--
ALTER TABLE `store`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `user`
--
ALTER TABLE `user`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `variant`
--
ALTER TABLE `variant`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=112;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `cart`
--
ALTER TABLE `cart`
  ADD CONSTRAINT `cart_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `cart_ibfk_2` FOREIGN KEY (`variant_id`) REFERENCES `variant` (`id`);

--
-- Constraints for table `custom_wallet`
--
ALTER TABLE `custom_wallet`
  ADD CONSTRAINT `custom_wallet_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);

--
-- Constraints for table `orders`
--
ALTER TABLE `orders`
  ADD CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`payment_id`) REFERENCES `payment` (`id`),
  ADD CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`customer_id`) REFERENCES `user` (`id`);

--
-- Constraints for table `order_item`
--
ALTER TABLE `order_item`
  ADD CONSTRAINT `order_item_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  ADD CONSTRAINT `order_item_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`),
  ADD CONSTRAINT `order_item_ibfk_3` FOREIGN KEY (`shipping_id`) REFERENCES `shipping` (`id`),
  ADD CONSTRAINT `order_item_ibfk_4` FOREIGN KEY (`store_id`) REFERENCES `store` (`id`);

--
-- Constraints for table `payment`
--
ALTER TABLE `payment`
  ADD CONSTRAINT `payment_ibfk_1` FOREIGN KEY (`bank_id`) REFERENCES `bank` (`id`),
  ADD CONSTRAINT `payment_ibfk_2` FOREIGN KEY (`card_number`) REFERENCES `card` (`card_number`),
  ADD CONSTRAINT `payment_ibfk_3` FOREIGN KEY (`custom_wallet_id`) REFERENCES `custom_wallet` (`id`);

--
-- Constraints for table `product`
--
ALTER TABLE `product`
  ADD CONSTRAINT `product_ibfk_1` FOREIGN KEY (`store_id`) REFERENCES `store` (`id`),
  ADD CONSTRAINT `product_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`);

--
-- Constraints for table `shipping`
--
ALTER TABLE `shipping`
  ADD CONSTRAINT `shipping_ibfk_1` FOREIGN KEY (`delivery_vendor_id`) REFERENCES `user` (`id`);

--
-- Constraints for table `store`
--
ALTER TABLE `store`
  ADD CONSTRAINT `store_ibfk_1` FOREIGN KEY (`seller_id`) REFERENCES `user` (`id`);

--
-- Constraints for table `variant`
--
ALTER TABLE `variant`
  ADD CONSTRAINT `variant_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`);

--
-- Constraints for table `wishlist`
--
ALTER TABLE `wishlist`
  ADD CONSTRAINT `wishlist_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `wishlist_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
