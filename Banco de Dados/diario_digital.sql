CREATE DATABASE  IF NOT EXISTS `diario_digital` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `diario_digital`;
-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: diario_digital
-- ------------------------------------------------------
-- Server version	8.0.44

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
-- Table structure for table `aluno`
--

DROP TABLE IF EXISTS `aluno`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `aluno` (
  `idAluno` int NOT NULL AUTO_INCREMENT,
  `nome` varchar(150) NOT NULL,
  `dataNascimento` date NOT NULL,
  `endereco` varchar(200) NOT NULL,
  `telefone` varchar(20) NOT NULL,
  `situacao` varchar(20) NOT NULL DEFAULT 'Ativo',
  PRIMARY KEY (`idAluno`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `aluno`
--

LOCK TABLES `aluno` WRITE;
/*!40000 ALTER TABLE `aluno` DISABLE KEYS */;
INSERT INTO `aluno` VALUES (1,'Fulano','2019-05-17','Rua A','11965234788','Ativo'),(2,'Ciclano','2018-04-03','Rua B','13654813477','Ativo'),(4,'Xisliano','2021-01-30','Rua D','11796548132','Ativo'),(5,'Betelizano','2020-01-14','Rua Nascimento','11368465477','ativo'),(6,'Flávio','2026-10-01','Endereço Institucional','1','Ativo'),(7,'José','2026-10-03','Endereço Institucional','2','Ativo'),(8,'Maria','2026-10-07','Endereço Institucional','3','Ativo'),(9,'Joaquina','2026-10-02','Endereço Institucional','4','Ativo'),(10,'Daniele','2026-10-09','Endereço Institucional','5','Ativo'),(11,'Maria','2026-10-10','Endereço Institucional','7','Ativo'),(12,'Matheus','2026-10-16','Endereço Institucional','8','Ativo'),(13,'Théo','2026-10-09','Endereço Institucional','9','Ativo'),(14,'Icaro','2026-10-01','Endereço Institucional','9','Ativo'),(15,'caleb','2026-11-13','Endereço Institucional','52316','Ativo');
/*!40000 ALTER TABLE `aluno` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `atividadeavaliativa`
--

DROP TABLE IF EXISTS `atividadeavaliativa`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `atividadeavaliativa` (
  `idAtividadeAvaliativa` int NOT NULL AUTO_INCREMENT,
  `idTurma` int NOT NULL,
  `idUsuario` int NOT NULL,
  `idTipoAtividadeAvaliativa` int NOT NULL,
  `idPeriodoLetivo` int NOT NULL,
  `descricao` varchar(150) NOT NULL,
  `dataAplicacao` date NOT NULL,
  PRIMARY KEY (`idAtividadeAvaliativa`),
  UNIQUE KEY `idTurma` (`idTurma`,`descricao`,`dataAplicacao`),
  KEY `idUsuario` (`idUsuario`),
  KEY `idTipoAtividadeAvaliativa` (`idTipoAtividadeAvaliativa`),
  KEY `idPeriodoLetivo` (`idPeriodoLetivo`),
  CONSTRAINT `atividadeavaliativa_ibfk_1` FOREIGN KEY (`idUsuario`) REFERENCES `usuario` (`idUsuario`),
  CONSTRAINT `atividadeavaliativa_ibfk_2` FOREIGN KEY (`idTurma`) REFERENCES `turma` (`idTurma`),
  CONSTRAINT `atividadeavaliativa_ibfk_3` FOREIGN KEY (`idTipoAtividadeAvaliativa`) REFERENCES `tipoatividadeavaliativa` (`idTipoAtividadeAvaliativa`),
  CONSTRAINT `atividadeavaliativa_ibfk_4` FOREIGN KEY (`idPeriodoLetivo`) REFERENCES `periodoletivo` (`idPeriodoLetivo`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `atividadeavaliativa`
--

LOCK TABLES `atividadeavaliativa` WRITE;
/*!40000 ALTER TABLE `atividadeavaliativa` DISABLE KEYS */;
INSERT INTO `atividadeavaliativa` VALUES (3,2,4,6,3,'prova','2026-03-27'),(4,3,3,2,4,'pesquisa','2026-03-27'),(5,4,5,1,6,'atividade','2026-03-27');
/*!40000 ALTER TABLE `atividadeavaliativa` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `conteudoaula`
--

DROP TABLE IF EXISTS `conteudoaula`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `conteudoaula` (
  `idConteudoAula` int NOT NULL AUTO_INCREMENT,
  `idTurma` int NOT NULL,
  `idUsuario` int NOT NULL,
  `idPeriodoLetivo` int NOT NULL,
  `dataAula` date NOT NULL,
  `descricaoConteudo` text NOT NULL,
  `recursosUtilizados` varchar(200) NOT NULL,
  PRIMARY KEY (`idConteudoAula`),
  KEY `idUsuario` (`idUsuario`),
  KEY `idTurma` (`idTurma`),
  KEY `idPeriodoLetivo` (`idPeriodoLetivo`),
  CONSTRAINT `conteudoaula_ibfk_1` FOREIGN KEY (`idUsuario`) REFERENCES `usuario` (`idUsuario`),
  CONSTRAINT `conteudoaula_ibfk_2` FOREIGN KEY (`idTurma`) REFERENCES `turma` (`idTurma`),
  CONSTRAINT `conteudoaula_ibfk_3` FOREIGN KEY (`idPeriodoLetivo`) REFERENCES `periodoletivo` (`idPeriodoLetivo`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `conteudoaula`
--

LOCK TABLES `conteudoaula` WRITE;
/*!40000 ALTER TABLE `conteudoaula` DISABLE KEYS */;
INSERT INTO `conteudoaula` VALUES (1,1,1,1,'2026-03-27','dlkfjaç','jogo'),(2,1,3,2,'2026-03-27','fjoqiejriq','brinquedo'),(4,3,3,4,'2026-03-27','v,cmvqoiwjef','tv'),(5,4,5,6,'2026-03-27','fjaosidfjqweio','parque'),(9,5,1,1,'2026-11-02','fdq f qwf wq f | BNCC: (EI03CG01) Habilidade curricular registrada pelo docente.','dfsd fas w'),(11,3,1,1,'2026-11-03','qwf qf q t | BNCC: (4523 TR GW) Habilidade curricular registrada pelo docente.','e qwerq');
/*!40000 ALTER TABLE `conteudoaula` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `escola`
--

DROP TABLE IF EXISTS `escola`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `escola` (
  `idEscola` int NOT NULL AUTO_INCREMENT,
  `nomeFantasia` varchar(150) NOT NULL,
  `razaoSocial` varchar(250) NOT NULL,
  `cnpj` varchar(18) NOT NULL,
  `endereco` varchar(250) NOT NULL,
  `telefone` varchar(20) NOT NULL,
  `email` varchar(100) NOT NULL,
  `inep` varchar(20) NOT NULL,
  PRIMARY KEY (`idEscola`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `escola`
--

LOCK TABLES `escola` WRITE;
/*!40000 ALTER TABLE `escola` DISABLE KEYS */;
INSERT INTO `escola` VALUES (1,'Escola Alfa','Escola Alfa LTDA','12345678000100','Rua A','11900000000','alfa@email.com','111111'),(2,'Escola Beta','Escola Beta LTDA','22345678000100','Rua B','11988888888','beta@email.com','222222'),(3,'Escola Gama','Escola Gama LTDA','32345678000100','Rua C','11977777777','gama@email.com','333333'),(4,'Escola Delta','Escola Delta LTDA','42345678000100','Rua D','11966666666','delta@email.com','444444');
/*!40000 ALTER TABLE `escola` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `filmes`
--

DROP TABLE IF EXISTS `filmes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `filmes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nome` varchar(150) COLLATE utf8mb4_general_ci NOT NULL,
  `datalancamento` date NOT NULL,
  `categoria` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `filmes`
--

LOCK TABLES `filmes` WRITE;
/*!40000 ALTER TABLE `filmes` DISABLE KEYS */;
/*!40000 ALTER TABLE `filmes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `frequencia`
--

DROP TABLE IF EXISTS `frequencia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `frequencia` (
  `idFrequencia` int NOT NULL AUTO_INCREMENT,
  `idConteudoAula` int NOT NULL,
  `idMatricula` int NOT NULL,
  `presenca` tinyint(1) NOT NULL,
  `observacoes` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`idFrequencia`),
  KEY `idConteudoAula` (`idConteudoAula`),
  KEY `idMatricula` (`idMatricula`),
  CONSTRAINT `frequencia_ibfk_1` FOREIGN KEY (`idConteudoAula`) REFERENCES `conteudoaula` (`idConteudoAula`),
  CONSTRAINT `frequencia_ibfk_2` FOREIGN KEY (`idMatricula`) REFERENCES `matricula` (`idMatricula`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `frequencia`
--

LOCK TABLES `frequencia` WRITE;
/*!40000 ALTER TABLE `frequencia` DISABLE KEYS */;
INSERT INTO `frequencia` VALUES (1,1,7,0,'ok'),(2,2,8,1,'ok'),(4,5,10,1,'ok'),(5,5,10,1,'Chamar família'),(6,1,15,0,'fds fqwf wq'),(7,1,13,1,''),(8,1,15,0,'fds fqwf wq'),(9,1,13,1,''),(10,1,14,1,''),(11,1,13,0,''),(12,1,9,0,''),(13,1,17,0,''),(14,1,18,1,''),(15,1,11,0,''),(16,1,12,1,''),(17,1,11,0,''),(18,1,12,1,''),(19,1,20,0,'');
/*!40000 ALTER TABLE `frequencia` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `matricula`
--

DROP TABLE IF EXISTS `matricula`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `matricula` (
  `idMatricula` int NOT NULL AUTO_INCREMENT,
  `idAluno` int NOT NULL,
  `idTurma` int NOT NULL,
  `dataMatricula` date NOT NULL,
  `matriculaSituacao` varchar(20) NOT NULL DEFAULT 'Ativa',
  PRIMARY KEY (`idMatricula`),
  KEY `idAluno` (`idAluno`),
  KEY `idTurma` (`idTurma`),
  CONSTRAINT `matricula_ibfk_1` FOREIGN KEY (`idAluno`) REFERENCES `aluno` (`idAluno`),
  CONSTRAINT `matricula_ibfk_2` FOREIGN KEY (`idTurma`) REFERENCES `turma` (`idTurma`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `matricula`
--

LOCK TABLES `matricula` WRITE;
/*!40000 ALTER TABLE `matricula` DISABLE KEYS */;
INSERT INTO `matricula` VALUES (7,2,3,'2026-03-30','Ativa'),(8,4,3,'2025-12-17','Ativa'),(9,5,4,'2025-11-15','Ativa'),(10,2,3,'2025-12-10','Ativa'),(11,6,5,'2026-10-31','Ativa'),(12,7,5,'2026-10-31','Ativa'),(13,8,2,'2026-10-31','Ativa'),(14,9,2,'2026-10-31','Ativa'),(15,10,1,'2026-10-31','Ativa'),(16,11,1,'2026-10-31','Ativa'),(17,12,4,'2026-10-31','Ativa'),(18,13,4,'2026-10-31','Ativa'),(19,14,3,'2026-10-31','Ativa'),(20,15,6,'2026-11-03','Ativa');
/*!40000 ALTER TABLE `matricula` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nota`
--

DROP TABLE IF EXISTS `nota`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nota` (
  `idNota` int NOT NULL AUTO_INCREMENT,
  `idMatricula` int NOT NULL,
  `idAtividadeAvaliativa` int NOT NULL,
  `nota` decimal(4,2) NOT NULL,
  PRIMARY KEY (`idNota`),
  UNIQUE KEY `idMatricula` (`idMatricula`,`idAtividadeAvaliativa`),
  KEY `idAtividadeAvaliativa` (`idAtividadeAvaliativa`),
  CONSTRAINT `nota_ibfk_1` FOREIGN KEY (`idMatricula`) REFERENCES `matricula` (`idMatricula`),
  CONSTRAINT `nota_ibfk_2` FOREIGN KEY (`idAtividadeAvaliativa`) REFERENCES `atividadeavaliativa` (`idAtividadeAvaliativa`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nota`
--

LOCK TABLES `nota` WRITE;
/*!40000 ALTER TABLE `nota` DISABLE KEYS */;
INSERT INTO `nota` VALUES (2,8,3,4.00),(3,9,4,6.00),(5,9,5,6.00),(6,15,4,6.00),(7,13,4,8.00),(8,11,4,5.00),(9,12,4,9.00),(10,20,4,10.00);
/*!40000 ALTER TABLE `nota` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `periodoletivo`
--

DROP TABLE IF EXISTS `periodoletivo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `periodoletivo` (
  `idPeriodoLetivo` int NOT NULL AUTO_INCREMENT,
  `ano` int NOT NULL,
  `periodo` varchar(20) NOT NULL,
  `dataInicio` date NOT NULL,
  `dataFim` date NOT NULL,
  `situacaoPeriodoLetivo` varchar(20) NOT NULL DEFAULT 'Ativo',
  PRIMARY KEY (`idPeriodoLetivo`),
  UNIQUE KEY `ano` (`ano`,`periodo`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `periodoletivo`
--

LOCK TABLES `periodoletivo` WRITE;
/*!40000 ALTER TABLE `periodoletivo` DISABLE KEYS */;
INSERT INTO `periodoletivo` VALUES (1,2025,'1º bimestre','2025-02-01','2025-04-30','Ativo'),(2,2025,'2º bimestre','2025-05-01','2025-06-30','Ativo'),(3,2025,'3º bimestre','2025-08-01','2025-09-30','Ativo'),(4,2025,'4º bimestre','2025-10-01','2025-12-17','Ativo'),(6,2025,'2º semestre','2025-07-01','2025-12-17','Ativo');
/*!40000 ALTER TABLE `periodoletivo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `resultadofinal`
--

DROP TABLE IF EXISTS `resultadofinal`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `resultadofinal` (
  `idResultadoFinal` int NOT NULL AUTO_INCREMENT,
  `mediaFinal` decimal(4,2) NOT NULL,
  `frequenciaFinal` decimal(4,2) NOT NULL,
  `situacaoFinal` varchar(20) NOT NULL,
  `anoLetivo` int NOT NULL,
  `idMatricula` int NOT NULL,
  PRIMARY KEY (`idResultadoFinal`),
  KEY `idMatricula_idx` (`idMatricula`),
  CONSTRAINT `idMatricula_ResultadoFinal` FOREIGN KEY (`idMatricula`) REFERENCES `matricula` (`idMatricula`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `resultadofinal`
--

LOCK TABLES `resultadofinal` WRITE;
/*!40000 ALTER TABLE `resultadofinal` DISABLE KEYS */;
/*!40000 ALTER TABLE `resultadofinal` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `resultadoperiodo`
--

DROP TABLE IF EXISTS `resultadoperiodo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `resultadoperiodo` (
  `idResultadoPeriodo` int NOT NULL AUTO_INCREMENT,
  `mediaPeriodo` decimal(4,2) NOT NULL,
  `frequenciaPeriodo` decimal(4,2) NOT NULL,
  `situacaoPeriodo` varchar(20) NOT NULL,
  `idMatricula` int NOT NULL,
  `idPeriodoLetivo` int NOT NULL,
  PRIMARY KEY (`idResultadoPeriodo`),
  KEY `idMatricula_idx` (`idMatricula`),
  KEY `idPeriodoLetivo_idx` (`idPeriodoLetivo`),
  CONSTRAINT `idMatricula` FOREIGN KEY (`idMatricula`) REFERENCES `matricula` (`idMatricula`),
  CONSTRAINT `idPeriodoLetivo` FOREIGN KEY (`idPeriodoLetivo`) REFERENCES `periodoletivo` (`idPeriodoLetivo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `resultadoperiodo`
--

LOCK TABLES `resultadoperiodo` WRITE;
/*!40000 ALTER TABLE `resultadoperiodo` DISABLE KEYS */;
/*!40000 ALTER TABLE `resultadoperiodo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `serie`
--

DROP TABLE IF EXISTS `serie`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `serie` (
  `idSerie` int NOT NULL AUTO_INCREMENT,
  `serie` varchar(45) NOT NULL,
  PRIMARY KEY (`idSerie`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `serie`
--

LOCK TABLES `serie` WRITE;
/*!40000 ALTER TABLE `serie` DISABLE KEYS */;
INSERT INTO `serie` VALUES (1,'Berçário'),(2,'Infantil I'),(3,'Infantil II'),(4,'Infantil III'),(6,'Infantil IV'),(7,'Ensino Fundamental I');
/*!40000 ALTER TABLE `serie` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tipoatividadeavaliativa`
--

DROP TABLE IF EXISTS `tipoatividadeavaliativa`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tipoatividadeavaliativa` (
  `idTipoAtividadeAvaliativa` int NOT NULL AUTO_INCREMENT,
  `descricao` varchar(45) NOT NULL,
  PRIMARY KEY (`idTipoAtividadeAvaliativa`),
  UNIQUE KEY `descricao` (`descricao`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tipoatividadeavaliativa`
--

LOCK TABLES `tipoatividadeavaliativa` WRITE;
/*!40000 ALTER TABLE `tipoatividadeavaliativa` DISABLE KEYS */;
INSERT INTO `tipoatividadeavaliativa` VALUES (3,'Atividade de Sala'),(4,'Atividade para Casa'),(6,'Participação'),(2,'Pesquisa'),(1,'Prova');
/*!40000 ALTER TABLE `tipoatividadeavaliativa` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tipousuario`
--

DROP TABLE IF EXISTS `tipousuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tipousuario` (
  `idTipoUsuario` int NOT NULL AUTO_INCREMENT,
  `funcao` varchar(45) NOT NULL,
  PRIMARY KEY (`idTipoUsuario`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tipousuario`
--

LOCK TABLES `tipousuario` WRITE;
/*!40000 ALTER TABLE `tipousuario` DISABLE KEYS */;
INSERT INTO `tipousuario` VALUES (1,'Oficial Administrativo'),(2,'Diretor'),(3,'Coordenador Pedagógico'),(4,'Professor'),(5,'Professor Auxiliar');
/*!40000 ALTER TABLE `tipousuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `turma`
--

DROP TABLE IF EXISTS `turma`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `turma` (
  `idTurma` int NOT NULL AUTO_INCREMENT,
  `nomeTurma` varchar(45) NOT NULL,
  `idSerie` int NOT NULL,
  `sala` varchar(20) NOT NULL,
  `horario` varchar(20) NOT NULL,
  PRIMARY KEY (`idTurma`),
  KEY `idSerie` (`idSerie`),
  CONSTRAINT `turma_ibfk_1` FOREIGN KEY (`idSerie`) REFERENCES `serie` (`idSerie`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `turma`
--

LOCK TABLES `turma` WRITE;
/*!40000 ALTER TABLE `turma` DISABLE KEYS */;
INSERT INTO `turma` VALUES (1,'Cajuzinho',1,'2','manhã'),(2,'Bananinha',2,'Infantil I','tarde'),(3,'Moranguinho',4,'123','integral'),(4,'Manguinha',3,'5','intermediário'),(5,'Algodão Doce',7,'Ensino Fundamental I','Vespertino'),(6,'Pé de Moleque',7,'Ensino Fundamental I','Noturno');
/*!40000 ALTER TABLE `turma` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `idUsuario` int NOT NULL AUTO_INCREMENT,
  `nome` varchar(150) NOT NULL,
  `login` varchar(50) NOT NULL,
  `senha` varchar(255) NOT NULL,
  `idTipoUsuario` int NOT NULL,
  `situacao` tinyint DEFAULT NULL,
  `idEscola` int NOT NULL,
  PRIMARY KEY (`idUsuario`),
  KEY `idTipoUsuario` (`idTipoUsuario`),
  KEY `fk_usuario_escola` (`idEscola`),
  CONSTRAINT `fk_usuario_escola` FOREIGN KEY (`idEscola`) REFERENCES `escola` (`idEscola`),
  CONSTRAINT `usuario_ibfk_1` FOREIGN KEY (`idTipoUsuario`) REFERENCES `tipousuario` (`idTipoUsuario`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,'João Silva','joao','123',1,1,1),(3,'Carlos Santos','carlos','123',1,1,2),(4,'Ana Paula','ana','123',3,1,2),(5,'Pedro Santos','pedro','123',1,1,3);
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario_has_turma`
--

DROP TABLE IF EXISTS `usuario_has_turma`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario_has_turma` (
  `idUsuario` int NOT NULL,
  `idTurma` int NOT NULL,
  PRIMARY KEY (`idUsuario`,`idTurma`),
  KEY `idTurma` (`idTurma`),
  CONSTRAINT `usuario_has_turma_ibfk_1` FOREIGN KEY (`idUsuario`) REFERENCES `usuario` (`idUsuario`),
  CONSTRAINT `usuario_has_turma_ibfk_2` FOREIGN KEY (`idTurma`) REFERENCES `turma` (`idTurma`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario_has_turma`
--

LOCK TABLES `usuario_has_turma` WRITE;
/*!40000 ALTER TABLE `usuario_has_turma` DISABLE KEYS */;
INSERT INTO `usuario_has_turma` VALUES (5,1),(1,2),(4,3),(1,4),(1,6);
/*!40000 ALTER TABLE `usuario_has_turma` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'diario_digital'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;


/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-04  6:21:36

USE diario_digital;

SELECT * FROM diario_digital.usuario;
SELECT * FROM diario_digital.tipousuario;
SELECT * FROM diario_digital.senha;

USE diario_digital;

-- 1. Cria o tipo de usuário Master / Mantenedor (se não existir)
INSERT INTO tipousuario (idTipoUsuario, funcao)
VALUES (6, 'Master');

-- 2. Cria o seu super usuário vinculado à primeira escola (Escola Alfa, idEscola = 1)
INSERT INTO usuario (nome, login, senha, idTipoUsuario, situacao, idEscola)
VALUES ('Flávio Luz Fontes', 'master', '123', 6, 1, 1);

-- Confere se ficou certinho
SELECT * FROM tipousuario;
SELECT * FROM usuario;


USE diario_digital;

-- 1. Adiciona a coluna idEscola na tabela turma
ALTER TABLE turma
ADD COLUMN idEscola INT NOT NULL DEFAULT 1;

-- 2. Cria o vínculo (chave estrangeira) com a tabela escola
ALTER TABLE turma
ADD CONSTRAINT fk_turma_escola
FOREIGN KEY (idEscola) REFERENCES escola(idEscola);

-- 3. Confere como ficou a estrutura da tabela
DESCRIBE turma;
SELECT * FROM turma;

USE diario_digital;

-- Adiciona a coluna disciplina na tabela usuario_has_turma
ALTER TABLE usuario_has_turma
ADD COLUMN disciplina VARCHAR(60) DEFAULT 'Polivalente';

-- Confere a estrutura atualizada
DESCRIBE usuario_has_turma;
SELECT * FROM usuario_has_turma;


USE diario_digital;

ALTER TABLE usuario_has_turma
ADD COLUMN disciplina VARCHAR(100) DEFAULT 'Polivalente';

USE diario_digital;

-- 1. Garante espaço suficiente na coluna sala (evita Data truncation com "Ensino Fundamental II)
ALTER TABLE turma MODIFY COLUMN sala varchar(60);

-- 2. Garante a coluna disciplina na tabela de vínculo professor x turma
-- ALTER TABLE usuario_has_turma ADD COLUMN disciplina VARCHAR(100) default "Polivalente";

-- 3. Garante a tabela periodoLetivo caso ainda não exista
create table IF not exists periodoLetivo (
	idPeriodoLetivo int auto_increment primary key,
    descricao varchar(50) not null
    );
insert ignore into periodoLetivo (idPeriodoLetivo, descricao) values (1, '2026 - Anual');

describe periodoLetivo;
select * from periodoLetivo;