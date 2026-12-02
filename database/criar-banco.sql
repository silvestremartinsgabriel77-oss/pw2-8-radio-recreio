-- Execute uma única vez no SQL Server (por exemplo, pelo SSMS).
IF DB_ID(N'RadioRecreioDB') IS NULL
BEGIN
    CREATE DATABASE RadioRecreioDB;
END;
GO
