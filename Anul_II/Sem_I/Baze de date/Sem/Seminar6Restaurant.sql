--Seminar 6, Varianta 2: note date restaurantelor
IF DB_ID('restauranteSem') IS NULL CREATE DATABASE restauranteSem;
GO
USE restauranteSem;
GO

--===== 1) Schema (4p) =====
DROP FUNCTION IF EXISTS dbo.EvaluariUtilizator;
DROP PROCEDURE IF EXISTS AdaugaNota;
DROP TABLE IF EXISTS Note;
DROP TABLE IF EXISTS Restaurante;
DROP TABLE IF EXISTS Utilizatori;
DROP TABLE IF EXISTS Orase;
DROP TABLE IF EXISTS TipuriRestaurant;
GO

CREATE TABLE TipuriRestaurant
(
id INT PRIMARY KEY IDENTITY(1,1),
nume NVARCHAR(50),
descriere NVARCHAR(200)
);

CREATE TABLE Orase
(
id INT PRIMARY KEY IDENTITY(1,1),
nume NVARCHAR(50)
);

--un restaurant apartine unui singur oras si unui singur tip (1:N de la oras/tip)
CREATE TABLE Restaurante
(
id INT PRIMARY KEY IDENTITY(1,1),
nume NVARCHAR(50),
adresa NVARCHAR(100),
telefon NVARCHAR(20),
id_tip INT FOREIGN KEY REFERENCES TipuriRestaurant(id),
id_oras INT FOREIGN KEY REFERENCES Orase(id)
);

CREATE TABLE Utilizatori
(
id INT PRIMARY KEY IDENTITY(1,1),
username NVARCHAR(50),
email NVARCHAR(100),
parola NVARCHAR(100)
);

--M:N intre utilizatori si restaurante; cheia compusa = o singura nota per pereche
CREATE TABLE Note
(
id_utilizator INT FOREIGN KEY REFERENCES Utilizatori(id),
id_restaurant INT FOREIGN KEY REFERENCES Restaurante(id),
nota REAL,
CONSTRAINT pk_note PRIMARY KEY (id_utilizator, id_restaurant)
);
GO

--===== 2) Procedura: adauga nota / actualizeaza daca exista (3p) =====
CREATE PROCEDURE AdaugaNota
    @id_restaurant INT,
    @id_utilizator INT,
    @nota REAL
AS
BEGIN
    IF EXISTS (SELECT * FROM Note
               WHERE id_restaurant = @id_restaurant AND id_utilizator = @id_utilizator)
        UPDATE Note
        SET nota = @nota
        WHERE id_restaurant = @id_restaurant AND id_utilizator = @id_utilizator;
    ELSE
        INSERT INTO Note (id_utilizator, id_restaurant, nota)
        VALUES (@id_utilizator, @id_restaurant, @nota);
END;
GO

--===== 3) Functie inline table-valued: evaluarile unui utilizator (2p) =====
CREATE FUNCTION dbo.EvaluariUtilizator(@email NVARCHAR(100))
RETURNS TABLE AS
RETURN SELECT T.nume AS tip_restaurant, R.nume AS restaurant, R.telefon,
              O.nume AS oras, N.nota, U.username, U.email
       FROM Utilizatori U
       INNER JOIN Note N ON N.id_utilizator = U.id
       INNER JOIN Restaurante R ON N.id_restaurant = R.id
       INNER JOIN TipuriRestaurant T ON R.id_tip = T.id
       INNER JOIN Orase O ON R.id_oras = O.id
       WHERE U.email = @email;
GO

--===== Date de test =====
INSERT INTO TipuriRestaurant (nume, descriere) VALUES ('Pizzerie', 'Pizza la cuptor'), ('Fast-food', 'Mancare rapida');
INSERT INTO Orase (nume) VALUES ('Cluj'), ('Iasi');
INSERT INTO Restaurante (nume, adresa, telefon, id_tip, id_oras) VALUES
('Napoli', 'Str. Dorobantilor 1', '0264111111', 1, 1),
('Burger House', 'Str. Lapusneanu 5', '0232222222', 2, 2);
INSERT INTO Utilizatori (username, email, parola) VALUES ('ana', 'ana@gmail.com', 'parola1'), ('mihai', 'mihai@gmail.com', 'parola2');
GO

EXEC AdaugaNota 1, 1, 8.5;    --insert
EXEC AdaugaNota 2, 1, 7;      --insert
EXEC AdaugaNota 1, 2, 9;      --insert
EXEC AdaugaNota 1, 1, 9.5;    --update: ana schimba nota la Napoli
GO
SELECT * FROM Note;           --ana-Napoli = 9.5
SELECT * FROM dbo.EvaluariUtilizator('ana@gmail.com');   --2 randuri
GO
