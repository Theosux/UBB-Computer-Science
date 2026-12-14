USE Restaurante;
GO

-- Lab 5: operatii CRUD
-- relatia M:N aleasa: Restaurante - Angajati (tabela de legatura Restaurante_Angajati)
-- pt fiecare din cele 3 tabele: 4 proceduri CRUD, un tabel de log, un trigger pe update si delete
-- la final: 2 view-uri si indecsi nonclustered


-- 0. curatenie, ca scriptul sa poata fi rulat de mai multe ori
-- (procedurile, functiile, triggerele si view-urile au CREATE OR ALTER, nu trebuie sterse)
ALTER TABLE Restaurante DROP CONSTRAINT IF EXISTS ck_Restaurante_rating;
ALTER TABLE Restaurante DROP CONSTRAINT IF EXISTS ck_Restaurante_nr_angajati;
ALTER TABLE Restaurante DROP CONSTRAINT IF EXISTS ck_Restaurante_nr_mese;
ALTER TABLE Angajati DROP CONSTRAINT IF EXISTS ck_Angajati_functie;
DROP TABLE IF EXISTS Restaurante_Log;
DROP TABLE IF EXISTS Angajati_Log;
DROP TABLE IF EXISTS Restaurante_Angajati_Log;
DROP INDEX IF EXISTS IX_Restaurante_nume ON Restaurante;
DROP INDEX IF EXISTS IX_Angajati_functie ON Angajati;
DROP INDEX IF EXISTS IX_Restaurante_Angajati_id_angajati ON Restaurante_Angajati;
GO


-- 1. constrangeri pe coloane
-- daca un INSERT/UPDATE le incalca, SQL Server il opreste (eroarea 547)
-- rating intre 1 si 5
ALTER TABLE Restaurante
ADD CONSTRAINT ck_Restaurante_rating CHECK (rating BETWEEN 1 AND 5);

-- numerele nu pot fi negative
ALTER TABLE Restaurante
ADD CONSTRAINT ck_Restaurante_nr_angajati CHECK (nr_angajati >= 0);

ALTER TABLE Restaurante
ADD CONSTRAINT ck_Restaurante_nr_mese CHECK (nr_mese >= 0);

-- doar functiile care exista in restaurant
ALTER TABLE Angajati
ADD CONSTRAINT ck_Angajati_functie CHECK (functie IN ('bucatar', 'ospatar', 'manager', 'barman'));

-- Restaurante_Angajati are deja din Lab1 pk compus (fara perechi duble) si fk spre ambele tabele
GO


-- 2. functii de validare
-- intorc 1 daca valoarea e buna, 0 daca nu

-- text: intre 3 si 20 de caractere, doar litere si spatii
-- parametrul e mai lung decat coloana (50), altfel un text prea lung s-ar taia singur la 20
CREATE OR ALTER FUNCTION dbo.ValideazaText(@text VARCHAR(50))
RETURNS BIT
AS
BEGIN
	IF @text IS NULL OR LEN(@text) < 3 OR LEN(@text) > 20
		RETURN 0;
	-- [^a-zA-Z ] = orice caracter care nu e litera sau spatiu
	IF @text LIKE '%[^a-zA-Z ]%'
		RETURN 0;
	RETURN 1;
END;
GO

-- rating: intre 1 si 5
CREATE OR ALTER FUNCTION dbo.ValideazaRating(@rating INT)
RETURNS BIT
AS
BEGIN
	IF @rating IS NULL OR @rating < 1 OR @rating > 5
		RETURN 0;
	RETURN 1;
END;
GO

-- numar: sa existe si sa nu fie negativ
CREATE OR ALTER FUNCTION dbo.ValideazaNumar(@numar INT)
RETURNS BIT
AS
BEGIN
	IF @numar IS NULL OR @numar < 0
		RETURN 0;
	RETURN 1;
END;
GO


-- 3. tabele de log, cate unul pt fiecare tabel
-- aceleasi coloane ca tabelul + tipul operatiei, data si ora, login-ul
CREATE TABLE Restaurante_Log
(
	id INT,
	nume VARCHAR(20),
	rating INT,
	nr_angajati INT,
	nr_mese INT,
	tip_operatie VARCHAR(10),
	data_operatie DATETIME,
	login_sql VARCHAR(100)
);

CREATE TABLE Angajati_Log
(
	id INT,
	nume VARCHAR(20),
	functie VARCHAR(20),
	tip_operatie VARCHAR(10),
	data_operatie DATETIME,
	login_sql VARCHAR(100)
);

CREATE TABLE Restaurante_Angajati_Log
(
	id_restaurante INT,
	id_angajati INT,
	tip_operatie VARCHAR(10),
	data_operatie DATETIME,
	login_sql VARCHAR(100)
);
GO


-- 4. triggere pe update si delete
-- deleted = randurile in forma veche (la update) sau randurile sterse (la delete)
-- inserted = randurile noi; la delete e gol, asa stim ce operatie a fost
CREATE OR ALTER TRIGGER trg_Restaurante_Log ON Restaurante
FOR UPDATE, DELETE
AS
BEGIN
	SET NOCOUNT ON;
	DECLARE @tip VARCHAR(10);

	IF EXISTS (SELECT * FROM inserted)
		SET @tip = 'UPDATE';
	ELSE
		SET @tip = 'DELETE';

	INSERT INTO Restaurante_Log (id, nume, rating, nr_angajati, nr_mese, tip_operatie, data_operatie, login_sql)
	SELECT id, nume, rating, nr_angajati, nr_mese, @tip, GETDATE(), SUSER_SNAME()
	FROM deleted;
END;
GO

CREATE OR ALTER TRIGGER trg_Angajati_Log ON Angajati
FOR UPDATE, DELETE
AS
BEGIN
	SET NOCOUNT ON;
	DECLARE @tip VARCHAR(10);

	IF EXISTS (SELECT * FROM inserted)
		SET @tip = 'UPDATE';
	ELSE
		SET @tip = 'DELETE';

	INSERT INTO Angajati_Log (id, nume, functie, tip_operatie, data_operatie, login_sql)
	SELECT id, nume, functie, @tip, GETDATE(), SUSER_SNAME()
	FROM deleted;
END;
GO

CREATE OR ALTER TRIGGER trg_Restaurante_Angajati_Log ON Restaurante_Angajati
FOR UPDATE, DELETE
AS
BEGIN
	SET NOCOUNT ON;
	DECLARE @tip VARCHAR(10);

	IF EXISTS (SELECT * FROM inserted)
		SET @tip = 'UPDATE';
	ELSE
		SET @tip = 'DELETE';

	INSERT INTO Restaurante_Angajati_Log (id_restaurante, id_angajati, tip_operatie, data_operatie, login_sql)
	SELECT id_restaurante, id_angajati, @tip, GETDATE(), SUSER_SNAME()
	FROM deleted;
END;
GO


-- 5. CRUD Restaurante
-- create: @id e parametru de iesire, primeste id-ul generat de IDENTITY
CREATE OR ALTER PROCEDURE AdaugaRestaurant @nume VARCHAR(50), @rating INT, @nr_angajati INT, @nr_mese INT, @id INT OUTPUT
AS
BEGIN
	SET NOCOUNT ON;

	IF dbo.ValideazaText(@nume) = 0
	BEGIN
		RAISERROR('Nume invalid: 3-20 caractere, doar litere si spatii.', 16, 1);
		RETURN;
	END;

	IF dbo.ValideazaRating(@rating) = 0
	BEGIN
		RAISERROR('Rating invalid: trebuie sa fie intre 1 si 5.', 16, 1);
		RETURN;
	END;

	IF dbo.ValideazaNumar(@nr_angajati) = 0 OR dbo.ValideazaNumar(@nr_mese) = 0
	BEGIN
		RAISERROR('Numarul de angajati si de mese nu poate fi negativ.', 16, 1);
		RETURN;
	END;

	INSERT INTO Restaurante (nume, rating, nr_angajati, nr_mese)
	VALUES (@nume, @rating, @nr_angajati, @nr_mese);

	SET @id = @@IDENTITY;
END;
GO

-- read
CREATE OR ALTER PROCEDURE CitesteRestaurant @id INT
AS
BEGIN
	SET NOCOUNT ON;

	IF NOT EXISTS (SELECT * FROM Restaurante WHERE id = @id)
	BEGIN
		RAISERROR('Nu exista restaurant cu acest id.', 16, 1);
		RETURN;
	END;

	SELECT * FROM Restaurante WHERE id = @id;
END;
GO

-- update: se trimit toate campurile, cele care nu se schimba raman cu valoarea veche
CREATE OR ALTER PROCEDURE ModificaRestaurant @id INT, @nume VARCHAR(50), @rating INT, @nr_angajati INT, @nr_mese INT
AS
BEGIN
	SET NOCOUNT ON;

	IF NOT EXISTS (SELECT * FROM Restaurante WHERE id = @id)
	BEGIN
		RAISERROR('Nu exista restaurant cu acest id.', 16, 1);
		RETURN;
	END;

	IF dbo.ValideazaText(@nume) = 0
	BEGIN
		RAISERROR('Nume invalid: 3-20 caractere, doar litere si spatii.', 16, 1);
		RETURN;
	END;

	IF dbo.ValideazaRating(@rating) = 0
	BEGIN
		RAISERROR('Rating invalid: trebuie sa fie intre 1 si 5.', 16, 1);
		RETURN;
	END;

	IF dbo.ValideazaNumar(@nr_angajati) = 0 OR dbo.ValideazaNumar(@nr_mese) = 0
	BEGIN
		RAISERROR('Numarul de angajati si de mese nu poate fi negativ.', 16, 1);
		RETURN;
	END;

	UPDATE Restaurante
	SET nume = @nume, rating = @rating, nr_angajati = @nr_angajati, nr_mese = @nr_mese
	WHERE id = @id;
END;
GO

-- delete
CREATE OR ALTER PROCEDURE StergeRestaurant @id INT
AS
BEGIN
	SET NOCOUNT ON;

	IF NOT EXISTS (SELECT * FROM Restaurante WHERE id = @id)
	BEGIN
		RAISERROR('Nu exista restaurant cu acest id.', 16, 1);
		RETURN;
	END;

	-- intai se sterg legaturile cu angajatii (StergeRestaurantAngajat)
	IF EXISTS (SELECT * FROM Restaurante_Angajati WHERE id_restaurante = @id)
	BEGIN
		RAISERROR('Restaurantul are angajati, sterge intai legaturile.', 16, 1);
		RETURN;
	END;

	-- daca restaurantul mai are mese, meniu etc., DELETE-ul e oprit de fk (eroarea 547)
	DELETE FROM Restaurante WHERE id = @id;
END;
GO


-- 6. CRUD Angajati
CREATE OR ALTER PROCEDURE AdaugaAngajat @nume VARCHAR(50), @functie VARCHAR(50), @id INT OUTPUT
AS
BEGIN
	SET NOCOUNT ON;

	IF dbo.ValideazaText(@nume) = 0
	BEGIN
		RAISERROR('Nume invalid: 3-20 caractere, doar litere si spatii.', 16, 1);
		RETURN;
	END;

	IF dbo.ValideazaText(@functie) = 0
	BEGIN
		RAISERROR('Functie invalida: 3-20 caractere, doar litere si spatii.', 16, 1);
		RETURN;
	END;

	-- daca functia nu e in lista, INSERT-ul e oprit de ck_Angajati_functie
	INSERT INTO Angajati (nume, functie)
	VALUES (@nume, @functie);

	SET @id = @@IDENTITY;
END;
GO

CREATE OR ALTER PROCEDURE CitesteAngajat @id INT
AS
BEGIN
	SET NOCOUNT ON;

	IF NOT EXISTS (SELECT * FROM Angajati WHERE id = @id)
	BEGIN
		RAISERROR('Nu exista angajat cu acest id.', 16, 1);
		RETURN;
	END;

	SELECT * FROM Angajati WHERE id = @id;
END;
GO

CREATE OR ALTER PROCEDURE ModificaAngajat @id INT, @nume VARCHAR(50), @functie VARCHAR(50)
AS
BEGIN
	SET NOCOUNT ON;

	IF NOT EXISTS (SELECT * FROM Angajati WHERE id = @id)
	BEGIN
		RAISERROR('Nu exista angajat cu acest id.', 16, 1);
		RETURN;
	END;

	IF dbo.ValideazaText(@nume) = 0
	BEGIN
		RAISERROR('Nume invalid: 3-20 caractere, doar litere si spatii.', 16, 1);
		RETURN;
	END;

	IF dbo.ValideazaText(@functie) = 0
	BEGIN
		RAISERROR('Functie invalida: 3-20 caractere, doar litere si spatii.', 16, 1);
		RETURN;
	END;

	UPDATE Angajati
	SET nume = @nume, functie = @functie
	WHERE id = @id;
END;
GO

CREATE OR ALTER PROCEDURE StergeAngajat @id INT
AS
BEGIN
	SET NOCOUNT ON;

	IF NOT EXISTS (SELECT * FROM Angajati WHERE id = @id)
	BEGIN
		RAISERROR('Nu exista angajat cu acest id.', 16, 1);
		RETURN;
	END;

	IF EXISTS (SELECT * FROM Restaurante_Angajati WHERE id_angajati = @id)
	BEGIN
		RAISERROR('Angajatul lucreaza la un restaurant, sterge intai legaturile.', 16, 1);
		RETURN;
	END;

	-- daca angajatul are comenzi, DELETE-ul e oprit de fk (eroarea 547)
	DELETE FROM Angajati WHERE id = @id;
END;
GO


-- 7. CRUD Restaurante_Angajati (tabela de legatura)
-- un rand = angajatul @id_angajat lucreaza la restaurantul @id_restaurant
CREATE OR ALTER PROCEDURE AdaugaRestaurantAngajat @id_restaurant INT, @id_angajat INT
AS
BEGIN
	SET NOCOUNT ON;

	IF NOT EXISTS (SELECT * FROM Restaurante WHERE id = @id_restaurant)
	BEGIN
		RAISERROR('Nu exista restaurant cu acest id.', 16, 1);
		RETURN;
	END;

	IF NOT EXISTS (SELECT * FROM Angajati WHERE id = @id_angajat)
	BEGIN
		RAISERROR('Nu exista angajat cu acest id.', 16, 1);
		RETURN;
	END;

	IF EXISTS (SELECT * FROM Restaurante_Angajati WHERE id_restaurante = @id_restaurant AND id_angajati = @id_angajat)
	BEGIN
		RAISERROR('Angajatul lucreaza deja la acest restaurant.', 16, 1);
		RETURN;
	END;

	INSERT INTO Restaurante_Angajati (id_restaurante, id_angajati)
	VALUES (@id_restaurant, @id_angajat);
END;
GO

-- read: angajatii unui restaurant
CREATE OR ALTER PROCEDURE CitesteRestaurantAngajati @id_restaurant INT
AS
BEGIN
	SET NOCOUNT ON;

	IF NOT EXISTS (SELECT * FROM Restaurante WHERE id = @id_restaurant)
	BEGIN
		RAISERROR('Nu exista restaurant cu acest id.', 16, 1);
		RETURN;
	END;

	SELECT * FROM Restaurante_Angajati WHERE id_restaurante = @id_restaurant;
END;
GO

-- update: mutam angajatul la alt restaurant
CREATE OR ALTER PROCEDURE ModificaRestaurantAngajat @id_restaurant INT, @id_angajat INT, @id_restaurant_nou INT
AS
BEGIN
	SET NOCOUNT ON;

	IF NOT EXISTS (SELECT * FROM Restaurante_Angajati WHERE id_restaurante = @id_restaurant AND id_angajati = @id_angajat)
	BEGIN
		RAISERROR('Angajatul nu lucreaza la acest restaurant.', 16, 1);
		RETURN;
	END;

	IF NOT EXISTS (SELECT * FROM Restaurante WHERE id = @id_restaurant_nou)
	BEGIN
		RAISERROR('Nu exista restaurantul nou.', 16, 1);
		RETURN;
	END;

	IF EXISTS (SELECT * FROM Restaurante_Angajati WHERE id_restaurante = @id_restaurant_nou AND id_angajati = @id_angajat)
	BEGIN
		RAISERROR('Angajatul lucreaza deja la restaurantul nou.', 16, 1);
		RETURN;
	END;

	UPDATE Restaurante_Angajati
	SET id_restaurante = @id_restaurant_nou
	WHERE id_restaurante = @id_restaurant AND id_angajati = @id_angajat;
END;
GO

CREATE OR ALTER PROCEDURE StergeRestaurantAngajat @id_restaurant INT, @id_angajat INT
AS
BEGIN
	SET NOCOUNT ON;

	IF NOT EXISTS (SELECT * FROM Restaurante_Angajati WHERE id_restaurante = @id_restaurant AND id_angajati = @id_angajat)
	BEGIN
		RAISERROR('Angajatul nu lucreaza la acest restaurant.', 16, 1);
		RETURN;
	END;

	DELETE FROM Restaurante_Angajati
	WHERE id_restaurante = @id_restaurant AND id_angajati = @id_angajat;
END;
GO


-- 8. view-uri
-- cine unde lucreaza
CREATE OR ALTER VIEW vw_AngajatiRestaurante
AS
SELECT R.nume AS restaurant, A.nume AS angajat, A.functie
FROM Restaurante R
	INNER JOIN Restaurante_Angajati RA ON RA.id_restaurante = R.id
	INNER JOIN Angajati A ON A.id = RA.id_angajati;
GO

-- cati angajati are fiecare restaurant
CREATE OR ALTER VIEW vw_NrAngajatiRestaurant
AS
SELECT R.nume AS restaurant, COUNT(RA.id_angajati) AS nr_angajati
FROM Restaurante R
	INNER JOIN Restaurante_Angajati RA ON RA.id_restaurante = R.id
GROUP BY R.id, R.nume;
GO


-- 9. indecsi nonclustered pe tabelele din view-uri
-- cautare dupa numele restaurantului
CREATE NONCLUSTERED INDEX IX_Restaurante_nume ON Restaurante (nume);

-- cautare dupa functie; INCLUDE (nume) ca sa nu mai caute numele in tabel
CREATE NONCLUSTERED INDEX IX_Angajati_functie ON Angajati (functie) INCLUDE (nume);

-- join-ul pe id_angajati (pk-ul incepe cu id_restaurante, deci nu ajuta aici)
CREATE NONCLUSTERED INDEX IX_Restaurante_Angajati_id_angajati ON Restaurante_Angajati (id_angajati);
GO