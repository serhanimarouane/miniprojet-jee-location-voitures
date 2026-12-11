CREATE DATABASE IF NOT EXISTS location_voiture CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE location_voiture;

CREATE TABLE utilisateur (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    nom VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'EMPLOYE', 'MECANICIEN') NOT NULL,
    actif BOOLEAN DEFAULT TRUE
);

CREATE TABLE categorie (
    id INT AUTO_INCREMENT PRIMARY KEY,
    libelle VARCHAR(50) NOT NULL,
    tarif_jour DECIMAL(10,2) NOT NULL,
    caution DECIMAL(10,2) NOT NULL,
    km_inclus_jour INT DEFAULT 250
);

CREATE TABLE vehicule (
    id INT AUTO_INCREMENT PRIMARY KEY,
    immatriculation VARCHAR(20) NOT NULL UNIQUE,
    marque VARCHAR(50) NOT NULL,
    modele VARCHAR(50) NOT NULL,
    annee INT NOT NULL,
    couleur VARCHAR(30),
    carburant VARCHAR(20),
    boite VARCHAR(20),
    nb_places INT,
    kilometrage INT DEFAULT 0,
    statut ENUM('DISPONIBLE', 'RESERVE', 'LOUE', 'MAINTENANCE', 'HORS_SERVICE') DEFAULT 'DISPONIBLE',
    categorie_id INT,
    date_assurance DATE,
    date_visite_technique DATE,
    FOREIGN KEY (categorie_id) REFERENCES categorie(id)
);

CREATE TABLE client (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(50) NOT NULL,
    prenom VARCHAR(50) NOT NULL,
    cin VARCHAR(20) NOT NULL UNIQUE,
    date_naissance DATE NOT NULL,
    telephone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    adresse TEXT,
    num_permis VARCHAR(30) NOT NULL UNIQUE,
    date_expiration_permis DATE NOT NULL,
    liste_noire BOOLEAN DEFAULT FALSE
);
