CREATE DATABASE  IF NOT EXISTS `gamestock` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `gamestock`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: gamestock
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `audit_log`
--

DROP TABLE IF EXISTS `audit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_log` (
  `id_log` bigint NOT NULL AUTO_INCREMENT,
  `accion` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fecha_hora` datetime(6) NOT NULL,
  `id_usuario` bigint DEFAULT NULL,
  PRIMARY KEY (`id_log`),
  KEY `FKhqlphqfxhugvbkpoux1rmpwe8` (`id_usuario`),
  CONSTRAINT `FKhqlphqfxhugvbkpoux1rmpwe8` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_log`
--

LOCK TABLES `audit_log` WRITE;
/*!40000 ALTER TABLE `audit_log` DISABLE KEYS */;
INSERT INTO `audit_log` VALUES (1,'LOGIN','Inicio de sesion correcto','2026-12-08 14:12:53.000000',1),(2,'LOGIN','Inicio de sesion correcto','2026-12-08 14:12:53.000000',2),(3,'LOGIN','Inicio de sesion correcto','2026-12-08 14:12:53.000000',3),(4,'LOGIN','Inicio de sesion correcto','2026-12-08 14:12:53.000000',4),(5,'LOGIN','Inicio de sesion correcto','2026-12-08 14:12:53.000000',5),(6,'LOGIN','Inicio de sesion correcto','2026-12-08 14:12:53.000000',6),(7,'LOGIN','Inicio de sesion correcto','2026-12-08 14:12:53.000000',7),(8,'LOGIN','Inicio de sesion correcto','2026-12-08 14:12:53.000000',8),(9,'LOGIN','Inicio de sesion correcto','2026-12-08 14:12:53.000000',9),(10,'LOGIN','Inicio de sesion correcto','2026-12-08 14:12:53.000000',10),(16,'EDITAR_PERFIL','Modificacion de los datos personales','2026-12-09 14:13:12.000000',1),(17,'EDITAR_PERFIL','Modificacion de los datos personales','2026-12-09 14:13:12.000000',2),(18,'EDITAR_PERFIL','Modificacion de los datos personales','2026-12-09 14:13:12.000000',3),(19,'EDITAR_PERFIL','Modificacion de los datos personales','2026-12-09 14:13:12.000000',4),(20,'EDITAR_PERFIL','Modificacion de los datos personales','2026-12-09 14:13:12.000000',5),(23,'LOGOUT','Cierre de sesion correcto','2026-12-10 14:13:22.000000',1),(24,'LOGOUT','Cierre de sesion correcto','2026-12-10 14:13:22.000000',2),(25,'LOGOUT','Cierre de sesion correcto','2026-12-10 14:13:22.000000',3),(26,'LOGOUT','Cierre de sesion correcto','2026-12-10 14:13:22.000000',4),(27,'LOGOUT','Cierre de sesion correcto','2026-12-10 14:13:22.000000',5);
/*!40000 ALTER TABLE `audit_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `confirmation_token`
--

DROP TABLE IF EXISTS `confirmation_token`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `confirmation_token` (
  `id_token` bigint NOT NULL AUTO_INCREMENT,
  `fecha_creacion` datetime(6) NOT NULL,
  `fecha_expiracion` datetime(6) NOT NULL,
  `token` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `utilizado` bit(1) NOT NULL,
  `id_usuario` bigint NOT NULL,
  PRIMARY KEY (`id_token`),
  UNIQUE KEY `UK54wolcn5ryqshiq8gq0epvr3v` (`token`),
  KEY `FKrbjlnsida77rr1mqxe9x0npgx` (`id_usuario`),
  CONSTRAINT `FKrbjlnsida77rr1mqxe9x0npgx` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `confirmation_token`
--

LOCK TABLES `confirmation_token` WRITE;
/*!40000 ALTER TABLE `confirmation_token` DISABLE KEYS */;
INSERT INTO `confirmation_token` VALUES (1,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-1',_binary '',1),(2,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-10',_binary '',10),(3,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-17',_binary '',17),(4,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-4',_binary '',4),(5,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-20',_binary '',20),(6,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-11',_binary '',11),(7,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-19',_binary '',19),(8,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-6',_binary '',6),(9,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-14',_binary '',14),(10,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-18',_binary '\0',18),(11,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-3',_binary '',3),(12,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-12',_binary '',12),(13,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-9',_binary '',9),(14,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-5',_binary '',5),(15,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-7',_binary '',7),(16,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-16',_binary '',16),(17,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-8',_binary '',8),(18,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-13',_binary '',13),(19,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-15',_binary '',15),(20,'2026-11-30 14:18:38.000000','2026-12-01 14:18:38.000000','confirmacion-prueba-2',_binary '',2);
/*!40000 ALTER TABLE `confirmation_token` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `equipo`
--

DROP TABLE IF EXISTS `equipo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `equipo` (
  `id_equipo` bigint NOT NULL AUTO_INCREMENT,
  `id_api` bigint DEFAULT NULL,
  `imagen` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `pais` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `siglas` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_juego` bigint NOT NULL,
  PRIMARY KEY (`id_equipo`),
  UNIQUE KEY `UKliivc8p7tiwt5x144iu4y8y2f` (`id_api`),
  KEY `FKms51uq2cm8vi6kh0txh1ql6oo` (`id_juego`),
  CONSTRAINT `FKms51uq2cm8vi6kh0txh1ql6oo` FOREIGN KEY (`id_juego`) REFERENCES `juego` (`id_juego`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `equipo`
--

LOCK TABLES `equipo` WRITE;
/*!40000 ALTER TABLE `equipo` DISABLE KEYS */;
INSERT INTO `equipo` VALUES (1,NULL,NULL,'Sentinels','Estados Unidos','SEN',1),(2,NULL,NULL,'Fnatic','Reino Unido','FNC',1),(3,NULL,NULL,'Team Heretics','España','TH',1),(4,NULL,NULL,'G2 Esports','Alemania','G2',1),(5,NULL,NULL,'T1','Corea del Sur','T1',2),(6,NULL,NULL,'Gen.G','Corea del Sur','GEN',2),(7,NULL,NULL,'KOI','España','KOI',2),(8,NULL,NULL,'Team Liquid','Países Bajos','TL',2),(9,NULL,NULL,'Natus Vincere','Ucrania','NAVI',3),(10,NULL,NULL,'Team Vitality','Francia','VIT',3),(11,NULL,NULL,'FaZe Clan','Estados Unidos','FAZE',3),(12,NULL,NULL,'Astralis','Dinamarca','AST',3),(13,NULL,NULL,'Karmine Corp','Francia','KC',4),(14,NULL,NULL,'Team Falcons','Arabia Saudí','FLC',4),(15,NULL,NULL,'Team BDS','Suiza','BDS',4),(16,NULL,NULL,'Dignitas','Estados Unidos','DIG',4),(17,NULL,NULL,'G2 Esports','Alemania','G2',5),(18,NULL,NULL,'Team Secret','Internacional','TS',5),(19,NULL,NULL,'FURIA','Brasil','FUR',5),(20,NULL,NULL,'Spacestation Gaming','Estados Unidos','SSG',5);
/*!40000 ALTER TABLE `equipo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inscripcion`
--

DROP TABLE IF EXISTS `inscripcion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inscripcion` (
  `id_inscripcion` bigint NOT NULL AUTO_INCREMENT,
  `estado` enum('ACTIVA','CANCELADA') COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_inscripcion` datetime(6) NOT NULL,
  `id_torneo` bigint NOT NULL,
  `id_usuario` bigint NOT NULL,
  PRIMARY KEY (`id_inscripcion`),
  UNIQUE KEY `UK86oadq8h3fgmjx5sbxmt9g3md` (`id_usuario`,`id_torneo`),
  KEY `FKaoas2l821tngx01xxrtig8xrs` (`id_torneo`),
  CONSTRAINT `FK97xgb6qdlqsgwc8q7h9un7v29` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`),
  CONSTRAINT `FKaoas2l821tngx01xxrtig8xrs` FOREIGN KEY (`id_torneo`) REFERENCES `torneo` (`id_torneo`)
) ENGINE=InnoDB AUTO_INCREMENT=110 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inscripcion`
--

LOCK TABLES `inscripcion` WRITE;
/*!40000 ALTER TABLE `inscripcion` DISABLE KEYS */;
INSERT INTO `inscripcion` VALUES (1,'ACTIVA','2026-12-15 00:00:00.000000',9,7),(2,'ACTIVA','2026-12-15 00:00:00.000000',9,5),(3,'ACTIVA','2026-12-15 00:00:00.000000',9,6),(4,'ACTIVA','2026-12-15 00:00:00.000000',9,4),(5,'ACTIVA','2026-12-13 00:00:00.000000',10,7),(6,'ACTIVA','2026-12-13 00:00:00.000000',10,5),(7,'ACTIVA','2026-12-13 00:00:00.000000',10,6),(8,'ACTIVA','2026-12-13 00:00:00.000000',10,4),(9,'ACTIVA','2026-12-14 00:00:00.000000',11,7),(10,'ACTIVA','2026-12-14 00:00:00.000000',11,5),(11,'ACTIVA','2026-12-14 00:00:00.000000',11,6),(12,'ACTIVA','2026-12-14 00:00:00.000000',11,4),(13,'ACTIVA','2026-12-16 00:00:00.000000',12,7),(14,'ACTIVA','2026-12-16 00:00:00.000000',12,5),(15,'ACTIVA','2026-12-16 00:00:00.000000',12,6),(16,'ACTIVA','2026-12-16 00:00:00.000000',12,4),(17,'ACTIVA','2026-11-30 00:00:00.000000',13,7),(18,'ACTIVA','2026-11-30 00:00:00.000000',13,5),(19,'ACTIVA','2026-11-30 00:00:00.000000',13,6),(20,'ACTIVA','2026-11-30 00:00:00.000000',13,4),(21,'ACTIVA','2026-12-01 00:00:00.000000',14,7),(22,'ACTIVA','2026-12-01 00:00:00.000000',14,5),(23,'ACTIVA','2026-12-01 00:00:00.000000',14,6),(24,'ACTIVA','2026-12-01 00:00:00.000000',14,4),(25,'ACTIVA','2026-12-02 00:00:00.000000',15,7),(26,'ACTIVA','2026-12-02 00:00:00.000000',15,5),(27,'ACTIVA','2026-12-02 00:00:00.000000',15,6),(28,'ACTIVA','2026-12-02 00:00:00.000000',15,4),(29,'ACTIVA','2026-12-03 00:00:00.000000',16,7),(30,'ACTIVA','2026-12-03 00:00:00.000000',16,5),(31,'ACTIVA','2026-12-03 00:00:00.000000',16,6),(32,'ACTIVA','2026-12-03 00:00:00.000000',16,4),(33,'ACTIVA','2026-11-05 00:00:00.000000',17,7),(34,'ACTIVA','2026-11-05 00:00:00.000000',17,5),(35,'ACTIVA','2026-11-05 00:00:00.000000',17,6),(36,'ACTIVA','2026-11-05 00:00:00.000000',17,4),(37,'ACTIVA','2026-11-10 00:00:00.000000',18,7),(38,'ACTIVA','2026-11-10 00:00:00.000000',18,5),(39,'ACTIVA','2026-11-10 00:00:00.000000',18,6),(40,'ACTIVA','2026-11-10 00:00:00.000000',18,4),(64,'ACTIVA','2026-12-10 13:49:02.000000',1,8),(65,'ACTIVA','2026-12-10 13:49:02.000000',1,9),(66,'ACTIVA','2026-12-10 13:49:02.000000',2,8),(67,'ACTIVA','2026-12-10 13:49:02.000000',2,9),(68,'ACTIVA','2026-12-10 13:49:02.000000',3,8),(69,'ACTIVA','2026-12-10 13:49:02.000000',3,9),(70,'ACTIVA','2026-12-10 13:49:02.000000',4,8),(71,'ACTIVA','2026-12-10 13:49:02.000000',4,9),(72,'ACTIVA','2026-12-10 13:49:02.000000',5,8),(73,'ACTIVA','2026-12-10 13:49:02.000000',5,9),(74,'ACTIVA','2026-12-10 13:49:02.000000',6,8),(75,'ACTIVA','2026-12-10 13:49:02.000000',6,9),(76,'ACTIVA','2026-12-10 13:49:02.000000',7,8),(77,'ACTIVA','2026-12-10 13:49:02.000000',7,9),(78,'ACTIVA','2026-12-10 13:49:02.000000',8,8),(79,'ACTIVA','2026-12-10 13:49:02.000000',8,9),(95,'CANCELADA','2026-12-10 13:49:10.000000',1,10),(96,'CANCELADA','2026-12-10 13:49:10.000000',2,10),(97,'CANCELADA','2026-12-10 13:49:10.000000',3,10),(98,'CANCELADA','2026-12-10 13:49:10.000000',4,10),(99,'CANCELADA','2026-12-10 13:49:10.000000',5,10),(100,'CANCELADA','2026-12-10 13:49:10.000000',6,10),(101,'CANCELADA','2026-12-10 13:49:10.000000',7,10),(102,'CANCELADA','2026-12-10 13:49:10.000000',8,10);
/*!40000 ALTER TABLE `inscripcion` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `juego`
--

DROP TABLE IF EXISTS `juego`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `juego` (
  `id_juego` bigint NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_cheapshark` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_pandascore` bigint DEFAULT NULL,
  `imagen` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_juego`),
  UNIQUE KEY `UKrucqcsm9j0cpih2bw61y563fp` (`id_cheapshark`),
  UNIQUE KEY `UK4e7ld1x0dxrksntngxxn3bhyy` (`id_pandascore`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `juego`
--

LOCK TABLES `juego` WRITE;
/*!40000 ALTER TABLE `juego` DISABLE KEYS */;
INSERT INTO `juego` VALUES (1,'Shooter táctico competitivo desarrollado por Riot Games',NULL,NULL,NULL,'Valorant'),(2,'Juego de estrategia multijugador desarrollado por Riot Games',NULL,NULL,NULL,'League of Legends'),(3,'Shooter competitivo desarrollado por Valve',NULL,NULL,NULL,'Counter-Strike 2'),(4,'Juego competitivo de fútbol con vehículos',NULL,NULL,NULL,'Rocket League'),(5,'Shooter táctico desarrollado por Ubisoft',NULL,NULL,NULL,'Rainbow Six Siege'),(6,'Battle royale desarrollado por Epic Games',NULL,NULL,NULL,'Fortnite'),(7,'Shooter multijugador por equipos',NULL,NULL,NULL,'Overwatch 2'),(8,'Juego de estrategia multijugador desarrollado por Valve',NULL,NULL,NULL,'Dota 2'),(9,'Battle royale desarrollado por Respawn Entertainment',NULL,NULL,NULL,'Apex Legends'),(10,'Battle royale de la saga Call of Duty',NULL,NULL,NULL,'Call of Duty: Warzone'),(11,'Simulador de fútbol desarrollado por EA Sports',NULL,NULL,NULL,'EA Sports FC 26'),(12,'Videojuego de construcción y supervivencia',NULL,NULL,NULL,'Minecraft'),(13,'Battle royale multijugador',NULL,NULL,NULL,'PUBG: Battlegrounds'),(14,'Videojuego de lucha desarrollado por Capcom',NULL,NULL,NULL,'Street Fighter 6'),(15,'Videojuego de lucha desarrollado por Bandai Namco',NULL,NULL,NULL,'Tekken 8'),(16,'Juego de cartas desarrollado por Blizzard',NULL,NULL,NULL,'Hearthstone'),(17,'Videojuego de estrategia en tiempo real',NULL,NULL,NULL,'StarCraft II'),(18,'Videojuego de acción y mundo abierto',NULL,NULL,NULL,'Grand Theft Auto V'),(19,'Videojuego multijugador de terror',NULL,NULL,NULL,'Dead by Daylight'),(20,'Videojuego multijugador de supervivencia',NULL,NULL,NULL,'Rust');
/*!40000 ALTER TABLE `juego` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `jugador`
--

DROP TABLE IF EXISTS `jugador`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `jugador` (
  `id_jugador` bigint NOT NULL AUTO_INCREMENT,
  `alias` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_api` bigint DEFAULT NULL,
  `imagen` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nacionalidad` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_equipo` bigint DEFAULT NULL,
  PRIMARY KEY (`id_jugador`),
  UNIQUE KEY `UKoavnja90k0u5iga9quy761nat` (`id_api`),
  KEY `FKi60lqb7emposedyui33q42u1i` (`id_equipo`),
  CONSTRAINT `FKi60lqb7emposedyui33q42u1i` FOREIGN KEY (`id_equipo`) REFERENCES `equipo` (`id_equipo`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `jugador`
--

LOCK TABLES `jugador` WRITE;
/*!40000 ALTER TABLE `jugador` DISABLE KEYS */;
INSERT INTO `jugador` VALUES (1,'TenZ',NULL,NULL,'Canadá','Tyson Ngo',1),(2,'zekken',NULL,NULL,'Estados Unidos','Zachary Patrone',1),(3,'Boaster',NULL,NULL,'Reino Unido','Jake Howlett',2),(4,'MiniBoo',NULL,NULL,'Lituania','Dominykas Lukaševičius',3),(5,'Faker',NULL,NULL,'Corea del Sur','Lee Sang-hyeok',5),(6,'Gumayusi',NULL,NULL,'Corea del Sur','Lee Min-hyeong',5),(7,'Chovy',NULL,NULL,'Corea del Sur','Jeong Ji-hoon',6),(8,'CoreJJ',NULL,NULL,'Corea del Sur','Jo Yong-in',8),(9,'b1t',NULL,NULL,'Ucrania','Valeriy Vakhovskiy',9),(10,'ZywOo',NULL,NULL,'Francia','Mathieu Herbaut',10),(11,'karrigan',NULL,NULL,'Dinamarca','Finn Andersen',11),(12,'device',NULL,NULL,'Dinamarca','Nicolai Reedtz',12),(13,'Vatira',NULL,NULL,'Francia','Axel Touret',13),(14,'trk511',NULL,NULL,'Arabia Saudí','Saleh Alrashid',14),(15,'M0nkey M00n',NULL,NULL,'Francia','Evan Rogez',15),(16,'ApparentlyJack',NULL,NULL,'Reino Unido','Jack Benton',16),(17,'Doki',NULL,NULL,'Reino Unido','Jack Robertson',17),(18,'Virtue',NULL,NULL,'Australia','Jake Grannan',17),(19,'HerdsZ',NULL,NULL,'Brasil','Gustavo Herdina',19),(20,'J9O',NULL,NULL,'Estados Unidos','Jack Burkard',20);
/*!40000 ALTER TABLE `jugador` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `oferta`
--

DROP TABLE IF EXISTS `oferta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `oferta` (
  `id_oferta` bigint NOT NULL AUTO_INCREMENT,
  `descuento` decimal(5,2) DEFAULT NULL,
  `fecha_actualizacion` datetime(6) DEFAULT NULL,
  `id_api` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `precio_oferta` decimal(10,2) DEFAULT NULL,
  `precio_original` decimal(10,2) DEFAULT NULL,
  `tienda` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_juego` bigint NOT NULL,
  PRIMARY KEY (`id_oferta`),
  UNIQUE KEY `UK298wljtup11r23qq5e0vdo2gd` (`id_api`),
  KEY `FKsln721fcsc5pbbapqo09vfhw4` (`id_juego`),
  CONSTRAINT `FKsln721fcsc5pbbapqo09vfhw4` FOREIGN KEY (`id_juego`) REFERENCES `juego` (`id_juego`)
) ENGINE=InnoDB AUTO_INCREMENT=50 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `oferta`
--

LOCK TABLES `oferta` WRITE;
/*!40000 ALTER TABLE `oferta` DISABLE KEYS */;
INSERT INTO `oferta` VALUES (1,20.00,'2026-12-10 13:53:44.000000',NULL,39.99,49.99,'Humble Store',NULL,14),(2,20.00,'2026-12-10 13:53:44.000000',NULL,39.99,49.99,'Humble Store',NULL,15),(3,20.00,'2026-12-10 13:53:44.000000',NULL,39.99,49.99,'Humble Store',NULL,18),(4,20.00,'2026-12-10 13:53:44.000000',NULL,39.99,49.99,'Humble Store',NULL,19),(5,20.00,'2026-12-10 13:53:44.000000',NULL,39.99,49.99,'Humble Store',NULL,20),(8,25.00,'2026-12-10 13:53:53.000000',NULL,44.99,59.99,'Fanatical',NULL,14),(9,25.00,'2026-12-10 13:53:53.000000',NULL,44.99,59.99,'Fanatical',NULL,15),(10,25.00,'2026-12-10 13:53:53.000000',NULL,44.99,59.99,'Fanatical',NULL,18),(11,25.00,'2026-12-10 13:53:53.000000',NULL,44.99,59.99,'Fanatical',NULL,19),(12,25.00,'2026-12-10 13:53:53.000000',NULL,44.99,59.99,'Fanatical',NULL,20),(15,40.00,'2026-12-10 13:54:03.000000',NULL,23.99,39.99,'Green Man Gaming',NULL,14),(16,40.00,'2026-12-10 13:54:03.000000',NULL,23.99,39.99,'Green Man Gaming',NULL,15),(17,40.00,'2026-12-10 13:54:03.000000',NULL,23.99,39.99,'Green Man Gaming',NULL,18),(18,40.00,'2026-12-10 13:54:03.000000',NULL,23.99,39.99,'Green Man Gaming',NULL,19),(19,40.00,'2026-12-10 13:54:03.000000',NULL,23.99,39.99,'Green Man Gaming',NULL,20),(43,50.00,'2026-12-10 14:20:44.000000',NULL,29.99,59.99,'Steam',NULL,14),(44,50.00,'2026-12-10 14:20:44.000000',NULL,29.99,59.99,'Steam',NULL,15),(45,50.00,'2026-12-10 14:20:44.000000',NULL,29.99,59.99,'Steam',NULL,18),(46,50.00,'2026-12-10 14:20:44.000000',NULL,29.99,59.99,'Steam',NULL,19),(47,50.00,'2026-12-10 14:20:44.000000',NULL,29.99,59.99,'Steam',NULL,20);
/*!40000 ALTER TABLE `oferta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `partido_real`
--

DROP TABLE IF EXISTS `partido_real`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `partido_real` (
  `id_partido_real` bigint NOT NULL AUTO_INCREMENT,
  `estado` enum('APLAZADO','CANCELADO','EN_CURSO','FINALIZADO','NO_INICIADO') COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_partido` datetime(6) DEFAULT NULL,
  `id_api` bigint DEFAULT NULL,
  `puntuacion1` int DEFAULT NULL,
  `puntuacion2` int DEFAULT NULL,
  `id_equipo1` bigint DEFAULT NULL,
  `id_equipo2` bigint DEFAULT NULL,
  `id_ganador` bigint DEFAULT NULL,
  `id_juego` bigint NOT NULL,
  PRIMARY KEY (`id_partido_real`),
  UNIQUE KEY `UKnk8vegqv6rjnnjm0s9njxhmcv` (`id_api`),
  KEY `FK7qwbhy3kd704ffgfs4cslswaw` (`id_equipo1`),
  KEY `FKiargy0glfvg92h2qewxlkoxx0` (`id_equipo2`),
  KEY `FKfdoitkfi74edorirwkfhseqak` (`id_ganador`),
  KEY `FKfcu7oljk8yq2j8y3jwn89lcqg` (`id_juego`),
  CONSTRAINT `FK7qwbhy3kd704ffgfs4cslswaw` FOREIGN KEY (`id_equipo1`) REFERENCES `equipo` (`id_equipo`),
  CONSTRAINT `FKfcu7oljk8yq2j8y3jwn89lcqg` FOREIGN KEY (`id_juego`) REFERENCES `juego` (`id_juego`),
  CONSTRAINT `FKfdoitkfi74edorirwkfhseqak` FOREIGN KEY (`id_ganador`) REFERENCES `equipo` (`id_equipo`),
  CONSTRAINT `FKiargy0glfvg92h2qewxlkoxx0` FOREIGN KEY (`id_equipo2`) REFERENCES `equipo` (`id_equipo`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `partido_real`
--

LOCK TABLES `partido_real` WRITE;
/*!40000 ALTER TABLE `partido_real` DISABLE KEYS */;
INSERT INTO `partido_real` VALUES (1,'FINALIZADO','2026-11-30 13:53:02.000000',NULL,2,1,1,2,1,1),(2,'FINALIZADO','2026-11-30 13:53:02.000000',NULL,2,1,1,3,1,1),(3,'FINALIZADO','2026-11-30 13:53:02.000000',NULL,2,1,1,4,1,1),(4,'FINALIZADO','2026-11-30 13:53:02.000000',NULL,2,1,2,3,2,1),(5,'FINALIZADO','2026-11-30 13:53:02.000000',NULL,2,1,2,4,2,1),(6,'FINALIZADO','2026-11-30 13:53:02.000000',NULL,2,1,3,4,3,1),(7,'FINALIZADO','2026-11-30 13:53:02.000000',NULL,2,1,5,6,5,2),(8,'FINALIZADO','2026-11-30 13:53:02.000000',NULL,2,1,5,7,5,2),(9,'FINALIZADO','2026-11-30 13:53:02.000000',NULL,2,1,5,8,5,2),(10,'FINALIZADO','2026-11-30 13:53:02.000000',NULL,2,1,6,7,6,2),(16,'NO_INICIADO','2026-12-15 13:53:13.000000',NULL,NULL,NULL,1,2,NULL,1),(17,'NO_INICIADO','2026-12-15 13:53:13.000000',NULL,NULL,NULL,1,3,NULL,1),(18,'NO_INICIADO','2026-12-15 13:53:13.000000',NULL,NULL,NULL,1,4,NULL,1),(19,'NO_INICIADO','2026-12-15 13:53:13.000000',NULL,NULL,NULL,2,3,NULL,1),(20,'NO_INICIADO','2026-12-15 13:53:13.000000',NULL,NULL,NULL,2,4,NULL,1),(23,'EN_CURSO','2026-12-10 13:53:25.000000',NULL,1,0,19,20,NULL,5),(24,'EN_CURSO','2026-12-10 13:53:25.000000',NULL,1,0,18,20,NULL,5),(25,'EN_CURSO','2026-12-10 13:53:25.000000',NULL,1,0,18,19,NULL,5),(26,'EN_CURSO','2026-12-10 13:53:25.000000',NULL,1,0,17,20,NULL,5),(27,'EN_CURSO','2026-12-10 13:53:25.000000',NULL,1,0,17,19,NULL,5);
/*!40000 ALTER TABLE `partido_real` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `partido_torneo`
--

DROP TABLE IF EXISTS `partido_torneo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `partido_torneo` (
  `id_partido_torneo` bigint NOT NULL AUTO_INCREMENT,
  `estado` enum('CANCELADO','EN_CURSO','FINALIZADO','PENDIENTE') COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_partido` datetime(6) DEFAULT NULL,
  `posicion` int NOT NULL,
  `puntuacion1` int DEFAULT NULL,
  `puntuacion2` int DEFAULT NULL,
  `ronda` int NOT NULL,
  `id_ganador` bigint DEFAULT NULL,
  `id_participante1` bigint DEFAULT NULL,
  `id_participante2` bigint DEFAULT NULL,
  `id_torneo` bigint NOT NULL,
  PRIMARY KEY (`id_partido_torneo`),
  UNIQUE KEY `UKm6s4u7gu355c99rbyn23398x3` (`id_torneo`,`ronda`,`posicion`),
  KEY `FKd0bdmci59c7v8stp559etk4g7` (`id_ganador`),
  KEY `FK9awp1wqjxyepl7g9ot4el83ot` (`id_participante1`),
  KEY `FKbqfqhkbar1dnly5x9fv05tflb` (`id_participante2`),
  CONSTRAINT `FK9awp1wqjxyepl7g9ot4el83ot` FOREIGN KEY (`id_participante1`) REFERENCES `inscripcion` (`id_inscripcion`),
  CONSTRAINT `FKbqfqhkbar1dnly5x9fv05tflb` FOREIGN KEY (`id_participante2`) REFERENCES `inscripcion` (`id_inscripcion`),
  CONSTRAINT `FKd0bdmci59c7v8stp559etk4g7` FOREIGN KEY (`id_ganador`) REFERENCES `inscripcion` (`id_inscripcion`),
  CONSTRAINT `FKfxb2gg1prec2pj0e36ty125tx` FOREIGN KEY (`id_torneo`) REFERENCES `torneo` (`id_torneo`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `partido_torneo`
--

LOCK TABLES `partido_torneo` WRITE;
/*!40000 ALTER TABLE `partido_torneo` DISABLE KEYS */;
INSERT INTO `partido_torneo` VALUES (1,'FINALIZADO','2026-12-05 00:00:00.000000',1,2,0,1,17,17,18,13),(2,'FINALIZADO','2026-12-05 00:00:00.000000',2,2,0,1,19,19,20,13),(3,'FINALIZADO','2026-12-06 00:00:00.000000',1,2,0,1,21,21,22,14),(4,'FINALIZADO','2026-12-06 00:00:00.000000',2,2,0,1,23,23,24,14),(5,'FINALIZADO','2026-12-07 00:00:00.000000',1,2,0,1,25,25,26,15),(6,'FINALIZADO','2026-12-07 00:00:00.000000',2,2,0,1,27,27,28,15),(7,'FINALIZADO','2026-12-08 00:00:00.000000',1,2,0,1,29,29,30,16),(8,'FINALIZADO','2026-12-08 00:00:00.000000',2,2,0,1,31,31,32,16),(9,'FINALIZADO','2026-11-10 00:00:00.000000',1,2,0,1,33,33,34,17),(10,'FINALIZADO','2026-11-10 00:00:00.000000',2,2,0,1,35,35,36,17),(11,'FINALIZADO','2026-11-15 00:00:00.000000',1,2,0,1,37,37,38,18),(12,'FINALIZADO','2026-11-15 00:00:00.000000',2,2,0,1,39,39,40,18),(16,'PENDIENTE','2026-12-20 00:00:00.000000',1,NULL,NULL,2,NULL,17,19,13),(17,'PENDIENTE','2026-12-18 00:00:00.000000',1,NULL,NULL,2,NULL,21,23,14),(18,'PENDIENTE','2026-12-19 00:00:00.000000',1,NULL,NULL,2,NULL,25,27,15),(19,'PENDIENTE','2026-12-22 00:00:00.000000',1,NULL,NULL,2,NULL,29,31,16),(20,'FINALIZADO','2026-11-20 00:00:00.000000',1,2,1,2,33,33,35,17),(21,'FINALIZADO','2026-11-25 00:00:00.000000',1,2,1,2,37,37,39,18),(23,'PENDIENTE','2026-12-20 00:00:00.000000',1,NULL,NULL,1,NULL,1,2,9),(24,'PENDIENTE','2026-12-20 00:00:00.000000',2,NULL,NULL,1,NULL,3,4,9),(26,'PENDIENTE','2026-12-24 00:00:00.000000',1,NULL,NULL,2,NULL,NULL,NULL,9);
/*!40000 ALTER TABLE `partido_torneo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `password_reset_token`
--

DROP TABLE IF EXISTS `password_reset_token`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `password_reset_token` (
  `id_token` bigint NOT NULL AUTO_INCREMENT,
  `fecha_creacion` datetime(6) NOT NULL,
  `fecha_expiracion` datetime(6) NOT NULL,
  `token` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `utilizado` bit(1) NOT NULL,
  `id_usuario` bigint NOT NULL,
  PRIMARY KEY (`id_token`),
  UNIQUE KEY `UKg0guo4k8krgpwuagos61oc06j` (`token`),
  KEY `FKno4ngi2ecktio49ytrq5d2cxh` (`id_usuario`),
  CONSTRAINT `FKno4ngi2ecktio49ytrq5d2cxh` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `password_reset_token`
--

LOCK TABLES `password_reset_token` WRITE;
/*!40000 ALTER TABLE `password_reset_token` DISABLE KEYS */;
INSERT INTO `password_reset_token` VALUES (1,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-1',_binary '',1),(2,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-10',_binary '',10),(3,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-17',_binary '',17),(4,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-4',_binary '',4),(5,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-20',_binary '',20),(6,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-11',_binary '',11),(7,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-19',_binary '',19),(8,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-6',_binary '',6),(9,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-14',_binary '',14),(10,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-18',_binary '',18),(11,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-3',_binary '',3),(12,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-12',_binary '',12),(13,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-9',_binary '',9),(14,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-5',_binary '',5),(15,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-7',_binary '',7),(16,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-16',_binary '',16),(17,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-8',_binary '',8),(18,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-13',_binary '',13),(19,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-15',_binary '',15),(20,'2026-12-05 14:19:04.000000','2026-12-06 14:19:04.000000','recuperacion-prueba-2',_binary '',2);
/*!40000 ALTER TABLE `password_reset_token` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rol`
--

DROP TABLE IF EXISTS `rol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rol` (
  `id_rol` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `UK43kr6s7bts1wqfv43f7jd87kp` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rol`
--

LOCK TABLES `rol` WRITE;
/*!40000 ALTER TABLE `rol` DISABLE KEYS */;
INSERT INTO `rol` VALUES (1,'ADMIN'),(3,'INVITADO'),(2,'USUARIO');
/*!40000 ALTER TABLE `rol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `torneo`
--

DROP TABLE IF EXISTS `torneo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `torneo` (
  `id_torneo` bigint NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` enum('ABIERTO','CANCELADO','CERRADO','EN_CURSO','FINALIZADO') COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_fin` date NOT NULL,
  `fecha_inicio` date NOT NULL,
  `max_participantes` int NOT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_juego` bigint NOT NULL,
  `id_organizador` bigint NOT NULL,
  PRIMARY KEY (`id_torneo`),
  KEY `FK1qf391tamq9lmabo8rf3sthf0` (`id_juego`),
  KEY `FK5uq8od1rlo86gindv9f9h2b4a` (`id_organizador`),
  CONSTRAINT `FK1qf391tamq9lmabo8rf3sthf0` FOREIGN KEY (`id_juego`) REFERENCES `juego` (`id_juego`),
  CONSTRAINT `FK5uq8od1rlo86gindv9f9h2b4a` FOREIGN KEY (`id_organizador`) REFERENCES `usuario` (`id_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `torneo`
--

LOCK TABLES `torneo` WRITE;
/*!40000 ALTER TABLE `torneo` DISABLE KEYS */;
INSERT INTO `torneo` VALUES (1,'Torneo competitivo de invierno','ABIERTO','2027-01-15','2027-01-10',16,'Valorant Winter Cup',1,1),(2,'Campeonato de League of Legends','ABIERTO','2027-01-20','2027-01-12',32,'League of Legends Championship',2,1),(3,'Competición de Fortnite','ABIERTO','2027-01-17','2027-01-15',32,'Fortnite Battle Cup',6,1),(4,'Campeonato de Rocket League','ABIERTO','2027-01-22','2027-01-18',16,'Rocket League Masters',4,1),(5,'Competición de combate PvP','ABIERTO','2027-01-25','2027-01-20',16,'Minecraft PvP Cup',12,1),(6,'Torneo de fútbol virtual','ABIERTO','2027-01-25','2027-01-22',8,'FC 26 Champions',11,1),(7,'Campeonato de lucha','ABIERTO','2027-02-05','2027-02-01',8,'Tekken Fighters Cup',15,1),(8,'Competición de Apex Legends','ABIERTO','2027-02-10','2027-02-05',16,'Apex Legends Challenge',9,1),(9,'Torneo especial de Navidad','CERRADO','2026-12-24','2026-12-20',8,'Valorant Christmas Cup',1,1),(10,'Competición de Counter-Strike 2','CERRADO','2026-12-22','2026-12-18',8,'CS2 Pro Challenge',3,1),(11,'Campeonato táctico','CERRADO','2026-12-23','2026-12-19',8,'Rainbow Six Tactical Cup',5,1),(12,'Competición de lucha individual','CERRADO','2026-12-24','2026-12-21',8,'Street Fighter Masters',14,1),(13,'Campeonato oficial de GameStock','EN_CURSO','2026-12-20','2026-12-05',8,'Valorant GameStock League',1,1),(14,'Competición de League of Legends','EN_CURSO','2026-12-18','2026-12-06',8,'LoL GameStock Cup',2,1),(15,'Campeonato de invierno','EN_CURSO','2026-12-19','2026-12-07',8,'Rocket League Winter League',4,1),(16,'Competición de Overwatch','EN_CURSO','2026-12-22','2026-12-08',8,'Overwatch Heroes Cup',7,1),(17,'Campeonato de otoño','FINALIZADO','2026-11-20','2026-11-10',8,'CS2 Autumn Cup',3,1),(18,'Competición de noviembre','FINALIZADO','2026-11-25','2026-11-15',8,'Fortnite November Cup',6,1),(19,'Torneo cancelado por falta de participantes','CANCELADO','2026-12-20','2026-12-15',16,'Dota 2 Invitational',8,1),(20,'Torneo cancelado por motivos organizativos','CANCELADO','2026-12-22','2026-12-18',32,'Warzone Battle Championship',10,1);
/*!40000 ALTER TABLE `torneo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id_usuario` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `apellidos` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `confirmado` bit(1) NOT NULL,
  `contrasena` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_registro` datetime(6) NOT NULL,
  `foto` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_proveedor` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `proveedor` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `UK5171l57faosmj8myawaucatdw` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,_binary '','Principal',_binary '','{bcrypt}$2a$10$.QZY8doAHyAMBhPwQZgMQOSCrwJ488GhLkpbMmKO3LNV7b/GhcBG6','admin@proyecto.com','2026-11-01 10:00:00.000000',NULL,NULL,'Admin',NULL),(2,_binary '','De Prueba',_binary '','{bcrypt}$2a$10$89ADwwfIDCfSMt5X3TfA1.yGdDplo1LefnVw8kTGfteuhurdbLEk6','usuario@proyecto.com','2026-11-01 10:00:00.000000',NULL,NULL,'Usuario',NULL),(3,_binary '','De Prueba',_binary '','{bcrypt}$2a$10$7M6ZJP4b8rwHSpA0e9Q/p.4.ueW8Pxl8AEBXYGtXKGZedaKYnOKYe','invitado@proyecto.com','2026-11-01 10:00:00.000000',NULL,NULL,'Invitado',NULL),(4,_binary '','García López',_binary '','{bcrypt}$2a$10$E0Hb./mJSv9Acra7sKpU6OZaeFKMl3GM7fAanCHaxofhmrzX2l182','alejandro@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Alejandro',NULL),(5,_binary '','Martínez Ruiz',_binary '','{bcrypt}$2a$10$2eTvr87eHs7soVpt4J9xsejz3aqjTUE90DpcZyDr1ICJMNAJ9SpIG','lucia@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Lucía',NULL),(6,_binary '','Rodríguez Pérez',_binary '','{bcrypt}$2a$10$j3pJZXHOIHD7zOZrgnBfDeODMTe6t4JAGaOHTPGN0vGSIhl.WhaP6','daniel@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Daniel',NULL),(7,_binary '','Sánchez Díaz',_binary '','{bcrypt}$2a$10$WO7QIUsAk4iDAfUdR5g1ROoHEQtNG5AjejCoiBoL.Bed/ZkwmzRBK','maria@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'María',NULL),(8,_binary '','Fernández Romero',_binary '','{bcrypt}$2a$10$tJMXRMHnj4dlhXsckVywO.eJo4SizCUSxQUNoRsxoJD2/yNCs1j6G','pablo@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Pablo',NULL),(9,_binary '','Gómez Torres',_binary '','{bcrypt}$2a$10$S0PmvTFr5DblhZLHvyQLhuWMWi8NBc0Fi70pe1X6bS8d2SWgMhCmi','laura@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Laura',NULL),(10,_binary '','Jiménez Moreno',_binary '','{bcrypt}$2a$10$SW71mHoSOyKxnai.OrFb7ufGuhdp4SECCjtz4wCqPFk3/eXScCaeS','adrian@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Adrián',NULL),(11,_binary '','Muñoz Castro',_binary '','{bcrypt}$2a$10$mAPLqBU8iDDq4EAfsFkWd.qDvPGZuUVtLSBNp9xr0X8MgZaFHf.AC','carmen@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Carmen',NULL),(12,_binary '','Alonso Ramos',_binary '','{bcrypt}$2a$10$2Gy9q88xbMkXNJ/0r.m32ui0eQv743nZOb6N0g633j5c4PC58Rjwy','javier@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Javier',NULL),(13,_binary '','Navarro Gil',_binary '','{bcrypt}$2a$10$nTOfHM8E.mwMT7Lm4r1WEuSUWu5wH0xTD23yM.snu3IPdJ7c2hXEq','paula@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Paula',NULL),(14,_binary '','Molina Ortiz',_binary '','{bcrypt}$2a$10$tSTMGA/XxYw5xhwuAGxfZOhqJh9QwQQWZuz8eKLVv/waj2LGu0kkm','david@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'David',NULL),(15,_binary '','Rubio Serrano',_binary '','{bcrypt}$2a$10$lXtKfotiOY1/EYwQf2kH5e0CsOVO3Jyf6qn1ugFW5efGg7Lh6gOFi','sara@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Sara',NULL),(16,_binary '','Delgado Vega',_binary '','{bcrypt}$2a$10$JeCe2jt2/MEC52Ur49mpq.WO2bh3ei/OPCvjQQopwu9fulREqkqTW','mario@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Mario',NULL),(17,_binary '','Medina Santos',_binary '','{bcrypt}$2a$10$.fAn6toEhVIiKpO2dzfGguDNPqRBgjTbN7PKmnyeQZ22o8OIxG3Vu','alba@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Alba',NULL),(18,_binary '','Castillo Reyes',_binary '\0','{bcrypt}$2a$10$xCEDZAETs3.ErhvZdJ7tBOncj4DlCq8EJfpDRQq5phwsn0gKbyF2y','hugo@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Hugo',NULL),(19,_binary '\0','Vargas León',_binary '','{bcrypt}$2a$10$DBKSRgvo6NgkuCny0xSHqOfAey/js8.hJ00j22uf7YclPsHEGiWeK','claudia@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Claudia',NULL),(20,_binary '\0','Herrera Cruz',_binary '','{bcrypt}$2a$10$X/ZmIz6A9u.HjqyL7ii/KOBXscRC0ne3SuwxuvaiMsuJbnytGpzbW','alvaro@example.com','2026-11-01 10:00:00.000000',NULL,NULL,'Álvaro',NULL);
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario_rol`
--

DROP TABLE IF EXISTS `usuario_rol`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario_rol` (
  `id_usuario` bigint NOT NULL,
  `id_rol` bigint NOT NULL,
  PRIMARY KEY (`id_usuario`,`id_rol`),
  KEY `FKkxcv7htfnm9x1wkofnud0ewql` (`id_rol`),
  CONSTRAINT `FK3ftpt75ebughsiy5g03b11akt` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`),
  CONSTRAINT `FKkxcv7htfnm9x1wkofnud0ewql` FOREIGN KEY (`id_rol`) REFERENCES `rol` (`id_rol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario_rol`
--

LOCK TABLES `usuario_rol` WRITE;
/*!40000 ALTER TABLE `usuario_rol` DISABLE KEYS */;
INSERT INTO `usuario_rol` VALUES (1,1),(2,2),(4,2),(5,2),(6,2),(7,2),(8,2),(9,2),(10,2),(11,2),(12,2),(13,2),(14,2),(15,2),(16,2),(17,2),(18,2),(19,2),(20,2),(3,3);
/*!40000 ALTER TABLE `usuario_rol` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wishlist`
--

DROP TABLE IF EXISTS `wishlist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wishlist` (
  `id_wishlist` bigint NOT NULL AUTO_INCREMENT,
  `fecha_creacion` datetime(6) NOT NULL,
  `notificar_ofertas` bit(1) NOT NULL,
  `id_juego` bigint NOT NULL,
  `id_usuario` bigint NOT NULL,
  PRIMARY KEY (`id_wishlist`),
  UNIQUE KEY `UKj0399muetkd42wunchtp5cr7u` (`id_usuario`,`id_juego`),
  KEY `FK84dxlsxd0sw3ipacn7bt3feru` (`id_juego`),
  CONSTRAINT `FK3s8a3gaje2982e6qfwtchouo6` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`),
  CONSTRAINT `FK84dxlsxd0sw3ipacn7bt3feru` FOREIGN KEY (`id_juego`) REFERENCES `juego` (`id_juego`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wishlist`
--

LOCK TABLES `wishlist` WRITE;
/*!40000 ALTER TABLE `wishlist` DISABLE KEYS */;
INSERT INTO `wishlist` VALUES (1,'2026-12-10 13:54:26.000000',_binary '',12,7),(2,'2026-12-10 13:54:26.000000',_binary '',12,5),(3,'2026-12-10 13:54:26.000000',_binary '',12,6),(4,'2026-12-10 13:54:26.000000',_binary '',12,4),(5,'2026-12-10 13:54:26.000000',_binary '',14,7),(6,'2026-12-10 13:54:26.000000',_binary '',14,5),(7,'2026-12-10 13:54:26.000000',_binary '',14,6),(8,'2026-12-10 13:54:26.000000',_binary '',14,4),(9,'2026-12-10 13:54:26.000000',_binary '',15,7),(10,'2026-12-10 13:54:26.000000',_binary '',15,5),(11,'2026-12-10 13:54:26.000000',_binary '',15,6),(12,'2026-12-10 13:54:26.000000',_binary '',15,4),(13,'2026-12-10 13:54:26.000000',_binary '',18,7),(14,'2026-12-10 13:54:26.000000',_binary '',18,5),(15,'2026-12-10 13:54:26.000000',_binary '',18,6),(16,'2026-12-10 13:54:26.000000',_binary '',18,4),(17,'2026-12-10 13:54:26.000000',_binary '',20,7),(18,'2026-12-10 13:54:26.000000',_binary '',20,5),(19,'2026-12-10 13:54:26.000000',_binary '',20,6),(20,'2026-12-10 13:54:26.000000',_binary '',20,4);
/*!40000 ALTER TABLE `wishlist` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-10 14:25:37
