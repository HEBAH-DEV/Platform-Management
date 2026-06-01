-- Script de création de la base de données pour GestionPlateforme

CREATE DATABASE IF NOT EXISTS GestionPlateforme;
USE GestionPlateforme;

-- Table des Administrateurs (pour le Login)
CREATE TABLE IF NOT EXISTS admin (
    cin VARCHAR(50) PRIMARY KEY,
    password VARCHAR(255) NOT NULL
);

-- Table des Utilisateurs
CREATE TABLE IF NOT EXISTS utilisateur (
    id_U INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    cin VARCHAR(50) NOT NULL UNIQUE,
    tel VARCHAR(30),
    date_naissance DATE,
    status VARCHAR(50),
    orientation VARCHAR(100)
);

-- Table des Projets
CREATE TABLE IF NOT EXISTS projet (
    id_P INT AUTO_INCREMENT PRIMARY KEY,
    intitule_p VARCHAR(255) NOT NULL,
    n_porteur_p0 VARCHAR(150),
    n_porteur_p1 VARCHAR(150),
    montant_engage_p DOUBLE NOT NULL,
    cont_num VARCHAR(100),
    cont_nat VARCHAR(100)
);

-- Table des Réservations de Salles
CREATE TABLE IF NOT EXISTS reservations (
    id_reservation INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    salle_name VARCHAR(100) NOT NULL,
    reservation_date DATE NOT NULL,
    time_slot VARCHAR(50) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES utilisateur(id_U) ON DELETE CASCADE
);

-- Insertion d'un compte administrateur de test par défaut
INSERT INTO admin (cin, password) VALUES ('admin', 'admin')
ON DUPLICATE KEY UPDATE cin = cin;
