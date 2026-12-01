-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3306
-- Generation Time: Dec 01, 2026 at 03:23 PM
-- Server version: 8.4.7
-- PHP Version: 8.3.28

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `online_voting`
--

-- --------------------------------------------------------

--
-- Table structure for table `accounts`
--

DROP TABLE IF EXISTS `accounts`;
CREATE TABLE IF NOT EXISTS `accounts` (
  `account_id` int NOT NULL AUTO_INCREMENT,
  `full_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `password_hash` char(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` enum('ADMIN','VOTER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`account_id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `uq_account_username` (`username`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `uq_account_email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `accounts`
--

INSERT INTO `accounts` (`account_id`, `full_name`, `username`, `email`, `password_hash`, `role`, `created_at`) VALUES
(1, 'System Administrator', 'admin', 'admin@onlinevoting.local', 'e86f78a8a3caf0b60d8e74e5942aa6d86dc150cd3c03338aef25b7d2d7e3acc7', 'ADMIN', '2026-10-26 04:24:45'),
(12, 'Jennifer Bacay', 'jenbacay', 'jen.bacay26@gmail.com', 'f1fc9b3273e962e1707dfe7c3246be3da52f5d4e00f05ff7fd21be642491e326', 'VOTER', '2026-12-01 07:54:10'),
(13, 'Janrich Damaolao', 'janrich2', 'janrich@gmail.com', 'f1fc9b3273e962e1707dfe7c3246be3da52f5d4e00f05ff7fd21be642491e326', 'VOTER', '2026-12-01 07:54:55'),
(14, 'Yuhei Sarmiento', 'yuheii', 'yuhei@gmail.com', 'f1fc9b3273e962e1707dfe7c3246be3da52f5d4e00f05ff7fd21be642491e326', 'VOTER', '2026-12-01 07:55:30');

-- --------------------------------------------------------

--
-- Table structure for table `candidates`
--

DROP TABLE IF EXISTS `candidates`;
CREATE TABLE IF NOT EXISTS `candidates` (
  `candidate_id` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `party` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `position_id` int NOT NULL,
  PRIMARY KEY (`candidate_id`),
  KEY `fk_candidate_position` (`position_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `candidates`
--

INSERT INTO `candidates` (`candidate_id`, `name`, `party`, `position_id`) VALUES
('C001', 'Ana', 'Partylist 1', 11),
('C002', 'James', 'Partylist 1', 12),
('C003', 'Robin', 'Partylist 1', 13),
('C004', 'Lans', 'Partylist 1', 13),
('C005', 'Jes', 'Partylist 1', 13),
('C006', 'May', 'Partylist 1', 13),
('C007', 'Teresita', 'Partylist 1', 13),
('C008', 'Kaycee', 'Partylist 1', 13),
('C009', 'John', 'Partylist 1', 13),
('C010', 'Joanna', 'Partylist 1', 13),
('C011', 'Cailo', 'Partylist 1', 13),
('C012', 'Colet', 'Partylist 1', 13),
('C013', 'Mimasaur', 'Partylist 1', 13),
('C014', 'Will', 'Partylist 1', 13),
('C015', 'Elsa', 'Partylist 2', 11),
('C016', 'Nobita', 'Partylist 2', 12),
('C017', 'Doraemon', 'Partylist 2', 13),
('C018', 'Dora', 'Partylist 2', 13),
('C019', 'Kimmy', 'Partylist 2', 13),
('C020', 'Atlas', 'Partylist 2', 13),
('C021', 'Nana', 'Partylist 2', 13),
('C022', 'Miya', 'Partylist 2', 13),
('C023', 'Gusion', 'Partylist 2', 13),
('C024', 'Ilsa', 'Partylist 2', 13),
('C025', 'Lancelot', 'Partylist 2', 13),
('C026', 'Jason', 'Partylist 2', 13),
('C027', 'Mathilda', 'Partylist 2', 13),
('C028', 'Mon', 'Partylist 2', 13),
('C029', 'Jenjen', 'Partylist 1', 7),
('C030', 'Jaz', 'Partylist 1', 14),
('C031', 'Jane', 'Partylist 2', 14),
('C032', 'Jessie', 'Partylist 1', 15),
('C033', 'Leo', 'Partylist 1', 17),
('C034', 'Kale', 'Partylist 1', 18),
('C035', 'Kristoff', 'Partylist 2', 15),
('C036', 'Caleb', 'Partylist 2', 17),
('C037', 'Faye', 'Partylist 2', 18),
('C038', 'Sol', 'Partylist 1', 19),
('C039', 'Ramil', 'Partylist 1', 19),
('C040', 'Art', 'Partylist 1', 22),
('C041', 'Andrei', 'Partylist 1', 23),
('C042', 'Ramil', 'Partylist 2', 19),
('C043', 'Calixto', 'Partylist 2', 22),
('C044', 'Martin', 'Partylist 2', 23),
('C045', 'Romar', 'Partylist 1', 9),
('C046', 'Althea', 'Partylist 1', 10),
('C047', 'Rachelle', 'Partylist 2', 7),
('C048', 'Ellise', 'Partylist 2', 9),
('C049', 'Alyssa', 'Partylist 2', 10),
('C050', 'Nikoah', 'Partylist 2', 8);

-- --------------------------------------------------------

--
-- Table structure for table `elections`
--

DROP TABLE IF EXISTS `elections`;
CREATE TABLE IF NOT EXISTS `elections` (
  `election_id` int NOT NULL AUTO_INCREMENT,
  `election_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `election_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'SK',
  `description` text COLLATE utf8mb4_unicode_ci,
  `start_datetime` datetime NOT NULL,
  `end_datetime` datetime NOT NULL,
  `status` enum('NOT STARTED','ONGOING','ENDED') COLLATE utf8mb4_unicode_ci DEFAULT 'NOT STARTED',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`election_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `elections`
--

INSERT INTO `elections` (`election_id`, `election_name`, `election_type`, `description`, `start_datetime`, `end_datetime`, `status`, `created_at`) VALUES
(1, 'National Election 2026', 'National', '', '2026-11-29 23:12:23', '2026-12-02 17:34:00', 'ONGOING', '2026-11-29 14:26:18'),
(2, 'Barangay Election 2026', 'Barangay', '', '2026-12-01 15:30:00', '2026-12-01 17:00:00', 'ENDED', '2026-11-29 14:23:43'),
(3, 'SK Election 2026', 'SK', '', '2026-12-01 23:12:20', '2026-12-05 11:10:20', 'NOT STARTED', '2026-11-30 12:25:51'),
(4, 'Local Election 2026', 'Local', '', '2026-12-03 23:12:20', '2026-12-07 11:10:20', 'ONGOING', '2026-11-30 12:34:37');

-- --------------------------------------------------------

--
-- Table structure for table `election_positions`
--

DROP TABLE IF EXISTS `election_positions`;
CREATE TABLE IF NOT EXISTS `election_positions` (
  `position_id` int NOT NULL AUTO_INCREMENT,
  `election_id` int NOT NULL,
  `position_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `max_selections` int NOT NULL DEFAULT '1',
  PRIMARY KEY (`position_id`),
  KEY `fk_position_election` (`election_id`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `election_positions`
--

INSERT INTO `election_positions` (`position_id`, `election_id`, `position_name`, `max_selections`) VALUES
(5, 3, 'Punong Barangay', 1),
(6, 3, 'Barangay Kagawad', 7),
(7, 2, 'Punong Barangay', 1),
(8, 2, 'Barangay Kagawad', 7),
(9, 2, 'Barangay Treasurer', 1),
(10, 2, 'Barangay Secretary', 1),
(11, 1, 'President', 1),
(12, 1, 'Vice President', 1),
(13, 1, 'Senator', 12),
(14, 1, 'Party-List Representative', 1),
(15, 3, 'SK Chairperson', 1),
(16, 3, 'SK Kagawad', 7),
(17, 3, 'SK Treasurer', 1),
(18, 3, 'SK Secretary', 1),
(19, 4, 'Governor', 1),
(20, 4, 'Vice Governor', 1),
(21, 4, 'Provincial Board Member', 13),
(22, 4, 'Mayor', 1),
(23, 4, 'Vice Mayor', 1),
(24, 4, 'City/Municipal Councilor', 12);

-- --------------------------------------------------------

--
-- Table structure for table `voters`
--

DROP TABLE IF EXISTS `voters`;
CREATE TABLE IF NOT EXISTS `voters` (
  `voter_id` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `account_id` int NOT NULL,
  `first_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `last_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `birthdate` date DEFAULT NULL,
  `registered` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`voter_id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `account_id` (`account_id`),
  UNIQUE KEY `uq_voter_account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `voters`
--

INSERT INTO `voters` (`voter_id`, `account_id`, `first_name`, `last_name`, `email`, `birthdate`, `registered`) VALUES
('V001', 12, 'Jennifer', 'Bacay', 'jen.bacay26@gmail.com', '2011-05-26', 1),
('V002', 13, 'Janrich', 'Damaolao', 'janrich@gmail.com', '1995-11-12', 1),
('V003', 14, 'Yuhei', 'Sarmiento', 'yuhei@gmail.com', '2007-11-30', 1);

-- --------------------------------------------------------

--
-- Table structure for table `voter_election_status`
--

DROP TABLE IF EXISTS `voter_election_status`;
CREATE TABLE IF NOT EXISTS `voter_election_status` (
  `id` int NOT NULL AUTO_INCREMENT,
  `voter_id` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `election_id` int NOT NULL,
  `voted_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_voter_election` (`voter_id`,`election_id`),
  KEY `fk_status_election` (`election_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `voter_election_status`
--

INSERT INTO `voter_election_status` (`id`, `voter_id`, `election_id`, `voted_at`) VALUES
(4, 'V002', 1, '2026-12-01 08:00:15'),
(5, 'V003', 1, '2026-12-01 13:32:26');

-- --------------------------------------------------------

--
-- Table structure for table `votes`
--

DROP TABLE IF EXISTS `votes`;
CREATE TABLE IF NOT EXISTS `votes` (
  `vote_id` int NOT NULL AUTO_INCREMENT,
  `voter_id` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `election_id` int NOT NULL,
  `candidate_id` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `timestamp` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`vote_id`),
  KEY `fk_vote_voter` (`voter_id`),
  KEY `fk_vote_candidate` (`candidate_id`),
  KEY `fk_vote_election` (`election_id`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `votes`
--

INSERT INTO `votes` (`vote_id`, `voter_id`, `election_id`, `candidate_id`, `timestamp`) VALUES
(1, 'V002', 1, 'C001', '2026-12-01 08:00:15'),
(2, 'V002', 1, 'C016', '2026-12-01 08:00:15'),
(3, 'V002', 1, 'C011', '2026-12-01 08:00:15'),
(4, 'V002', 1, 'C012', '2026-12-01 08:00:15'),
(5, 'V002', 1, 'C005', '2026-12-01 08:00:15'),
(6, 'V002', 1, 'C010', '2026-12-01 08:00:15'),
(7, 'V002', 1, 'C009', '2026-12-01 08:00:15'),
(8, 'V002', 1, 'C008', '2026-12-01 08:00:15'),
(9, 'V002', 1, 'C004', '2026-12-01 08:00:15'),
(10, 'V002', 1, 'C006', '2026-12-01 08:00:15'),
(11, 'V002', 1, 'C013', '2026-12-01 08:00:15'),
(12, 'V002', 1, 'C003', '2026-12-01 08:00:15'),
(13, 'V002', 1, 'C007', '2026-12-01 08:00:15'),
(14, 'V002', 1, 'C014', '2026-12-01 08:00:15'),
(15, 'V003', 1, 'C001', '2026-12-01 13:32:26'),
(16, 'V003', 1, 'C002', '2026-12-01 13:32:26'),
(17, 'V003', 1, 'C011', '2026-12-01 13:32:26'),
(18, 'V003', 1, 'C012', '2026-12-01 13:32:26'),
(19, 'V003', 1, 'C005', '2026-12-01 13:32:26'),
(20, 'V003', 1, 'C010', '2026-12-01 13:32:26'),
(21, 'V003', 1, 'C009', '2026-12-01 13:32:26');

--
-- Constraints for dumped tables
--

--
-- Constraints for table `candidates`
--
ALTER TABLE `candidates`
  ADD CONSTRAINT `fk_candidate_position` FOREIGN KEY (`position_id`) REFERENCES `election_positions` (`position_id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `election_positions`
--
ALTER TABLE `election_positions`
  ADD CONSTRAINT `fk_position_election` FOREIGN KEY (`election_id`) REFERENCES `elections` (`election_id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `voters`
--
ALTER TABLE `voters`
  ADD CONSTRAINT `fk_voter_account` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `voter_election_status`
--
ALTER TABLE `voter_election_status`
  ADD CONSTRAINT `fk_status_election` FOREIGN KEY (`election_id`) REFERENCES `elections` (`election_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_status_voter` FOREIGN KEY (`voter_id`) REFERENCES `voters` (`voter_id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `votes`
--
ALTER TABLE `votes`
  ADD CONSTRAINT `fk_vote_candidate` FOREIGN KEY (`candidate_id`) REFERENCES `candidates` (`candidate_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_vote_election` FOREIGN KEY (`election_id`) REFERENCES `elections` (`election_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_vote_voter` FOREIGN KEY (`voter_id`) REFERENCES `voters` (`voter_id`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
