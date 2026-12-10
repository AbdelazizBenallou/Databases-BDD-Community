-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Generation Time: Dec 10, 2026 at 10:06 AM
-- Server version: 10.4.28-MariaDB
-- PHP Version: 8.2.4

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `gestion_insfp`
--

-- --------------------------------------------------------

--
-- Table structure for table `groupes`
--

CREATE TABLE `groupes` (
  `id` int(11) NOT NULL,
  `nom` varchar(100) NOT NULL,
  `section_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `groupes`
--

INSERT INTO `groupes` (`id`, `nom`, `section_id`) VALUES
(1, 'Groupe 01', 1),
(4, 'Groupe 01', 2),
(7, 'Groupe 01', 3),
(10, 'Groupe 01', 4),
(13, 'Groupe 01', 5),
(16, 'Groupe 01', 6),
(19, 'Groupe 01', 7),
(22, 'Groupe 01', 8),
(25, 'Groupe 01', 9),
(2, 'Groupe 02', 1),
(5, 'Groupe 02', 2),
(8, 'Groupe 02', 3),
(11, 'Groupe 02', 4),
(14, 'Groupe 02', 5),
(17, 'Groupe 02', 6),
(20, 'Groupe 02', 7),
(23, 'Groupe 02', 8),
(26, 'Groupe 02', 9),
(3, 'Groupe 03', 1),
(6, 'Groupe 03', 2),
(9, 'Groupe 03', 3),
(12, 'Groupe 03', 4),
(15, 'Groupe 03', 5),
(18, 'Groupe 03', 6),
(21, 'Groupe 03', 7),
(24, 'Groupe 03', 8),
(27, 'Groupe 03', 9);

-- --------------------------------------------------------

--
-- Table structure for table `sections`
--

CREATE TABLE `sections` (
  `id` int(11) NOT NULL,
  `numero` int(11) NOT NULL,
  `specialite_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `sections`
--

INSERT INTO `sections` (`id`, `numero`, `specialite_id`) VALUES
(1, 1, 1),
(4, 1, 2),
(7, 1, 3),
(2, 2, 1),
(5, 2, 2),
(8, 2, 3),
(3, 3, 1),
(6, 3, 2),
(9, 3, 3);

-- --------------------------------------------------------

--
-- Table structure for table `specialites`
--

CREATE TABLE `specialites` (
  `id` int(11) NOT NULL,
  `nom` varchar(150) NOT NULL,
  `code` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `specialites`
--

INSERT INTO `specialites` (`id`, `nom`, `code`) VALUES
(1, 'Cyber Security', 'CybSec'),
(2, 'Bases de Donnees (BDD)', 'BDD'),
(3, 'Reseaux Fils et Sans Fils', 'RFSF');

-- --------------------------------------------------------

--
-- Table structure for table `stagiaires`
--

CREATE TABLE `stagiaires` (
  `id` int(11) NOT NULL,
  `date_inscription` date NOT NULL,
  `nom` varchar(100) NOT NULL,
  `prenom` varchar(100) NOT NULL,
  `sexe` enum('Male','Female') NOT NULL,
  `date_naissance` date DEFAULT NULL,
  `adresse` varchar(255) DEFAULT NULL,
  `telephone` varchar(20) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `groupe_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `stagiaires`
--

INSERT INTO `stagiaires` (`id`, `date_inscription`, `nom`, `prenom`, `sexe`, `date_naissance`, `adresse`, `telephone`, `email`, `groupe_id`) VALUES
(1, '2026-12-04', 'Benali', 'Ahmed', 'Male', '2003-05-12', 'Tiaret Centre', '0550123456', 'ahmed@gmail.com', 1),
(7, '2026-12-05', 'Amrani', 'Sara', 'Female', '2004-06-15', 'Tiaret', '0551234567', 'sara.amrani@gmail.com', 10);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `groupes`
--
ALTER TABLE `groupes`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nom` (`nom`,`section_id`),
  ADD UNIQUE KEY `uq_groupe_section` (`id`,`section_id`),
  ADD KEY `fk_groupe_section` (`section_id`);

--
-- Indexes for table `sections`
--
ALTER TABLE `sections`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `numero` (`numero`,`specialite_id`),
  ADD UNIQUE KEY `uq_section_specialite` (`id`,`specialite_id`),
  ADD KEY `fk_section_specialite` (`specialite_id`);

--
-- Indexes for table `specialites`
--
ALTER TABLE `specialites`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nom` (`nom`),
  ADD UNIQUE KEY `code` (`code`);

--
-- Indexes for table `stagiaires`
--
ALTER TABLE `stagiaires`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_stagiaire_groupe` (`groupe_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `groupes`
--
ALTER TABLE `groupes`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT for table `sections`
--
ALTER TABLE `sections`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT for table `specialites`
--
ALTER TABLE `specialites`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `stagiaires`
--
ALTER TABLE `stagiaires`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `groupes`
--
ALTER TABLE `groupes`
  ADD CONSTRAINT `fk_groupe_section` FOREIGN KEY (`section_id`) REFERENCES `sections` (`id`) ON UPDATE CASCADE;

--
-- Constraints for table `sections`
--
ALTER TABLE `sections`
  ADD CONSTRAINT `fk_section_specialite` FOREIGN KEY (`specialite_id`) REFERENCES `specialites` (`id`) ON UPDATE CASCADE;

--
-- Constraints for table `stagiaires`
--
ALTER TABLE `stagiaires`
  ADD CONSTRAINT `fk_stagiaire_groupe` FOREIGN KEY (`groupe_id`) REFERENCES `groupes` (`id`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
