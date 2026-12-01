-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Server version:               8.4.3 - MySQL Community Server - GPL
-- Server OS:                    Win64
-- HeidiSQL Version:             12.8.0.6908
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- Dumping database structure for martabak
CREATE DATABASE IF NOT EXISTS `martabak` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `martabak`;

-- Dumping structure for table martabak.detail_pesanan
CREATE TABLE IF NOT EXISTS `detail_pesanan` (
  `id_detail` int NOT NULL AUTO_INCREMENT,
  `id_pesanan` int NOT NULL,
  `no_item` int NOT NULL,
  `id_base` int NOT NULL,
  `id_topping` int DEFAULT NULL,
  `jumlah` int NOT NULL,
  `harga_satuan` int NOT NULL,
  `subtotal` int NOT NULL,
  `catatan` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_detail`),
  KEY `id_pesanan` (`id_pesanan`),
  KEY `id_base` (`id_base`),
  KEY `id_topping` (`id_topping`),
  CONSTRAINT `detail_pesanan_ibfk_1` FOREIGN KEY (`id_pesanan`) REFERENCES `pesanan` (`id_pesanan`),
  CONSTRAINT `detail_pesanan_ibfk_2` FOREIGN KEY (`id_base`) REFERENCES `menu_base` (`id_base`),
  CONSTRAINT `detail_pesanan_ibfk_3` FOREIGN KEY (`id_topping`) REFERENCES `menu_topping` (`id_topping`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table martabak.detail_pesanan: ~16 rows (approximately)
DELETE FROM `detail_pesanan`;
INSERT INTO `detail_pesanan` (`id_detail`, `id_pesanan`, `no_item`, `id_base`, `id_topping`, `jumlah`, `harga_satuan`, `subtotal`, `catatan`) VALUES
	(1, 1, 1, 1, NULL, 1, 20000, 20000, 'mans'),
	(2, 1, 1, 1, 2, 1, 5000, 5000, NULL),
	(3, 1, 1, 1, 3, 1, 3000, 3000, NULL),
	(4, 2, 1, 1, NULL, 1, 20000, 20000, NULL),
	(5, 2, 2, 1, NULL, 1, 20000, 20000, NULL),
	(6, 3, 1, 5, NULL, 1, 10000, 10000, 'sss'),
	(7, 3, 1, 5, 9, 1, 7000, 7000, NULL),
	(8, 3, 1, 5, 10, 1, 10000, 10000, NULL),
	(9, 4, 1, 1, NULL, 1, 20000, 20000, 'sss'),
	(10, 4, 1, 1, 1, 1, 5000, 5000, NULL),
	(11, 4, 1, 1, 2, 1, 5000, 5000, NULL),
	(12, 4, 1, 1, 3, 1, 3000, 3000, NULL),
	(13, 5, 1, 1, NULL, 1, 20000, 20000, 'sss'),
	(14, 5, 1, 1, 1, 1, 5000, 5000, NULL),
	(15, 5, 1, 1, 3, 1, 3000, 3000, NULL),
	(16, 5, 1, 1, 5, 1, 5000, 5000, NULL);

-- Dumping structure for table martabak.menu_base
CREATE TABLE IF NOT EXISTS `menu_base` (
  `id_base` int NOT NULL AUTO_INCREMENT,
  `kategori` enum('manis','telor') NOT NULL,
  `nama` varchar(50) NOT NULL,
  `harga` int NOT NULL,
  PRIMARY KEY (`id_base`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table martabak.menu_base: ~10 rows (approximately)
DELETE FROM `menu_base`;
INSERT INTO `menu_base` (`id_base`, `kategori`, `nama`, `harga`) VALUES
	(1, 'manis', 'Original', 20000),
	(2, 'manis', 'Black', 21000),
	(3, 'manis', 'Pandan', 21000),
	(4, 'manis', 'Red Velvet', 220),
	(5, 'telor', '2 Telor Ayam', 10000),
	(6, 'telor', '3 Telor Ayam', 12000),
	(7, 'telor', '4 Telor Ayam', 15000),
	(8, 'telor', '2 Telor Bebek', 15000),
	(9, 'telor', '3 Telor Bebek', 17000),
	(11, 'manis', 'matcha', 20000);

-- Dumping structure for table martabak.menu_topping
CREATE TABLE IF NOT EXISTS `menu_topping` (
  `id_topping` int NOT NULL AUTO_INCREMENT,
  `kategori` enum('manis','telor') NOT NULL,
  `nama` varchar(50) NOT NULL,
  `harga` int NOT NULL,
  PRIMARY KEY (`id_topping`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table martabak.menu_topping: ~9 rows (approximately)
DELETE FROM `menu_topping`;
INSERT INTO `menu_topping` (`id_topping`, `kategori`, `nama`, `harga`) VALUES
	(1, 'manis', 'Coklat', 5000),
	(2, 'manis', 'Keju', 5000),
	(3, 'manis', 'Kacang', 3000),
	(4, 'manis', 'Wijen', 2000),
	(5, 'manis', 'Ketan', 5000),
	(6, 'manis', 'Duren', 7000),
	(9, 'telor', 'Daging Ayam', 7000),
	(10, 'telor', 'Daging Sapi', 10000),
	(13, 'manis', '5 telor ayam', 450000);

-- Dumping structure for table martabak.pesanan
CREATE TABLE IF NOT EXISTS `pesanan` (
  `id_pesanan` int NOT NULL AUTO_INCREMENT,
  `waktu` datetime DEFAULT CURRENT_TIMESTAMP,
  `nama_pelanggan` varchar(100) NOT NULL,
  `pengambilan` enum('Pick Up','Delivery') NOT NULL,
  `alamat` varchar(255) DEFAULT NULL,
  `ongkir` int DEFAULT '0',
  `total` int DEFAULT '0',
  `status` tinyint(1) DEFAULT '0',
  `no_telepon` varchar(20) DEFAULT NULL,
  `catatan` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_pesanan`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table martabak.pesanan: ~5 rows (approximately)
DELETE FROM `pesanan`;
INSERT INTO `pesanan` (`id_pesanan`, `waktu`, `nama_pelanggan`, `pengambilan`, `alamat`, `ongkir`, `total`, `status`, `no_telepon`, `catatan`) VALUES
	(1, '2026-11-25 14:46:14', 'akmal', 'Pick Up', NULL, 0, 28000, 1, '081316389380', NULL),
	(2, '2026-11-25 14:52:38', 'akmal anerol', 'Delivery', 'jalan asri', 5000, 45000, 1, '081316389380', 'manis'),
	(3, '2026-11-25 14:59:04', 'rangga rasya', 'Delivery', 'jalan engkol', 5000, 32000, 1, '08123333333333', 's'),
	(4, '2026-11-25 15:00:08', 'deardo', 'Pick Up', NULL, 0, 33000, 1, '08133333333', NULL),
	(5, '2026-11-25 16:07:01', 'deardo', 'Delivery', 'jalan ciseke', 5000, 38000, 1, '081316389380', 'sss');

/*!40101 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
