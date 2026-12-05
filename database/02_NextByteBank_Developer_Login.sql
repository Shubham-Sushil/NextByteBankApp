/*
  NextByteBank - Local Developer Login Setup
  -------------------------------------------
  Run this AFTER 01_NextByteBank_Schema.sql on each developer's OWN local
  SQL Server instance.

  IMPORTANT:
  1. Replace the two placeholder values before running this script.
  2. Give each teammate a different login name and strong password.
  3. Never commit this edited file or share passwords in Git.
  4. This creates a SQL Server login and grants access only to NextByteBank.
*/

USE [master];
GO

IF SUSER_ID(N'REPLACE_WITH_DEVELOPER_LOGIN') IS NULL
BEGIN
    CREATE LOGIN [REPLACE_WITH_DEVELOPER_LOGIN]
    WITH PASSWORD = N'REPLACE_WITH_A_STRONG_UNIQUE_PASSWORD',
         CHECK_POLICY = ON,
         CHECK_EXPIRATION = ON;
END;
GO

USE [NextByteBank];
GO

IF DATABASE_PRINCIPAL_ID(N'REPLACE_WITH_DEVELOPER_LOGIN') IS NULL
BEGIN
    CREATE USER [REPLACE_WITH_DEVELOPER_LOGIN]
    FOR LOGIN [REPLACE_WITH_DEVELOPER_LOGIN];
END;
GO

-- Local development only: allows this developer to work with this database.
-- It does NOT grant server-wide administrator privileges.
ALTER ROLE [db_owner] ADD MEMBER [REPLACE_WITH_DEVELOPER_LOGIN];
GO

PRINT 'Developer login setup completed for the NextByteBank database.';
GO
