USE master;
ALTER DATABASE Restaurante SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
RESTORE DATABASE Restaurante FROM DISK = 'RestauranteLab4Test_src.bak' WITH REPLACE;
ALTER DATABASE Restaurante SET MULTI_USER;


--

USE Restaurante;
SELECT CASE WHEN OBJECT_ID('Legaturi_Eliminate') IS NULL
            THEN 'ORIGINAL (backup)'
            ELSE 'MODIFICAT (Lab4)'
       END AS stare;