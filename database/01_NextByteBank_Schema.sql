/*
    NextByteBank - Database Schema Initialization
    SQL Server 2022

    Creates the database and tables only when they do not already exist.
    Existing tables and records are not deleted or overwritten.

    A new developer database will be empty after this script runs.
    This script does not export/import the current database records.
*/

IF DB_ID(N'NextByteBank') IS NULL
    CREATE DATABASE NextByteBank;
GO

USE NextByteBank;
GO

IF OBJECT_ID(N'dbo.Customers', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Customers
    (
        customer_id INT IDENTITY(1,1) NOT NULL,
        full_name NVARCHAR(100) NOT NULL,
        email NVARCHAR(100) NOT NULL,
        password_hash NVARCHAR(255) NOT NULL,
        contact_number NVARCHAR(15) NULL,
        date_of_birth DATE NULL,
        created_at DATETIME2 NULL
            CONSTRAINT DF_Customers_created_at DEFAULT (SYSDATETIME()),
        status NVARCHAR(20) NULL
            CONSTRAINT DF_Customers_status DEFAULT (N'ACTIVE'),

        CONSTRAINT PK_Customers PRIMARY KEY (customer_id),
        CONSTRAINT UQ_Customers_email UNIQUE (email),
        CONSTRAINT CK_Customers_status
            CHECK (status IN (N'ACTIVE', N'INACTIVE', N'SUSPENDED'))
    );
END;
GO

IF OBJECT_ID(N'dbo.Accounts', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Accounts
    (
        account_id INT IDENTITY(1,1) NOT NULL,
        customer_id INT NOT NULL,
        account_number NVARCHAR(20) NOT NULL,
        account_type NVARCHAR(20) NOT NULL,
        balance DECIMAL(19,4) NULL
            CONSTRAINT DF_Accounts_balance DEFAULT (0.0000),
        status NVARCHAR(20) NULL
            CONSTRAINT DF_Accounts_status DEFAULT (N'ACTIVE'),
        opened_at DATETIME2 NULL
            CONSTRAINT DF_Accounts_opened_at DEFAULT (SYSDATETIME()),

        CONSTRAINT PK_Accounts PRIMARY KEY (account_id),
        CONSTRAINT UQ_Accounts_account_number UNIQUE (account_number),
        CONSTRAINT FK_Accounts_Customers
            FOREIGN KEY (customer_id) REFERENCES dbo.Customers(customer_id),
        CONSTRAINT CK_Accounts_account_type
            CHECK (account_type IN (N'CURRENT', N'SAVINGS')),
        CONSTRAINT CK_Accounts_balance CHECK (balance >= 0),
        CONSTRAINT CK_Accounts_status
            CHECK (status IN (N'ACTIVE', N'INACTIVE', N'CLOSED', N'FROZEN'))
    );
END;
GO

IF OBJECT_ID(N'dbo.Transactions', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Transactions
    (
        transaction_id BIGINT IDENTITY(1,1) NOT NULL,
        sender_account INT NULL,
        receiver_account INT NULL,
        amount DECIMAL(19,4) NOT NULL,
        transaction_date DATETIME2 NULL
            CONSTRAINT DF_Transactions_transaction_date DEFAULT (SYSDATETIME()),
        transaction_type NVARCHAR(10) NOT NULL,
        status NVARCHAR(20) NULL
            CONSTRAINT DF_Transactions_status DEFAULT (N'PENDING'),
        reference_id NVARCHAR(50) NOT NULL,
        description NVARCHAR(500) NULL,

        CONSTRAINT PK_Transactions PRIMARY KEY (transaction_id),
        CONSTRAINT FK_Transactions_SenderAccount
            FOREIGN KEY (sender_account) REFERENCES dbo.Accounts(account_id),
        CONSTRAINT FK_Transactions_ReceiverAccount
            FOREIGN KEY (receiver_account) REFERENCES dbo.Accounts(account_id),
        CONSTRAINT CK_Transactions_amount CHECK (amount > 0),
        CONSTRAINT CK_Transactions_type
            CHECK (transaction_type IN (N'CREDIT', N'DEBIT')),
        CONSTRAINT CK_Transactions_status
            CHECK (status IN (N'FAILED', N'SUCCESS', N'PENDING'))
    );
END;
GO

SELECT s.name AS schema_name, t.name AS table_name
FROM sys.tables AS t
JOIN sys.schemas AS s ON s.schema_id = t.schema_id
WHERE s.name = N'dbo'
  AND t.name IN (N'Customers', N'Accounts', N'Transactions')
ORDER BY t.name;
GO
