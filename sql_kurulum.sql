-- MySQL dump 10.13  Distrib 9.6.0, for Linux (x86_64)
--
-- Host: localhost    Database: hepsisepette_db
-- ------------------------------------------------------
-- Server version	9.6.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ 'fde86d56-34cb-11f1-ba15-06bfd372ced9:1-193';

--
-- Table structure for table `kullanicilar`
--

DROP TABLE IF EXISTS `kullanicilar`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kullanicilar` (
  `id` int NOT NULL AUTO_INCREMENT,
  `email` varchar(255) NOT NULL,
  `sifre` varchar(255) NOT NULL,
  `rol` varchar(255) DEFAULT NULL,
  `bakiye` double NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kullanicilar`
--

LOCK TABLES `kullanicilar` WRITE;
/*!40000 ALTER TABLE `kullanicilar` DISABLE KEYS */;
INSERT INTO `kullanicilar` VALUES (1,'musteri1@test.com','123456','MUSTERI',18012.5),(2,'musteri2@test.com','123456','MUSTERI',2592.5),(3,'iletisim@technow.com','123456','KURUMSAL',0),(4,'satis@modaperi.com','123456','KURUMSAL',0),(5,'satis@carpo.com','112233','KURUMSAL',0),(6,'ege@test.com','321321','MUSTERI',514975),(7,'didem@test.com','1235','MUSTERI',35),(8,'eminsancaklı@test.com','343434','MUSTERI',125);
/*!40000 ALTER TABLE `kullanicilar` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `odemeler`
--

DROP TABLE IF EXISTS `odemeler`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `odemeler` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `durum` varchar(255) DEFAULT NULL,
  `islem_tarihi` datetime(6) DEFAULT NULL,
  `kart_numarasi` varchar(255) DEFAULT NULL,
  `kart_sahibi` varchar(255) DEFAULT NULL,
  `tutar` double NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `odemeler`
--

LOCK TABLES `odemeler` WRITE;
/*!40000 ALTER TABLE `odemeler` DISABLE KEYS */;
/*!40000 ALTER TABLE `odemeler` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `urunler`
--

DROP TABLE IF EXISTS `urunler`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `urunler` (
  `id` int NOT NULL AUTO_INCREMENT,
  `satici_id` int NOT NULL,
  `urun_adi` varchar(255) NOT NULL,
  `kategori` varchar(255) DEFAULT NULL,
  `fiyat` double NOT NULL,
  `stok` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `satici_id` (`satici_id`),
  CONSTRAINT `urunler_ibfk_1` FOREIGN KEY (`satici_id`) REFERENCES `kullanicilar` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=65 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `urunler`
--

LOCK TABLES `urunler` WRITE;
/*!40000 ALTER TABLE `urunler` DISABLE KEYS */;
INSERT INTO `urunler` VALUES (1,3,'Gaming Kulaklik RGB','Elektronik',1250,40),(2,3,'Bluetooth Hoparlor 10W','Elektronik',950,25),(3,3,'Akilli LED Ampul','Elektronik',300,98),(4,3,'Laptop Sogutucu Stand','Elektronik',450,15),(5,3,'Kablosuz Klavye Mouse Set','Elektronik',1100,29),(6,3,'Webcam Full HD 1080p','Elektronik',1400,20),(7,3,'USB Bellek 128GB','Elektronik',250,198),(8,3,'Harici Harddisk 1TB','Elektronik',1850,11),(9,3,'Grafik Tablet Cizim','Elektronik',2750,5),(10,3,'Akilli Priz Wifi','Elektronik',350,53),(11,4,'Spor Esortman Alti','Giyim & Moda',450,79),(12,4,'Yazlik Keten Gomlek','Giyim & Moda',550,60),(13,4,'Polar Hirka Fermuarli','Giyim & Moda',750,45),(14,4,'Klasik Deri Ayakkabi','Giyim & Moda',1950,20),(15,4,'Kislik Atki Bere Seti','Giyim & Moda',200,150),(16,4,'Paslanmaz Celik Tencere','Ev & Yasam',1200,30),(17,4,'Bambu Kesme Tahtasi','Ev & Yasam',180,100),(18,4,'Porselen Yemek Takimi','Ev & Yasam',4500,10),(19,4,'Satin Nevresim Takimi','Ev & Yasam',850,40),(20,4,'Dekoratif Duvar Tablosu','Ev & Yasam',300,25),(21,4,'Lego Sehir Serisi','Oyuncak & Hobi',1100,15),(22,4,'Satranc Takimi Miknatisli','Oyuncak & Hobi',250,50),(23,4,'Pelus Ayi 50cm','Oyuncak & Hobi',400,35),(24,3,'Oyun Bilgisayari Pro 15','Elektronik',45000,11),(25,3,'Kablosuz Oyuncu Faresi','Elektronik',850,100),(26,3,'Mekanik Klavye Mavi Switch','Elektronik',2100,45),(27,3,'27 inc 144Hz Monitor','Elektronik',8500,31),(28,3,'Akilli Telefon 128GB','Elektronik',32000,48),(29,3,'Bluetooth Kulakustu Kulaklik','Elektronik',1500,75),(30,3,'Akilli Saat Seri 5','Elektronik',3500,60),(31,3,'Tablet 10 inc 64GB','Elektronik',9000,25),(32,3,'Hizli Sarj Aleti 20W','Elektronik',450,120),(33,4,'Siyah Pamuklu Tisort L','Giyim & Moda',250,300),(34,4,'Mavi Kot Pantolon Dar Kesim','Giyim & Moda',800,150),(35,4,'Su Gecirmez Kislik Mont','Giyim & Moda',2500,40),(36,4,'Kosu Ayakkabisi Numara 42','Giyim & Moda',1800,80),(37,4,'Gri Yun Kazak','Giyim & Moda',600,59),(38,4,'Yazlik Kisa Sort','Giyim & Moda',300,119),(39,4,'Kirmizi Spor Sapka','Giyim & Moda',150,199),(40,4,'Filtre Kahve Makinesi','Ev & Yasam',3500,29),(41,4,'Akilli Robot Supurge V2','Ev & Yasam',8200,23),(42,4,'Dokunmatik Masa Lambasi','Ev & Yasam',350,100),(43,4,'Ortopedik Hafizali Yastik','Ev & Yasam',500,80),(44,4,'Seramik Kupa Seti 4lu','Ev & Yasam',250,150),(45,4,'Ahsap Duvar Saati','Ev & Yasam',200,60),(46,4,'Kaymaz Yoga Mati','Spor & Outdoor',300,100),(47,4,'Dambil Seti 2x10kg','Spor & Outdoor',800,50),(48,4,'Hizli Atlama Ipi','Spor & Outdoor',100,200),(49,4,'Celik Su Matarasi 1 Litre','Spor & Outdoor',150,300),(50,4,'Kamp Cadiri 2 Kisilik','Spor & Outdoor',2200,28),(51,4,'Ergonomik Ofis Koltugu','Ofis & Kirtasiye',4500,44),(52,4,'Cizgisiz Not Defteri A5','Ofis & Kirtasiye',50,500),(53,4,'Tukenmez Kalem Seti Mavi','Ofis & Kirtasiye',80,400),(54,4,'Ahsap Masa Duzenleyici','Ofis & Kirtasiye',120,150),(55,5,'Mikrofiber Temizlik Bezi 5li','Otomotiv & Motosiklet',80,500),(56,5,'Arac Ici Telefon Tutucu','Otomotiv & Motosiklet',150,200),(57,5,'Tasinabilir Lastik Pompasi','Otomotiv & Motosiklet',650,40),(58,4,'Oyuncak Yaris Arabasi','Oyuncak & Hobi',450,60),(59,4,'1000 Parca Manzara Yapboz','Oyuncak & Hobi',180,120),(60,4,'Uzaktan Kumandali Helikopter','Oyuncak & Hobi',850,35),(61,4,'Buyuk Boy Pelus Ayicik','Oyuncak & Hobi',350,44),(62,5,'Fiat Egea Ön Tampon Lip','Otomotiv & Motosiklet',5350.5,3);
/*!40000 ALTER TABLE `urunler` ENABLE KEYS */;
UNLOCK TABLES;
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-16 13:21:41
