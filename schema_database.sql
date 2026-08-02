-- Rubrica - creazione del database
-- Eseguire con:  mysql -u root -p < schema_database.sql

-- COLLATE = regole di confronto dei caratteri (case sensitive, accent sensitive, ecc.); in questo caso voglio che sia case-insensitive e accent-insensitive, quindi "à" = "a" = "A" e quindi lo imposto a utf8mb4_unicode_ci (ci = case-insensitive)
-- CHARACTER SET = set di caratteri da usare per le colonne di tipo stringa (VARCHAR, TEXT...); in questo caso voglio che sia utf8mb4 (UTF-8 con supporto ai caratteri fino a 4 byte [most-bytes-4]{come le emoji})
CREATE DATABASE IF NOT EXISTS rubrica
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE rubrica;

-- ENGINE=InnoDB perché supporta le transazioni (ACID), il rollback, l'integrità e le chiavi esterne (foreign key) [il più usato e consigliato negli stack moderni]
CREATE TABLE IF NOT EXISTS persone (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL,
    cognome   VARCHAR(100) NOT NULL,
    indirizzo VARCHAR(255) NOT NULL DEFAULT '',
    telefono  VARCHAR(50)  NOT NULL DEFAULT '',
    eta       INT          NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS utenti (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64)    NOT NULL
) ENGINE=InnoDB;

-- Utente iniziale: admin / admin
-- Il valore è lo SHA-256 esadecimale della stringa "admin", lo stesso che calcola PasswordHasher
-- ON DUPLICATE KEY UPDATE username = username serve a non generare errore se l'utente esiste già (non fa nulla -> no-op) -> idempotenza
INSERT INTO utenti (username, password_hash)
VALUES ('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918')
ON DUPLICATE KEY UPDATE username = username;
