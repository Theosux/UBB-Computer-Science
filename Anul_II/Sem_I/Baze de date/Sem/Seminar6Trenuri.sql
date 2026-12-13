--Seminar 6, Varianta 1: gestiunea mersului trenurilor
IF DB_ID('trenuri') IS NULL CREATE DATABASE trenuri;
GO
USE trenuri;
GO

--===== 1) Schema (4p) =====
DROP VIEW IF EXISTS vw_RuteCuToateStatiile;
DROP PROCEDURE IF EXISTS AdaugaStatieLaRuta;
DROP TABLE IF EXISTS RUTE_Statii;
DROP TABLE IF EXISTS RUTE;
DROP TABLE IF EXISTS STATIE;
DROP TABLE IF EXISTS Trenuri;
DROP TABLE IF EXISTS Tipuri_Trenuri;
GO

CREATE TABLE Tipuri_Trenuri
(
id INT PRIMARY KEY IDENTITY(1,1),
descriere NVARCHAR(50)
);

CREATE TABLE Trenuri
(
id INT PRIMARY KEY IDENTITY(1,1),
nume NVARCHAR(30),
id_tip INT FOREIGN KEY REFERENCES Tipuri_Trenuri(id)   --fiecare tren apartine unui tip
);

CREATE TABLE STATIE
(
id INT PRIMARY KEY IDENTITY(1,1),
nume NVARCHAR(30)
);

CREATE TABLE RUTE
(
id INT PRIMARY KEY IDENTITY(1,1),
nume_ruta NVARCHAR(30),
id_tren INT FOREIGN KEY REFERENCES Trenuri(id)         --fiecare ruta are un tren asociat
);

--tabela de legatura M:N intre rute si statii (lista de statii a rutei)
CREATE TABLE RUTE_Statii
(
id_ruta INT FOREIGN KEY REFERENCES RUTE(id),
id_statie INT FOREIGN KEY REFERENCES STATIE(id),
ora_sosire TIME,
ora_plecare TIME,
CONSTRAINT pk_rute_statii PRIMARY KEY (id_ruta, id_statie),
CONSTRAINT ck_ore CHECK (ora_plecare >= ora_sosire)
);
GO

--===== 2) Procedura: adauga statia la ruta / actualizeaza orele (3p) =====
CREATE PROCEDURE AdaugaStatieLaRuta
    @id_ruta INT,
    @id_statie INT,
    @ora_sosire TIME,
    @ora_plecare TIME
AS
BEGIN
    IF EXISTS (SELECT * FROM RUTE_Statii
               WHERE id_ruta = @id_ruta AND id_statie = @id_statie)
        UPDATE RUTE_Statii
        SET ora_sosire = @ora_sosire, ora_plecare = @ora_plecare
        WHERE id_ruta = @id_ruta AND id_statie = @id_statie;
    ELSE
        INSERT INTO RUTE_Statii (id_ruta, id_statie, ora_sosire, ora_plecare)
        VALUES (@id_ruta, @id_statie, @ora_sosire, @ora_plecare);
END;
GO

--===== 3) View: rutele care contin toate statiile (2p) =====
--ruta e buna daca are tot atatea statii distincte cat statii exista in total
CREATE VIEW vw_RuteCuToateStatiile
AS
SELECT R.nume_ruta
FROM RUTE R
INNER JOIN RUTE_Statii RS ON RS.id_ruta = R.id
GROUP BY R.id, R.nume_ruta
HAVING COUNT(DISTINCT RS.id_statie) = (SELECT COUNT(*) FROM STATIE);
GO

--===== Date de test =====
INSERT INTO Tipuri_Trenuri (descriere) VALUES ('InterCity'), ('Regio');
INSERT INTO Trenuri (nume, id_tip) VALUES ('IC 531', 1), ('R 2001', 2);
INSERT INTO STATIE (nume) VALUES ('Bucuresti'), ('Ploiesti'), ('Brasov'), ('Cluj');
INSERT INTO RUTE (nume_ruta, id_tren) VALUES ('Bucuresti-Cluj', 1), ('Bucuresti-Brasov', 2);
GO

--ruta 1 primeste toate cele 4 statii
EXEC AdaugaStatieLaRuta 1, 1, '08:00', '08:00';
EXEC AdaugaStatieLaRuta 1, 2, '09:00', '09:05';
EXEC AdaugaStatieLaRuta 1, 3, '10:30', '10:40';
EXEC AdaugaStatieLaRuta 1, 4, '14:00', '14:00';
--ruta 2 doar 2 statii
EXEC AdaugaStatieLaRuta 2, 1, '07:00', '07:00';
EXEC AdaugaStatieLaRuta 2, 3, '10:00', '10:00';
GO

--test update: statia exista deja, se schimba orele
EXEC AdaugaStatieLaRuta 1, 2, '09:10', '09:15';
SELECT * FROM RUTE_Statii ORDER BY id_ruta, id_statie;   --ruta 1, statia 2: 09:10 / 09:15
GO

SELECT * FROM vw_RuteCuToateStatiile;   --doar 'Bucuresti-Cluj'
GO
