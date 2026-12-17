CREATE DATABASE IF NOT EXISTS feld_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE feld_db;

CREATE TABLE IF NOT EXISTS status (
    Zuteilung INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS professoren (
    Professoren_ID INT PRIMARY KEY,
    Nachname VARCHAR(100) NULL,
    Vorname VARCHAR(100) NULL,
    E_Mail VARCHAR(150) NULL,
    Kennwort VARCHAR(100) NULL,
    Anmeldename VARCHAR(100) NULL
);

CREATE TABLE IF NOT EXISTS ppa (
    Professoren_ID INT PRIMARY KEY,
    Nachname VARCHAR(100) NOT NULL,
    Vorname VARCHAR(100) NOT NULL,
    E_Mail VARCHAR(150) NOT NULL,
    Kennwort VARCHAR(100) NOT NULL,
    Anmeldename VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS studierendensekretariat (
    ID INT PRIMARY KEY,
    Nachname VARCHAR(100) NOT NULL,
    Vorname VARCHAR(100) NOT NULL,
    E_Mail VARCHAR(150) NOT NULL,
    Kennwort VARCHAR(100) NOT NULL,
    Anmeldename VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS studenten (
    Matrikelnummer INT PRIMARY KEY,
    Nachname VARCHAR(100) NOT NULL,
    Vorname VARCHAR(100) NOT NULL,
    E_Mail VARCHAR(150) NOT NULL,
    Anmeldename VARCHAR(100) NOT NULL,
    Kennwort VARCHAR(100) NOT NULL,
    Name_Unternehmen VARCHAR(150) NOT NULL,
    Firmenanschrift VARCHAR(255) NOT NULL,
    URL_Unternehmen VARCHAR(255) NOT NULL,
    E_Mail_Unternehmen VARCHAR(150) NOT NULL,
    Firmenbetreuer VARCHAR(150) NOT NULL,
    Telefonnummer_Unternehmen VARCHAR(50) NOT NULL,
    Abteilung VARCHAR(150) NOT NULL,
    Beginn_BPS DATE NOT NULL,
    Ende_BPS DATE NOT NULL,
    Themenbereich_BPS VARCHAR(255) NOT NULL,
    Stellenbeschreibung TEXT NOT NULL,
    Professoren_ID INT NOT NULL DEFAULT 0,
    Bericht VARCHAR(10) NOT NULL DEFAULT 'nein',
    Tätigkeitsnachweis VARCHAR(10) NOT NULL DEFAULT 'nein',
    BPS_Vortrag VARCHAR(10) NOT NULL DEFAULT 'nein',
    Besuchsbericht TEXT,
    CONSTRAINT fk_studenten_professor
        FOREIGN KEY (Professoren_ID) REFERENCES professoren(Professoren_ID)
);

-- Initialer Zuteilungsstatus: 0 = waehrend der Zuteilung, 1 = nach der Zuteilung
INSERT INTO status (Zuteilung) VALUES (0);

-- Platzhalter-Datensatz (ID 0) fuer noch nicht zugeteilte Studierende
INSERT INTO professoren (Professoren_ID, Nachname, Vorname, E_Mail, Kennwort, Anmeldename)
VALUES (0, NULL, NULL, NULL, NULL, NULL);

-- Beispiel-Professoren (Anmeldename mit Punkt nach dem Vornamen)
INSERT INTO professoren (Professoren_ID, Nachname, Vorname, E_Mail, Kennwort, Anmeldename) VALUES
(1, 'Mustermann', 'Max', 'max.mustermann@hft-stuttgart.de', 'test1234', 'max.mustermann'),
(2, 'Schmidt', 'Anna', 'anna.schmidt@hft-stuttgart.de', 'test1234', 'anna.schmidt');

-- Beispiel-PPA (Anmeldename mit Punkt an zweiter Stelle)
INSERT INTO ppa (Professoren_ID, Nachname, Vorname, E_Mail, Kennwort, Anmeldename) VALUES
(10, 'Mueller', 'Petra', 'p.mueller@hft-stuttgart.de', 'test1234', 'p.mueller');

-- Beispiel-Studierendensekretariat (Anmeldename mit Bindestrich; Login ab Status = 1)
INSERT INTO studierendensekretariat (ID, Nachname, Vorname, E_Mail, Kennwort, Anmeldename) VALUES
(1, 'Weber', 'Sabine', 'studien-sekretariat@hft-stuttgart.de', 'test1234', 'studien-sekretariat');

-- Beispiel-Studierende (Anmeldename ohne Punkt und ohne Bindestrich)
INSERT INTO studenten (
    Matrikelnummer, Nachname, Vorname, E_Mail, Anmeldename, Kennwort,
    Name_Unternehmen, Firmenanschrift, URL_Unternehmen, E_Mail_Unternehmen,
    Firmenbetreuer, Telefonnummer_Unternehmen, Abteilung,
    Beginn_BPS, Ende_BPS, Themenbereich_BPS, Stellenbeschreibung,
    Professoren_ID, Bericht, Tätigkeitsnachweis, BPS_Vortrag, Besuchsbericht
) VALUES
(
    123456, 'Musterstudent', 'Lukas', '22mulu1bwi@hft-stuttgart.de', '22mulu1bwi', 'test1234',
    'Beispiel GmbH', 'Musterstrasse 1, 70174 Stuttgart', 'https://beispiel.de', 'kontakt@beispiel.de',
    'Herr Meier', '0711-123456', 'IT-Entwicklung',
    '2025-03-01', '2025-08-31', 'Softwareentwicklung', 'Entwicklung von Java-Anwendungen und Datenbankanbindung',
    0, 'nein', 'nein', 'nein', ' '
),
(
    654321, 'Becker', 'Lisa', '22beli1bwi@hft-stuttgart.de', '22beli1bwi', 'test1234',
    'Tech AG', 'Industrieweg 42, 70565 Stuttgart', 'https://tech-ag.de', 'info@tech-ag.de',
    'Frau Klein', '0711-654321', 'Data Analytics',
    '2025-03-01', '2025-08-31', 'Datenanalyse', 'Aufbau von Dashboards und ETL-Prozessen',
    1, 'nein', 'nein', 'nein', ' '
);
