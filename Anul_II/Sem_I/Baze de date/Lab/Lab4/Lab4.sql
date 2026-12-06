USE Restaurante;
GO

-- Lab 4: re-proiectare BD
-- relatiile alese (8 tabele distincte):
--   Mese - Rezervari              1:N  ->  N:1
--   CategoriiProduse - Produse    1:N  ->  M:N
--   Restaurante - Furnizori       M:N  ->  1:N
--   Clienti - Recenzii            1:N  ->  1:1


-- 0. pregatire

-- minim 10 inregistrari in fiecare tabel: Restaurante avea 7, Meniu 7, Furnizori 6
INSERT INTO Restaurante (nume, rating, nr_angajati, nr_mese) VALUES
('Hanul Dacilor', 4, 3, 2),
('Taverna Greceasca', 3, 2, 2),
('Burger Garage', 4, 3, 2);

-- restaurantele noi au id 8, 9, 10
INSERT INTO Meniu (id_restaurante) VALUES
(8), (9), (10);

-- furnizorii noi au id 7, 8, 9, 10
INSERT INTO Furnizori (nume) VALUES
('Panificatie Dorna'),
('Fructe Bio SRL'),
('Bauturi Ursus'),
('Condimente Orient');

INSERT INTO Restaurante_Furnizori (id_restaurante, id_furnizori) VALUES
(8, 3), (8, 7),
(9, 5), (9, 8), (9, 10),
(10, 4), (10, 7), (10, 9),
(2, 8), (5, 10);
GO

-- tabela in care salvam legaturile pe care le stergem
CREATE TABLE Legaturi_Eliminate
(
	NumeTabelSt VARCHAR(50),
	IdSt INT,
	NumeTabelDr VARCHAR(50),
	IdDr INT
);
GO

-- cheile straine din lab 1 nu au nume date de mine (FK__Rezervari__id_ma__...),
-- asa ca numele il caut in tabelele sistem si sterg constrangerea cu executie dinamica
CREATE OR ALTER PROCEDURE StergeCheieStraina @tabel VARCHAR(50), @tabel_referit VARCHAR(50)
AS
BEGIN
	DECLARE @nume_fk VARCHAR(200);

	SELECT @nume_fk = name
	FROM sys.foreign_keys
	WHERE parent_object_id = OBJECT_ID(@tabel)
		AND referenced_object_id = OBJECT_ID(@tabel_referit);

	EXEC('ALTER TABLE ' + @tabel + ' DROP CONSTRAINT ' + @nume_fk);
END;
GO


-- 1. Mese - Rezervari: 1:N -> N:1
-- inainte: o masa are mai multe rezervari (Rezervari.id_masa)
-- dupa: o rezervare are mai multe mese, o masa tine de o singura rezervare (Mese.id_rezervare)
ALTER TABLE Mese
ADD id_rezervare INT;
GO

-- o masa cu mai multe rezervari o pastreaza pe cea cu id-ul cel mai mare
UPDATE Mese
SET id_rezervare = (SELECT MAX(Rz.id) FROM Rezervari Rz WHERE Rz.id_masa = Mese.id);

-- restul legaturilor se pierd, le salvam
INSERT INTO Legaturi_Eliminate (NumeTabelSt, IdSt, NumeTabelDr, IdDr)
SELECT 'Mese', M.id, 'Rezervari', Rz.id
FROM Mese M
	INNER JOIN Rezervari Rz ON Rz.id_masa = M.id
WHERE Rz.id <> M.id_rezervare;

-- stergem vechea legatura (intai cheia straina, apoi coloana)
EXEC StergeCheieStraina 'Rezervari', 'Mese';
ALTER TABLE Rezervari
DROP COLUMN id_masa;

ALTER TABLE Mese
ADD CONSTRAINT fk_Mese_Rezervari FOREIGN KEY (id_rezervare) REFERENCES Rezervari(id);
GO


-- 2. CategoriiProduse - Produse: 1:N -> M:N
-- inainte: un produs e intr-o singura categorie (Produse.id_categorii_produse)
-- dupa: un produs poate fi in mai multe categorii (tabela de legatura)
CREATE TABLE CategoriiProduse_Produse
(
	id_categorii_produse INT FOREIGN KEY REFERENCES CategoriiProduse(id),
	id_produse INT FOREIGN KEY REFERENCES Produse(id),
	CONSTRAINT pk_CategoriiProduse_Produse PRIMARY KEY (id_categorii_produse, id_produse)
);
GO

-- mutam legaturile existente, aici nu se pierde nimic
INSERT INTO CategoriiProduse_Produse (id_categorii_produse, id_produse)
SELECT id_categorii_produse, id
FROM Produse
WHERE id_categorii_produse IS NOT NULL;

EXEC StergeCheieStraina 'Produse', 'CategoriiProduse';
ALTER TABLE Produse
DROP COLUMN id_categorii_produse;
GO


-- 3. Restaurante - Furnizori: M:N -> 1:N
-- inainte: un furnizor livreaza la mai multe restaurante (Restaurante_Furnizori)
-- dupa: un furnizor livreaza la un singur restaurant (Furnizori.id_restaurant)
ALTER TABLE Furnizori
ADD id_restaurant INT;
GO

-- un furnizor cu mai multe restaurante il pastreaza pe cel cu id-ul cel mai mare
UPDATE Furnizori
SET id_restaurant = (SELECT MAX(RF.id_restaurante) FROM Restaurante_Furnizori RF WHERE RF.id_furnizori = Furnizori.id);

INSERT INTO Legaturi_Eliminate (NumeTabelSt, IdSt, NumeTabelDr, IdDr)
SELECT 'Restaurante', RF.id_restaurante, 'Furnizori', RF.id_furnizori
FROM Restaurante_Furnizori RF
	INNER JOIN Furnizori F ON F.id = RF.id_furnizori
WHERE RF.id_restaurante <> F.id_restaurant;

-- tabela de legatura nu mai e necesara
DROP TABLE Restaurante_Furnizori;

ALTER TABLE Furnizori
ADD CONSTRAINT fk_Furnizori_Restaurante FOREIGN KEY (id_restaurant) REFERENCES Restaurante(id);
GO


-- 4. Clienti - Recenzii: 1:N -> 1:1
-- inainte: un client are mai multe recenzii (Recenzii.id_client)
-- dupa: un client are o singura recenzie (Clienti.id_recenzie, UNIQUE)
ALTER TABLE Clienti
ADD id_recenzie INT;
GO

-- un client cu mai multe recenzii o pastreaza pe cea cu id-ul cel mai mare
UPDATE Clienti
SET id_recenzie = (SELECT MAX(Rec.id) FROM Recenzii Rec WHERE Rec.id_client = Clienti.id);

INSERT INTO Legaturi_Eliminate (NumeTabelSt, IdSt, NumeTabelDr, IdDr)
SELECT 'Clienti', C.id, 'Recenzii', Rec.id
FROM Clienti C
	INNER JOIN Recenzii Rec ON Rec.id_client = C.id
WHERE Rec.id <> C.id_recenzie;

EXEC StergeCheieStraina 'Recenzii', 'Clienti';
ALTER TABLE Recenzii
DROP COLUMN id_client;

ALTER TABLE Clienti
ADD CONSTRAINT fk_Clienti_Recenzii FOREIGN KEY (id_recenzie) REFERENCES Recenzii(id);

-- UNIQUE = doi clienti nu pot avea aceeasi recenzie, asta face relatia 1:1
ALTER TABLE Clienti
ADD CONSTRAINT uq_Clienti_id_recenzie UNIQUE (id_recenzie);
GO


-- legaturile eliminate la 1, 3 si 4
SELECT * FROM Legaturi_Eliminate;